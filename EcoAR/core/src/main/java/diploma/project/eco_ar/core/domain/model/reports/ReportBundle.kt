package diploma.project.eco_ar.core.domain.model.reports

import androidx.compose.runtime.Immutable

@Immutable
data class ReportBundle(
    val air: AirReport,
    val soil: SoilReport?,
    val water: WaterReport?
)
