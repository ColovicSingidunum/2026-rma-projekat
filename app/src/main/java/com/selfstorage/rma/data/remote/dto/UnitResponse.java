package com.selfstorage.rma.data.remote.dto;

import java.math.BigDecimal;

/**
 * Detalji skladišne jedinice koje API vraća.
 */
public class UnitResponse {
    public Long id;
    public String broj;
    public int sprat;
    public String status;
    public Long unitTypeId;
    public String unitTypeNaziv;
    public BigDecimal cenaMesec;
    public boolean klimatizovano;
    public double povrsinaM2;
}
