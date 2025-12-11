package com.example.exaccapp.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.exaccapp.model.Accident;

import java.util.List;

@Dao
public interface AccidentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Accident accident);

    @Update
    void update(Accident accident);

    @Delete
    void delete(Accident accident);

    @Query("SELECT * FROM accidents")
    LiveData<List<Accident>> getAllAccidents();
}
