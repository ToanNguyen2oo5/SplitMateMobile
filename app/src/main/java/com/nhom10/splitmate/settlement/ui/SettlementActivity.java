package com.nhom10.splitmate.settlement.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.core.util.ShareUtils;
import com.nhom10.splitmate.databinding.ActivitySettlementBinding;
import com.nhom10.splitmate.databinding.ItemSettlementHistoryBinding;
import com.nhom10.splitmate.databinding.ItemSuggestionBinding;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.model.DebtSuggestion;
import com.nhom10.splitmate.settlement.model.Settlement;
import com.nhom10.splitmate.settlement.notify.DebtReminderNotifier;

import java.util.ArrayList;
import java.util.List;

/** Màn hình 6 – Tổng kết công nợ: danh sách giao dịch đã tối giản, đánh dấu đã trả, chia sẻ, nhắc nợ. */
public class SettlementActivity extends BaseActivity {
    private static final String EXTRA_GROUP_ID = "group_id";

    private ActivitySettlementBinding binding;
    private SettlementViewModel viewModel;
    private long groupId;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> sendReminder());

    public static Intent newIntent(Context context, long groupId) {
        return new Intent(context, SettlementActivity.class).putExtra(EXTRA_GROUP_ID, groupId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettlementBinding.inflate(getLayoutInflater());
        setupScreen(binding.getRoot(), binding.toolbar, true);

        groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        viewModel = new ViewModelProvider(this).get(SettlementViewModel.class);
        viewModel.getState().observe(this, state -> {
            renderSuggestions(state);
            renderHistory(state);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load(groupId);
    }

    // ----- Hiển thị -----

    private void renderSuggestions(SettlementViewModel.State state) {
        binding.textIntro.setText(getString(R.string.settlement_intro, state.suggestions.size()));
        binding.textNoDebts.setVisibility(state.suggestions.isEmpty() ? View.VISIBLE : View.GONE);
        binding.containerSuggestions.removeAllViews();
        for (DebtSuggestion debt : state.suggestions) {
            ItemSuggestionBinding row = ItemSuggestionBinding.inflate(getLayoutInflater(),
                    binding.containerSuggestions, false);
            String from = Member.findName(state.members, debt.getFromUserId());
            String to = Member.findName(state.members, debt.getToUserId());
            String amount = CurrencyFormatter.format(debt.getAmount());
            boolean canEdit = state.canEdit(debt.getFromUserId(), debt.getToUserId());

            UiUtils.bindAvatar(row.textAvatar, from, debt.getFromUserId());
            row.textLine.setText(getString(R.string.settlement_line, from, to));
            row.textAmount.setText(amount);
            row.buttonSettle.setVisibility(canEdit ? View.VISIBLE : View.GONE);
            row.buttonSettle.setOnClickListener(v -> UiUtils.confirm(this, R.string.action_mark_settled,
                    getString(R.string.confirm_settle_body, from, to, amount),
                    R.string.action_confirm, () -> viewModel.markAsSettled(groupId, debt)));
            binding.containerSuggestions.addView(row.getRoot());
        }
    }

    private void renderHistory(SettlementViewModel.State state) {
        binding.textHistoryTitle.setVisibility(state.history.isEmpty() ? View.GONE : View.VISIBLE);
        binding.containerHistory.removeAllViews();
        for (Settlement settlement : state.history) {
            ItemSettlementHistoryBinding row = ItemSettlementHistoryBinding.inflate(getLayoutInflater(),
                    binding.containerHistory, false);
            String from = Member.findName(state.members, settlement.getFromUserId());
            String to = Member.findName(state.members, settlement.getToUserId());
            boolean canEdit = state.canEdit(settlement.getFromUserId(), settlement.getToUserId());

            row.textLine.setText(getString(R.string.settlement_history_line, from, to));
            row.textDate.setText(DateUtils.formatDate(settlement.getSettledAt()));
            row.textAmount.setText(CurrencyFormatter.format(settlement.getAmount()));
            row.buttonUndo.setVisibility(canEdit ? View.VISIBLE : View.GONE);
            row.buttonUndo.setOnClickListener(v -> viewModel.undo(groupId, settlement.getId()));
            binding.containerHistory.addView(row.getRoot());
        }
    }

    // ----- Chia sẻ và nhắc nợ -----

    /** Mỗi khoản nợ thành một dòng chữ, ví dụ "Dũng trả An: 1.000.000đ". */
    private List<String> debtLines(SettlementViewModel.State state) {
        List<String> lines = new ArrayList<>();
        for (DebtSuggestion debt : state.suggestions) {
            String from = Member.findName(state.members, debt.getFromUserId());
            String to = Member.findName(state.members, debt.getToUserId());
            lines.add(getString(R.string.settlement_line, from, to) + ": " + CurrencyFormatter.format(debt.getAmount()));
        }
        return lines;
    }

    private void shareResult() {
        SettlementViewModel.State state = viewModel.getState().getValue();
        if (state == null) return; // chưa tải xong

        List<String> lines = debtLines(state);
        StringBuilder text = new StringBuilder(getString(R.string.share_header, state.group.getTitle()));
        if (lines.isEmpty()) text.append("\n").append(getString(R.string.share_all_settled));
        for (int i = 0; i < lines.size(); i++) {
            text.append("\n").append(i + 1).append(". ").append(lines.get(i));
        }
        ShareUtils.shareText(this, getString(R.string.action_share_result), text.toString());
    }

    /** Android 13 trở lên phải xin quyền trước khi gửi thông báo. */
    private void requestReminder() {
        if (DebtReminderNotifier.canNotify(this)) sendReminder();
        else notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    private void sendReminder() {
        SettlementViewModel.State state = viewModel.getState().getValue();
        if (state == null) return; // chưa tải xong

        List<String> lines = debtLines(state);
        if (lines.isEmpty()) {
            showMessage(R.string.msg_no_debts);
        } else if (!DebtReminderNotifier.canNotify(this)) {
            showMessage(R.string.msg_reminder_denied);
        } else {
            DebtReminderNotifier.notifyDebts(this, groupId, state.group.getTitle(), lines);
            showMessage(R.string.msg_reminder_sent);
        }
    }

    private void showMessage(@StringRes int message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
    }

    // ----- Menu -----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_settlement, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_share) {
            shareResult();
        } else if (item.getItemId() == R.id.action_remind) {
            requestReminder();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}
