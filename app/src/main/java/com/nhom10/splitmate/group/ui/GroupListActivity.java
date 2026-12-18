package com.nhom10.splitmate.group.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.databinding.ActivityGroupListBinding;
import com.nhom10.splitmate.group.model.GroupSummary;
import com.nhom10.splitmate.settings.SettingsActivity;

/** Màn hình 1 – Danh sách nhóm (Home). */
public class GroupListActivity extends BaseActivity {
    private ActivityGroupListBinding binding;
    private GroupListViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, false);

        GroupAdapter adapter = new GroupAdapter(summary ->
                startActivity(GroupDetailActivity.newIntent(this, summary.getGroup().getId())));
        binding.recyclerGroups.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerGroups.setAdapter(adapter);
        binding.fabCreateGroup.setOnClickListener(v ->
                startActivity(new Intent(this, CreateGroupActivity.class)));

        SplitMateApp app = SplitMateApp.from(this);
        viewModel = new ViewModelProvider(this, new ViewModelFactory<>(() -> new GroupListViewModel(app)))
                .get(GroupListViewModel.class);
        viewModel.getGroups().observe(this, groups -> {
            adapter.submit(groups);
            boolean empty = groups.isEmpty();
            binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.cardTotal.setVisibility(empty ? View.GONE : View.VISIBLE);
            long total = 0;
            for (GroupSummary s : groups) total += s.getMyBalance();
            UiUtils.bindBalance(binding.textTotalBalance, total);
            binding.textTotalHint.setText(total > 0 ? R.string.hint_you_receive
                    : total < 0 ? R.string.hint_you_owe : R.string.hint_all_settled);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_group_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
