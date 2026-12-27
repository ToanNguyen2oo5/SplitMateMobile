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
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.databinding.ActivityGroupListBinding;
import com.nhom10.splitmate.group.model.GroupSummary;
import com.nhom10.splitmate.settings.SettingsActivity;

import java.util.List;

/** Màn hình 1 – Danh sách nhóm (Home). */
public class GroupListActivity extends BaseActivity {
    private ActivityGroupListBinding binding;
    private GroupListViewModel viewModel;
    private GroupAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupListBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, false);

        adapter = new GroupAdapter(summary ->
                startActivity(GroupDetailActivity.newIntent(this, summary.getGroup().getId())));
        binding.recyclerGroups.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerGroups.setAdapter(adapter);
        binding.fabCreateGroup.setOnClickListener(v -> startActivity(new Intent(this, CreateGroupActivity.class)));

        viewModel = new ViewModelProvider(this).get(GroupListViewModel.class);
        viewModel.getGroups().observe(this, this::render);
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }

    private void render(List<GroupSummary> groups) {
        adapter.submit(groups);
        binding.textEmpty.setVisibility(groups.isEmpty() ? View.VISIBLE : View.GONE);
        binding.cardTotal.setVisibility(groups.isEmpty() ? View.GONE : View.VISIBLE);

        long myTotal = 0;
        for (GroupSummary summary : groups) myTotal += summary.getMyBalance();
        int hint = R.string.hint_all_settled;
        if (myTotal > 0) hint = R.string.hint_you_receive;
        if (myTotal < 0) hint = R.string.hint_you_owe;
        binding.textTotalHint.setText(hint);
        UiUtils.bindBalance(binding.textTotalBalance, myTotal);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_group_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() != R.id.action_settings) return super.onOptionsItemSelected(item);
        startActivity(new Intent(this, SettingsActivity.class));
        return true;
    }
}
