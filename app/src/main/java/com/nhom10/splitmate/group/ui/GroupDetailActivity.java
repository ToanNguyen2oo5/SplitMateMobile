package com.nhom10.splitmate.group.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.databinding.ActivityGroupDetailBinding;
import com.nhom10.splitmate.databinding.DialogEditGroupBinding;
import com.nhom10.splitmate.expense.ui.AddExpenseActivity;
import com.nhom10.splitmate.expense.ui.ExpenseListFragment;
import com.nhom10.splitmate.member.ui.MembersActivity;
import com.nhom10.splitmate.settlement.ui.BalanceFragment;
import com.nhom10.splitmate.settlement.ui.SettlementActivity;
import com.nhom10.splitmate.statistics.logic.StatisticsCalculator;
import com.nhom10.splitmate.statistics.ui.StatisticsFragment;

/** Màn hình 3 – Chi tiết nhóm với ba tab Khoản chi / Số dư / Thống kê. */
public class GroupDetailActivity extends BaseActivity {
    private static final String EXTRA_GROUP_ID = "group_id";
    private static final String KEY_TAB = "selected_tab";

    private ActivityGroupDetailBinding binding;
    private GroupDetailViewModel viewModel;
    private long groupId;

    public static Intent newIntent(Context context, long groupId) {
        return new Intent(context, GroupDetailActivity.class).putExtra(EXTRA_GROUP_ID, groupId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupDetailBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, true);

        groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        viewModel = new ViewModelProvider(this).get(GroupDetailViewModel.class);
        viewModel.getData().observe(this, data -> {
            long total = StatisticsCalculator.total(data.expenses);
            binding.toolbar.setTitle(data.group.getTitle());
            binding.toolbar.setSubtitle(getString(R.string.label_total_spent, CurrencyFormatter.format(total)));
        });
        viewModel.getDeleted().observe(this, deleted -> {
            if (deleted) finish();
        });

        int selectedTab = savedInstanceState == null ? 0 : savedInstanceState.getInt(KEY_TAB);
        setupTabs(selectedTab);
        binding.fabAddExpense.setOnClickListener(v -> startActivity(AddExpenseActivity.newIntent(this, groupId, 0)));
    }

    private void setupTabs(int selectedTab) {
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_expenses));
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_balances));
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_statistics));
        binding.tabs.selectTab(binding.tabs.getTabAt(selectedTab));
        showTab(selectedTab);
        binding.tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { showTab(tab.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private void showTab(int position) {
        Fragment fragment = switch (position) {
            case 1 -> new BalanceFragment();
            case 2 -> new StatisticsFragment();
            default -> new ExpenseListFragment();
        };
        getSupportFragmentManager().beginTransaction().replace(R.id.tabContainer, fragment).commit();
        binding.fabAddExpense.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, binding.tabs.getSelectedTabPosition());
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load(groupId);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_group_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settlement) {
            startActivity(SettlementActivity.newIntent(this, groupId));
        } else if (id == R.id.action_members) {
            startActivity(MembersActivity.newIntent(this, groupId));
        } else if (id == R.id.action_edit_group) {
            showEditDialog();
        } else if (id == R.id.action_delete_group) {
            UiUtils.confirm(this, R.string.action_delete_group, getString(R.string.confirm_delete_group),
                    R.string.action_delete, () -> viewModel.deleteGroup(groupId));
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void showEditDialog() {
        GroupDetailData data = viewModel.getData().getValue();
        if (data == null) return; // chưa tải xong

        DialogEditGroupBinding dialogBinding = DialogEditGroupBinding.inflate(getLayoutInflater());
        dialogBinding.editTitle.setText(data.group.getTitle());
        dialogBinding.editDescription.setText(data.group.getDescription());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.action_edit_group)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String title = UiUtils.textOf(dialogBinding.editTitle);
                    String description = UiUtils.textOf(dialogBinding.editDescription);
                    if (!title.isEmpty()) viewModel.updateGroup(groupId, title, description);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
