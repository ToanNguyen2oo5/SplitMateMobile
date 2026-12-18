package com.nhom10.splitmate.settlement.data;

import com.nhom10.splitmate.settlement.model.Settlement;
import com.nhom10.splitmate.settlement.model.SettlementStatus;

import java.util.List;

/** Repository của domain tất toán. Các hàm chạy đồng bộ, gọi từ luồng nền. */
public class SettlementRepository {
    private final SettlementDao settlementDao;

    public SettlementRepository(SettlementDao settlementDao) {
        this.settlementDao = settlementDao;
    }

    public List<Settlement> getSettlements(long groupId) {
        return settlementDao.getByGroup(groupId);
    }

    /** Ghi nhận một khoản đã trả (trạng thái COMPLETED). */
    public long markAsSettled(long groupId, long fromUserId, long toUserId, long amount) {
        return settlementDao.insert(groupId, fromUserId, toUserId, amount,
                SettlementStatus.COMPLETED, System.currentTimeMillis());
    }

    public void undoSettlement(long settlementId) {
        settlementDao.delete(settlementId);
    }

    public boolean isUserInvolved(long groupId, long userId) {
        return settlementDao.isUserInvolved(groupId, userId);
    }
}
