package diploma.project.eco_ar.core.data.remote.dto.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SaveReportToListRequestDTO(
    val listId: String,
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double
)