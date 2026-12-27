package com.nhom10.splitmate.expense.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.FragmentExpenseListBinding;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.ui.GroupDetailData;
import com.nhom10.splitmate.group.ui.GroupDetailViewModel;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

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
        adapter = new ExpenseAdapter(expense ->
                startActivity(ExpenseDetailActivity.newIntent(requireContext(), expense.getId())));
        binding.recyclerExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerExpenses.addItemDecoration(
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        binding.recyclerExpenses.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(GroupDetailViewModel.class);
        viewModel.getData().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(GroupDetailData data) {
        List<Expense> filtered = new ArrayList<>();
        for (Expense expense : data.expenses) if (matchesFilter(expense)) filtered.add(expense);
        adapter.submit(filtered, data.members);

        boolean noExpenses = data.expenses.isEmpty();
        binding.textEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.textEmpty.setText(noExpenses ? R.string.empty_expenses : R.string.empty_filtered);
        binding.scrollFilters.setVisibility(noExpenses ? View.GONE : View.VISIBLE);
        renderFilters(data.expenses);
    }

    private boolean matchesFilter(Expense expense) {
        Category category = viewModel.getCategoryFilter();
        Integer month = viewModel.getMonthFilter();
        if (category != null && category != expense.getCategory()) return false;
        return month == null || month == DateUtils.monthKey(expense.getExpenseDate());
    }

    /** Các nút lọc: Tất cả, từng tháng và từng danh mục đang có khoản chi. Bấm lại nút đang chọn để bỏ lọc. */
    private void renderFilters(List<Expense> expenses) {
        Set<Integer> months = new LinkedHashSet<>();
        Set<Category> categories = new TreeSet<>();
        for (Expense expense : expenses) {
            months.add(DateUtils.monthKey(expense.getExpenseDate()));
            categories.add(expense.getCategory());
        }

        binding.chipGroupFilters.removeAllViews();
        boolean noFilter = viewModel.getCategoryFilter() == null && viewModel.getMonthFilter() == null;
        addChip(getString(R.string.filter_all), noFilter, () -> {
            viewModel.setCategoryFilter(null);
            viewModel.setMonthFilter(null);
        });
        for (Integer month : months) {
            boolean selected = month.equals(viewModel.getMonthFilter());
            addChip(getString(R.string.filter_month, DateUtils.monthKeyLabel(month)), selected,
                    () -> viewModel.setMonthFilter(selected ? null : month));
        }
        for (Category category : categories) {
            boolean selected = category == viewModel.getCategoryFilter();
            addChip(category.getDisplayName(), selected,
                    () -> viewModel.setCategoryFilter(selected ? null : category));
        }
    }

    private void addChip(String text, boolean checked, Runnable onClick) {
        Chip chip = new Chip(requireContext());
        chip.setText(text);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setOnClickListener(v -> {
            onClick.run();
            render(viewModel.getData().getValue());
        });
        binding.chipGroupFilters.addView(chip);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
