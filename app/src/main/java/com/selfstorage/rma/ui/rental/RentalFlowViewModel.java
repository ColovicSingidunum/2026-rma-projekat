package com.selfstorage.rma.ui.rental;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.data.repo.CatalogRepository;
import com.selfstorage.rma.data.repo.RentalRepository;
import com.selfstorage.rma.util.Resource;

/**
 * ViewModel za {@link RentalFlowActivity}; učitava jedinicu i kreira ili
 * produžava zakup.
 */
public class RentalFlowViewModel extends AndroidViewModel {

    private final RentalRepository rentalRepo;
    private final CatalogRepository catalogRepo;

    public RentalFlowViewModel(@NonNull Application application) {
        super(application);
        this.rentalRepo = new RentalRepository(application);
        this.catalogRepo = new CatalogRepository(application);
    }

    public LiveData<Resource<UnitResponse>> loadUnit(long id) {
        return catalogRepo.loadUnit(id);
    }

    public LiveData<Resource<RentalResponse>> createRental(Long reservationId, Long unitId, int brojMeseci) {
        return rentalRepo.create(reservationId, unitId, brojMeseci);
    }

    public LiveData<Resource<RentalResponse>> extendRental(long rentalId, int dodatniMeseci) {
        return rentalRepo.extend(rentalId, dodatniMeseci);
    }
}
