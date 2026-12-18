package com.nhom10.splitmate.settlement.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.databinding.FragmentBalanceBinding;
import com.nhom10.splitmate.databinding.ItemPersonAmountBinding;
import com.nhom10.splitmate.group.ui.GroupDetailActivity;
import com.nhom10.splitmate.group.ui.GroupDetailData;
import com.nhom10.splitmate.settlement.model.MemberBalance;

/** Tab Số dư: số tiền từng thành viên đã trả, phải chịu và còn được nhận / phải trả. */
public class BalanceFragment extends Fragment {
    private FragmentBalanceBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBalanceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        GroupDetailActivity.sharedViewModel(this).getData().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(GroupDetailData data) {
        binding.buttonSettlement.setOnClickListener(v ->
                startActivity(SettlementActivity.newIntent(requireContext(), data.group.getId())));
        binding.containerBalances.removeAllViews();
        for (MemberBalance b : data.balances) {
            ItemPersonAmountBinding row = ItemPersonAmountBinding.inflate(getLayoutInflater(),
                    binding.containerBalances, false);
            String name = b.getMember().getName();
            UiUtils.bindAvatar(row.textAvatar, name, b.getMember().getId());
            row.textName.setText(b.getMember().getId() == data.myId ? getString(R.string.label_you_suffix, name) : name);
            row.textSubtitle.setText(getString(R.string.balance_detail,
                    CurrencyFormatter.format(b.getPaid()), CurrencyFormatter.format(b.getOwed())));
            UiUtils.bindBalance(row.textAmount, b.getBalance());
            row.textStatus.setVisibility(View.VISIBLE);
            row.textStatus.setText(b.getBalance() > 0 ? R.string.status_receive
                    : b.getBalance() < 0 ? R.string.status_owe : R.string.status_settled);
            binding.containerBalances.addView(row.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
