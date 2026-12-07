package diploma.project.eco_ar.core.data.repository

import diploma.project.eco_ar.core.data.common.errors.parseAsError
import diploma.project.eco_ar.core.data.mappers.RecommendationsMapper
import diploma.project.eco_ar.core.data.mappers.ReportsMapper
import diploma.project.eco_ar.core.data.remote.dto.requests.LocationAndLangRequestDTO
import diploma.project.eco_ar.core.data.remote.dto.requests.LocationRequestDTO
import diploma.project.eco_ar.core.data.remote.dto.responses.MapDataForLocationResponseDTO
import diploma.project.eco_ar.core.data.remote.dto.responses.RecommendationBundleForLocationResponseDTO
import diploma.project.eco_ar.core.data.remote.dto.responses.ReportBundleForLocationResponseDTO
import diploma.project.eco_ar.core.domain.miscellaneous.authFailure
import diploma.project.eco_ar.core.domain.model.recommendations.RecommendationBundle
import diploma.project.eco_ar.core.domain.model.reports.MapAirSoilReport
import diploma.project.eco_ar.core.domain.model.reports.ReportBundle
import diploma.project.eco_ar.core.domain.string.StringProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherDataRepository(
    private val httpClient: HttpClient,
    private val stringProvider: StringProvider,
    private val userDataRepository: UserDataRepository,
    private val reportsMapper: ReportsMapper,
    private val recommendationsMapper: RecommendationsMapper
) {

    private val _cachedLocationData = mutableMapOf<Pair<Double, Double>, ReportBundle>()

    suspend fun getReportBundleForLocation(latitude: Double, longitude: Double): Result<ReportBundle> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        _cachedLocationData[latitude to longitude]?.let { return Result.success(it) }

        return withContext(Dispatchers.IO) {
            try {
                val request = LocationRequestDTO(
                    latitude = latitude,
                    longitude = longitude
                )

                val response = httpClient.post("/all/fetch") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                    bearerAuth(savedToken)
                }

                if (response.status == HttpStatusCode.OK) {
                    val reportBundleForLocationResponseDTO = response.body<ReportBundleForLocationResponseDTO>()
                    val bundle = reportsMapper.bundleDtoToBundleModel(reportBundleForLocationResponseDTO)

                    _cachedLocationData[latitude to longitude] = bundle

                    Result.success(bundle)
                } else {
                    response.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }

    suspend fun getRecommendationBundleForLocation(latitude: Double, longitude: Double): Result<RecommendationBundle> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        return withContext(Dispatchers.IO) {
            try {
                val request = LocationAndLangRequestDTO(
                    latitude = latitude,
                    longitude = longitude
                )

                val response = httpClient.post("/recommendations") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                    bearerAuth(savedToken)
                }

                if (response.status == HttpStatusCode.OK) {
                    val recommendationBundleForLocationResponseDTO = response.body<RecommendationBundleForLocationResponseDTO>()
                    val bundle = recommendationsMapper.bundleDtoToBundleModel(recommendationBundleForLocationResponseDTO)

                    Result.success(bundle)
                } else {
                    response.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }

    suspend fun getMapDataForLocation(latitude: Double, longitude: Double): Result<MapAirSoilReport> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        return withContext(Dispatchers.IO) {
            try {
                val request = LocationRequestDTO(
                    latitude = latitude,
                    longitude = longitude
                )

                val response = httpClient.post("/map/data") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                    bearerAuth(savedToken)
                }

                if (response.status == HttpStatusCode.OK) {
                    val mapDataForLocationResponseDTO = response.body<MapDataForLocationResponseDTO>()
                    val report = reportsMapper.mapDataDtoToMapDataModel(latitude, longitude, mapDataForLocationResponseDTO)

                    Result.success(report)
                } else {
                    response.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }
}