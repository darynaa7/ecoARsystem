package diploma.project.eco_ar.core.data.remote.dto

import diploma.project.eco_ar.core.domain.model.Condition
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WaterDataDTO(
    val id: String,
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double,
    val condition: Condition? = null,
    val avgMaxTemp7d: Double?,
    val distanceKm: Double?,
    val farmlandAreas: Int?,
    val farmyards: Int?,
    val fuelStations: Int?,
    val industrialAreas: Int?,
    val landfills: Int?,
    val quarries: Int?,
    val rain3d: Double?,
    val riskIndex: Int?,
    val score: Int?,
    val status: String?,
    val wastewaterPlants: Int?,
    val waterLat: Double?,
    val waterLon: Double?,
    val waterName: String?,
    val waterType: String?,
    val createdAt: String,
    val updatedAt: String
)