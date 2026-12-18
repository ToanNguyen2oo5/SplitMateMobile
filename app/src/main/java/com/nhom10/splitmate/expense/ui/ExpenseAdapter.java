package com.nhom10.splitmate.expense.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.ItemExpenseBinding;
import com.nhom10.splitmate.expense.model.Expense;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongFunction;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.Holder> {

    public interface OnExpenseClick {
        void onClick(Expense expense);
    }

    private final List<Expense> items = new ArrayList<>();
    private final OnExpenseClick listener;
    private LongFunction<String> memberName = id -> "?";

    public ExpenseAdapter(OnExpenseClick listener) {
        this.listener = listener;
    }

    public static void addDivider(RecyclerView recyclerView) {
        recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(),
                DividerItemDecoration.VERTICAL));
    }

    public void submit(List<Expense> data, LongFunction<String> memberName) {
        this.memberName = memberName;
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemExpenseBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Expense e = items.get(position);
        ItemExpenseBinding b = holder.binding;
        b.textCategory.setText(e.getCategory().getEmoji());
        b.textTitle.setText(e.getTitle());
        b.textSubtitle.setText(b.getRoot().getContext().getString(R.string.expense_subtitle,
                memberName.apply(e.getPayerId()), DateUtils.formatDate(e.getExpenseDate())));
        b.textAmount.setText(CurrencyFormatter.format(e.getAmount()));
        b.getRoot().setOnClickListener(v -> listener.onClick(e));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemExpenseBinding binding;

        Holder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
