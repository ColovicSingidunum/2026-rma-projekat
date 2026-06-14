package com.selfstorage.rma.ui.catalog;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.selfstorage.rma.data.remote.dto.ReservationResponse;
import com.selfstorage.rma.data.repo.ReservationRepository;
import com.selfstorage.rma.util.Resource;

/**
 * ViewModel za ekran detalja jedinice; kreira rezervacije preko {@link ReservationRepository}.
 */
public class UnitDetailViewModel extends AndroidViewModel {

    private final ReservationRepository repo;

    public UnitDetailViewModel(@NonNull Application application) {
        super(application);
        this.repo = new ReservationRepository(application);
    }

    public LiveData<Resource<ReservationResponse>> reserve(long unitTypeId) {
        return repo.create(unitTypeId);
    }
}
