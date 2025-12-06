package com.example.semester.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 0,
    val volume: Float,
    val notificationsEnabled: Boolean,
    val topBarColorR: Int,
    val topBarColorG: Int,
    val topBarColorB: Int,
    val bottomBarColorR: Int,
    val bottomBarColorG: Int,
    val bottomBarColorB: Int
)