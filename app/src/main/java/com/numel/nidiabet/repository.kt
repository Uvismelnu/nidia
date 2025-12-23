package com.numel.nidiabet

import kotlinx.coroutines.flow.Flow

class GlucoseRepository(
    private val dao: GlucoseDao
) {

    fun getAll(): Flow<List<GlucoseEntity>> =
        dao.getAll()

    suspend fun insert(entity: GlucoseEntity) =
        dao.insert(entity)

    suspend fun update(entity: GlucoseEntity) =
        dao.update(entity)

    suspend fun delete(entity: GlucoseEntity) =
        dao.delete(entity)

    suspend fun deleteAll() =
        dao.deleteAll()

    fun getByDateRange(
        from: Long,
        to: Long
    ): Flow<List<GlucoseEntity>> =
        dao.getByDateRange(from, to)

}
