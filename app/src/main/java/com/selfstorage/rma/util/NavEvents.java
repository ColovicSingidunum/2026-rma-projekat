package com.selfstorage.rma.util;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * Singleton koji signalizira zahtev za prikaz taba „Moja iznajmljivanja" kroz aplikaciju preko {@link LiveData}.
 */
public final class NavEvents {

    private static final NavEvents INSTANCE = new NavEvents();

    private final MutableLiveData<Boolean> showRentals = new MutableLiveData<>(false);

    private NavEvents() {
    }

    public static NavEvents getInstance() {
        return INSTANCE;
    }

    public LiveData<Boolean> showRentals() {
        return showRentals;
    }

    public void requestRentals() {
        showRentals.postValue(true);
    }

    public void consume() {
        showRentals.postValue(false);
    }
}
