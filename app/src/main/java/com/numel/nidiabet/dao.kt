package com.numel.nidiabet

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GlucoseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(glucose: GlucoseEntity)

    @Query("SELECT * FROM glucose ORDER BY timestamp DESC")
    fun getAll(): Flow<List<GlucoseEntity>>
}
