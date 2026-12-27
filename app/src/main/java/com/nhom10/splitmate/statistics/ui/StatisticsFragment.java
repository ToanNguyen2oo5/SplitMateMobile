package com.nhom10.splitmate.statistics.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.databinding.FragmentStatisticsBinding;
import com.nhom10.splitmate.databinding.ItemLegendBinding;
import com.nhom10.splitmate.databinding.ItemMonthBarBinding;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.group.ui.GroupDetailData;
import com.nhom10.splitmate.group.ui.GroupDetailViewModel;
import com.nhom10.splitmate.statistics.logic.StatisticsCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Tab Thống kê: biểu đồ tròn theo danh mục và tổng chi theo tháng (FR-20, FR-21). */
public class StatisticsFragment extends Fragment {
    private FragmentStatisticsBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        GroupDetailViewModel viewModel = new ViewModelProvider(requireActivity()).get(GroupDetailViewModel.class);
        viewModel.getData().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(GroupDetailData data) {
        boolean empty = data.expenses.isEmpty();
        binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.scrollContent.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) return;

        long total = StatisticsCalculator.total(data.expenses);
        binding.textTotal.setText(CurrencyFormatter.format(total));

        List<CategoryPieChartView.Slice> slices = new ArrayList<>();
        binding.containerLegend.removeAllViews();
        int index = 0;
        for (Map.Entry<Category, Long> e : StatisticsCalculator.byCategory(data.expenses).entrySet()) {
            int color = UiUtils.colorForIndex(requireContext(), index++);
            slices.add(new CategoryPieChartView.Slice(e.getValue(), color));
            ItemLegendBinding row = ItemLegendBinding.inflate(getLayoutInflater(), binding.containerLegend, false);
            row.viewColor.setBackgroundTintList(ColorStateList.valueOf(color));
            row.textLabel.setText(e.getKey().getDisplayName());
            row.textPercent.setText(String.format(Locale.US, "%.1f%%", e.getValue() * 100.0 / total));
            row.textValue.setText(CurrencyFormatter.format(e.getValue()));
            binding.containerLegend.addView(row.getRoot());
        }
        binding.pieChart.setSlices(slices);

        Map<Integer, Long> byMonth = StatisticsCalculator.byMonth(data.expenses);
        long max = 1;
        for (long v : byMonth.values()) max = Math.max(max, v);
        binding.containerMonths.removeAllViews();
        for (Map.Entry<Integer, Long> e : byMonth.entrySet()) {
            ItemMonthBarBinding row = ItemMonthBarBinding.inflate(getLayoutInflater(), binding.containerMonths, false);
            row.textMonth.setText(DateUtils.monthKeyLabel(e.getKey()));
            row.progress.setProgress((int) (e.getValue() * 1000 / max));
            row.textValue.setText(CurrencyFormatter.format(e.getValue()));
            binding.containerMonths.addView(row.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
