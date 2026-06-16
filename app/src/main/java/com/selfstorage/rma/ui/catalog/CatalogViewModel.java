package com.selfstorage.rma.ui.catalog;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.data.remote.dto.UnitTypeResponse;
import com.selfstorage.rma.data.repo.CatalogRepository;
import com.selfstorage.rma.util.Resource;

import java.util.List;

/**
 * ViewModel za ekran kataloga; učitava slobodne jedinice i tipove jedinica iz {@link CatalogRepository}.
 */
public class CatalogViewModel extends AndroidViewModel {

    private final CatalogRepository repo;

    private final MediatorLiveData<Resource<List<UnitResponse>>> units = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<List<UnitTypeResponse>>> types = new MediatorLiveData<>();

    private LiveData<Resource<List<UnitResponse>>> unitsSource;
    private LiveData<Resource<List<UnitTypeResponse>>> typesSource;

    public CatalogViewModel(@NonNull Application application) {
        super(application);
        this.repo = new CatalogRepository(application);
        load();
    }

    public void load() {
        if (unitsSource != null) {
            units.removeSource(unitsSource);
        }
        unitsSource = repo.loadFreeUnits();
        units.addSource(unitsSource, units::setValue);

        if (typesSource != null) {
            types.removeSource(typesSource);
        }
        typesSource = repo.loadTypes();
        types.addSource(typesSource, types::setValue);
    }

    public LiveData<Resource<List<UnitResponse>>> getUnits() {
        return units;
    }

    public LiveData<Resource<List<UnitTypeResponse>>> getTypes() {
        return types;
    }
}
