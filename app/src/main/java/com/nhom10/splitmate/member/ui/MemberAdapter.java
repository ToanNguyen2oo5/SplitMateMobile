package com.nhom10.splitmate.member.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.databinding.ItemMemberManageBinding;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.model.MemberBalance;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Danh sách thành viên kèm số dư, nút sửa và nút xóa. */
public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.Holder> {
    private final Consumer<MemberBalance> onEdit;
    private final Consumer<MemberBalance> onDelete;
    private List<MemberBalance> balances = new ArrayList<>();
    private long myId;

    public MemberAdapter(Consumer<MemberBalance> onEdit, Consumer<MemberBalance> onDelete) {
        this.onEdit = onEdit;
        this.onDelete = onDelete;
    }

    public void submit(List<MemberBalance> balances, long myId) {
        this.balances = balances;
        this.myId = myId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemMemberManageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        MemberBalance balance = balances.get(position);
        Member member = balance.getMember();
        ItemMemberManageBinding binding = holder.binding;
        UiUtils.bindAvatar(binding.textAvatar, member.getName(), member.getId());
        binding.textName.setText(UiUtils.nameWithYou(holder.itemView.getContext(),
                member.getName(), member.getId() == myId));
        UiUtils.bindBalance(binding.textBalance, balance.getBalance());
        binding.buttonEdit.setOnClickListener(v -> onEdit.accept(balance));
        binding.buttonDelete.setOnClickListener(v -> onDelete.accept(balance));
    }

    @Override
    public int getItemCount() {
        return balances.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemMemberManageBinding binding;

        Holder(ItemMemberManageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
