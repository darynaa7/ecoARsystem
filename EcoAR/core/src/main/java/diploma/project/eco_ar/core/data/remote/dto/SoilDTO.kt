package diploma.project.eco_ar.core.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SoilDTO(
    val ph: Float? = null,
    val organicCarbonPercent: Float? = null,
    val nitrogenPercent: Float? = null,
    val clayPercent: Float? = null
)
