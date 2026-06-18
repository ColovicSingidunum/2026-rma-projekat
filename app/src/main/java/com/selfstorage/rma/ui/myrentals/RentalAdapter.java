package com.selfstorage.rma.ui.myrentals;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.databinding.ItemRentalBinding;
import com.selfstorage.rma.ui.UiStatus;
import com.selfstorage.rma.util.DateUtil;
import com.selfstorage.rma.util.Money;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter za listu korisnikovih zakupa.
 */
public class RentalAdapter extends RecyclerView.Adapter<RentalAdapter.RentalHolder> {

    /** Callback za akcije zakupa u svakom redu. */
    public interface OnRentalAction {
        void onExtend(RentalResponse rental);

        void onTerminate(RentalResponse rental);
    }

    private final List<RentalResponse> items = new ArrayList<>();
    private final OnRentalAction listener;

    public RentalAdapter(OnRentalAction listener) {
        this.listener = listener;
    }

    public void submit(List<RentalResponse> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RentalHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRentalBinding binding = ItemRentalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RentalHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RentalHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class RentalHolder extends RecyclerView.ViewHolder {

        private final ItemRentalBinding binding;

        RentalHolder(ItemRentalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(RentalResponse rental) {
            binding.textBroj.setText(binding.getRoot().getContext()
                    .getString(R.string.label_unit_number, rental.unitBroj));
            binding.textPeriod.setText(binding.getRoot().getContext().getString(
                    R.string.label_period, DateUtil.date(rental.startDate), DateUtil.date(rental.endDate)));
            binding.textTotal.setText(Money.format(rental.ukupnaCena));
            UiStatus.apply(binding.textStatus, rental.status);

            boolean active = "ACTIVE".equals(rental.status);
            binding.actions.setVisibility(active ? View.VISIBLE : View.GONE);
            binding.btnExtend.setOnClickListener(v -> listener.onExtend(rental));
            binding.btnTerminate.setOnClickListener(v -> listener.onTerminate(rental));
        }
    }
}
