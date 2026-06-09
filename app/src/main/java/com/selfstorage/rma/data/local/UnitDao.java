package com.selfstorage.rma.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * DAO za {@code units} tabelu.
 */
@Dao
public interface UnitDao {

    @Query("SELECT * FROM units ORDER BY broj")
    List<UnitEntity> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UnitEntity> items);

    @Query("DELETE FROM units")
    void clear();
}
