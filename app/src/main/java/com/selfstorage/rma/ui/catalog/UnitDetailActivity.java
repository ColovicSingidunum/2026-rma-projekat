package com.selfstorage.rma.ui.catalog;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.databinding.ActivityUnitDetailBinding;

import java.math.BigDecimal;

/**
 * Aktivnost koja sadrži {@link UnitDetailFragment} da prikaže detalje jedne jedinice.
 */
public class UnitDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_BROJ = "broj";
    public static final String EXTRA_SPRAT = "sprat";
    public static final String EXTRA_STATUS = "status";
    public static final String EXTRA_TYPE_ID = "typeId";
    public static final String EXTRA_TYPE_NAZIV = "typeNaziv";
    public static final String EXTRA_CENA = "cena";
    public static final String EXTRA_KLIMA = "klima";
    public static final String EXTRA_POVRSINA = "povrsina";

    public static Intent newIntent(Context context, UnitResponse unit) {
        Intent intent = new Intent(context, UnitDetailActivity.class);
        intent.putExtra(EXTRA_ID, unit.id == null ? -1L : unit.id);
        intent.putExtra(EXTRA_BROJ, unit.broj);
        intent.putExtra(EXTRA_SPRAT, unit.sprat);
        intent.putExtra(EXTRA_STATUS, unit.status);
        intent.putExtra(EXTRA_TYPE_ID, unit.unitTypeId == null ? -1L : unit.unitTypeId);
        intent.putExtra(EXTRA_TYPE_NAZIV, unit.unitTypeNaziv);
        intent.putExtra(EXTRA_CENA, unit.cenaMesec == null ? "0" : unit.cenaMesec.toPlainString());
        intent.putExtra(EXTRA_KLIMA, unit.klimatizovano);
        intent.putExtra(EXTRA_POVRSINA, unit.povrsinaM2);
        return intent;
    }

    private ActivityUnitDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUnitDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent in = getIntent();
        String broj = in.getStringExtra(EXTRA_BROJ);
        binding.toolbar.setTitle(getString(R.string.label_unit_number, broj == null ? "" : broj));
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (savedInstanceState == null) {
            UnitResponse unit = new UnitResponse();
            unit.id = in.getLongExtra(EXTRA_ID, -1L);
            unit.broj = broj;
            unit.sprat = in.getIntExtra(EXTRA_SPRAT, 0);
            unit.status = in.getStringExtra(EXTRA_STATUS);
            long typeId = in.getLongExtra(EXTRA_TYPE_ID, -1L);
            unit.unitTypeId = typeId < 0 ? null : typeId;
            unit.unitTypeNaziv = in.getStringExtra(EXTRA_TYPE_NAZIV);
            String cena = in.getStringExtra(EXTRA_CENA);
            unit.cenaMesec = cena == null ? BigDecimal.ZERO : new BigDecimal(cena);
            unit.klimatizovano = in.getBooleanExtra(EXTRA_KLIMA, false);
            unit.povrsinaM2 = in.getDoubleExtra(EXTRA_POVRSINA, 0);

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.detail_container, UnitDetailFragment.newInstance(unit))
                    .commit();
        }
    }
}
