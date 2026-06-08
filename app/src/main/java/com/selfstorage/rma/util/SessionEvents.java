package com.selfstorage.rma.util;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * Singleton koji signalizira istek sesije kroz celu aplikaciju preko {@link LiveData}.
 */
public final class SessionEvents {

    private static final SessionEvents INSTANCE = new SessionEvents();

    private final MutableLiveData<Boolean> expired = new MutableLiveData<>(false);

    private SessionEvents() {
    }

    public static SessionEvents getInstance() {
        return INSTANCE;
    }

    public LiveData<Boolean> expired() {
        return expired;
    }

    public void notifyExpired() {
        expired.postValue(true);
    }

    public void consume() {
        expired.postValue(false);
    }
}
