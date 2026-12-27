package com.nhom10.splitmate.group.ui;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.group.model.GroupSummary;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;
import com.nhom10.splitmate.settlement.model.MemberBalance;
import com.nhom10.splitmate.statistics.logic.StatisticsCalculator;

import java.util.ArrayList;
import java.util.List;

public class GroupListViewModel extends AndroidViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<List<GroupSummary>> groups = new MutableLiveData<>();

    public GroupListViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
    }

    public LiveData<List<GroupSummary>> getGroups() { return groups; }

    public void load() {
        AppExecutors.io(() -> {
            long myId = app.getMemberRepository().getCurrentUserId();
            List<GroupSummary> summaries = new ArrayList<>();
            for (Group group : app.getGroupRepository().getGroups()) {
                List<Expense> expenses = app.getExpenseRepository().getExpenses(group.getId());
                List<MemberBalance> balances = app.getSettlementRepository().getBalances(group.getId());
                int memberCount = balances.size(); // mỗi thành viên có một số dư
                long totalSpent = StatisticsCalculator.total(expenses);
                long myBalance = BalanceCalculator.balanceOf(balances, myId);
                summaries.add(new GroupSummary(group, memberCount, totalSpent, myBalance));
            }
            groups.postValue(summaries);
        });
    }
}
