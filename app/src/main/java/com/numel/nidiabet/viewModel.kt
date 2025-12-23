package com.numel.nidiabet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale   // <-- ESTE ES EL IMPORT CORRECTO
import kotlin.math.abs

class GlucoseViewModel(
    private val repository: GlucoseRepository
) : ViewModel() {

    val glucoseList: StateFlow<List<GlucoseEntity>> =
        repository.getAll()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val suggestionMorning: StateFlow<String> =
        glucoseList
            .map { calculateSuggestion(it, true) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(),
                "—"
            )

    val suggestionNight: StateFlow<String> =
        glucoseList
            .map { calculateSuggestion(it, false) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(),
                "—"
            )

    /* ================= CRUD ================= */

    fun addGlucose(glucose: Int, insulinDose: Float) {
        viewModelScope.launch {
            repository.insert(
                GlucoseEntity(
                    glucose = glucose,
                    insulinDose = insulinDose
                )
            )
        }
    }

    fun updateGlucose(entity: GlucoseEntity) {
        viewModelScope.launch {
            repository.update(entity)
        }
    }

    fun deleteGlucose(entity: GlucoseEntity) {
        viewModelScope.launch {
            repository.delete(entity)
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }

    /* ================= LÓGICA DE SUGERENCIAS ================= */

    private fun calculateSuggestion(
        list: List<GlucoseEntity>,
        morning: Boolean
    ): String {

        val filtered = list
            .sortedByDescending { it.timestamp }
            .filter { entity ->
                val cal = Calendar.getInstance().apply {
                    timeInMillis = entity.timestamp
                }

                val minutes =
                    cal.get(Calendar.HOUR_OF_DAY) * 60 +
                            cal.get(Calendar.MINUTE)

                val isMorningRange =
                    minutes in (2 * 60 + 45)..(14 * 60 + 45)

                if (morning) !isMorningRange else isMorningRange
            }
            .take(4)

        if (filtered.isEmpty()) return "Sin datos suficientes"

        val avgGlucose = filtered.map { it.glucose }.average()
        val avgInsulin = filtered.map { it.insulinDose }.average()

        val adjustment = doseAdjustmentValue(avgGlucose)
        return buildSuggestion(avgInsulin, adjustment)
    }

    private fun doseAdjustmentValue(avg: Double): Int =
        when {
            avg > 180 -> 4
            avg in 140.0..180.0 -> 2
            avg in 100.0..139.9 -> 0
            avg in 70.0..99.9 -> -2
            else -> -4
        }

    private fun buildSuggestion(
        pr: Double,
        adjustment: Int
    ): String {

        val finalDose = pr + adjustment

        val baseText = String.format(
            Locale.US,
            "%.1f UI",
            pr
        )

        val finalText = String.format(
            Locale.US,
            "%.1f UI",
            finalDose
        )

        return when {
            adjustment > 0 ->
                "$baseText + $adjustment UI ≈ $finalText"
            adjustment < 0 ->
                "$baseText − ${abs(adjustment)} UI ≈ $finalText"
            else ->
                "$baseText (Mantener) ≈ $finalText"
        }
    }
}
