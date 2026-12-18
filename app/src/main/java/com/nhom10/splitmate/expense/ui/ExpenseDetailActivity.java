package com.nhom10.splitmate.expense.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.ActivityExpenseDetailBinding;
import com.nhom10.splitmate.databinding.ItemPersonAmountBinding;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;

import java.util.Locale;

/** Màn hình 5 – Chi tiết khoản chi: thông tin, ảnh hóa đơn, phần chia; sửa hoặc xóa. */
public class ExpenseDetailActivity extends BaseActivity {
    private static final String EXTRA_EXPENSE_ID = "expense_id";

    private ActivityExpenseDetailBinding binding;
    private ExpenseDetailViewModel viewModel;

    public static Intent newIntent(Context context, long expenseId) {
        return new Intent(context, ExpenseDetailActivity.class).putExtra(EXTRA_EXPENSE_ID, expenseId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpenseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        long expenseId = getIntent().getLongExtra(EXTRA_EXPENSE_ID, 0);
        SplitMateApp app = SplitMateApp.from(this);
        viewModel = new ViewModelProvider(this,
                new ViewModelFactory<>(() -> new ExpenseDetailViewModel(app, expenseId)))
                .get(ExpenseDetailViewModel.class);
        viewModel.getExpense().observe(this, this::render);
        viewModel.getMissing().observe(this, missing -> {
            if (Boolean.TRUE.equals(missing)) finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }

    private void render(Expense e) {
        binding.content.setVisibility(View.VISIBLE);
        binding.textCategory.setText(e.getCategory().getDisplayName());
        binding.textTitle.setText(e.getTitle());
        binding.textAmount.setText(CurrencyFormatter.format(e.getAmount()));
        binding.textPayer.setText(getString(R.string.detail_payer, viewModel.memberName(e.getPayerId())));
        binding.textDate.setText(getString(R.string.detail_date, DateUtils.formatDate(e.getExpenseDate())));
        int typeRes = e.getSplitType() == SplitType.PERCENTAGE ? R.string.split_percentage
                : e.getSplitType() == SplitType.CUSTOM_AMOUNT ? R.string.split_custom : R.string.split_equal;
        binding.textSplitType.setText(getString(R.string.detail_split_type, getString(typeRes)));

        Bitmap bitmap = e.getReceiptImagePath() == null ? null : BitmapFactory.decodeFile(e.getReceiptImagePath());
        binding.imageReceipt.setVisibility(bitmap == null ? View.GONE : View.VISIBLE);
        if (bitmap != null) binding.imageReceipt.setImageBitmap(bitmap);

        binding.containerSplits.removeAllViews();
        for (ExpenseSplit s : e.getSplits()) {
            ItemPersonAmountBinding row = ItemPersonAmountBinding.inflate(getLayoutInflater(),
                    binding.containerSplits, false);
            String name = viewModel.memberName(s.getUserId());
            UiUtils.bindAvatar(row.textAvatar, name, s.getUserId());
            row.textName.setText(name);
            row.textSubtitle.setText(String.format(Locale.US, "%.1f%%", s.getOwedShare() * 100.0 / e.getAmount()));
            row.textAmount.setText(CurrencyFormatter.format(s.getOwedShare()));
            binding.containerSplits.addView(row.getRoot());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_expense_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        Expense e = viewModel.getExpense().getValue();
        if (e == null) return super.onOptionsItemSelected(item);
        if (item.getItemId() == R.id.action_edit) {
            startActivity(AddExpenseActivity.newIntent(this, e.getGroupId(), e.getId()));
            return true;
        }
        if (item.getItemId() == R.id.action_delete) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.confirm_delete_expense_title)
                    .setMessage(R.string.confirm_delete_expense_body)
                    .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.delete())
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
