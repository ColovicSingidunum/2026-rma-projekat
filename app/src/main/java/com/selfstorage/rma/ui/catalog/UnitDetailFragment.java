package com.selfstorage.rma.ui.catalog;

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
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.databinding.FragmentUnitDetailBinding;
import com.selfstorage.rma.ui.UiStatus;
import com.selfstorage.rma.ui.auth.AuthActivity;
import com.selfstorage.rma.ui.rental.RentalFlowActivity;
import com.selfstorage.rma.util.Money;
import com.selfstorage.rma.util.NetworkMonitor;
import com.selfstorage.rma.util.Resource;
import com.selfstorage.rma.util.SessionManager;

import java.math.BigDecimal;

/**
 * Fragment koji prikazuje detalje jedinice i omogućava korisniku da je iznajmi ili rezerviše.
 */
public class UnitDetailFragment extends Fragment {

    private static final String ARG_ID = "id";
    private static final String ARG_BROJ = "broj";
    private static final String ARG_SPRAT = "sprat";
    private static final String ARG_STATUS = "status";
    private static final String ARG_TYPE_ID = "typeId";
    private static final String ARG_TYPE_NAZIV = "typeNaziv";
    private static final String ARG_CENA = "cena";
    private static final String ARG_KLIMA = "klima";
    private static final String ARG_POVRSINA = "povrsina";

    private FragmentUnitDetailBinding binding;
    private UnitDetailViewModel viewModel;

    private long id;
    private String broj;
    private String typeNaziv;
    private long typeId;
    private BigDecimal cena = BigDecimal.ZERO;
    private boolean available;
    private boolean online = true;
    private boolean loading;
    private String pendingAction;

    private final ActivityResultLauncher<Intent> authLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && pendingAction != null
                        && SessionManager.getInstance(requireContext()).isLoggedIn()) {
                    String action = pendingAction;
                    pendingAction = null;
                    performAction(action);
                } else {
                    pendingAction = null;
                }
            });

    public static UnitDetailFragment newInstance(UnitResponse unit) {
        Bundle args = new Bundle();
        args.putLong(ARG_ID, unit.id);
        args.putString(ARG_BROJ, unit.broj);
        args.putInt(ARG_SPRAT, unit.sprat);
        args.putString(ARG_STATUS, unit.status);
        args.putLong(ARG_TYPE_ID, unit.unitTypeId == null ? -1 : unit.unitTypeId);
        args.putString(ARG_TYPE_NAZIV, unit.unitTypeNaziv);
        args.putString(ARG_CENA, unit.cenaMesec == null ? "0" : unit.cenaMesec.toPlainString());
        args.putBoolean(ARG_KLIMA, unit.klimatizovano);
        args.putDouble(ARG_POVRSINA, unit.povrsinaM2);
        UnitDetailFragment fragment = new UnitDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentUnitDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(UnitDetailViewModel.class);
        Bundle args = requireArguments();

        id = args.getLong(ARG_ID);
        broj = args.getString(ARG_BROJ);
        int sprat = args.getInt(ARG_SPRAT);
        String status = args.getString(ARG_STATUS);
        typeId = args.getLong(ARG_TYPE_ID);
        typeNaziv = args.getString(ARG_TYPE_NAZIV);
        cena = new BigDecimal(args.getString(ARG_CENA, "0"));
        available = status != null && status.equalsIgnoreCase("FREE");

        binding.textBroj.setText(getString(R.string.label_unit_number, broj));
        binding.textType.setText(getString(R.string.label_type, typeNaziv));
        binding.textFloor.setText(getString(R.string.label_floor, sprat));
        binding.textArea.setText(getString(R.string.label_area, args.getDouble(ARG_POVRSINA)));
        binding.textAc.setText(args.getBoolean(ARG_KLIMA)
                ? R.string.label_ac_yes : R.string.label_ac_no);
        UiStatus.apply(binding.textStatus, status);
        binding.textPrice.setText(getString(R.string.label_price_month, Money.format(cena)));

        binding.textUnavailable.setVisibility(available ? View.GONE : View.VISIBLE);
        updateButtons();

        binding.btnRentNow.setOnClickListener(v -> startAction("rent"));
        binding.btnReserve.setOnClickListener(v -> startAction("reserve"));

        new NetworkMonitor(requireContext()).observe(getViewLifecycleOwner(), connected -> {
            online = Boolean.TRUE.equals(connected);
            binding.textOffline.setVisibility(online ? View.GONE : View.VISIBLE);
            updateButtons();
        });
    }

    private void updateButtons() {
        boolean enabled = available && !loading && online;
        binding.btnRentNow.setEnabled(enabled);
        binding.btnReserve.setEnabled(enabled);
    }

    private void startAction(String action) {
        if (!available) {
            return;
        }
        if (!online) {
            Toast.makeText(requireContext(), R.string.error_offline_action, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!SessionManager.getInstance(requireContext()).isLoggedIn()) {
            pendingAction = action;
            Toast.makeText(requireContext(), R.string.error_auth_required, Toast.LENGTH_SHORT).show();
            authLauncher.launch(new Intent(requireContext(), AuthActivity.class));
            return;
        }
        performAction(action);
    }

    private void performAction(String action) {
        if (action.equals("rent")) {
            Intent intent = new Intent(requireContext(), RentalFlowActivity.class);
            intent.putExtra(RentalFlowActivity.EXTRA_UNIT_ID, id);
            intent.putExtra(RentalFlowActivity.EXTRA_UNIT_BROJ, broj);
            intent.putExtra(RentalFlowActivity.EXTRA_TYPE_NAZIV, typeNaziv);
            intent.putExtra(RentalFlowActivity.EXTRA_CENA, cena.toPlainString());
            intent.putExtra(RentalFlowActivity.EXTRA_RESERVATION_ID, -1L);
            startActivity(intent);
            requireActivity().finish();
        } else {
            doReserve(typeId);
        }
    }

    private void doReserve(long typeId) {
        setLoading(true);
        viewModel.reserve(typeId).observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                setLoading(true);
            } else if (res.status == Resource.Status.SUCCESS) {
                setLoading(false);
                Toast.makeText(requireContext(), R.string.reserve_success, Toast.LENGTH_LONG).show();
                requireActivity().finish();
            } else {
                setLoading(false);
                Toast.makeText(requireContext(), res.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        this.loading = loading;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        updateButtons();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
