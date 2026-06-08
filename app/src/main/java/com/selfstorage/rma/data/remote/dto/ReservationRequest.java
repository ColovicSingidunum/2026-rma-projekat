package com.selfstorage.rma.data.remote.dto;

/**
 * Telo zahteva, podaci koje klijent šalje API-ju da rezerviše jedinicu datog tipa.
 */
public class ReservationRequest {
    public Long unitTypeId;

    public ReservationRequest(Long unitTypeId) {
        this.unitTypeId = unitTypeId;
    }
}
