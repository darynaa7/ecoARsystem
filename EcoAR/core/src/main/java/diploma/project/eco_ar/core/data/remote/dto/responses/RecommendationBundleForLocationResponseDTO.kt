package diploma.project.eco_ar.core.data.remote.dto.responses

import diploma.project.eco_ar.core.data.remote.dto.RecommendationDTO
import kotlinx.serialization.Serializable

@Serializable
data class RecommendationBundleForLocationResponseDTO(
    val air: RecommendationDTO,
    val soil: RecommendationDTO,
    val water: RecommendationDTO
)