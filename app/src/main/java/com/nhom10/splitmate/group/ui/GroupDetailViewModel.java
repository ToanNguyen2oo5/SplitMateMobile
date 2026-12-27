package com.nhom10.splitmate.group.ui;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.group.model.Group;

/** ViewModel dùng chung giữa GroupDetailActivity và các Fragment tab. */
public class GroupDetailViewModel extends AndroidViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<GroupDetailData> data = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deleted = new MutableLiveData<>(false);

    // Bộ lọc danh sách khoản chi (null = không lọc)
    private Category categoryFilter;
    private Integer monthFilter;

    public GroupDetailViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
    }

    public LiveData<GroupDetailData> getData() { return data; }
    public LiveData<Boolean> getDeleted() { return deleted; }

    public Category getCategoryFilter() { return categoryFilter; }
    public Integer getMonthFilter() { return monthFilter; }
    public void setCategoryFilter(Category category) { categoryFilter = category; }
    public void setMonthFilter(Integer month) { monthFilter = month; }

    public void load(long groupId) {
        AppExecutors.io(() -> {
            Group group = app.getGroupRepository().getGroup(groupId);
            if (group == null) {
                deleted.postValue(true);
                return;
            }
            data.postValue(new GroupDetailData(
                    group,
                    app.getMemberRepository().getMembers(groupId),
                    app.getExpenseRepository().getExpenses(groupId),
                    app.getSettlementRepository().getBalances(groupId),
                    app.getMemberRepository().getCurrentUserId()));
        });
    }

    public void updateGroup(long groupId, String title, String description) {
        AppExecutors.io(() -> {
            app.getGroupRepository().updateGroup(groupId, title, description);
            load(groupId);
        });
    }

    public void deleteGroup(long groupId) {
        AppExecutors.io(() -> {
            app.getExpenseRepository().deleteReceiptsOfGroup(groupId);
            app.getGroupRepository().deleteGroup(groupId);
            deleted.postValue(true);
        });
    }
}
