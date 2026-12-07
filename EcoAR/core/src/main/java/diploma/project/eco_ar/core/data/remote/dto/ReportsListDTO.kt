package diploma.project.eco_ar.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReportsListDTO(
    val id: String,
    val name: String,
    @SerialName("recordsCount") val reportsSize: Int
)
