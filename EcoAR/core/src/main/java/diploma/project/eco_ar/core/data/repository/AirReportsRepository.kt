package diploma.project.eco_ar.core.data.repository

import diploma.project.eco_ar.core.data.common.errors.parseAsError
import diploma.project.eco_ar.core.data.mappers.ReportsMapper
import diploma.project.eco_ar.core.data.remote.dto.AirDataDTO
import diploma.project.eco_ar.core.data.remote.dto.ReportsListDTO
import diploma.project.eco_ar.core.data.remote.dto.requests.CreateReportsListRequestDTO
import diploma.project.eco_ar.core.data.remote.dto.requests.SaveReportToListRequestDTO
import diploma.project.eco_ar.core.domain.miscellaneous.authFailure
import diploma.project.eco_ar.core.domain.miscellaneous.emptySuccess
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.list.ReportsList
import diploma.project.eco_ar.core.domain.string.StringProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

class AirReportsRepository(
    private val httpClient: HttpClient,
    private val stringProvider: StringProvider,
    private val userDataRepository: UserDataRepository,
    private val reportsMapper: ReportsMapper
) {

    private var _cachedReports: List<AirReport>? = null

    suspend fun getReportsLists(): Result<List<ReportsList>> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        return withContext(Dispatchers.IO) {
            try {
                val response = httpClient.get("/environment/user/lists") {
                    contentType(ContentType.Application.Json)
                    bearerAuth(savedToken)
                }

                if (response.status.isSuccess()) {
                    val reportsListsResponseDTO = response.body<List<ReportsListDTO>>()
                    val reportsLists = reportsListsResponseDTO.map { reportsMapper.reportsListDtoToReportsList(it) }

                    Result.success(reportsLists)
                } else {
                    response.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }

    suspend fun getReportsForList(listId: String): Result<List<AirReport>> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        return withContext(Dispatchers.IO) {
            try {
                val response = httpClient.get("/environment/user/history") {
                    contentType(ContentType.Application.Json)
                    bearerAuth(savedToken)
                    parameter("listId", listId)
                }

                if (response.status.isSuccess()) {
                    val reportsResponseDTO = response.body<List<AirDataDTO>>()
                    val reports = reportsResponseDTO.map { reportsMapper.airDtoToAirModel(it) }

                    _cachedReports = reports

                    Result.success(reports)
                } else {
                    response.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }

    suspend fun saveReport(listId: String, report: AirReport): Result<Unit> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        return withContext(Dispatchers.IO) {
            try {
                val request = SaveReportToListRequestDTO(
                    listId = listId,
                    latitude = report.coordinates.first,
                    longitude = report.coordinates.second
                )

                val response = httpClient.post("/environment/user/save") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                    bearerAuth(savedToken)
                }

                if (response.status.isSuccess()) {
                    Result.emptySuccess()
                } else {
                    response.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }

    suspend fun saveReportToNewList(listName: String, report: AirReport): Result<ReportsList> {
        val savedToken = userDataRepository.getToken() ?: return Result.authFailure(stringProvider)

        return withContext(Dispatchers.IO) {
            try {
                val createListRequest = CreateReportsListRequestDTO(listName)

                val createListResponse = httpClient.post("/environment/user/lists") {
                    contentType(ContentType.Application.Json)
                    setBody(createListRequest)
                    bearerAuth(savedToken)
                }

                if (createListResponse.status.isSuccess()) {
                    val reportsListDTO = createListResponse.body<ReportsListDTO>()
                    val reportsList = reportsMapper.reportsListDtoToReportsList(reportsListDTO)

                    val request = SaveReportToListRequestDTO(
                        listId = reportsList.id,
                        latitude = report.coordinates.first,
                        longitude = report.coordinates.second
                    )

                    val response = httpClient.post("/environment/user/save") {
                        contentType(ContentType.Application.Json)
                        setBody(request)
                        bearerAuth(savedToken)
                    }

                    if (response.status.isSuccess()) {
                        Result.success(reportsList.copy(reportsSize = 1))
                    } else {
                        response.parseAsError()
                    }
                } else {
                    createListResponse.parseAsError()
                }
            } catch (e: Exception) {
                e.printStackTrace()

                Result.failure(e)
            }
        }
    }

    fun getLastWeekReports(): List<AirReport> {
        val lastWeek = LocalDateTime.now().minusDays(7)

        return _cachedReports
            ?.filter { it.dateTime >= lastWeek }
            ?.sortedByDescending { it.id }
            ?: emptyList()
    }

    fun getLastMonthReports(): List<AirReport> {
        val lastMonth = LocalDateTime.now().minusMonths(1)

        return _cachedReports
            ?.filter { it.dateTime >= lastMonth }
            ?.sortedByDescending { it.id }
            ?: emptyList()
    }

    fun getLastYearReports(): List<AirReport> {
        val lastYear = LocalDateTime.now().minusYears(1)

        return _cachedReports
            ?.filter { it.dateTime >= lastYear }
            ?.sortedByDescending { it.id }
            ?: emptyList()
    }

    fun clearCache() {
        _cachedReports = null
    }
}