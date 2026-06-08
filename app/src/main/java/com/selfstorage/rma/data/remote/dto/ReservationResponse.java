package com.selfstorage.rma.data.remote.dto;

/**
 * Detalji rezervacije koje API vraća.
 */
public class ReservationResponse {
    public Long id;
    public Long unitId;
    public String unitBroj;
    public Long unitTypeId;
    public String createdAt;
    public String expiresAt;
    public String status;
}
