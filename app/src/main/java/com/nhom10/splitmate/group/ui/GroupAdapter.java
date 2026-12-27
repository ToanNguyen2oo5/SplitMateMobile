package com.nhom10.splitmate.group.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.core.ui.UiUtils;
import com.nhom10.splitmate.core.util.CurrencyFormatter;
import com.nhom10.splitmate.databinding.ItemGroupBinding;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.group.model.GroupSummary;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Danh sách thẻ nhóm ở màn hình chính. */
public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.Holder> {
    private final Consumer<GroupSummary> onClick;
    private List<GroupSummary> groups = new ArrayList<>();

    public GroupAdapter(Consumer<GroupSummary> onClick) {
        this.onClick = onClick;
    }

    public void submit(List<GroupSummary> groups) {
        this.groups = groups;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemGroupBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        GroupSummary summary = groups.get(position);
        Group group = summary.getGroup();
        ItemGroupBinding binding = holder.binding;
        UiUtils.bindAvatar(binding.textAvatar, group.getTitle(), group.getId());
        binding.textTitle.setText(group.getTitle());
        binding.textSubtitle.setText(holder.itemView.getContext().getString(R.string.group_card_subtitle,
                summary.getMemberCount(), CurrencyFormatter.format(summary.getTotalSpent())));
        UiUtils.bindBalance(binding.textBalance, summary.getMyBalance());
        holder.itemView.setOnClickListener(v -> onClick.accept(summary));
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemGroupBinding binding;

        Holder(ItemGroupBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
