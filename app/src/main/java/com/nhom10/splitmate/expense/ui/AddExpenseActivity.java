package com.nhom10.splitmate.expense.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.core.util.MoneyTextWatcher;
import com.nhom10.splitmate.core.util.SimpleTextWatcher;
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
    /** Dòng chia tiền của từng thành viên: userId -> dòng trên giao diện. */
    private final Map<Long, ItemSplitRowBinding> splitRows = new HashMap<>();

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
        setupScreen(binding.getRoot(), binding.toolbar, true);

        viewModel = new ViewModelProvider(this).get(AddExpenseViewModel.class);
        viewModel.start(getIntent().getLongExtra(EXTRA_GROUP_ID, 0), getIntent().getLongExtra(EXTRA_EXPENSE_ID, 0));
        binding.toolbar.setTitle(viewModel.isEditing() ? R.string.title_edit_expense : R.string.title_add_expense);

        viewModel.getLoaded().observe(this, loaded -> {
            if (loaded) bindForm();
        });
        viewModel.getPreview().observe(this, this::renderPreview);
        viewModel.getReceipt().observe(this, this::renderReceipt);
        viewModel.getError().observe(this, this::renderError);
        viewModel.getSavedId().observe(this, id -> {
            if (!viewModel.isEditing()) startActivity(ExpenseDetailActivity.newIntent(this, id));
            finish();
        });

        binding.buttonSave.setOnClickListener(v -> viewModel.save());
        binding.buttonDate.setOnClickListener(v -> showDatePicker());
        binding.buttonRemoveReceipt.setOnClickListener(v -> viewModel.removeReceipt());
        binding.buttonPickReceipt.setOnClickListener(v -> pickReceipt.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (viewModel.isDirty()) confirmDiscard();
                else finish();
            }
        });
    }

    // ----- Biểu mẫu -----

    /** Đổ dữ liệu ban đầu vào biểu mẫu sau khi tải xong. */
    private void bindForm() {
        binding.editTitle.setText(viewModel.getTitle());
        binding.editTitle.addTextChangedListener(new SimpleTextWatcher(viewModel::setTitle));
        if (viewModel.getAmount() > 0) {
            binding.editAmount.setText(CurrencyFormatter.formatNumber(viewModel.getAmount()));
        }
        binding.editAmount.addTextChangedListener(new MoneyTextWatcher(binding.editAmount, viewModel::setAmount));
        renderDate();

        for (Member member : viewModel.getMembers()) {
            addChoiceChip(binding.chipGroupPayer, member.getName(), member.getId() == viewModel.getPayerId(),
                    () -> viewModel.setPayer(member.getId()));
        }
        for (Category category : Category.values()) {
            addChoiceChip(binding.chipGroupCategory, category.getDisplayName(), category == viewModel.getCategory(),
                    () -> viewModel.setCategory(category));
        }

        binding.toggleSplitType.check(switch (viewModel.getSplitType()) {
            case EQUAL -> R.id.buttonSplitEqual;
            case PERCENTAGE -> R.id.buttonSplitPercent;
            case CUSTOM_AMOUNT -> R.id.buttonSplitCustom;
        });
        binding.toggleSplitType.addOnButtonCheckedListener((group, buttonId, isChecked) -> {
            if (!isChecked) return;
            if (buttonId == R.id.buttonSplitEqual) viewModel.setSplitType(SplitType.EQUAL);
            if (buttonId == R.id.buttonSplitPercent) viewModel.setSplitType(SplitType.PERCENTAGE);
            if (buttonId == R.id.buttonSplitCustom) viewModel.setSplitType(SplitType.CUSTOM_AMOUNT);
            buildSplitRows();
        });
        buildSplitRows();
    }

    /** Thêm một lựa chọn dạng Chip (người trả, danh mục). */
    private void addChoiceChip(ChipGroup group, String text, boolean checked, Runnable onSelected) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_choice, group, false);
        chip.setId(View.generateViewId());
        chip.setText(text);
        chip.setChecked(checked);
        chip.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) onSelected.run();
        });
        group.addView(chip);
    }

    /** Dựng lại danh sách thành viên theo kiểu chia hiện tại. */
    private void buildSplitRows() {
        binding.containerSplits.removeAllViews();
        splitRows.clear();
        for (Member member : viewModel.getMembers()) {
            ItemSplitRowBinding row = ItemSplitRowBinding.inflate(getLayoutInflater(), binding.containerSplits, false);
            UiUtils.bindAvatar(row.textAvatar, member.getName(), member.getId());
            row.textName.setText(member.getName());
            switch (viewModel.getSplitType()) {
                case EQUAL -> bindEqualRow(row, member.getId());
                case PERCENTAGE -> bindPercentRow(row, member.getId());
                case CUSTOM_AMOUNT -> bindCustomRow(row, member.getId());
            }
            splitRows.put(member.getId(), row);
            binding.containerSplits.addView(row.getRoot());
        }
        renderPreview(viewModel.getPreview().getValue());
    }

    /** Chia đều: ô chọn thành viên + số tiền phải chịu. */
    private void bindEqualRow(ItemSplitRowBinding row, long memberId) {
        row.layoutValue.setVisibility(View.GONE);
        row.checkSelected.setChecked(viewModel.isSelected(memberId));
        row.checkSelected.setOnCheckedChangeListener((box, checked) -> viewModel.setSelected(memberId, checked));
    }

    /** Theo %: ô nhập phần trăm + số tiền phải chịu. */
    private void bindPercentRow(ItemSplitRowBinding row, long memberId) {
        row.checkSelected.setVisibility(View.GONE);
        row.layoutValue.setSuffixText(getString(R.string.percent_suffix));
        row.editValue.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        row.editValue.setText(viewModel.getPercentInput(memberId));
        row.editValue.addTextChangedListener(new SimpleTextWatcher(text -> viewModel.setPercent(memberId, text)));
    }

    /** Theo số tiền: chỉ có ô nhập số tiền. */
    private void bindCustomRow(ItemSplitRowBinding row, long memberId) {
        row.checkSelected.setVisibility(View.GONE);
        row.textShare.setVisibility(View.GONE);
        row.layoutValue.setSuffixText(getString(R.string.currency_suffix));
        row.editValue.setInputType(InputType.TYPE_CLASS_NUMBER);
        long amount = viewModel.getCustomInput(memberId);
        if (amount > 0) row.editValue.setText(CurrencyFormatter.formatNumber(amount));
        row.editValue.addTextChangedListener(new MoneyTextWatcher(row.editValue,
                value -> viewModel.setCustom(memberId, value)));
    }

    // ----- Hiển thị -----

    /** Cập nhật số tiền từng người và dòng tổng kết (xanh = hợp lệ, đỏ = chưa khớp). */
    private void renderPreview(SplitResult result) {
        for (ItemSplitRowBinding row : splitRows.values()) row.textShare.setText(CurrencyFormatter.format(0));
        for (ExpenseSplit split : result.getSplits()) {
            ItemSplitRowBinding row = splitRows.get(split.getUserId());
            if (row != null) row.textShare.setText(CurrencyFormatter.format(split.getOwedShare()));
        }

        String allocated = CurrencyFormatter.format(viewModel.getAllocatedTotal());
        String total = CurrencyFormatter.format(viewModel.getAmount());
        if (viewModel.getSplitType() == SplitType.PERCENTAGE) {
            String percent = String.format(Locale.US, "%.1f", viewModel.getPercentTotal());
            binding.textSplitSummary.setText(getString(R.string.split_summary_percent, percent, allocated, total));
        } else {
            binding.textSplitSummary.setText(getString(R.string.split_summary_amount, allocated, total));
        }
        int color = result.isSuccess() ? R.color.teal_primary : R.color.negative_red;
        binding.textSplitSummary.setTextColor(ContextCompat.getColor(this, color));
    }

    private void renderReceipt(String path) {
        Bitmap image = path == null ? null : BitmapFactory.decodeFile(path);
        boolean hasImage = image != null;
        binding.imageReceipt.setImageBitmap(image);
        binding.imageReceipt.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        binding.buttonRemoveReceipt.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        binding.buttonPickReceipt.setText(hasImage ? R.string.action_change_receipt : R.string.action_pick_receipt);
    }

    private void renderError(Integer message) {
        binding.textError.setVisibility(message == null ? View.GONE : View.VISIBLE);
        if (message != null) binding.textError.setText(message);
    }

    private void renderDate() {
        binding.buttonDate.setText(getString(R.string.label_date, DateUtils.formatDate(viewModel.getExpenseDate())));
    }

    // ----- Hộp thoại -----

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
                .setPositiveButton(R.string.action_discard, (dialog, which) -> finish())
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }
}
