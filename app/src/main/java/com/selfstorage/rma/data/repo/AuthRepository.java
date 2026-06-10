package com.selfstorage.rma.data.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.selfstorage.rma.data.remote.ApiService;
import com.selfstorage.rma.data.remote.RetrofitClient;
import com.selfstorage.rma.data.remote.dto.AuthResponse;
import com.selfstorage.rma.data.remote.dto.LoginRequest;
import com.selfstorage.rma.data.remote.dto.RegisterRequest;
import com.selfstorage.rma.util.ErrorUtil;
import com.selfstorage.rma.util.Resource;
import com.selfstorage.rma.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Obrađuje pozive za autentifikaciju, izlažući rezultate kao {@link Resource} stanje.
 */
public class AuthRepository {

    private final ApiService api;
    private final SessionManager session;

    public AuthRepository(Context context) {
        this.api = RetrofitClient.getApi(context);
        this.session = SessionManager.getInstance(context);
    }

    public LiveData<Resource<AuthResponse>> login(String email, String password) {
        MutableLiveData<Resource<AuthResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.login(new LoginRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                handleAuth(result, response, "Neispravan email ili lozinka");
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<AuthResponse>> register(String email, String password, String ime,
                                                     String prezime, String telefon) {
        MutableLiveData<Resource<AuthResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.register(new RegisterRequest(email, password, ime, prezime, telefon))
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        handleAuth(result, response, "Registracija nije uspela");
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        result.setValue(Resource.error("Nema veze sa serverom"));
                    }
                });
        return result;
    }

    private void handleAuth(MutableLiveData<Resource<AuthResponse>> result,
                            Response<AuthResponse> response, String fallback) {
        if (response.isSuccessful() && response.body() != null) {
            AuthResponse body = response.body();
            session.save(body.token, body.email, body.role);
            result.setValue(Resource.success(body));
        } else {
            result.setValue(Resource.error(ErrorUtil.messageFrom(response, fallback)));
        }
    }
}
