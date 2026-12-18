package com.nhom10.splitmate.group.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.List;

public class CreateGroupViewModel extends ViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<Member> me = new MutableLiveData<>();
    private final MutableLiveData<List<String>> memberNames = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Long> createdGroupId = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveFailed = new MutableLiveData<>(false);

    public CreateGroupViewModel(SplitMateApp app, String defaultName) {
        this.app = app;
        AppExecutors.io(() -> me.postValue(app.getMemberRepository().getOrCreateCurrentUser(defaultName)));
    }

    public LiveData<Member> getMe() { return me; }
    public LiveData<List<String>> getMemberNames() { return memberNames; }
    public LiveData<Long> getCreatedGroupId() { return createdGroupId; }
    public LiveData<Boolean> getSaveFailed() { return saveFailed; }

    /** Trả về false nếu tên đã có trong danh sách. */
    public boolean addMember(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return true;
        List<String> current = new ArrayList<>(memberNames.getValue());
        for (String n : current) if (n.equalsIgnoreCase(trimmed)) return false;
        current.add(trimmed);
        memberNames.setValue(current);
        return true;
    }

    public void removeMember(String name) {
        List<String> current = new ArrayList<>(memberNames.getValue());
        current.remove(name);
        memberNames.setValue(current);
    }

    public void save(String title, String description) {
        List<String> names = new ArrayList<>(memberNames.getValue());
        String desc = description.trim().isEmpty() ? null : description.trim();
        AppExecutors.io(() -> {
            try {
                long myId = app.getMemberRepository().getCurrentUserId();
                createdGroupId.postValue(app.getGroupRepository().createGroup(title, desc, myId, names));
            } catch (RuntimeException e) {
                saveFailed.postValue(true);
            }
        });
    }
}
