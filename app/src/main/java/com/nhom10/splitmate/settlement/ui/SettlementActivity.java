package com.nhom10.splitmate.settlement.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.ui.BaseActivity;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.ui.ViewModelFactory;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.core.util.ShareUtils;
import com.nhom10.splitmate.databinding.ActivitySettlementBinding;
import com.nhom10.splitmate.databinding.ItemSettlementHistoryBinding;
import com.nhom10.splitmate.databinding.ItemSuggestionBinding;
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
        setContentView(binding.getRoot());
        applySystemInsets(binding.root);
        setupToolbar(binding.toolbar, true);

        groupId = getIntent().getLongExtra(EXTRA_GROUP_ID, 0);
        SplitMateApp app = SplitMateApp.from(this);
        viewModel = new ViewModelProvider(this,
                new ViewModelFactory<>(() -> new SettlementViewModel(app, groupId)))
                .get(SettlementViewModel.class);
        viewModel.getState().observe(this, this::render);
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }

    private void render(SettlementViewModel.State state) {
        binding.textIntro.setText(getString(R.string.settlement_intro, state.suggestions.size()));
        binding.textNoDebts.setVisibility(state.suggestions.isEmpty() ? View.VISIBLE : View.GONE);

        binding.containerSuggestions.removeAllViews();
        for (DebtSuggestion s : state.suggestions) {
            ItemSuggestionBinding row = ItemSuggestionBinding.inflate(getLayoutInflater(),
                    binding.containerSuggestions, false);
            String from = state.memberName(s.getFromUserId());
            String to = state.memberName(s.getToUserId());
            UiUtils.bindAvatar(row.textAvatar, from, s.getFromUserId());
            row.textLine.setText(getString(R.string.settlement_line, from, to));
            row.textAmount.setText(CurrencyFormatter.format(s.getAmount()));
            row.buttonSettle.setVisibility(
                    state.canEdit(s.getFromUserId(), s.getToUserId()) ? View.VISIBLE : View.GONE);
            row.buttonSettle.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.action_mark_settled)
                    .setMessage(getString(R.string.confirm_settle_body, from, to, CurrencyFormatter.format(s.getAmount())))
                    .setPositiveButton(R.string.action_confirm, (d, w) -> viewModel.markAsSettled(s))
                    .setNegativeButton(R.string.action_cancel, null)
                    .show());
            binding.containerSuggestions.addView(row.getRoot());
        }

        binding.textHistoryTitle.setVisibility(state.history.isEmpty() ? View.GONE : View.VISIBLE);
        binding.containerHistory.removeAllViews();
        for (Settlement h : state.history) {
            ItemSettlementHistoryBinding row = ItemSettlementHistoryBinding.inflate(getLayoutInflater(),
                    binding.containerHistory, false);
            row.textLine.setText(getString(R.string.settlement_history_line,
                    state.memberName(h.getFromUserId()), state.memberName(h.getToUserId())));
            row.textDate.setText(DateUtils.formatDate(h.getSettledAt()));
            row.textAmount.setText(CurrencyFormatter.format(h.getAmount()));
            row.buttonUndo.setVisibility(
                    state.canEdit(h.getFromUserId(), h.getToUserId()) ? View.VISIBLE : View.GONE);
            row.buttonUndo.setOnClickListener(v -> viewModel.undo(h.getId()));
            binding.containerHistory.addView(row.getRoot());
        }
    }

    private List<String> suggestionLines(SettlementViewModel.State state) {
        List<String> lines = new ArrayList<>();
        for (DebtSuggestion s : state.suggestions) {
            lines.add(getString(R.string.settlement_line, state.memberName(s.getFromUserId()),
                    state.memberName(s.getToUserId())) + ": " + CurrencyFormatter.format(s.getAmount()));
        }
        return lines;
    }

    private void shareResult() {
        SettlementViewModel.State state = viewModel.getState().getValue();
        if (state == null) return;
        StringBuilder text = new StringBuilder(getString(R.string.share_header, state.group.getTitle()));
        List<String> lines = suggestionLines(state);
        if (lines.isEmpty()) text.append('\n').append(getString(R.string.share_all_settled));
        for (int i = 0; i < lines.size(); i++) text.append('\n').append(i + 1).append(". ").append(lines.get(i));
        ShareUtils.shareText(this, getString(R.string.action_share_result), text.toString());
    }

    private void requestReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !DebtReminderNotifier.canNotify(this)) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            sendReminder();
        }
    }

    private void sendReminder() {
        SettlementViewModel.State state = viewModel.getState().getValue();
        if (state == null) return;
        List<String> lines = suggestionLines(state);
        int message;
        if (lines.isEmpty()) message = R.string.msg_no_debts;
        else if (DebtReminderNotifier.notifyDebts(this, groupId, state.group.getTitle(), lines)) message = R.string.msg_reminder_sent;
        else message = R.string.msg_reminder_denied;
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_settlement, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_share) {
            shareResult();
            return true;
        }
        if (item.getItemId() == R.id.action_remind) {
            requestReminder();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
