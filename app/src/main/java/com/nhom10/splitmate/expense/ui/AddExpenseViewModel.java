package com.nhom10.splitmate.expense.ui;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.expense.logic.SplitCalculator;
import com.nhom10.splitmate.expense.logic.SplitResult;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Giữ trạng thái biểu mẫu thêm/sửa khoản chi và tính phần chia tức thì. */
public class AddExpenseViewModel extends ViewModel {
    private final SplitMateApp app;
    private final long groupId;
    private final long expenseId;

    // Trạng thái biểu mẫu
    private List<Member> members = new ArrayList<>();
    private String title = "";
    private long amount;
    private long payerId = -1;
    private Category category = Category.FOOD;
    private long expenseDate = System.currentTimeMillis();
    private String receiptPath;
    private SplitType splitType = SplitType.EQUAL;
    private final Set<Long> selectedMemberIds = new LinkedHashSet<>();
    private final Map<Long, String> percentInputs = new HashMap<>();
    private final Map<Long, Long> customInputs = new HashMap<>();
    private boolean dirty;

    private final MutableLiveData<Boolean> loaded = new MutableLiveData<>(false);
    private final MutableLiveData<SplitResult> preview = new MutableLiveData<>();
    private final MutableLiveData<String> receipt = new MutableLiveData<>();
    private final MutableLiveData<Integer> error = new MutableLiveData<>();
    private final MutableLiveData<Long> savedId = new MutableLiveData<>();

    public AddExpenseViewModel(SplitMateApp app, long groupId, long expenseId) {
        this.app = app;
        this.groupId = groupId;
        this.expenseId = expenseId;
        AppExecutors.io(this::loadInitial);
    }

    private void loadInitial() {
        List<Member> loadedMembers = app.getMemberRepository().getMembers(groupId);
        long myId = app.getMemberRepository().getCurrentUserId();
        Expense existing = expenseId > 0 ? app.getExpenseRepository().getExpense(expenseId) : null;
        AppExecutors.main(() -> {
            members = loadedMembers;
            if (existing != null) {
                title = existing.getTitle();
                amount = existing.getAmount();
                payerId = existing.getPayerId();
                category = existing.getCategory();
                expenseDate = existing.getExpenseDate();
                receiptPath = existing.getReceiptImagePath();
                splitType = existing.getSplitType();
                for (ExpenseSplit s : existing.getSplits()) {
                    selectedMemberIds.add(s.getUserId());
                    customInputs.put(s.getUserId(), s.getOwedShare());
                    percentInputs.put(s.getUserId(), formatPercent(s.getOwedShare() * 100.0 / existing.getAmount()));
                }
            } else {
                payerId = loadedMembers.isEmpty() ? -1 : loadedMembers.get(0).getId();
                for (Member m : loadedMembers) {
                    if (m.getId() == myId) payerId = myId;
                    selectedMemberIds.add(m.getId());
                }
            }
            receipt.setValue(receiptPath);
            loaded.setValue(true);
            recompute();
        });
    }

    // ----- LiveData -----
    public LiveData<Boolean> getLoaded() { return loaded; }
    public LiveData<SplitResult> getPreview() { return preview; }
    public LiveData<String> getReceipt() { return receipt; }
    public LiveData<Integer> getError() { return error; }
    public LiveData<Long> getSavedId() { return savedId; }

    // ----- Đọc trạng thái -----
    public boolean isEditing() { return expenseId > 0; }
    public List<Member> getMembers() { return members; }
    public String getTitle() { return title; }
    public long getAmount() { return amount; }
    public long getPayerId() { return payerId; }
    public Category getCategory() { return category; }
    public long getExpenseDate() { return expenseDate; }
    public SplitType getSplitType() { return splitType; }
    public boolean isSelected(long memberId) { return selectedMemberIds.contains(memberId); }
    public String getPercentInput(long memberId) { return percentInputs.getOrDefault(memberId, ""); }
    public long getCustomInput(long memberId) { return customInputs.getOrDefault(memberId, 0L); }
    public boolean isDirty() { return dirty; }

    public double getPercentTotal() {
        double total = 0;
        for (String v : percentInputs.values()) total += parsePercent(v);
        return total;
    }

    /** Tổng đã chia hiển thị dưới danh sách. */
    public long getAllocatedTotal() {
        if (splitType == SplitType.CUSTOM_AMOUNT) {
            long total = 0;
            for (long v : customInputs.values()) total += v;
            return total;
        }
        SplitResult r = preview.getValue();
        return r == null ? 0 : r.getTotal();
    }

