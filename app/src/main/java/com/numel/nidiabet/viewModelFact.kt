package com.numel.nidiabet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class GlucoseViewModelFactory(
    private val database: AppDatabase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GlucoseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GlucoseViewModel(
                GlucoseRepository(database.glucoseDao())
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
