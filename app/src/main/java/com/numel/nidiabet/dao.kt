package com.numel.nidiabet

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GlucoseDao {

    // CREATE
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: GlucoseEntity)

    // READ
    @Query("SELECT * FROM glucose ORDER BY timestamp DESC")
    fun getAll(): Flow<List<GlucoseEntity>>

    // UPDATE
    @Update
    suspend fun update(entity: GlucoseEntity)

    // DELETE (uno)
    @Delete
    suspend fun delete(entity: GlucoseEntity)

    // DELETE (todos)
    @Query("DELETE FROM glucose")
    suspend fun deleteAll()

    @Query("""
    SELECT * FROM glucose
    WHERE timestamp BETWEEN :from AND :to
    ORDER BY timestamp DESC
""")
    fun getByDateRange(
        from: Long,
        to: Long
    ): Flow<List<GlucoseEntity>>

}
