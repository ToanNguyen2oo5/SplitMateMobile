package com.nhom10.splitmate.settings;

import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.databinding.ActivitySettingsBinding;
import com.nhom10.splitmate.member.data.MemberRepository;
import com.nhom10.splitmate.member.model.Member;

/** Thiết lập cá nhân: đổi tên hiển thị của người dùng hiện tại. */
public class SettingsActivity extends BaseActivity {
    private ActivitySettingsBinding binding;
    private MemberRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, true);
        repository = SplitMateApp.from(this).getMemberRepository();

        // Xoay màn hình thì Android tự giữ lại chữ đang gõ, không cần điền lại.
        if (savedInstanceState == null) showCurrentName();
        binding.buttonSave.setOnClickListener(v -> save());
    }

    private void showCurrentName() {
        String defaultName = getString(R.string.default_me_name);
        AppExecutors.io(() -> {
            Member me = repository.getOrCreateCurrentUser(defaultName);
            AppExecutors.main(() -> binding.editName.setText(me.getName()));
        });
    }

    private void save() {
        String name = UiUtils.textOf(binding.editName);
        if (name.isEmpty()) return;
        AppExecutors.io(() -> {
            repository.rename(repository.getCurrentUserId(), name);
            AppExecutors.main(() ->
                    Snackbar.make(binding.getRoot(), R.string.msg_saved, Snackbar.LENGTH_SHORT).show());
        });
    }
}
