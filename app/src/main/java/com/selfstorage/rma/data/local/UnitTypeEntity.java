package com.selfstorage.rma.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

/**
 * Room entitet za tip jedinice u lokalnom kešu, mapiran na
 * {@code unit_types} tabelu.
 */
@Entity(tableName = "unit_types")
public class UnitTypeEntity {

    @PrimaryKey
    public long id;
    public String naziv;
    public double povrsinaM2;
    public boolean klimatizovano;
    public BigDecimal cenaMesec;
}
