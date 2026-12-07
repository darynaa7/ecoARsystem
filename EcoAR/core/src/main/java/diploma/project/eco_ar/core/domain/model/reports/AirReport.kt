package diploma.project.eco_ar.core.domain.model.reports

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.Condition
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Immutable
data class AirReport(
    val id: String,
    val coordinates: Pair<Double, Double>,
    val condition: Condition,
    val temperature: Float,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Float,
    val windDegrees: Int,
    val aqi: Int,
    val pm2point5: Float,
    val pm10: Float,
    val no2: Float,
    val o3: Float,
    val co: Float,
    val dateTime: LocalDateTime
) {
    fun dateTimeFormatted(): String {
        return dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    }
}