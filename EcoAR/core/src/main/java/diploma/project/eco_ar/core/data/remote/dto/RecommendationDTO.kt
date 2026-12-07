package diploma.project.eco_ar.core.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecommendationDTO(
    val status: String,
    val text: String,
    val title: String
)