package com.selfstorage.rma.ui.myrentals;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.data.remote.dto.ReservationResponse;
import com.selfstorage.rma.data.repo.RentalRepository;
import com.selfstorage.rma.data.repo.ReservationRepository;
import com.selfstorage.rma.util.Resource;

import java.util.List;

/**
 * ViewModel za {@link MyRentalsFragment}; čuva korisnikove zakupe i
 * rezervacije i akcije nad njima.
 */
public class MyRentalsViewModel extends AndroidViewModel {

    private final RentalRepository rentalRepo;
    private final ReservationRepository reservationRepo;

    private final MediatorLiveData<Resource<List<RentalResponse>>> rentals = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<List<ReservationResponse>>> reservations = new MediatorLiveData<>();

    private LiveData<Resource<List<RentalResponse>>> rentalsSource;
    private LiveData<Resource<List<ReservationResponse>>> reservationsSource;

    public MyRentalsViewModel(@NonNull Application application) {
        super(application);
        this.rentalRepo = new RentalRepository(application);
        this.reservationRepo = new ReservationRepository(application);
    }

    public void load() {
        if (rentalsSource != null) {
            rentals.removeSource(rentalsSource);
        }
        rentalsSource = rentalRepo.loadMine();
        rentals.addSource(rentalsSource, rentals::setValue);

        if (reservationsSource != null) {
            reservations.removeSource(reservationsSource);
        }
        reservationsSource = reservationRepo.loadMine();
        reservations.addSource(reservationsSource, reservations::setValue);
    }

    public LiveData<Resource<List<RentalResponse>>> getRentals() {
        return rentals;
    }

    public LiveData<Resource<List<ReservationResponse>>> getReservations() {
        return reservations;
    }

    public LiveData<Resource<RentalResponse>> extend(long id, int dodatniMeseci) {
        return rentalRepo.extend(id, dodatniMeseci);
    }

    public LiveData<Resource<RentalResponse>> terminate(long id) {
        return rentalRepo.terminate(id);
    }

    public LiveData<Resource<Boolean>> cancelReservation(long id) {
        return reservationRepo.cancel(id);
    }
}
