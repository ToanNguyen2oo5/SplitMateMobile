package com.nhom10.splitmate.member.ui;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.settlement.model.MemberBalance;

import java.util.List;

public class MembersViewModel extends AndroidViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<List<MemberBalance>> balances = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final long myId;

    public MembersViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
        myId = app.getMemberRepository().getCurrentUserId();
    }

    public LiveData<List<MemberBalance>> getBalances() { return balances; }
    /** Thông báo kết quả xóa thành viên. */
    public LiveData<String> getMessage() { return message; }
    public long getMyId() { return myId; }

    public void load(long groupId) {
        AppExecutors.io(() -> balances.postValue(app.getSettlementRepository().getBalances(groupId)));
    }

    public void addMember(long groupId, String name) {
        AppExecutors.io(() -> {
            app.getMemberRepository().addMember(groupId, name);
            load(groupId);
        });
    }

    public void rename(long groupId, long userId, String name) {
        AppExecutors.io(() -> {
            app.getMemberRepository().rename(userId, name);
            load(groupId);
        });
    }

    /** Chỉ xóa khi số dư bằng 0 và thành viên chưa xuất hiện trong khoản chi / tất toán nào. */
    public void remove(long groupId, MemberBalance b) {
        AppExecutors.io(() -> {
            long id = b.getMember().getId();
            int result;
            if (id == myId) {
                result = R.string.error_remove_self;
            } else if (b.getBalance() != 0) {
                result = R.string.error_remove_has_balance;
            } else if (app.getExpenseRepository().isUserInvolved(groupId, id)
                    || app.getSettlementRepository().isUserInvolved(groupId, id)) {
                result = R.string.error_remove_involved;
            } else {
                app.getMemberRepository().removeFromGroup(groupId, id);
                result = R.string.msg_member_removed;
                load(groupId);
            }
            message.postValue(app.getString(result, b.getMember().getName()));
        });
    }
}
