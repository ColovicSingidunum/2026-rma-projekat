package com.selfstorage.rma.ui.rental;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.databinding.ActivityRentalFlowBinding;
import com.selfstorage.rma.util.Money;
import com.selfstorage.rma.util.NavEvents;
import com.selfstorage.rma.util.NetworkMonitor;
import com.selfstorage.rma.util.PriceCalculator;
import com.selfstorage.rma.util.Resource;
import com.selfstorage.rma.util.SessionEvents;

import java.math.BigDecimal;

/**
 * Ekran u dva koraka za zakup, pretvaranje rezervacije ili produženje zakupa:
 * korak konfiguracije i korak plaćanja.
 */
public class RentalFlowActivity extends AppCompatActivity {

    public static final String EXTRA_UNIT_ID = "unitId";
    public static final String EXTRA_UNIT_BROJ = "unitBroj";
    public static final String EXTRA_TYPE_NAZIV = "typeNaziv";
    public static final String EXTRA_CENA = "cena";
    public static final String EXTRA_RESERVATION_ID = "reservationId";
    public static final String EXTRA_RENTAL_ID = "rentalId";
    public static final String EXTRA_EXISTING_MONTHS = "existingMonths";

    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 36;

    private ActivityRentalFlowBinding binding;
    private RentalFlowViewModel viewModel;

    private long unitId;
    private long reservationId;
    private long rentalId;
    private int existingMonths;
    private boolean extendMode;
    private int maxMonths = MAX_MONTHS;
    private BigDecimal cena = BigDecimal.ZERO;
    private int months = 1;
    private boolean online = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRentalFlowBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(RentalFlowViewModel.class);

        unitId = getIntent().getLongExtra(EXTRA_UNIT_ID, -1);
        reservationId = getIntent().getLongExtra(EXTRA_RESERVATION_ID, -1);
        rentalId = getIntent().getLongExtra(EXTRA_RENTAL_ID, -1);
        existingMonths = getIntent().getIntExtra(EXTRA_EXISTING_MONTHS, 0);
        extendMode = rentalId > 0;
        maxMonths = extendMode ? Math.max(MIN_MONTHS, MAX_MONTHS - existingMonths) : MAX_MONTHS;
        String broj = getIntent().getStringExtra(EXTRA_UNIT_BROJ);
        String typeNaziv = getIntent().getStringExtra(EXTRA_TYPE_NAZIV);
        String cenaStr = getIntent().getStringExtra(EXTRA_CENA);
        if (cenaStr != null) {
            cena = new BigDecimal(cenaStr);
        }

