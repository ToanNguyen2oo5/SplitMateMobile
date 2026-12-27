package com.nhom10.splitmate.settlement.ui;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;
import com.nhom10.splitmate.settlement.logic.DebtSimplifier;
import com.nhom10.splitmate.settlement.model.DebtSuggestion;
import com.nhom10.splitmate.settlement.model.MemberBalance;
import com.nhom10.splitmate.settlement.model.Settlement;

import java.util.List;

public class SettlementViewModel extends AndroidViewModel {

    /** Dữ liệu màn hình tổng kết công nợ. */
    public static class State {
        public final Group group;
        public final List<Member> members;
        public final List<DebtSuggestion> suggestions;
        public final List<Settlement> history;
        public final long myId;

        State(Group group, List<Member> members, List<DebtSuggestion> suggestions, List<Settlement> history,
              long myId) {
            this.group = group;
            this.members = members;
            this.suggestions = suggestions;
            this.history = history;
            this.myId = myId;
        }

        /** Chỉ người trả hoặc người nhận của khoản nợ mới được đánh dấu / hoàn tác. */
        public boolean canEdit(long fromUserId, long toUserId) {
            return myId == fromUserId || myId == toUserId;
        }
    }

    private final SplitMateApp app;
    private final MutableLiveData<State> state = new MutableLiveData<>();

    public SettlementViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
    }

    public LiveData<State> getState() { return state; }

    public void load(long groupId) {
        AppExecutors.io(() -> {
            List<MemberBalance> balances = app.getSettlementRepository().getBalances(groupId);
            state.postValue(new State(
                    app.getGroupRepository().getGroup(groupId),
                    app.getMemberRepository().getMembers(groupId),
                    DebtSimplifier.simplifyDebts(BalanceCalculator.toBalanceMap(balances)),
                    app.getSettlementRepository().getSettlements(groupId),
                    app.getMemberRepository().getCurrentUserId()));
        });
    }

    public void markAsSettled(long groupId, DebtSuggestion debt) {
        AppExecutors.io(() -> {
            app.getSettlementRepository().markAsSettled(groupId, debt.getFromUserId(), debt.getToUserId(),
                    debt.getAmount());
            load(groupId);
        });
    }

    public void undo(long groupId, long settlementId) {
        AppExecutors.io(() -> {
            app.getSettlementRepository().undoSettlement(settlementId);
            load(groupId);
        });
    }
}
