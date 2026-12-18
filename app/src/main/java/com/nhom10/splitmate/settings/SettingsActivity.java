package com.nhom10.splitmate.settings;

import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.databinding.ActivitySettingsBinding;
import com.nhom10.splitmate.member.data.MemberRepository;
import com.nhom10.splitmate.member.model.Member;

/** Thiết lập cá nhân: đổi tên hiển thị của người dùng hiện tại. */
public class SettingsActivity extends BaseActivity {
    private ActivitySettingsBinding binding;
    private long userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        MemberRepository repository = SplitMateApp.from(this).getMemberRepository();
        String defaultName = getString(R.string.default_me_name);
        AppExecutors.io(() -> {
            Member me = repository.getOrCreateCurrentUser(defaultName);
            AppExecutors.main(() -> {
                userId = me.getId();
                if (savedInstanceState == null) binding.editName.setText(me.getName());
            });
        });

        binding.buttonSave.setOnClickListener(v -> {
            String name = binding.editName.getText() == null ? "" : binding.editName.getText().toString().trim();
            if (userId <= 0 || name.isEmpty()) return;
            AppExecutors.io(() -> {
                repository.rename(userId, name);
                AppExecutors.main(() -> Snackbar.make(binding.getRoot(), R.string.msg_saved, Snackbar.LENGTH_SHORT).show());
            });
        });
    }
}
