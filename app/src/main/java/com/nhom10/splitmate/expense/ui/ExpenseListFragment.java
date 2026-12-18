package com.nhom10.splitmate.expense.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.FragmentExpenseListBinding;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.ui.GroupDetailActivity;
import com.nhom10.splitmate.group.ui.GroupDetailData;
import com.nhom10.splitmate.group.ui.GroupDetailViewModel;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Tab Khoản chi: danh sách khoản chi của nhóm, lọc theo tháng hoặc danh mục. */
public class ExpenseListFragment extends Fragment {
    private FragmentExpenseListBinding binding;
    private GroupDetailViewModel viewModel;
    private ExpenseAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExpenseListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = GroupDetailActivity.sharedViewModel(this);
        adapter = new ExpenseAdapter(e -> startActivity(ExpenseDetailActivity.newIntent(requireContext(), e.getId())));
        binding.recyclerExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerExpenses.setAdapter(adapter);
        ExpenseAdapter.addDivider(binding.recyclerExpenses);
        viewModel.getData().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(GroupDetailData data) {
        renderFilters(data.expenses);
        List<Expense> filtered = new ArrayList<>();
        for (Expense e : data.expenses) {
            boolean categoryOk = viewModel.getCategoryFilter() == null || e.getCategory() == viewModel.getCategoryFilter();
            boolean monthOk = viewModel.getMonthFilter() == null
                    || DateUtils.monthKey(e.getExpenseDate()) == viewModel.getMonthFilter();
            if (categoryOk && monthOk) filtered.add(e);
        }
        adapter.submit(filtered, data::memberName);
        boolean empty = filtered.isEmpty();
        binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.textEmpty.setText(data.expenses.isEmpty() ? R.string.empty_expenses : R.string.empty_filtered);
        binding.scrollFilters.setVisibility(data.expenses.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void renderFilters(List<Expense> expenses) {
        binding.chipGroupFilters.removeAllViews();
        addChip(getString(R.string.filter_all),
                viewModel.getCategoryFilter() == null && viewModel.getMonthFilter() == null, () -> {
                    viewModel.setCategoryFilter(null);
                    viewModel.setMonthFilter(null);
                });

        Set<Integer> months = new LinkedHashSet<>();
        Set<Category> categories = new LinkedHashSet<>();
        for (Expense e : expenses) {
            months.add(DateUtils.monthKey(e.getExpenseDate()));
            categories.add(e.getCategory());
        }
        for (Integer month : months) {
            boolean selected = month.equals(viewModel.getMonthFilter());
            addChip(getString(R.string.filter_month, DateUtils.monthKeyLabel(month)), selected,
                    () -> viewModel.setMonthFilter(selected ? null : month));
        }
        for (Category c : Category.values()) {
            if (!categories.contains(c)) continue;
            boolean selected = c == viewModel.getCategoryFilter();
            addChip(c.getDisplayName(), selected, () -> viewModel.setCategoryFilter(selected ? null : c));
        }
    }

    private void addChip(String text, boolean checked, Runnable onClick) {
        Chip chip = new Chip(requireContext());
        chip.setText(text);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setOnClickListener(v -> {
            onClick.run();
            GroupDetailData data = viewModel.getData().getValue();
            if (data != null) render(data);
        });
        binding.chipGroupFilters.addView(chip);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
