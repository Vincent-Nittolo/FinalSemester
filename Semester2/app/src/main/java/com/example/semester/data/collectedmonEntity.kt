package com.example.semester.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collected_mons")
data class CollectedMonEntity(
    @PrimaryKey val monIndex: Int,
    val count: Int
)