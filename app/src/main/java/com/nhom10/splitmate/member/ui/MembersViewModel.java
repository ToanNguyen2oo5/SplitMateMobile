package com.nhom10.splitmate.member.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;
import com.nhom10.splitmate.settlement.model.MemberBalance;

import java.util.List;

public class MembersViewModel extends ViewModel {

    /** Kết quả thao tác xóa: messageRes kèm tên thành viên (nếu cần). */
    public static class Message {
        public final int messageRes;
        public final String name;

        Message(int messageRes, String name) {
            this.messageRes = messageRes;
            this.name = name;
        }
    }

    private final SplitMateApp app;
    private final long groupId;
    private final MutableLiveData<List<MemberBalance>> balances = new MutableLiveData<>();
    private final MutableLiveData<Message> message = new MutableLiveData<>();
    private long myId = -1;

    public MembersViewModel(SplitMateApp app, long groupId) {
        this.app = app;
        this.groupId = groupId;
    }

    public LiveData<List<MemberBalance>> getBalances() { return balances; }
    public LiveData<Message> getMessage() { return message; }
    public long getMyId() { return myId; }

    public void load() {
        AppExecutors.io(() -> {
            myId = app.getMemberRepository().getCurrentUserId();
            List<Member> members = app.getMemberRepository().getMembers(groupId);
            balances.postValue(BalanceCalculator.calculateNetBalances(members,
                    app.getExpenseRepository().getExpenses(groupId),
                    app.getSettlementRepository().getSettlements(groupId)));
        });
    }

    public void addMember(String name) {
        AppExecutors.io(() -> {
            app.getMemberRepository().addMember(groupId, name);
            load();
        });
    }

    public void rename(long userId, String name) {
        AppExecutors.io(() -> {
            app.getMemberRepository().rename(userId, name);
            load();
        });
    }

    /** Chỉ xóa khi số dư bằng 0 và thành viên chưa xuất hiện trong khoản chi / tất toán nào. */
    public void remove(MemberBalance b) {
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
                load();
            }
            message.postValue(new Message(result, b.getMember().getName()));
        });
    }
}
