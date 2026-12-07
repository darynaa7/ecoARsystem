package diploma.project.eco_ar.core.data.remote.dto

import diploma.project.eco_ar.core.domain.model.Condition
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SoilDataDTO(
    val id: String,
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double,
    val condition: Condition? = null,
    val clay: Int?,
    val nitrogen: Int?,
    val organicCarbon: Int?,
    val ph: Int?,
    val sand: Int?,
    val silt: Int?,
    val createdAt: String,
    val updatedAt: String
)