package com.selfstorage.rma.data.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.selfstorage.rma.data.remote.ApiService;
import com.selfstorage.rma.data.remote.RetrofitClient;
import com.selfstorage.rma.data.remote.dto.ExtendRequest;
import com.selfstorage.rma.data.remote.dto.RentalRequest;
import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.util.ErrorUtil;
import com.selfstorage.rma.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Obrađuje API pozive za zakupe, izlažući rezultate kao {@link Resource} stanje.
 */
public class RentalRepository {

    private final ApiService api;

    public RentalRepository(Context context) {
        this.api = RetrofitClient.getApi(context);
    }

    public LiveData<Resource<RentalResponse>> create(Long reservationId, Long unitId, int brojMeseci) {
        MutableLiveData<Resource<RentalResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.createRental(new RentalRequest(reservationId, unitId, brojMeseci)).enqueue(new Callback<RentalResponse>() {
            @Override
            public void onResponse(Call<RentalResponse> call, Response<RentalResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Zakup nije uspeo")));
                }
            }

            @Override
            public void onFailure(Call<RentalResponse> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<List<RentalResponse>>> loadMine() {
        MutableLiveData<Resource<List<RentalResponse>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.getMyRentals().enqueue(new Callback<List<RentalResponse>>() {
            @Override
            public void onResponse(Call<List<RentalResponse>> call, Response<List<RentalResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Greška pri učitavanju")));
                }
            }

            @Override
            public void onFailure(Call<List<RentalResponse>> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<RentalResponse>> extend(long id, int dodatniMeseci) {
        MutableLiveData<Resource<RentalResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.extendRental(id, new ExtendRequest(dodatniMeseci)).enqueue(new Callback<RentalResponse>() {
            @Override
            public void onResponse(Call<RentalResponse> call, Response<RentalResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Produženje nije uspelo")));
                }
            }

            @Override
            public void onFailure(Call<RentalResponse> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<RentalResponse>> terminate(long id) {
        MutableLiveData<Resource<RentalResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.terminateRental(id).enqueue(new Callback<RentalResponse>() {
            @Override
            public void onResponse(Call<RentalResponse> call, Response<RentalResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(ErrorUtil.messageFrom(response, "Raskid nije uspeo")));
                }
            }

            @Override
            public void onFailure(Call<RentalResponse> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }
}
