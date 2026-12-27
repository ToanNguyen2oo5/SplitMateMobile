package com.nhom10.splitmate.settlement.data;

import com.nhom10.splitmate.expense.data.ExpenseDao;
import com.nhom10.splitmate.member.data.MemberDao;
import com.nhom10.splitmate.settlement.logic.BalanceCalculator;
import com.nhom10.splitmate.settlement.model.MemberBalance;
import com.nhom10.splitmate.settlement.model.Settlement;
import com.nhom10.splitmate.settlement.model.SettlementStatus;

import java.util.List;

/** Repository của domain tất toán. Các hàm chạy đồng bộ, gọi từ luồng nền. */
public class SettlementRepository {
    private final SettlementDao settlementDao;
    private final MemberDao memberDao;
    private final ExpenseDao expenseDao;

    public SettlementRepository(SettlementDao settlementDao, MemberDao memberDao, ExpenseDao expenseDao) {
        this.settlementDao = settlementDao;
        this.memberDao = memberDao;
        this.expenseDao = expenseDao;
    }

    public List<Settlement> getSettlements(long groupId) {
        return settlementDao.getByGroup(groupId);
    }

    /** Số dư hiện tại của từng thành viên trong nhóm. */
    public List<MemberBalance> getBalances(long groupId) {
        return BalanceCalculator.calculateNetBalances(
                memberDao.getMembersOfGroup(groupId),
                expenseDao.getByGroup(groupId),
                settlementDao.getByGroup(groupId));
    }

    /** Ghi nhận một khoản đã trả. */
    public void markAsSettled(long groupId, long fromUserId, long toUserId, long amount) {
        settlementDao.insert(groupId, fromUserId, toUserId, amount,
                SettlementStatus.COMPLETED, System.currentTimeMillis());
    }

    public void undoSettlement(long settlementId) {
        settlementDao.delete(settlementId);
    }

    public boolean isUserInvolved(long groupId, long userId) {
        return settlementDao.isUserInvolved(groupId, userId);
    }
}
