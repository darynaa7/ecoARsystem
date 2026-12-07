package diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import diploma.project.eco_ar.core.data.repository.AirReportsRepository
import diploma.project.eco_ar.core.data.repository.SoilReportsRepository
import diploma.project.eco_ar.core.data.repository.WaterReportsRepository
import diploma.project.eco_ar.core.data.repository.WeatherDataRepository
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.domain.string.StringProvider
import diploma.project.eco_ar.feature_ar.R
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SaveReportViewModel(
    toSaveType: SuperInfoLayer,
    private val airReportsRepository: AirReportsRepository,
    private val soilReportsRepository: SoilReportsRepository,
    private val waterReportsRepository: WaterReportsRepository,
    private val weatherDataRepository: WeatherDataRepository,
    private val stringProvider: StringProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(SaveReportUiState(toSaveType = toSaveType))
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<SaveReportEvent>()
    val events = _events.receiveAsFlow()

    private var savingReportJob: Job? = null

    init {
        viewModelScope.launch {
            when (toSaveType) {
                SuperInfoLayer.AIR -> {
                    _uiState.update {
                        it.copy(
                            isLoadingAirReportsLists = false,
                            airReportsLists = airReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf()
                        )
                    }
                }
                SuperInfoLayer.SOIL -> {
                    _uiState.update {
                        it.copy(
                            isLoadingSoilReportsLists = false,
                            soilReportsLists = soilReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf()
                        )
                    }
                }
                SuperInfoLayer.WATER -> {
                    _uiState.update {
                        it.copy(
                            isLoadingWaterReportsLists = false,
                            waterReportsLists = waterReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf()
                        )
                    }
                }
            }

        }
    }

    fun onAction(action: SaveReportAction) {
        when (action) {
            is SaveReportAction.SaveAirReport -> saveAirReport(action.listId)
            is SaveReportAction.SaveAirReportToNewList -> saveAirReportToNewList(action.listName)
            is SaveReportAction.SaveSoilReport -> saveSoilReport(action.listId)
            is SaveReportAction.SaveSoilReportToNewList -> saveSoilReportToNewList(action.listName)
            is SaveReportAction.SaveWaterReport -> saveWaterReport(action.listId)
            is SaveReportAction.SaveWaterReportToNewList -> saveWaterReportToNewList(action.listName)
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchReportBundle(context: Context) {
        viewModelScope.launch {
            val client = LocationServices.getFusedLocationProviderClient(context)

            val (latitude, longitude) = try {
                val location = client.lastLocation.await()
                val coordinates = location?.let { it.latitude to it.longitude }

                coordinates ?: let { null to null }
            } catch (e: Exception) {
                e.printStackTrace()

                null to null
            }

            if (latitude == null || longitude == null) {
                _events.send(SaveReportEvent.FetchReportFailure(stringProvider.provide(R.string.error_fetching_location)))
                return@launch
            }

            weatherDataRepository.getReportBundleForLocation(latitude, longitude)
                .onSuccess { report ->
                    _uiState.update {
                        it.copy(
                            loadedReportBundle = report
                        )
                    }
                }
                .onFailure {
                    _events.send(SaveReportEvent.FetchReportFailure(it.message))
                }
        }
    }

    private fun saveAirReport(listId: String) {
        if (savingReportJob?.isActive == true) return

        uiState.value.loadedReportBundle?.air?.let { report ->
            savingReportJob = viewModelScope.launch {
                airReportsRepository.saveReport(listId, report)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                airReportsLists = it.airReportsLists
                                    .map { list ->
                                        if (list.id == listId) {
                                            list.copy(reportsSize = list.reportsSize + 1)
                                        } else {
                                            list
                                        }
                                    }
                                    .toPersistentList()
                            )
                        }

                        _events.send(SaveReportEvent.ReportSaveSuccess)
                    }
                    .onFailure { e ->
                        _events.send(SaveReportEvent.ReportSaveFailure(e.message))
                    }

                savingReportJob = null
            }
        }
    }

    private fun saveAirReportToNewList(listName: String) {
        if (savingReportJob?.isActive == true) return

        uiState.value.loadedReportBundle?.air?.let { report ->
            savingReportJob = viewModelScope.launch {
                airReportsRepository.saveReportToNewList(listName, report)
                    .onSuccess { newList ->
                        _uiState.update {
                            it.copy(
                                airReportsLists = (it.airReportsLists + newList).toPersistentList()
                            )
                        }

                        _events.send(SaveReportEvent.ReportSaveSuccess)
                    }
                    .onFailure { e ->
                        _events.send(SaveReportEvent.ReportSaveFailure(e.message))
                    }

                savingReportJob = null
            }
        }
    }

    private fun saveSoilReport(listId: String) {
        if (savingReportJob?.isActive == true) return

        uiState.value.loadedReportBundle?.soil?.let { report ->
            savingReportJob = viewModelScope.launch {
                soilReportsRepository.saveReport(listId, report)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                soilReportsLists = it.soilReportsLists
                                    .map { list ->
                                        if (list.id == listId) {
                                            list.copy(reportsSize = list.reportsSize + 1)
                                        } else {
                                            list
                                        }
                                    }
                                    .toPersistentList()
                            )
                        }

                        _events.send(SaveReportEvent.ReportSaveSuccess)
                    }
                    .onFailure { e ->
                        _events.send(SaveReportEvent.ReportSaveFailure(e.message))
                    }

                savingReportJob = null
            }
        }
    }

    private fun saveSoilReportToNewList(listName: String) {
        if (savingReportJob?.isActive == true) return

        uiState.value.loadedReportBundle?.soil?.let { report ->
            savingReportJob = viewModelScope.launch {
                soilReportsRepository.saveReportToNewList(listName, report)
                    .onSuccess { newList ->
                        _uiState.update {
                            it.copy(
                                soilReportsLists = (it.soilReportsLists + newList).toPersistentList()
                            )
                        }

                        _events.send(SaveReportEvent.ReportSaveSuccess)
                    }
                    .onFailure { e ->
                        _events.send(SaveReportEvent.ReportSaveFailure(e.message))
                    }

                savingReportJob = null
            }
        }
    }

    private fun saveWaterReport(listId: String) {
        if (savingReportJob?.isActive == true) return

        uiState.value.loadedReportBundle?.water?.let { report ->
            savingReportJob = viewModelScope.launch {
                waterReportsRepository.saveReport(listId, report)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                waterReportsLists = it.waterReportsLists
                                    .map { list ->
                                        if (list.id == listId) {
                                            list.copy(reportsSize = list.reportsSize + 1)
                                        } else {
                                            list
                                        }
                                    }
                                    .toPersistentList()
                            )
                        }

                        _events.send(SaveReportEvent.ReportSaveSuccess)
                    }
                    .onFailure { e ->
                        _events.send(SaveReportEvent.ReportSaveFailure(e.message))
                    }

                savingReportJob = null
            }
        }
    }

    private fun saveWaterReportToNewList(listName: String) {
        if (savingReportJob?.isActive == true) return

        uiState.value.loadedReportBundle?.water?.let { report ->
            savingReportJob = viewModelScope.launch {
                waterReportsRepository.saveReportToNewList(listName, report)
                    .onSuccess { newList ->
                        _uiState.update {
                            it.copy(
                                waterReportsLists = (it.waterReportsLists + newList).toPersistentList()
                            )
                        }

                        _events.send(SaveReportEvent.ReportSaveSuccess)
                    }
                    .onFailure { e ->
                        _events.send(SaveReportEvent.ReportSaveFailure(e.message))
                    }

                savingReportJob = null
            }
        }
    }
}