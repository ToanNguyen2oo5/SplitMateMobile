package com.nhom10.splitmate.settlement.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;
import com.nhom10.splitmate.settlement.logic.DebtSimplifier;
import com.nhom10.splitmate.settlement.model.DebtSuggestion;
import com.nhom10.splitmate.settlement.model.Settlement;

import java.util.List;

public class SettlementViewModel extends ViewModel {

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

        public String memberName(long id) {
            for (Member m : members) if (m.getId() == id) return m.getName();
            return "?";
        }
    }

    private final SplitMateApp app;
    private final long groupId;
    private final MutableLiveData<State> state = new MutableLiveData<>();

    public SettlementViewModel(SplitMateApp app, long groupId) {
        this.app = app;
        this.groupId = groupId;
    }

    public LiveData<State> getState() { return state; }

    public void load() {
        AppExecutors.io(() -> {
            List<Member> members = app.getMemberRepository().getMembers(groupId);
            List<Expense> expenses = app.getExpenseRepository().getExpenses(groupId);
            List<Settlement> settlements = app.getSettlementRepository().getSettlements(groupId);
            List<DebtSuggestion> suggestions = DebtSimplifier.simplifyDebts(BalanceCalculator.toBalanceMap(
                    BalanceCalculator.calculateNetBalances(members, expenses, settlements)));
            state.postValue(new State(app.getGroupRepository().getGroup(groupId), members, suggestions, settlements,
                    app.getMemberRepository().getCurrentUserId()));
        });
    }

    public void markAsSettled(DebtSuggestion s) {
        AppExecutors.io(() -> {
            app.getSettlementRepository().markAsSettled(groupId, s.getFromUserId(), s.getToUserId(), s.getAmount());
            load();
        });
    }

    public void undo(long settlementId) {
        AppExecutors.io(() -> {
            app.getSettlementRepository().undoSettlement(settlementId);
            load();
        });
    }
}
