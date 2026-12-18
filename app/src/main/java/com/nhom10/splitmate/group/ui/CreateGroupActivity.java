package com.nhom10.splitmate.group.ui;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.databinding.ActivityCreateGroupBinding;

/** Màn hình 2 – Tạo nhóm và khai báo thành viên ban đầu (chỉ cần nhập tên). */
public class CreateGroupActivity extends BaseActivity {
    private ActivityCreateGroupBinding binding;
    private CreateGroupViewModel viewModel;
    private String myName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateGroupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        SplitMateApp app = SplitMateApp.from(this);
        String defaultName = getString(R.string.default_me_name);
        viewModel = new ViewModelProvider(this,
                new ViewModelFactory<>(() -> new CreateGroupViewModel(app, defaultName)))
                .get(CreateGroupViewModel.class);

        viewModel.getMe().observe(this, me -> {
            myName = me.getName();
            renderChips();
        });
        viewModel.getMemberNames().observe(this, names -> renderChips());
        viewModel.getCreatedGroupId().observe(this, id -> {
            if (id == null) return;
            startActivity(GroupDetailActivity.newIntent(this, id));
            finish();
        });
        viewModel.getSaveFailed().observe(this, failed -> {
            if (Boolean.TRUE.equals(failed)) {
                binding.buttonCreate.setEnabled(true);
                Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
            }
        });

        binding.buttonAddMember.setOnClickListener(v -> addMember());
        binding.editMember.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addMember();
                return true;
            }
            return false;
        });
        binding.buttonCreate.setOnClickListener(v -> save());
    }

    private void addMember() {
        String name = text(binding.editMember);
        if (viewModel.addMember(name)) {
            binding.editMember.setText("");
            binding.layoutMember.setError(null);
        } else {
            binding.layoutMember.setError(getString(R.string.error_member_duplicate, name.trim()));
        }
    }

    private void renderChips() {
        binding.chipGroupMembers.removeAllViews();
        if (!myName.isEmpty()) {
            Chip me = new Chip(this);
            me.setText(getString(R.string.label_you_suffix, myName));
            binding.chipGroupMembers.addView(me);
        }
        for (String name : viewModel.getMemberNames().getValue()) {
            Chip chip = new Chip(this);
            chip.setText(name);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> viewModel.removeMember(name));
            binding.chipGroupMembers.addView(chip);
        }
    }

    private void save() {
        String title = text(binding.editTitle);
        if (title.trim().isEmpty()) {
            binding.layoutTitle.setError(getString(R.string.error_group_name_required));
            return;
        }
        binding.layoutTitle.setError(null);
        // Thêm luôn tên đang gõ dở (nếu có) để người dùng không bị mất.
        if (!text(binding.editMember).trim().isEmpty()) addMember();
        binding.buttonCreate.setEnabled(false);
        viewModel.save(title, text(binding.editDescription));
    }

    private static String text(android.widget.EditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString();
    }
}
