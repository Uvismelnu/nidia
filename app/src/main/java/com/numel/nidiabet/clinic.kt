package com.numel.nidiabet

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "glucose")
data class GlucoseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val glucose: Int,
    val insulinDose: Float,
    val timestamp: Long = System.currentTimeMillis()
)
