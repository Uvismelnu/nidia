package com.numel.nidiabet

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [GlucoseEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun glucoseDao(): GlucoseDao
}
