package com.selfstorage.rma.ui.catalog;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.databinding.ItemUnitBinding;
import com.selfstorage.rma.util.Money;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter koji prikazuje katalog kao listu kartica jedinica.
 */
public class UnitAdapter extends RecyclerView.Adapter<UnitAdapter.UnitHolder> {

    /** Callback koji se poziva kada korisnik klikne na karticu jedinice. */
    public interface OnUnitClick {
        void onClick(UnitResponse unit);
    }

    private final List<UnitResponse> items = new ArrayList<>();
    private final OnUnitClick listener;

    public UnitAdapter(OnUnitClick listener) {
        this.listener = listener;
    }

    public void submit(List<UnitResponse> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UnitHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUnitBinding binding = ItemUnitBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new UnitHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull UnitHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class UnitHolder extends RecyclerView.ViewHolder {

        private final ItemUnitBinding binding;

        UnitHolder(ItemUnitBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(UnitResponse unit) {
            binding.textBroj.setText(binding.getRoot().getContext()
                    .getString(R.string.label_unit_number, unit.broj));
            binding.textType.setText(binding.getRoot().getContext()
                    .getString(R.string.label_type, unit.unitTypeNaziv));
            binding.textFloor.setText(binding.getRoot().getContext()
                    .getString(R.string.label_floor, unit.sprat));
            binding.textPrice.setText(binding.getRoot().getContext()
                    .getString(R.string.label_price_month, Money.format(unit.cenaMesec)));
            binding.getRoot().setOnClickListener(v -> listener.onClick(unit));
        }
    }
}
