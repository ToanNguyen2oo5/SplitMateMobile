package com.nhom10.splitmate.expense.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.ItemExpenseBinding;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Danh sách khoản chi trong tab Khoản chi. */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.Holder> {
    private final Consumer<Expense> onClick;
    private List<Expense> expenses = new ArrayList<>();
    private List<Member> members = new ArrayList<>();

    public ExpenseAdapter(Consumer<Expense> onClick) {
        this.onClick = onClick;
    }

    public void submit(List<Expense> expenses, List<Member> members) {
        this.expenses = expenses;
        this.members = members;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemExpenseBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Expense expense = expenses.get(position);
        ItemExpenseBinding binding = holder.binding;
        String payerName = Member.findName(members, expense.getPayerId());
        binding.textCategory.setText(expense.getCategory().getEmoji());
        binding.textTitle.setText(expense.getTitle());
        binding.textSubtitle.setText(holder.itemView.getContext().getString(R.string.expense_subtitle,
                payerName, DateUtils.formatDate(expense.getExpenseDate())));
        binding.textAmount.setText(CurrencyFormatter.format(expense.getAmount()));
        holder.itemView.setOnClickListener(v -> onClick.accept(expense));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemExpenseBinding binding;

        Holder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
