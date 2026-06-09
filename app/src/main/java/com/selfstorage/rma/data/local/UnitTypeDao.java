package com.selfstorage.rma.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * DAO za {@code unit_types} tabelu.
 */
@Dao
public interface UnitTypeDao {

    @Query("SELECT * FROM unit_types ORDER BY naziv")
    List<UnitTypeEntity> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UnitTypeEntity> items);

    @Query("DELETE FROM unit_types")
    void clear();
}
