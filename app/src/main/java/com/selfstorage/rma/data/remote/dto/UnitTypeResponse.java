package com.selfstorage.rma.data.remote.dto;

import java.math.BigDecimal;

/**
 * Tip skladišne jedinice koji API vraća.
 */
public class UnitTypeResponse {
    public Long id;
    public String naziv;
    public double povrsinaM2;
    public boolean klimatizovano;
    public BigDecimal cenaMesec;
}
