package diploma.project.eco_ar.core.data.remote.dto

import diploma.project.eco_ar.core.domain.model.Condition
import kotlinx.serialization.Serializable

@Serializable
data class SoilReportDTO(
    val data: SoilDataDTO?,
    val condition: Condition
)