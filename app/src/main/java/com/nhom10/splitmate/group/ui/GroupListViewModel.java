package com.nhom10.splitmate.group.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.group.model.GroupSummary;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;
import com.nhom10.splitmate.statistics.logic.StatisticsCalculator;

import java.util.ArrayList;
import java.util.List;

public class GroupListViewModel extends ViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<List<GroupSummary>> groups = new MutableLiveData<>();

    public GroupListViewModel(SplitMateApp app) {
        this.app = app;
    }

    public LiveData<List<GroupSummary>> getGroups() {
        return groups;
    }

    public void load() {
        AppExecutors.io(() -> {
            long myId = app.getMemberRepository().getCurrentUserId();
            List<GroupSummary> result = new ArrayList<>();
            for (Group g : app.getGroupRepository().getGroups()) {
                List<Member> members = app.getMemberRepository().getMembers(g.getId());
                List<Expense> expenses = app.getExpenseRepository().getExpenses(g.getId());
                long myBalance = BalanceCalculator.balanceOf(
                        BalanceCalculator.calculateNetBalances(members, expenses,
                                app.getSettlementRepository().getSettlements(g.getId())),
                        myId);
                result.add(new GroupSummary(g, members.size(), StatisticsCalculator.total(expenses), myBalance));
            }
            groups.postValue(result);
        });
    }
}
