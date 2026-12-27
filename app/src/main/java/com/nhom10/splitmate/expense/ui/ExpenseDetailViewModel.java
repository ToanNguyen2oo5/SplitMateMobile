package com.nhom10.splitmate.expense.ui;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.List;

public class ExpenseDetailViewModel extends AndroidViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<Expense> expense = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deleted = new MutableLiveData<>(false);
    private List<Member> members = new ArrayList<>();

    public ExpenseDetailViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
    }

    public LiveData<Expense> getExpense() { return expense; }
    /** true khi khoản chi không còn (đã bị xóa). */
    public LiveData<Boolean> getDeleted() { return deleted; }
    public List<Member> getMembers() { return members; }

    public void load(long expenseId) {
        AppExecutors.io(() -> {
            Expense found = app.getExpenseRepository().getExpense(expenseId);
            if (found == null) {
                deleted.postValue(true);
                return;
            }
            members = app.getMemberRepository().getMembers(found.getGroupId());
            expense.postValue(found);
        });
    }

    public void delete(long expenseId) {
        AppExecutors.io(() -> {
            app.getExpenseRepository().deleteExpense(expenseId);
            deleted.postValue(true);
        });
    }
}
