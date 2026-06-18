package com.selfstorage.rma.ui.myrentals;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.data.remote.dto.ReservationResponse;
import com.selfstorage.rma.databinding.FragmentMyRentalsBinding;
import com.selfstorage.rma.ui.Refreshable;
import com.selfstorage.rma.ui.auth.AuthActivity;
import com.selfstorage.rma.ui.rental.RentalFlowActivity;
import com.selfstorage.rma.util.NetworkMonitor;
import com.selfstorage.rma.util.Resource;
import com.selfstorage.rma.util.SessionManager;

import java.util.List;

/**
 * Prikazuje korisnikove aktivne zakupe i rezervacije sa akcijama za svaku stavku.
 */
public class MyRentalsFragment extends Fragment implements Refreshable {

    private FragmentMyRentalsBinding binding;
    private MyRentalsViewModel viewModel;
    private RentalAdapter rentalAdapter;
    private ReservationAdapter reservationAdapter;
    private boolean online = true;

    private final ActivityResultLauncher<Intent> authLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    refresh();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMyRentalsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(MyRentalsViewModel.class);

        binding.swipeRefresh.setOnRefreshListener(this::refresh);
        binding.btnLoginPrompt.setOnClickListener(v ->
                authLauncher.launch(new Intent(requireContext(), AuthActivity.class)));

        rentalAdapter = new RentalAdapter(new RentalAdapter.OnRentalAction() {
            @Override
            public void onExtend(RentalResponse rental) {
                if (requireOnline()) {
                    openExtend(rental);
                }
            }

            @Override
            public void onTerminate(RentalResponse rental) {
                if (requireOnline()) {
                    showTerminateDialog(rental);
                }
            }
        });
        binding.recyclerRentals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerRentals.setAdapter(rentalAdapter);

        reservationAdapter = new ReservationAdapter(new ReservationAdapter.OnReservationAction() {
            @Override
            public void onCancel(ReservationResponse reservation) {
                if (requireOnline()) {
                    doCancel(reservation);
                }
            }

            @Override
            public void onConvert(ReservationResponse reservation) {
                if (requireOnline()) {
                    doConvert(reservation);
                }
            }
        });
        binding.recyclerReservations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReservations.setAdapter(reservationAdapter);

        viewModel.getRentals().observe(getViewLifecycleOwner(), this::renderRentals);
        viewModel.getReservations().observe(getViewLifecycleOwner(), this::renderReservations);

        new NetworkMonitor(requireContext()).observe(getViewLifecycleOwner(),
                connected -> online = Boolean.TRUE.equals(connected));

        refresh();
    }

    @Override
    public void refresh() {
        if (binding == null) {
            return;
        }
        boolean loggedIn = SessionManager.getInstance(requireContext()).isLoggedIn();
        if (loggedIn) {
            binding.loginPrompt.setVisibility(View.GONE);
            binding.swipeRefresh.setVisibility(View.VISIBLE);
            viewModel.load();
        } else {
            binding.loginPrompt.setVisibility(View.VISIBLE);
            binding.swipeRefresh.setVisibility(View.GONE);
            binding.progress.setVisibility(View.GONE);
        }
    }

    private boolean requireOnline() {
        if (!online) {
            Toast.makeText(requireContext(), R.string.error_offline_action, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void renderRentals(Resource<List<RentalResponse>> res) {
        boolean loading = res.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (!loading) {
            binding.swipeRefresh.setRefreshing(false);
        }
        if (res.isSuccess() && res.data != null) {
            rentalAdapter.submit(res.data);
            binding.emptyRentals.setVisibility(res.data.isEmpty() ? View.VISIBLE : View.GONE);
        } else if (res.status == Resource.Status.ERROR) {
            binding.emptyRentals.setVisibility(View.GONE);
            Toast.makeText(requireContext(), R.string.error_loading_rentals, Toast.LENGTH_LONG).show();
        }
    }

    private void renderReservations(Resource<List<ReservationResponse>> res) {
        boolean loading = res.status == Resource.Status.LOADING;
        if (loading) {
            binding.progress.setVisibility(View.VISIBLE);
        } else {
            binding.progress.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
        }
        if (res.isSuccess() && res.data != null) {
            reservationAdapter.submit(res.data);
            binding.emptyReservations.setVisibility(res.data.isEmpty() ? View.VISIBLE : View.GONE);
        } else if (res.status == Resource.Status.ERROR) {
            binding.emptyReservations.setVisibility(View.GONE);
            Toast.makeText(requireContext(), R.string.error_loading_reservations, Toast.LENGTH_LONG).show();
        }
    }

    private void openExtend(RentalResponse rental) {
        Intent intent = new Intent(requireContext(), RentalFlowActivity.class);
        intent.putExtra(RentalFlowActivity.EXTRA_RENTAL_ID, rental.id);
        intent.putExtra(RentalFlowActivity.EXTRA_UNIT_ID, rental.unitId == null ? -1L : rental.unitId);
        intent.putExtra(RentalFlowActivity.EXTRA_UNIT_BROJ, rental.unitBroj);
        intent.putExtra(RentalFlowActivity.EXTRA_EXISTING_MONTHS, rental.brojMeseci);
        startActivity(intent);
    }

    private void showTerminateDialog(RentalResponse rental) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_terminate_title)
                .setMessage(R.string.dialog_terminate_message)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> doTerminate(rental.id))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void doTerminate(long id) {
        binding.progress.setVisibility(View.VISIBLE);
        viewModel.terminate(id).observe(getViewLifecycleOwner(), this::handleAction);
    }

    private void doCancel(ReservationResponse reservation) {
        binding.progress.setVisibility(View.VISIBLE);
        viewModel.cancelReservation(reservation.id).observe(getViewLifecycleOwner(), this::handleAction);
    }

    private void doConvert(ReservationResponse reservation) {
        Intent intent = new Intent(requireContext(), RentalFlowActivity.class);
        intent.putExtra(RentalFlowActivity.EXTRA_UNIT_ID, reservation.unitId == null ? -1L : reservation.unitId);
        intent.putExtra(RentalFlowActivity.EXTRA_UNIT_BROJ, reservation.unitBroj);
        intent.putExtra(RentalFlowActivity.EXTRA_RESERVATION_ID, reservation.id);
        startActivity(intent);
    }

    private void handleAction(Resource<?> res) {
        if (res.status == Resource.Status.SUCCESS) {
            viewModel.load();
        } else if (res.status == Resource.Status.ERROR) {
            binding.progress.setVisibility(View.GONE);
            Toast.makeText(requireContext(), res.message, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
