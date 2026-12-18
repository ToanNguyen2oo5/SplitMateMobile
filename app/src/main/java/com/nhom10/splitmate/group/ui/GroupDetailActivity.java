package com.nhom10.splitmate.group.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.databinding.ActivityGroupDetailBinding;
import com.nhom10.splitmate.databinding.DialogEditGroupBinding;
import com.nhom10.splitmate.expense.ui.AddExpenseActivity;
import com.nhom10.splitmate.expense.ui.ExpenseListFragment;
import com.nhom10.splitmate.member.ui.MembersActivity;
import com.nhom10.splitmate.settlement.ui.BalanceFragment;
import com.nhom10.splitmate.settlement.ui.SettlementActivity;
import com.nhom10.splitmate.statistics.ui.StatisticsFragment;

/** Màn hình 3 – Chi tiết nhóm với ba tab Khoản chi / Số dư / Thống kê. */
public class GroupDetailActivity extends BaseActivity {
    public static final String EXTRA_GROUP_ID = "group_id";
    private static final String KEY_TAB = "selected_tab";

    private ActivityGroupDetailBinding binding;
    private GroupDetailViewModel viewModel;
    private long groupId;

    public static Intent newIntent(Context context, long groupId) {
        return new Intent(context, GroupDetailActivity.class).putExtra(EXTRA_GROUP_ID, groupId);
    }

    /** Fragment tab lấy ViewModel dùng chung của Activity. */
    public static GroupDetailViewModel sharedViewModel(Fragment fragment) {
        return ((GroupDetailActivity) fragment.requireActivity()).viewModel;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        SplitMateApp app = SplitMateApp.from(this);
        viewModel = new ViewModelProvider(this,
                new ViewModelFactory<>(() -> new GroupDetailViewModel(app, groupId)))
                .get(GroupDetailViewModel.class);
        super.onCreate(savedInstanceState);
        binding = ActivityGroupDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_expenses));
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_balances));
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_statistics));
        binding.tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { showTab(tab.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        int tab = savedInstanceState == null ? 0 : savedInstanceState.getInt(KEY_TAB, 0);
        TabLayout.Tab selected = binding.tabs.getTabAt(tab);
        if (selected != null) selected.select();
        if (savedInstanceState == null) showTab(tab);
        else binding.fabAddExpense.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);

        binding.fabAddExpense.setOnClickListener(v ->
                startActivity(AddExpenseActivity.newIntent(this, groupId, 0)));

        viewModel.getData().observe(this, data -> {
            binding.toolbar.setTitle(data.group.getTitle());
            binding.toolbar.setSubtitle(getString(R.string.label_total_spent,
                    CurrencyFormatter.format(data.totalSpent())));
        });
        viewModel.getDeleted().observe(this, deleted -> {
            if (Boolean.TRUE.equals(deleted)) finish();
        });
    }

    private void showTab(int position) {
        Fragment fragment;
        if (position == 1) fragment = new BalanceFragment();
        else if (position == 2) fragment = new StatisticsFragment();
        else fragment = new ExpenseListFragment();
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
        viewModel.load();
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
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.action_delete_group)
                    .setMessage(R.string.confirm_delete_group)
                    .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.deleteGroup())
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void showEditDialog() {
        GroupDetailData data = viewModel.getData().getValue();
        if (data == null) return;
        DialogEditGroupBinding dialog = DialogEditGroupBinding.inflate(getLayoutInflater());
        dialog.editTitle.setText(data.group.getTitle());
        dialog.editDescription.setText(data.group.getDescription());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.action_edit_group)
                .setView(dialog.getRoot())
                .setPositiveButton(R.string.action_save, (d, w) -> {
                    String title = text(dialog.editTitle).trim();
                    String desc = text(dialog.editDescription).trim();
                    if (!title.isEmpty()) viewModel.updateGroup(title, desc.isEmpty() ? null : desc);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private static String text(EditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString();
    }
}
