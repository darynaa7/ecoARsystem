package diploma.project.eco_ar.core.domain.model.reports

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.Condition

@Immutable
data class MapAirSoilReport(
    val location: String,
    val coordinates: Pair<Double, Double>,
    val temperature: Float,
    val humidity: Int,
    val windSpeed: Float,
    val aqi: Int,
    val soilAvailable: Boolean,
    val ph: Float,
    val organicCarbon: Float,
    val nitrogen: Float,
    val clay: Float
) {
    fun getCondition(): Condition {
        return when (aqi) {
            in 0..50 -> Condition.EXCELLENT
            in 51..100 -> Condition.AVERAGE
            in 101..150 -> Condition.DEGRADED
            else -> Condition.SEVERE
        }
    }
}