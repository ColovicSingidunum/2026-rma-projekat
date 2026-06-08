package com.selfstorage.rma.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

/**
 * {@link LiveData} koji emituje true kada je dostupna mreža sa pristupom
 * internetu, a false u suprotnom.
 */
public class NetworkMonitor extends LiveData<Boolean> {

    private final ConnectivityManager manager;
    private final ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(@NonNull Network network) {
            postValue(true);
        }

        @Override
        public void onLost(@NonNull Network network) {
            postValue(isOnline());
        }

        @Override
        public void onUnavailable() {
            postValue(false);
        }
    };

    public NetworkMonitor(Context context) {
        manager = (ConnectivityManager) context.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    @Override
    protected void onActive() {
        setValue(isOnline());
        if (manager != null) {
            manager.registerDefaultNetworkCallback(callback);
        }
    }

    @Override
    protected void onInactive() {
        if (manager != null) {
            try {
                manager.unregisterNetworkCallback(callback);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private boolean isOnline() {
        if (manager == null) {
            return false;
        }
        Network active = manager.getActiveNetwork();
        if (active == null) {
            return false;
        }
        NetworkCapabilities caps = manager.getNetworkCapabilities(active);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
