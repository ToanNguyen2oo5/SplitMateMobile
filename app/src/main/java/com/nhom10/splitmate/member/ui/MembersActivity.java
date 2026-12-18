package com.nhom10.splitmate.member.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.TextInputDialog;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.databinding.ActivityMembersBinding;
import com.nhom10.splitmate.settlement.model.MemberBalance;

/** Màn hình 7 – Quản lý thành viên: thêm, đổi tên, xóa thành viên có số dư bằng 0. */
public class MembersActivity extends BaseActivity {
    private static final String EXTRA_GROUP_ID = "group_id";

    private ActivityMembersBinding binding;
    private MembersViewModel viewModel;

    public static Intent newIntent(Context context, long groupId) {
        return new Intent(context, MembersActivity.class).putExtra(EXTRA_GROUP_ID, groupId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMembersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        long groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        SplitMateApp app = SplitMateApp.from(this);
        viewModel = new ViewModelProvider(this,
                new ViewModelFactory<>(() -> new MembersViewModel(app, groupId)))
                .get(MembersViewModel.class);

        MemberAdapter adapter = new MemberAdapter(new MemberAdapter.Listener() {
            @Override
            public void onEdit(MemberBalance member) {
                TextInputDialog.show(MembersActivity.this, R.string.action_rename_member,
                        R.string.label_member_name, member.getMember().getName(),
                        name -> viewModel.rename(member.getMember().getId(), name));
            }

            @Override
            public void onDelete(MemberBalance member) {
                new MaterialAlertDialogBuilder(MembersActivity.this)
                        .setTitle(R.string.action_remove_member)
                        .setMessage(getString(R.string.confirm_remove_member, member.getMember().getName()))
                        .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.remove(member))
                        .setNegativeButton(R.string.action_cancel, null)
                        .show();
            }
        });
        binding.recyclerMembers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerMembers.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.recyclerMembers.setAdapter(adapter);
        binding.fabAddMember.setOnClickListener(v -> TextInputDialog.show(this, R.string.action_add_member,
                R.string.label_member_name, "", viewModel::addMember));

        viewModel.getBalances().observe(this, list -> adapter.submit(list, viewModel.getMyId()));
        viewModel.getMessage().observe(this, msg -> {
            if (msg == null) return;
            Snackbar.make(binding.getRoot(), getString(msg.messageRes, msg.name), Snackbar.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }
}
