package diploma.project.eco_ar.core.domain.model.reports

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.Condition
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Immutable
data class WaterReport(
    val id: String,
    val coordinates: Pair<Double, Double>,
    val condition: Condition,
    val waterName: String?,
    val waterType: String?,
    val riskIndex: Int,
    val avgMaxTemp7d: Float,
    val distanceKm: Float,
    val farmlandAreas: Int?,
    val farmyards: Int?,
    val fuelStations: Int?,
    val industrialAreas: Int?,
    val landfills: Int?,
    val quarries: Int?,
    val rain3d: Float,
    val score: Int?,
    val status: String?,
    val wastewaterPlants: Int?,
    val waterLat: Double?,
    val waterLon: Double?,
    val dateTime: LocalDateTime
) {
    fun dateTimeFormatted(): String {
        return dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    }
}