        if (extendMode) {
            binding.toolbar.setTitle(R.string.dialog_extend_title);
            binding.labelMonths.setText(R.string.label_extend_months);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.panelPayment.getVisibility() == View.VISIBLE) {
                    showConfigure();
                } else {
                    finish();
                }
            }
        });
        binding.toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        binding.textUnit.setText(getString(R.string.label_unit_number, broj == null ? "" : broj));
        if (typeNaziv != null) {
            binding.textUnit.append("  ·  " + typeNaziv);
        }

        binding.btnMinus.setOnClickListener(v -> {
            if (months > MIN_MONTHS) {
                months--;
                updatePrice();
            }
        });
        binding.btnPlus.setOnClickListener(v -> {
            if (months < maxMonths) {
                months++;
                updatePrice();
            }
        });
        binding.btnToPayment.setOnClickListener(v -> showPayment());
        binding.btnBackToConfigure.setOnClickListener(v -> showConfigure());
        binding.btnConfirmPayment.setOnClickListener(v -> confirmRental());

        showConfigure();

        SessionEvents.getInstance().expired().observe(this, expired -> {
            if (Boolean.TRUE.equals(expired)) {
                finish();
            }
        });

        new NetworkMonitor(this).observe(this, connected -> {
            online = Boolean.TRUE.equals(connected);
            binding.textOffline.setVisibility(online ? View.GONE : View.VISIBLE);
            binding.btnToPayment.setEnabled(online);
            binding.btnConfirmPayment.setEnabled(online);
        });

        if (cena.signum() <= 0 && unitId > 0) {
            loadUnitPrice();
        } else {
            updatePrice();
        }
    }

    private void loadUnitPrice() {
        setLoading(true);
        viewModel.loadUnit(unitId).observe(this, res -> {
            if (res.status == Resource.Status.SUCCESS && res.data != null) {
                setLoading(false);
                cena = res.data.cenaMesec == null ? BigDecimal.ZERO : res.data.cenaMesec;
                binding.textUnit.setText(getString(R.string.label_unit_number, res.data.broj));
                if (res.data.unitTypeNaziv != null) {
                    binding.textUnit.append("  ·  " + res.data.unitTypeNaziv);
                }
                updatePrice();
            } else if (res.status == Resource.Status.ERROR) {
                setLoading(false);
                Toast.makeText(this, res.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updatePrice() {
        binding.textMonths.setText(String.valueOf(months));
        binding.btnMinus.setEnabled(months > MIN_MONTHS);
        binding.btnPlus.setEnabled(months < maxMonths);
        binding.textUnitPrice.setText(getString(R.string.label_price_month, Money.format(cena)));
        BigDecimal base = PriceCalculator.base(cena, months);
        BigDecimal total;
        BigDecimal discount;
        if (extendMode) {
            total = PriceCalculator.total(cena, existingMonths + months)
                    .subtract(PriceCalculator.total(cena, existingMonths));
            discount = base.subtract(total);
        } else {
            total = PriceCalculator.total(cena, months);
            discount = PriceCalculator.discountAmount(cena, months);
        }
        binding.textBase.setText(getString(R.string.label_base, Money.format(base)));
        if (discount.signum() > 0) {
            binding.textDiscount.setVisibility(View.VISIBLE);
            binding.textDiscount.setText(getString(R.string.label_discount, Money.format(discount)));
        } else {
            binding.textDiscount.setVisibility(View.GONE);
        }
        int totalLabel = extendMode ? R.string.label_surcharge : R.string.label_total;
        binding.textTotal.setText(getString(totalLabel, Money.format(total)));
    }

    private void showConfigure() {
        binding.textStep.setText(getString(R.string.step_indicator, 1, 2));
        binding.panelPayment.setVisibility(View.GONE);
        binding.panelConfigure.setVisibility(View.VISIBLE);
    }

    private void showPayment() {
        binding.textStep.setText(getString(R.string.step_indicator, 2, 2));
        if (extendMode) {
            BigDecimal surcharge = PriceCalculator.total(cena, existingMonths + months)
                    .subtract(PriceCalculator.total(cena, existingMonths));
            binding.textPaymentSummary.setText(
                    getString(R.string.payment_summary_extend, Money.format(surcharge), months));
        } else {
            BigDecimal total = PriceCalculator.total(cena, months);
            binding.textPaymentSummary.setText(getString(R.string.payment_summary, Money.format(total), months));
        }
        binding.panelConfigure.setVisibility(View.GONE);
        binding.panelPayment.setVisibility(View.VISIBLE);
    }

    /**
     * Režim produženja produžava zakup; u suprotnom kreira zakup iz rezervacije
     * ili direktno iz jedinice.
     */
    private void confirmRental() {
        if (!online) {
            Toast.makeText(this, R.string.error_offline_action, Toast.LENGTH_SHORT).show();
            return;
        }
        setLoading(true);
        binding.btnConfirmPayment.setEnabled(false);
        LiveData<Resource<RentalResponse>> call;
        if (extendMode) {
            call = viewModel.extendRental(rentalId, months);
        } else {
            Long resId = reservationId == -1 ? null : reservationId;
            Long uId = reservationId == -1 ? unitId : null;
            call = viewModel.createRental(resId, uId, months);
        }
        call.observe(this, res -> {
            if (res.status == Resource.Status.SUCCESS) {
                setLoading(false);
                showSuccess();
            } else if (res.status == Resource.Status.ERROR) {
                setLoading(false);
                binding.btnConfirmPayment.setEnabled(true);
                Toast.makeText(this, res.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showSuccess() {
        int title = extendMode ? R.string.extend_success : R.string.rental_success;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setPositiveButton(R.string.action_view_rentals, (dialog, which) -> openMyRentals())
                .setCancelable(false)
                .show();
    }

    private void openMyRentals() {
        NavEvents.getInstance().requestRentals();
        finish();
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
