package com.selfstorage.rma.data.remote.dto;

/**
 * Telo zahteva, podaci koje klijent šalje API-ju da kreira zakup za jedinicu.
 */
public class RentalRequest {
    public Long reservationId;
    public Long unitId;
    public int brojMeseci;

    public RentalRequest(Long reservationId, Long unitId, int brojMeseci) {
        this.reservationId = reservationId;
        this.unitId = unitId;
        this.brojMeseci = brojMeseci;
    }
}
