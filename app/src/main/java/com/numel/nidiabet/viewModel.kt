package com.numel.nidiabet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class GlucoseViewModel(
    private val repository: GlucoseRepository
) : ViewModel() {

    val glucoseList = repository.getAll()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val suggestionMorning: StateFlow<String> =
        glucoseList.map { calculateSuggestion(it, true) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "—")

    val suggestionNight: StateFlow<String> =
        glucoseList.map { calculateSuggestion(it, false) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "—")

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

    private fun calculateSuggestion(
        list: List<GlucoseEntity>,
        morning: Boolean
    ): String {

        // Orden cronológico descendente (más reciente primero)
        val sorted = list.sortedByDescending { it.timestamp }

        val filtered = sorted.filter { entity ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = entity.timestamp
            }
            val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 +
                    cal.get(Calendar.MINUTE)

            val isMorningRange = minutes in (2 * 60 + 45)..(14 * 60 + 45)

            // LÓGICA CLAVE:
            // 7:00 am -> usa datos nocturnos previos
            // 10:30 pm -> usa datos matutinos previos
            if (morning) !isMorningRange else isMorningRange
        }.take(4)

        if (filtered.isEmpty()) return "Sin datos suficientes"

        val p = filtered.map { it.glucose }.average()
        val pr = filtered.map { it.insulinDose }.average()

        val adjustment = doseAdjustmentValue(p)

        return buildSuggestion(pr, adjustment)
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
        val baseDose = pr
        val finalDose = pr + adjustment

        val baseText = String.format("%.1f UI", baseDose)
        val finalText = String.format("%.1f UI", finalDose)

        return when {
            adjustment > 0 ->
                "$baseText + $adjustment UI  ≈ $finalText"

            adjustment < 0 ->
                "$baseText − ${kotlin.math.abs(adjustment)} UI  ≈ $finalText"

            else ->
                "$baseText (Mantener)  ≈ $finalText"
        }
    }
}
