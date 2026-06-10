package com.selfstorage.rma.data.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.selfstorage.rma.data.local.AppDatabase;
import com.selfstorage.rma.data.mapper.UnitMapper;
import com.selfstorage.rma.data.mapper.UnitTypeMapper;
import com.selfstorage.rma.data.remote.ApiService;
import com.selfstorage.rma.data.remote.RetrofitClient;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.data.remote.dto.UnitTypeResponse;
import com.selfstorage.rma.util.AppExecutors;
import com.selfstorage.rma.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Učitava katalog tipova jedinica i skladišnih jedinica, vraćajući se na lokalni
 * Room keš kada nema mreže.
 */
public class CatalogRepository {

    private final ApiService api;
    private final AppDatabase db;

    public CatalogRepository(Context context) {
        this.api = RetrofitClient.getApi(context);
        this.db = AppDatabase.get(context);
    }

    /**
     * Učitava tipove jedinica sa API-ja i osvežava keš, ili se vraća na
     * keširane tipove kada mreža nije dostupna.
     */
    public LiveData<Resource<List<UnitTypeResponse>>> loadTypes() {
        MutableLiveData<Resource<List<UnitTypeResponse>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.getUnitTypes().enqueue(new Callback<List<UnitTypeResponse>>() {
            @Override
            public void onResponse(Call<List<UnitTypeResponse>> call, Response<List<UnitTypeResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    final List<UnitTypeResponse> data = response.body();
                    AppExecutors.disk(() -> {
                        db.unitTypeDao().clear();
                        db.unitTypeDao().insertAll(UnitTypeMapper.toEntities(data));
                    });
                    result.setValue(Resource.success(data));
                } else {
                    emitTypesCache(result);
                }
            }

            @Override
            public void onFailure(Call<List<UnitTypeResponse>> call, Throwable t) {
                emitTypesCache(result);
            }
        });
        return result;
    }

    public LiveData<Resource<UnitResponse>> loadUnit(long id) {
        MutableLiveData<Resource<UnitResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.getUnit(id).enqueue(new Callback<UnitResponse>() {
            @Override
            public void onResponse(Call<UnitResponse> call, Response<UnitResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Greška pri učitavanju"));
                }
            }

            @Override
            public void onFailure(Call<UnitResponse> call, Throwable t) {
                result.setValue(Resource.error("Nema veze sa serverom"));
            }
        });
        return result;
    }

    public LiveData<Resource<List<UnitResponse>>> loadFreeUnits() {
        MutableLiveData<Resource<List<UnitResponse>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        api.getUnits(null, "FREE").enqueue(new Callback<List<UnitResponse>>() {
            @Override
            public void onResponse(Call<List<UnitResponse>> call, Response<List<UnitResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    final List<UnitResponse> data = response.body();
                    AppExecutors.disk(() -> {
                        db.unitDao().clear();
                        db.unitDao().insertAll(UnitMapper.toEntities(data));
                    });
                    result.setValue(Resource.success(data));
                } else {
                    emitUnitsCache(result);
                }
            }

            @Override
            public void onFailure(Call<List<UnitResponse>> call, Throwable t) {
                emitUnitsCache(result);
            }
        });
        return result;
    }

    private void emitTypesCache(MutableLiveData<Resource<List<UnitTypeResponse>>> result) {
        AppExecutors.disk(() -> {
            final List<UnitTypeResponse> cached = UnitTypeMapper.toResponses(db.unitTypeDao().getAll());
            AppExecutors.main(() -> {
                if (!cached.isEmpty()) {
                    result.setValue(Resource.success(cached, true));
                } else {
                    result.setValue(Resource.error("Nema veze sa serverom"));
                }
            });
        });
    }

    private void emitUnitsCache(MutableLiveData<Resource<List<UnitResponse>>> result) {
        AppExecutors.disk(() -> {
            final List<UnitResponse> cached = UnitMapper.toResponses(db.unitDao().getAll());
            AppExecutors.main(() -> {
                if (!cached.isEmpty()) {
                    result.setValue(Resource.success(cached, true));
                } else {
                    result.setValue(Resource.error("Nema veze sa serverom"));
                }
            });
        });
    }
}
