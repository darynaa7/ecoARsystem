package diploma.project.eco_ar.core.data.remote.dto

import diploma.project.eco_ar.core.domain.model.Condition
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirDataDTO(
    val id: String,
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double,
    val condition: Condition? = null,
    val aqi: Int,
    val co: Float,
    val humidity: Int,
    val no2: Float,
    val o3: Float,
    val pm10: Float,
    @SerialName("pm2_5") val pm2point5: Float,
    val pressure: Int,
    val so2: Float,
    val temperature: Float,
    @SerialName("windDeg") val windDegrees: Int,
    val windSpeed: Float,
    val createdAt: String,
    val updatedAt: String
)