package com.selfstorage.rma.data.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.selfstorage.rma.data.remote.ApiService;
import com.selfstorage.rma.data.remote.RetrofitClient;
import com.selfstorage.rma.data.remote.dto.ReservationRequest;
import com.selfstorage.rma.data.remote.dto.ReservationResponse;
import com.selfstorage.rma.util.ErrorUtil;
import com.selfstorage.rma.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Obrađuje API pozive za rezervacije, izlažući rezultate kao {@link Resource} stanje.
 */
public class ReservationRepository {

    private final ApiService api;

    public ReservationRepository(Context context) {
        this.api = RetrofitClient.getApi(context);
    }

    public LiveData<Resource<ReservationResponse>> create(long unitTypeId) {
        MutableLiveData<Resource<ReservationResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.createReservation(new ReservationRequest(unitTypeId)).enqueue(new Callback<ReservationResponse>() {
            @Override
            public void onResponse(Call<ReservationResponse> call, Response<ReservationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Rezervacija nije uspela")));
                }
            }

            @Override
            public void onFailure(Call<ReservationResponse> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<List<ReservationResponse>>> loadMine() {
        MutableLiveData<Resource<List<ReservationResponse>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.getMyReservations().enqueue(new Callback<List<ReservationResponse>>() {
            @Override
            public void onResponse(Call<List<ReservationResponse>> call, Response<List<ReservationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Greška pri učitavanju")));
                }
            }

            @Override
            public void onFailure(Call<List<ReservationResponse>> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<Boolean>> cancel(long id) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.cancelReservation(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    result.setValue(Resource.success(Boolean.TRUE));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Otkazivanje nije uspelo")));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }
}
