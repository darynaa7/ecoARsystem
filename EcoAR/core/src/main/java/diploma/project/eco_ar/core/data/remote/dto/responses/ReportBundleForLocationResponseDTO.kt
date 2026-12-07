package diploma.project.eco_ar.core.data.remote.dto.responses

import diploma.project.eco_ar.core.data.remote.dto.AirReportDTO
import diploma.project.eco_ar.core.data.remote.dto.SoilReportDTO
import diploma.project.eco_ar.core.data.remote.dto.WaterReportDTO
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReportBundleForLocationResponseDTO(
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double,
    val air: AirReportDTO,
    val soil: SoilReportDTO,
    val water: WaterReportDTO
)