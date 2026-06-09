package com.selfstorage.rma.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

/**
 * Room entitet za jednu skladišnu jedinicu u lokalnom kešu, mapiran na
 * {@code units} tabelu.
 */
@Entity(tableName = "units")
public class UnitEntity {

    @PrimaryKey
    public long id;
    public String broj;
    public int sprat;
    public String status;
    public long unitTypeId;
    public String unitTypeNaziv;
    public BigDecimal cenaMesec;
    public boolean klimatizovano;
    public double povrsinaM2;
}
