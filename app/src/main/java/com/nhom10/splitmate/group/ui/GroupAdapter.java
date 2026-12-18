package com.nhom10.splitmate.group.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.databinding.ItemGroupBinding;
import com.nhom10.splitmate.group.model.GroupSummary;

import java.util.ArrayList;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.Holder> {

    public interface OnGroupClick {
        void onClick(GroupSummary summary);
    }

    private final List<GroupSummary> items = new ArrayList<>();
    private final OnGroupClick listener;

    public GroupAdapter(OnGroupClick listener) {
        this.listener = listener;
    }

    public void submit(List<GroupSummary> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemGroupBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        GroupSummary s = items.get(position);
        ItemGroupBinding b = holder.binding;
        UiUtils.bindAvatar(b.textAvatar, s.getGroup().getTitle(), s.getGroup().getId());
        b.textTitle.setText(s.getGroup().getTitle());
        b.textSubtitle.setText(b.getRoot().getContext().getString(R.string.group_card_subtitle,
                s.getMemberCount(), CurrencyFormatter.format(s.getTotalSpent())));
        UiUtils.bindBalance(b.textBalance, s.getMyBalance());
        b.getRoot().setOnClickListener(v -> listener.onClick(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemGroupBinding binding;

        Holder(ItemGroupBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
