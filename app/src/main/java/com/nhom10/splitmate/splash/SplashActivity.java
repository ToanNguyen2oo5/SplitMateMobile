package com.nhom10.splitmate.splash;

import android.content.Intent;
import android.os.Bundle;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.group.ui.GroupListActivity;

/** Màn hình khởi động: tạo người dùng hiện tại (nếu chưa có) rồi chuyển đến danh sách nhóm. */
public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        String defaultName = getString(R.string.default_me_name);
        SplitMateApp app = SplitMateApp.from(this);
        AppExecutors.io(() -> {
            app.getMemberRepository().getOrCreateCurrentUser(defaultName);
            AppExecutors.main(() -> {
                startActivity(new Intent(this, GroupListActivity.class));
                finish();
            });
        });
    }
}
