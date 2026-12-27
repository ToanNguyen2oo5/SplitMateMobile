package com.nhom10.splitmate.expense.ui;

import android.app.Application;
import android.net.Uri;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Giữ trạng thái biểu mẫu thêm/sửa khoản chi và tính phần chia tức thì. */
public class AddExpenseViewModel extends AndroidViewModel {
    private final SplitMateApp app;
    private boolean started;
    private long groupId;
    private long expenseId;

    // Nội dung biểu mẫu
    private List<Member> members = new ArrayList<>();
    private String title = "";
    private long amount;
    private long payerId;
    private Category category = Category.FOOD;
    private long expenseDate = System.currentTimeMillis();
    private String receiptPath;
    private SplitType splitType = SplitType.EQUAL;
    private final Set<Long> selectedMemberIds = new HashSet<>();        // dùng khi chia đều
    private final Map<Long, String> percentInputs = new HashMap<>();    // dùng khi chia theo %
    private final Map<Long, Long> customInputs = new HashMap<>();       // dùng khi chia theo số tiền
    private boolean dirty;

    private final MutableLiveData<Boolean> loaded = new MutableLiveData<>(false);
    private final MutableLiveData<SplitResult> preview = new MutableLiveData<>();
    private final MutableLiveData<String> receipt = new MutableLiveData<>();
    private final MutableLiveData<Integer> error = new MutableLiveData<>();
    private final MutableLiveData<Long> savedId = new MutableLiveData<>();

