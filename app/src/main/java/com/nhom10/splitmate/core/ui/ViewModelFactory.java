package com.nhom10.splitmate.core.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.function.Supplier;

/** Factory đơn giản để tạo ViewModel có tham số. */
public class ViewModelFactory<T extends ViewModel> implements ViewModelProvider.Factory {
    private final Supplier<T> creator;

    public ViewModelFactory(Supplier<T> creator) {
        this.creator = creator;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <VM extends ViewModel> VM create(@NonNull Class<VM> modelClass) {
        return (VM) creator.get();
    }
}
