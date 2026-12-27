package com.nhom10.splitmate;

import android.app.Application;
import android.content.Context;

import com.nhom10.splitmate.core.database.SplitMateDatabase;
import com.nhom10.splitmate.core.session.CurrentUserManager;
import com.nhom10.splitmate.expense.data.ExpenseDao;
import com.nhom10.splitmate.expense.data.ExpenseRepository;
import com.nhom10.splitmate.expense.data.ReceiptStorage;
import com.nhom10.splitmate.group.data.GroupDao;
import com.nhom10.splitmate.group.data.GroupRepository;
import com.nhom10.splitmate.member.data.MemberDao;
import com.nhom10.splitmate.member.data.MemberRepository;
import com.nhom10.splitmate.settlement.data.SettlementDao;
import com.nhom10.splitmate.settlement.data.SettlementRepository;
import com.nhom10.splitmate.settlement.notify.DebtReminderNotifier;

/** Application: tạo CSDL và các Repository dùng chung cho toàn ứng dụng. */
public class SplitMateApp extends Application {
    private GroupRepository groupRepository;
    private MemberRepository memberRepository;
    private ExpenseRepository expenseRepository;
    private SettlementRepository settlementRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        SplitMateDatabase db = new SplitMateDatabase(this);
        MemberDao memberDao = new MemberDao(db);
        ExpenseDao expenseDao = new ExpenseDao(db);

        memberRepository = new MemberRepository(memberDao, new CurrentUserManager(this));
        groupRepository = new GroupRepository(db, new GroupDao(db), memberDao);
        expenseRepository = new ExpenseRepository(expenseDao, new ReceiptStorage(this));
        settlementRepository = new SettlementRepository(new SettlementDao(db), memberDao, expenseDao);

        DebtReminderNotifier.createChannel(this);
    }

    public static SplitMateApp from(Context context) {
        return (SplitMateApp) context.getApplicationContext();
    }

    public GroupRepository getGroupRepository() { return groupRepository; }
    public MemberRepository getMemberRepository() { return memberRepository; }
    public ExpenseRepository getExpenseRepository() { return expenseRepository; }
    public SettlementRepository getSettlementRepository() { return settlementRepository; }
}