    public AddExpenseViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
    }

    // ----- Tải dữ liệu ban đầu -----

    /** expenseId = 0 khi thêm mới. Chỉ tải một lần để xoay màn hình không làm mất phần đang nhập. */
    public void start(long groupId, long expenseId) {
        if (started) return;
        started = true;
        this.groupId = groupId;
        this.expenseId = expenseId;

        AppExecutors.io(() -> {
            List<Member> groupMembers = app.getMemberRepository().getMembers(groupId);
            long myId = app.getMemberRepository().getCurrentUserId();
            Expense existing = app.getExpenseRepository().getExpense(expenseId);
            AppExecutors.main(() -> {
                members = groupMembers;
                if (existing == null) fillNewForm(myId);
                else fillFrom(existing);
                receipt.setValue(receiptPath);
                updatePreview();
                loaded.setValue(true);
            });
        });
    }

    /** Khoản chi mới: mặc định mình là người trả và chia đều cho cả nhóm. */
    private void fillNewForm(long myId) {
        if (!members.isEmpty()) payerId = members.get(0).getId();
        for (Member m : members) {
            if (m.getId() == myId) payerId = myId;
            selectedMemberIds.add(m.getId());
        }
    }

    private void fillFrom(Expense expense) {
        title = expense.getTitle();
        amount = expense.getAmount();
        payerId = expense.getPayerId();
        category = expense.getCategory();
        expenseDate = expense.getExpenseDate();
        receiptPath = expense.getReceiptImagePath();
        splitType = expense.getSplitType();
        for (ExpenseSplit split : expense.getSplits()) {
            long userId = split.getUserId();
            selectedMemberIds.add(userId);
            customInputs.put(userId, split.getOwedShare());
            percentInputs.put(userId, formatPercent(split.getOwedShare() * 100.0 / amount));
        }
    }

    // ----- LiveData cho giao diện theo dõi -----

    public LiveData<Boolean> getLoaded() { return loaded; }
    public LiveData<SplitResult> getPreview() { return preview; }
    public LiveData<String> getReceipt() { return receipt; }
    public LiveData<Integer> getError() { return error; }
    public LiveData<Long> getSavedId() { return savedId; }

    // ----- Đọc biểu mẫu -----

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
        for (String input : percentInputs.values()) total += parsePercent(input);
        return total;
    }

    /** Tổng tiền đã chia, hiển thị dưới danh sách. */
    public long getAllocatedTotal() {
        if (splitType != SplitType.CUSTOM_AMOUNT) return preview.getValue().getTotal();
        long total = 0;
        for (long input : customInputs.values()) total += input;
        return total;
    }

    // ----- Cập nhật khi người dùng nhập -----

    public void setTitle(String value) { title = value; dirty = true; error.setValue(null); }
    public void setPayer(long id) { payerId = id; dirty = true; }
    public void setCategory(Category c) { category = c; dirty = true; }
    public void setExpenseDate(long millis) { expenseDate = millis; dirty = true; }

    public void setAmount(long value) {
        amount = value;
        onSplitChanged();
    }

    public void setSplitType(SplitType type) {
        if (type == splitType) return;
        splitType = type;
        if (type == SplitType.PERCENTAGE && getPercentTotal() == 0) suggestEqualPercents();
        onSplitChanged();
    }

    public void setSelected(long memberId, boolean selected) {
        if (selected) selectedMemberIds.add(memberId);
        else selectedMemberIds.remove(memberId);
        onSplitChanged();
    }

    public void setPercent(long memberId, String value) {
        percentInputs.put(memberId, value);
        onSplitChanged();
    }

    public void setCustom(long memberId, long value) {
        customInputs.put(memberId, value);
        onSplitChanged();
    }

    /** Điền sẵn tỷ lệ % bằng nhau cho các thành viên đang được chọn (hoặc cả nhóm nếu chưa chọn ai). */
    private void suggestEqualPercents() {
        List<Long> ids = getSelectedIds();
        if (ids.isEmpty()) for (Member m : members) ids.add(m.getId());
        percentInputs.clear();
        for (long id : ids) percentInputs.put(id, formatPercent(100.0 / ids.size()));
    }

    private void onSplitChanged() {
        dirty = true;
        error.setValue(null);
        updatePreview();
    }

    private void updatePreview() {
        Map<Long, Double> percentages = new LinkedHashMap<>();
        Map<Long, Long> customAmounts = new LinkedHashMap<>();
        for (Member m : members) {
            percentages.put(m.getId(), parsePercent(getPercentInput(m.getId())));
            customAmounts.put(m.getId(), getCustomInput(m.getId()));
        }
        preview.setValue(SplitCalculator.calculate(splitType, amount, getSelectedIds(), percentages, customAmounts));
    }

    /** Các thành viên được chọn, theo đúng thứ tự trong nhóm. */
    private List<Long> getSelectedIds() {
        List<Long> ids = new ArrayList<>();
        for (Member m : members) if (isSelected(m.getId())) ids.add(m.getId());
        return ids;
    }

    // ----- Ảnh hóa đơn -----

    public void onReceiptPicked(Uri uri) {
        AppExecutors.io(() -> {
            String path = app.getExpenseRepository().saveReceipt(uri);
            AppExecutors.main(() -> {
                if (path == null) error.setValue(R.string.error_receipt_failed);
                else setReceipt(path);
            });
        });
    }

    public void removeReceipt() {
        setReceipt(null);
    }

    private void setReceipt(String path) {
        receiptPath = path;
        dirty = true;
        receipt.setValue(path);
    }

    // ----- Lưu -----

    public void save() {
        Integer formError = findFormError();
        if (formError != null) {
            error.setValue(formError);
            return;
        }
        Expense expense = new Expense(expenseId, groupId, payerId, title.trim(), amount, category, splitType,
                receiptPath, expenseDate, preview.getValue().getSplits());
        AppExecutors.io(() -> {
            try {
                savedId.postValue(app.getExpenseRepository().saveExpense(expense));
            } catch (RuntimeException e) {
                error.postValue(R.string.error_save_failed);
            }
        });
    }

    /** Trả về id chuỗi thông báo lỗi, hoặc null nếu biểu mẫu hợp lệ. */
    private Integer findFormError() {
        if (preview.getValue() == null) return R.string.error_save_failed; // dữ liệu chưa tải xong
        if (title.trim().isEmpty()) return R.string.error_title_required;
        if (amount <= 0) return R.string.error_invalid_amount;
        if (payerId <= 0) return R.string.error_payer_required;
        if (preview.getValue().isSuccess()) return null;
        return switch (preview.getValue().getError()) {
            case INVALID_AMOUNT -> R.string.error_invalid_amount;
            case NO_MEMBER -> R.string.error_no_member;
            case NEGATIVE_VALUE -> R.string.error_negative_value;
            case PERCENT_NOT_100 -> R.string.error_percent_not_100;
            case TOTAL_MISMATCH -> R.string.error_total_mismatch;
        };
    }

    // ----- Đổi qua lại giữa chữ và số phần trăm -----

    private static double parsePercent(String input) {
        try {
            return Double.parseDouble(input.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0; // để trống hoặc đang gõ dở
        }
    }

    /** Tối đa 2 chữ số thập phân, bỏ số 0 thừa: 33.33, 12.5, 50. */
    private static String formatPercent(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
