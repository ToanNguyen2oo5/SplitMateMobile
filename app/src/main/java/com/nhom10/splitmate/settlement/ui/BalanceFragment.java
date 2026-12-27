package com.nhom10.splitmate.settlement.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.databinding.FragmentBalanceBinding;
import com.nhom10.splitmate.databinding.ItemPersonAmountBinding;
import com.nhom10.splitmate.group.ui.GroupDetailData;
import com.nhom10.splitmate.group.ui.GroupDetailViewModel;
import com.nhom10.splitmate.member.model.Member;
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
        GroupDetailViewModel viewModel = new ViewModelProvider(requireActivity()).get(GroupDetailViewModel.class);
        viewModel.getData().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(GroupDetailData data) {
        binding.buttonSettlement.setOnClickListener(v ->
                startActivity(SettlementActivity.newIntent(requireContext(), data.group.getId())));
        binding.containerBalances.removeAllViews();
        for (MemberBalance balance : data.balances) addRow(balance, data.myId);
    }

    private void addRow(MemberBalance balance, long myId) {
        ItemPersonAmountBinding row = ItemPersonAmountBinding.inflate(getLayoutInflater(),
                binding.containerBalances, false);
        Member member = balance.getMember();
        UiUtils.bindAvatar(row.textAvatar, member.getName(), member.getId());
        row.textName.setText(UiUtils.nameWithYou(requireContext(), member.getName(), member.getId() == myId));
        row.textSubtitle.setText(getString(R.string.balance_detail,
                CurrencyFormatter.format(balance.getPaid()), CurrencyFormatter.format(balance.getOwed())));
        UiUtils.bindBalance(row.textAmount, balance.getBalance());

        int status = R.string.status_settled;
        if (balance.getBalance() > 0) status = R.string.status_receive;
        if (balance.getBalance() < 0) status = R.string.status_owe;
        row.textStatus.setText(status);
        row.textStatus.setVisibility(View.VISIBLE);
        binding.containerBalances.addView(row.getRoot());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
