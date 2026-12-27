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

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.ActivityExpenseDetailBinding;
import com.nhom10.splitmate.databinding.ItemPersonAmountBinding;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.member.model.Member;

import java.util.Locale;

/** Màn hình 5 – Chi tiết khoản chi: thông tin, ảnh hóa đơn, phần chia; sửa hoặc xóa. */
public class ExpenseDetailActivity extends BaseActivity {
    private static final String EXTRA_EXPENSE_ID = "expense_id";

    private ActivityExpenseDetailBinding binding;
    private ExpenseDetailViewModel viewModel;
    private long expenseId;

    public static Intent newIntent(Context context, long expenseId) {
        return new Intent(context, ExpenseDetailActivity.class).putExtra(EXTRA_EXPENSE_ID, expenseId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpenseDetailBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, true);

        expenseId = getIntent().getLongExtra(EXTRA_EXPENSE_ID, 0);
        viewModel = new ViewModelProvider(this).get(ExpenseDetailViewModel.class);
        viewModel.getExpense().observe(this, this::render);
        viewModel.getDeleted().observe(this, deleted -> {
            if (deleted) finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load(expenseId);
    }

    private void render(Expense expense) {
        String payerName = Member.findName(viewModel.getMembers(), expense.getPayerId());
        int splitTypeName = switch (expense.getSplitType()) {
            case EQUAL -> R.string.split_equal;
            case PERCENTAGE -> R.string.split_percentage;
            case CUSTOM_AMOUNT -> R.string.split_custom;
        };
        binding.content.setVisibility(View.VISIBLE);
        binding.textCategory.setText(expense.getCategory().getDisplayName());
        binding.textTitle.setText(expense.getTitle());
        binding.textAmount.setText(CurrencyFormatter.format(expense.getAmount()));
        binding.textPayer.setText(getString(R.string.detail_payer, payerName));
        binding.textDate.setText(getString(R.string.detail_date, DateUtils.formatDate(expense.getExpenseDate())));
        binding.textSplitType.setText(getString(R.string.detail_split_type, getString(splitTypeName)));
        renderReceipt(expense.getReceiptImagePath());
        renderSplits(expense);
    }

    private void renderReceipt(String path) {
        Bitmap image = path == null ? null : BitmapFactory.decodeFile(path);
        binding.imageReceipt.setImageBitmap(image);
        binding.imageReceipt.setVisibility(image == null ? View.GONE : View.VISIBLE);
    }

    private void renderSplits(Expense expense) {
        binding.containerSplits.removeAllViews();
        for (ExpenseSplit split : expense.getSplits()) {
            ItemPersonAmountBinding row = ItemPersonAmountBinding.inflate(getLayoutInflater(),
                    binding.containerSplits, false);
            String name = Member.findName(viewModel.getMembers(), split.getUserId());
            double percent = split.getOwedShare() * 100.0 / expense.getAmount();
            UiUtils.bindAvatar(row.textAvatar, name, split.getUserId());
            row.textName.setText(name);
            row.textSubtitle.setText(String.format(Locale.US, "%.1f%%", percent));
            row.textAmount.setText(CurrencyFormatter.format(split.getOwedShare()));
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
        Expense expense = viewModel.getExpense().getValue();
        if (expense == null) return super.onOptionsItemSelected(item); // chưa tải xong

        if (item.getItemId() == R.id.action_edit) {
            startActivity(AddExpenseActivity.newIntent(this, expense.getGroupId(), expenseId));
        } else if (item.getItemId() == R.id.action_delete) {
            UiUtils.confirm(this, R.string.confirm_delete_expense_title, getString(R.string.confirm_delete_expense_body),
                    R.string.action_delete, () -> viewModel.delete(expenseId));
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}
