package com.nhom10.splitmate.expense.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.core.util.MoneyTextWatcher;
import com.nhom10.splitmate.databinding.ActivityAddExpenseBinding;
import com.nhom10.splitmate.databinding.ItemSplitRowBinding;
import com.nhom10.splitmate.expense.logic.SplitResult;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;
import com.nhom10.splitmate.member.model.Member;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Màn hình 4 – Thêm / Sửa khoản chi và cách chia tiền. */
public class AddExpenseActivity extends BaseActivity {
    private static final String EXTRA_GROUP_ID = "group_id";
    private static final String EXTRA_EXPENSE_ID = "expense_id";

    private ActivityAddExpenseBinding binding;
    private AddExpenseViewModel viewModel;
    private final Map<Long, ItemSplitRowBinding> rows = new HashMap<>();
    private boolean formBound;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickReceipt =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) viewModel.onReceiptPicked(uri);
            });

    /** expenseId = 0 khi thêm mới. */
    public static Intent newIntent(Context context, long groupId, long expenseId) {
        return new Intent(context, AddExpenseActivity.class)
                .putExtra(EXTRA_GROUP_ID, groupId)
                .putExtra(EXTRA_EXPENSE_ID, expenseId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddExpenseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        long groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        long expenseId = getIntent().getLongExtra(EXTRA_EXPENSE_ID, 0);
        SplitMateApp app = SplitMateApp.from(this);
        viewModel = new ViewModelProvider(this,
                new ViewModelFactory<>(() -> new AddExpenseViewModel(app, groupId, expenseId)))
                .get(AddExpenseViewModel.class);
        binding.toolbar.setTitle(viewModel.isEditing() ? R.string.title_edit_expense : R.string.title_add_expense);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (viewModel.isDirty()) confirmDiscard();
                else finish();
            }
        });

        viewModel.getLoaded().observe(this, loaded -> {
            if (Boolean.TRUE.equals(loaded) && !formBound) {
                formBound = true;
                bindForm();
            }
        });
        viewModel.getPreview().observe(this, this::renderPreview);
        viewModel.getReceipt().observe(this, this::renderReceipt);
        viewModel.getError().observe(this, err -> {
            binding.textError.setVisibility(err == null ? View.GONE : View.VISIBLE);
            if (err != null) binding.textError.setText(err);
        });
        viewModel.getSavedId().observe(this, id -> {
            if (id == null) return;
            if (!viewModel.isEditing()) startActivity(ExpenseDetailActivity.newIntent(this, id));
            finish();
        });

        binding.buttonSave.setOnClickListener(v -> viewModel.save());
        binding.buttonPickReceipt.setOnClickListener(v -> pickReceipt.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));
        binding.buttonRemoveReceipt.setOnClickListener(v -> viewModel.removeReceipt());
        binding.buttonDate.setOnClickListener(v -> showDatePicker());
    }

    /** Đổ dữ liệu ban đầu vào biểu mẫu (chỉ một lần sau khi tải xong). */
    private void bindForm() {
        binding.editTitle.setText(viewModel.getTitle());
        binding.editTitle.addTextChangedListener(new SimpleWatcher(s -> viewModel.setTitle(s)));
        if (viewModel.getAmount() > 0) binding.editAmount.setText(CurrencyFormatter.formatNumber(viewModel.getAmount()));
        binding.editAmount.addTextChangedListener(new MoneyTextWatcher(binding.editAmount, viewModel::setAmount));
        renderDate();

        for (Member m : viewModel.getMembers()) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_choice, binding.chipGroupPayer, false);
            chip.setId(View.generateViewId());
            chip.setText(m.getName());
            chip.setChecked(m.getId() == viewModel.getPayerId());
            chip.setOnCheckedChangeListener((c, checked) -> { if (checked) viewModel.setPayer(m.getId()); });
            binding.chipGroupPayer.addView(chip);
        }
        for (Category category : Category.values()) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_choice, binding.chipGroupCategory, false);
            chip.setId(View.generateViewId());
            chip.setText(category.getDisplayName());
            chip.setChecked(category == viewModel.getCategory());
            chip.setOnCheckedChangeListener((c, checked) -> { if (checked) viewModel.setCategory(category); });
            binding.chipGroupCategory.addView(chip);
        }

        int buttonId = viewModel.getSplitType() == SplitType.PERCENTAGE ? R.id.buttonSplitPercent
                : viewModel.getSplitType() == SplitType.CUSTOM_AMOUNT ? R.id.buttonSplitCustom : R.id.buttonSplitEqual;
        binding.toggleSplitType.check(buttonId);
        binding.toggleSplitType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            SplitType type = checkedId == R.id.buttonSplitPercent ? SplitType.PERCENTAGE
                    : checkedId == R.id.buttonSplitCustom ? SplitType.CUSTOM_AMOUNT : SplitType.EQUAL;
            viewModel.setSplitType(type);
            buildSplitRows();
        });
        buildSplitRows();
    }

    /** Dựng lại danh sách thành viên theo kiểu chia hiện tại. */
    private void buildSplitRows() {
        binding.containerSplits.removeAllViews();
        rows.clear();
        SplitType type = viewModel.getSplitType();
        for (Member m : viewModel.getMembers()) {
            ItemSplitRowBinding row = ItemSplitRowBinding.inflate(getLayoutInflater(), binding.containerSplits, false);
            UiUtils.bindAvatar(row.textAvatar, m.getName(), m.getId());
            row.textName.setText(m.getName());
            row.checkSelected.setVisibility(type == SplitType.EQUAL ? View.VISIBLE : View.GONE);
            row.layoutValue.setVisibility(type == SplitType.EQUAL ? View.GONE : View.VISIBLE);
            row.textShare.setVisibility(type == SplitType.CUSTOM_AMOUNT ? View.GONE : View.VISIBLE);

            if (type == SplitType.EQUAL) {
                row.checkSelected.setChecked(viewModel.isSelected(m.getId()));
                row.checkSelected.setOnCheckedChangeListener((c, checked) -> viewModel.setSelected(m.getId(), checked));
            } else if (type == SplitType.PERCENTAGE) {
                row.layoutValue.setSuffixText(getString(R.string.percent_suffix));
                row.editValue.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                row.editValue.setText(viewModel.getPercentInput(m.getId()));
                row.editValue.addTextChangedListener(new SimpleWatcher(s -> viewModel.setPercent(m.getId(), s)));
            } else {
                row.layoutValue.setSuffixText(getString(R.string.currency_suffix));
                row.editValue.setInputType(InputType.TYPE_CLASS_NUMBER);
                long value = viewModel.getCustomInput(m.getId());
                if (value > 0) row.editValue.setText(CurrencyFormatter.formatNumber(value));
                row.editValue.addTextChangedListener(new MoneyTextWatcher(row.editValue,
                        amount -> viewModel.setCustom(m.getId(), amount)));
            }
            rows.put(m.getId(), row);
            binding.containerSplits.addView(row.getRoot());
        }
        renderPreview(viewModel.getPreview().getValue());
    }

    private void renderPreview(SplitResult result) {
        if (result == null) return;
        Map<Long, Long> shares = new HashMap<>();
        for (ExpenseSplit s : result.getSplits()) shares.put(s.getUserId(), s.getOwedShare());
        for (Map.Entry<Long, ItemSplitRowBinding> e : rows.entrySet()) {
            Long share = shares.get(e.getKey());
            e.getValue().textShare.setText(CurrencyFormatter.format(share == null ? 0 : share));
        }
        String allocated = CurrencyFormatter.format(viewModel.getAllocatedTotal());
        String total = CurrencyFormatter.format(viewModel.getAmount());
        if (viewModel.getSplitType() == SplitType.PERCENTAGE) {
            binding.textSplitSummary.setText(getString(R.string.split_summary_percent,
                    String.format(Locale.US, "%.1f", viewModel.getPercentTotal()), allocated, total));
        } else {
            binding.textSplitSummary.setText(getString(R.string.split_summary_amount, allocated, total));
        }
        binding.textSplitSummary.setTextColor(ContextCompat.getColor(this,
                result.isSuccess() ? R.color.teal_primary : R.color.negative_red));
    }

    private void renderReceipt(String path) {
        boolean has = path != null && BitmapFactory.decodeFile(path) != null;
        binding.imageReceipt.setVisibility(has ? View.VISIBLE : View.GONE);
        binding.buttonRemoveReceipt.setVisibility(has ? View.VISIBLE : View.GONE);
        binding.buttonPickReceipt.setText(has ? R.string.action_change_receipt : R.string.action_pick_receipt);
        if (has) binding.imageReceipt.setImageBitmap(BitmapFactory.decodeFile(path));
    }

    private void renderDate() {
        binding.buttonDate.setText(getString(R.string.label_date, DateUtils.formatDate(viewModel.getExpenseDate())));
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(viewModel.getExpenseDate())
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            viewModel.setExpenseDate(selection);
            renderDate();
        });
        picker.show(getSupportFragmentManager(), "date_picker");
    }

    private void confirmDiscard() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_discard_title)
                .setMessage(R.string.confirm_discard_body)
                .setPositiveButton(R.string.action_discard, (d, w) -> finish())
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }

    /** TextWatcher rút gọn chỉ quan tâm nội dung sau khi thay đổi. */
    private static class SimpleWatcher implements TextWatcher {
        interface OnText { void onText(String text); }

        private final OnText callback;

        SimpleWatcher(OnText callback) { this.callback = callback; }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
        @Override public void afterTextChanged(Editable s) { callback.onText(s.toString()); }
    }
}
