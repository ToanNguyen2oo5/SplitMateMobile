package com.nhom10.splitmate.member.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.TextInputDialog;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.databinding.ActivityMembersBinding;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.model.MemberBalance;

/** Màn hình 7 – Quản lý thành viên: thêm, đổi tên, xóa thành viên có số dư bằng 0. */
public class MembersActivity extends BaseActivity {
    private static final String EXTRA_GROUP_ID = "group_id";

    private MembersViewModel viewModel;
    private long groupId;

    public static Intent newIntent(Context context, long groupId) {
        return new Intent(context, MembersActivity.class).putExtra(EXTRA_GROUP_ID, groupId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMembersBinding binding = ActivityMembersBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, true);

        MemberAdapter adapter = new MemberAdapter(this::showRenameDialog, this::confirmRemove);
        binding.recyclerMembers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerMembers.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.recyclerMembers.setAdapter(adapter);
        binding.fabAddMember.setOnClickListener(v -> showAddDialog());

        groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        viewModel = new ViewModelProvider(this).get(MembersViewModel.class);
        viewModel.getBalances().observe(this, balances -> adapter.submit(balances, viewModel.getMyId()));
        viewModel.getMessage().observe(this, message ->
                Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load(groupId);
    }

    private void showAddDialog() {
        TextInputDialog.show(this, R.string.action_add_member, R.string.label_member_name, "",
                name -> viewModel.addMember(groupId, name));
    }

    private void showRenameDialog(MemberBalance balance) {
        Member member = balance.getMember();
        TextInputDialog.show(this, R.string.action_rename_member, R.string.label_member_name, member.getName(),
                name -> viewModel.rename(groupId, member.getId(), name));
    }

    private void confirmRemove(MemberBalance balance) {
        String message = getString(R.string.confirm_remove_member, balance.getMember().getName());
        UiUtils.confirm(this, R.string.action_remove_member, message, R.string.action_delete,
                () -> viewModel.remove(groupId, balance));
    }
}
