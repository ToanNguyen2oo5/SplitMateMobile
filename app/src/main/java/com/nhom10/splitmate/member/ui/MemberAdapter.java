package com.nhom10.splitmate.member.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.databinding.ItemMemberManageBinding;
import com.nhom10.splitmate.settlement.model.MemberBalance;

import java.util.ArrayList;
import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.Holder> {

    public interface Listener {
        void onEdit(MemberBalance member);
        void onDelete(MemberBalance member);
    }

    private final List<MemberBalance> items = new ArrayList<>();
    private final Listener listener;
    private long myId = -1;

    public MemberAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<MemberBalance> data, long myId) {
        this.myId = myId;
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemMemberManageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        MemberBalance b = items.get(position);
        ItemMemberManageBinding v = holder.binding;
        String name = b.getMember().getName();
        UiUtils.bindAvatar(v.textAvatar, name, b.getMember().getId());
        v.textName.setText(b.getMember().getId() == myId
                ? v.getRoot().getContext().getString(R.string.label_you_suffix, name) : name);
        UiUtils.bindBalance(v.textBalance, b.getBalance());
        v.buttonEdit.setOnClickListener(x -> listener.onEdit(b));
        v.buttonDelete.setOnClickListener(x -> listener.onDelete(b));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemMemberManageBinding binding;

        Holder(ItemMemberManageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
