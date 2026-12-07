package diploma.project.eco_ar.core.data.remote.dto

import diploma.project.eco_ar.core.domain.model.Condition
import kotlinx.serialization.Serializable

@Serializable
data class WaterReportDTO(
    val data: WaterDataDTO?,
    val condition: Condition
)