package com.nhom10.splitmate.group.ui;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.databinding.ActivityCreateGroupBinding;
import com.nhom10.splitmate.member.model.Member;

/** Màn hình 2 – Tạo nhóm và khai báo thành viên ban đầu (chỉ cần nhập tên). */
public class CreateGroupActivity extends BaseActivity {
    private ActivityCreateGroupBinding binding;
    private CreateGroupViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateGroupBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, true);

        viewModel = new ViewModelProvider(this).get(CreateGroupViewModel.class);
        viewModel.getMe().observe(this, me -> renderChips());
        viewModel.getMemberNames().observe(this, names -> renderChips());
        viewModel.getCreatedGroupId().observe(this, id -> {
            startActivity(GroupDetailActivity.newIntent(this, id));
            finish();
        });
        viewModel.getSaveFailed().observe(this, failed -> {
            if (!failed) return;
            binding.buttonCreate.setEnabled(true);
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
        });

        binding.buttonAddMember.setOnClickListener(v -> addMember());
        binding.editMember.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            addMember();
            return true;
        });
        binding.buttonCreate.setOnClickListener(v -> save());
    }

    private void addMember() {
        String name = UiUtils.textOf(binding.editMember);
        if (name.isEmpty() || viewModel.addMember(name)) {
            binding.editMember.setText("");
            binding.layoutMember.setError(null);
        } else {
            binding.layoutMember.setError(getString(R.string.error_member_duplicate, name));
        }
    }

    /** Mỗi thành viên là một Chip; chip của mình đứng đầu và không xóa được. */
    private void renderChips() {
        binding.chipGroupMembers.removeAllViews();
        Member me = viewModel.getMe().getValue();
        if (me != null) addChip(getString(R.string.label_you_suffix, me.getName()));
        for (String name : viewModel.getMemberNames().getValue()) {
            Chip chip = addChip(name);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> viewModel.removeMember(name));
        }
    }

    private Chip addChip(String text) {
        Chip chip = new Chip(this);
        chip.setText(text);
        binding.chipGroupMembers.addView(chip);
        return chip;
    }

    private void save() {
        String title = UiUtils.textOf(binding.editTitle);
        if (title.isEmpty()) {
            binding.layoutTitle.setError(getString(R.string.error_group_name_required));
            return;
        }
        binding.layoutTitle.setError(null);
        addMember(); // thêm luôn tên đang gõ dở (nếu có) để người dùng không bị mất
        binding.buttonCreate.setEnabled(false);
        viewModel.save(title, UiUtils.textOf(binding.editDescription));
    }
}
