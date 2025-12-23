package com.numel.nidiabet

import kotlinx.coroutines.flow.Flow

class GlucoseRepository(
    private val dao: GlucoseDao
) {
    suspend fun insert(glucose: GlucoseEntity) =
        dao.insert(glucose)

    fun getAll(): Flow<List<GlucoseEntity>> =
        dao.getAll()
}
