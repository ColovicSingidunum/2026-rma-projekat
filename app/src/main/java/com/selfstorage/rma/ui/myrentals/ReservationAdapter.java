package com.selfstorage.rma.ui.myrentals;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.ReservationResponse;
import com.selfstorage.rma.databinding.ItemReservationBinding;
import com.selfstorage.rma.ui.UiStatus;
import com.selfstorage.rma.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter za listu korisnikovih rezervacija.
 */
public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationHolder> {

    /** Callback za akcije rezervacije u svakom redu. */
    public interface OnReservationAction {
        void onCancel(ReservationResponse reservation);

        void onConvert(ReservationResponse reservation);
    }

    private final List<ReservationResponse> items = new ArrayList<>();
    private final OnReservationAction listener;

    public ReservationAdapter(OnReservationAction listener) {
        this.listener = listener;
    }

    public void submit(List<ReservationResponse> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReservationHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReservationBinding binding = ItemReservationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReservationHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ReservationHolder extends RecyclerView.ViewHolder {

        private final ItemReservationBinding binding;

        ReservationHolder(ItemReservationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ReservationResponse reservation) {
            binding.textBroj.setText(binding.getRoot().getContext()
                    .getString(R.string.label_unit_number, reservation.unitBroj));
            UiStatus.apply(binding.textStatus, reservation.status);
            binding.textExpires.setText(binding.getRoot().getContext()
                    .getString(R.string.label_expires, DateUtil.dateTime(reservation.expiresAt)));

            boolean pending = "PENDING".equals(reservation.status);
            binding.actions.setVisibility(pending ? View.VISIBLE : View.GONE);
            binding.btnCancel.setOnClickListener(v -> listener.onCancel(reservation));
            binding.btnConvert.setOnClickListener(v -> listener.onConvert(reservation));
        }
    }
}
