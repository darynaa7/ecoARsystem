package diploma.project.eco_ar.core.domain.model.reports

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.Condition
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Immutable
data class SoilReport(
    val id: String,
    val coordinates: Pair<Double, Double>,
    val condition: Condition,
    val clay: Float,
    val nitrogen: Float,
    val organicCarbon: Float,
    val ph: Float,
    val sand: Float,
    val silt: Float,
    val dateTime: LocalDateTime
) {
    fun dateTimeFormatted(): String {
        return dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    }
}