    // ----- Cập nhật từ giao diện -----
    private void changed() {
        dirty = true;
        error.setValue(null);
        recompute();
    }

    public void setTitle(String value) { title = value; dirty = true; error.setValue(null); }
    public void setAmount(long value) { amount = value; changed(); }
    public void setPayer(long id) { payerId = id; dirty = true; }
    public void setCategory(Category c) { category = c; dirty = true; }
    public void setExpenseDate(long millis) { expenseDate = millis; dirty = true; }

    public void setSplitType(SplitType type) {
        if (type == splitType) return;
        splitType = type;
        if (type == SplitType.PERCENTAGE && getPercentTotal() == 0) {
            // Gợi ý chia đều theo % cho các thành viên đang được chọn.
            List<Long> ids = new ArrayList<>();
            for (Member m : members) if (selectedMemberIds.contains(m.getId())) ids.add(m.getId());
            if (ids.isEmpty()) for (Member m : members) ids.add(m.getId());
            percentInputs.clear();
            for (Long id : ids) percentInputs.put(id, formatPercent(100.0 / ids.size()));
        }
        changed();
    }

    public void setSelected(long memberId, boolean selected) {
        if (selected) selectedMemberIds.add(memberId);
        else selectedMemberIds.remove(memberId);
        changed();
    }

    public void setPercent(long memberId, String value) {
        percentInputs.put(memberId, value);
        changed();
    }

    public void setCustom(long memberId, long value) {
        customInputs.put(memberId, value);
        changed();
    }

    public void onReceiptPicked(Uri uri) {
        AppExecutors.io(() -> {
            String path = app.getExpenseRepository().getReceiptStorage().saveReceipt(uri);
            AppExecutors.main(() -> {
                if (path == null) {
                    error.setValue(R.string.error_receipt_failed);
                } else {
                    receiptPath = path;
                    dirty = true;
                    receipt.setValue(path);
                }
            });
        });
    }

    public void removeReceipt() {
        receiptPath = null;
        dirty = true;
        receipt.setValue(null);
    }

    private void recompute() {
        List<Long> selected = new ArrayList<>();
        for (Member m : members) if (selectedMemberIds.contains(m.getId())) selected.add(m.getId());
        Map<Long, Double> percentages = new LinkedHashMap<>();
        Map<Long, Long> customs = new LinkedHashMap<>();
        for (Member m : members) {
            percentages.put(m.getId(), parsePercent(percentInputs.get(m.getId())));
            customs.put(m.getId(), customInputs.getOrDefault(m.getId(), 0L));
        }
        preview.setValue(SplitCalculator.calculate(splitType, amount, selected, percentages, customs));
    }

    public void save() {
        SplitResult result = preview.getValue();
        Integer err = null;
        if (title.trim().isEmpty()) err = R.string.error_title_required;
        else if (amount <= 0) err = R.string.error_invalid_amount;
        else if (payerId <= 0) err = R.string.error_payer_required;
        else if (result == null || !result.isSuccess()) err = errorMessage(result);
        if (err != null) {
            error.setValue(err);
            return;
        }
        Expense expense = new Expense(expenseId, groupId, payerId, title.trim(), amount, category, splitType,
                receiptPath, expenseDate, result.getSplits());
        AppExecutors.io(() -> {
            try {
                long id = app.getExpenseRepository().saveExpense(expense);
                AppExecutors.main(() -> {
                    dirty = false;
                    savedId.setValue(id);
                });
            } catch (RuntimeException e) {
                error.postValue(R.string.error_save_failed);
            }
        });
    }

    /** Ánh xạ lỗi tính phần chia sang chuỗi hiển thị. */
    public static int errorMessage(SplitResult result) {
        if (result == null || result.getError() == null) return R.string.error_save_failed;
        switch (result.getError()) {
            case INVALID_AMOUNT: return R.string.error_invalid_amount;
            case NO_MEMBER: return R.string.error_no_member;
            case NEGATIVE_VALUE: return R.string.error_negative_value;
            case PERCENT_NOT_100: return R.string.error_percent_not_100;
            case TOTAL_MISMATCH:
            default: return R.string.error_total_mismatch;
        }
    }

    public static double parsePercent(String value) {
        if (value == null || value.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String formatPercent(double value) {
        String s = String.format(Locale.US, "%.2f", value);
        while (s.contains(".") && (s.endsWith("0") || s.endsWith("."))) s = s.substring(0, s.length() - 1);
        return s;
    }
}
