package com.nhom10.splitmate.expense.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.List;

public class ExpenseDetailViewModel extends ViewModel {
    private final SplitMateApp app;
    private final long expenseId;
    private final MutableLiveData<Expense> expense = new MutableLiveData<>();
    private final MutableLiveData<Boolean> missing = new MutableLiveData<>(false);
    private List<Member> members = new ArrayList<>();

    public ExpenseDetailViewModel(SplitMateApp app, long expenseId) {
        this.app = app;
        this.expenseId = expenseId;
    }

    public LiveData<Expense> getExpense() { return expense; }
    /** true khi khoản chi không còn (đã bị xóa). */
    public LiveData<Boolean> getMissing() { return missing; }

    public String memberName(long id) {
        for (Member m : members) if (m.getId() == id) return m.getName();
        return "?";
    }

    public void load() {
        AppExecutors.io(() -> {
            Expense e = app.getExpenseRepository().getExpense(expenseId);
            if (e == null) {
                missing.postValue(true);
                return;
            }
            List<Member> list = app.getMemberRepository().getMembers(e.getGroupId());
            AppExecutors.main(() -> {
                members = list;
                expense.setValue(e);
            });
        });
    }

    public void delete() {
        AppExecutors.io(() -> {
            app.getExpenseRepository().deleteExpense(expenseId);
            missing.postValue(true);
        });
    }
}
