package com.selfstorage.rma.ui;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.selfstorage.rma.R;

/**
 * UI pomoćnik koji prikazuje vrednost statusa u {@link TextView}-u sa
 * lokalizovanom oznakom i odgovarajućom bojom.
 */
public final class UiStatus {

    private UiStatus() {
    }

    public static void apply(TextView view, String status) {
        Context ctx = view.getContext();
        int label;
        int fg;
        String key = status == null ? "" : status.toUpperCase();
        switch (key) {
            case "FREE":
                label = R.string.status_free;
                fg = R.color.status_free;
                break;
            case "ACTIVE":
                label = R.string.status_active;
                fg = R.color.status_free;
                break;
            case "CONVERTED":
                label = R.string.status_converted;
                fg = R.color.status_free;
                break;
            case "RESERVED":
                label = R.string.status_reserved;
                fg = R.color.status_warn;
                break;
            case "PENDING":
                label = R.string.status_pending;
                fg = R.color.status_warn;
                break;
            case "TERMINATED":
                label = R.string.status_terminated;
                fg = R.color.status_busy;
                break;
            case "OCCUPIED":
                label = R.string.status_occupied;
                fg = R.color.status_neutral;
                break;
            case "MAINTENANCE":
                label = R.string.status_maintenance;
                fg = R.color.status_neutral;
                break;
            case "EXPIRED":
                label = R.string.status_expired;
                fg = R.color.status_neutral;
                break;
            case "CANCELLED":
                label = R.string.status_cancelled;
                fg = R.color.status_neutral;
                break;
            default:
                view.setText(status);
                view.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary));
                return;
        }
        view.setText(ctx.getString(R.string.label_status, ctx.getString(label)));
        view.setTextColor(ContextCompat.getColor(ctx, fg));
    }
}
