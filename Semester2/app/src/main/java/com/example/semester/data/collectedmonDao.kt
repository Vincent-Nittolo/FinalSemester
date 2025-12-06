package com.example.semester.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CollectedMonDao {
    @Query("SELECT * FROM collected_mons")
    suspend fun getAll(): List<CollectedMonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(mon: CollectedMonEntity)
}