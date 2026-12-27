package com.nhom10.splitmate.group.ui;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nhom10.splitmate.R;
import com.nhom10.splitmate.SplitMateApp;
import com.nhom10.splitmate.core.AppExecutors;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.List;

public class CreateGroupViewModel extends AndroidViewModel {
    private final SplitMateApp app;
    private final MutableLiveData<Member> me = new MutableLiveData<>();
    private final MutableLiveData<List<String>> memberNames = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Long> createdGroupId = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveFailed = new MutableLiveData<>(false);

    public CreateGroupViewModel(Application application) {
        super(application);
        app = (SplitMateApp) application;
        String defaultName = app.getString(R.string.default_me_name);
        AppExecutors.io(() -> me.postValue(app.getMemberRepository().getOrCreateCurrentUser(defaultName)));
    }

    public LiveData<Member> getMe() { return me; }
    public LiveData<List<String>> getMemberNames() { return memberNames; }
    public LiveData<Long> getCreatedGroupId() { return createdGroupId; }
    public LiveData<Boolean> getSaveFailed() { return saveFailed; }

    /** Trả về false nếu tên đã có trong danh sách. */
    public boolean addMember(String name) {
        List<String> names = memberNames.getValue();
        for (String existing : names) if (existing.equalsIgnoreCase(name)) return false;
        names.add(name);
        memberNames.setValue(names);
        return true;
    }

    public void removeMember(String name) {
        List<String> names = memberNames.getValue();
        names.remove(name);
        memberNames.setValue(names);
    }

    public void save(String title, String description) {
        List<String> names = new ArrayList<>(memberNames.getValue());
        AppExecutors.io(() -> {
            try {
                long myId = app.getMemberRepository().getCurrentUserId();
                createdGroupId.postValue(app.getGroupRepository().createGroup(title, description, myId, names));
            } catch (RuntimeException e) {
                saveFailed.postValue(true);
            }
        });
    }
}
