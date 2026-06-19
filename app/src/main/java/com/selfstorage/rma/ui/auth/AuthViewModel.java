package com.selfstorage.rma.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.selfstorage.rma.data.remote.dto.AuthResponse;
import com.selfstorage.rma.data.repo.AuthRepository;
import com.selfstorage.rma.util.Resource;

/**
 * Zajednički ViewModel za ekrane prijave i naloga; prosleđuje pozive ka {@link AuthRepository}.
 */
public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository repo;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.repo = new AuthRepository(application);
    }

    public LiveData<Resource<AuthResponse>> login(String email, String password) {
        return repo.login(email, password);
    }

    public LiveData<Resource<AuthResponse>> register(String email, String password, String ime,
                                                     String prezime, String telefon) {
        return repo.register(email, password, ime, prezime, telefon);
    }

    public LiveData<Resource<Void>> changePassword(String oldPassword, String newPassword) {
        return repo.changePassword(oldPassword, newPassword);
    }

    public LiveData<Resource<com.selfstorage.rma.data.remote.dto.ProfileResponse>> getProfile() {
        return repo.getProfile();
    }

    public LiveData<Resource<com.selfstorage.rma.data.remote.dto.ProfileResponse>> updateProfile(
            String ime, String prezime, String telefon) {
        return repo.updateProfile(ime, prezime, telefon);
    }
}
