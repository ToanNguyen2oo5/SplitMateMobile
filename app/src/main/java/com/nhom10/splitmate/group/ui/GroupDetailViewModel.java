package com.nhom10.splitmate.group.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;

import java.util.List;

/** ViewModel dùng chung giữa GroupDetailActivity và các Fragment tab. */
public class GroupDetailViewModel extends ViewModel {
    private final SplitMateApp app;
    private final long groupId;
    private final MutableLiveData<GroupDetailData> data = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deleted = new MutableLiveData<>(false);

    // Bộ lọc danh sách khoản chi (null = không lọc)
    private Category categoryFilter;
    private Integer monthFilter;

    public GroupDetailViewModel(SplitMateApp app, long groupId) {
        this.app = app;
        this.groupId = groupId;
    }

    public LiveData<GroupDetailData> getData() { return data; }
    public LiveData<Boolean> getDeleted() { return deleted; }

    public Category getCategoryFilter() { return categoryFilter; }
    public Integer getMonthFilter() { return monthFilter; }
    public void setCategoryFilter(Category c) { categoryFilter = c; }
    public void setMonthFilter(Integer m) { monthFilter = m; }

    public void load() {
        AppExecutors.io(() -> {
            Group group = app.getGroupRepository().getGroup(groupId);
            if (group == null) {
                deleted.postValue(true);
                return;
            }
            List<Member> members = app.getMemberRepository().getMembers(groupId);
            List<Expense> expenses = app.getExpenseRepository().getExpenses(groupId);
            data.postValue(new GroupDetailData(group, members, expenses,
                    BalanceCalculator.calculateNetBalances(members, expenses,
                            app.getSettlementRepository().getSettlements(groupId)),
                    app.getMemberRepository().getCurrentUserId()));
        });
    }

    public void updateGroup(String title, String description) {
        AppExecutors.io(() -> {
            app.getGroupRepository().updateGroup(groupId, title, description);
            load();
        });
    }

    public void deleteGroup() {
        AppExecutors.io(() -> {
            app.getExpenseRepository().deleteReceiptsOfGroup(groupId);
            app.getGroupRepository().deleteGroup(groupId);
            deleted.postValue(true);
        });
    }
}
