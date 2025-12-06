package com.example.semester.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gamestate")
data class GameStateEntity(
    @PrimaryKey val id: Int = 0,
    val gold: Int,
    val upgradeLevelGold: Int,
    val upgradeLevelMining: Int,
    val upgradeLevelAuto: Int,
    val currentNumber: Int,
    val timeLeft: Int,
    val motionSensorEnabled: Boolean
)
