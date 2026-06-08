package com.selfstorage.rma.data.remote.dto;

import java.math.BigDecimal;

/**
 * Detalji zakupa koje API vraća.
 */
public class RentalResponse {
    public Long id;
    public Long unitId;
    public String unitBroj;
    public Long userId;
    public String startDate;
    public String endDate;
    public int brojMeseci;
    public BigDecimal ukupnaCena;
    public BigDecimal primenjenPopust;
    public String status;
}
