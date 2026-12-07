package diploma.project.eco_ar.feature_ar.ui.viewModel.ar

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import diploma.project.eco_ar.core.data.repository.AirReportsRepository
import diploma.project.eco_ar.core.data.repository.SoilReportsRepository
import diploma.project.eco_ar.core.data.repository.WaterReportsRepository
import diploma.project.eco_ar.core.data.repository.WeatherDataRepository
import diploma.project.eco_ar.core.domain.string.StringProvider
import diploma.project.eco_ar.feature_ar.R
import diploma.project.eco_ar.feature_ar.domain.InfoLayer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ARViewModel(
    private val airReportsRepository: AirReportsRepository,
    private val soilReportsRepository: SoilReportsRepository,
    private val waterReportsRepository: WaterReportsRepository,
    private val weatherDataRepository: WeatherDataRepository,
    private val stringProvider: StringProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(ARUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<AREvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    airReportsLists = airReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf(),
                    soilReportsLists = soilReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf(),
                    waterReportsLists = waterReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf()
                )
            }
        }
    }

    fun onAction(action: ARAction) {
        when (action) {
            is ARAction.FetchReport -> fetchReportBundle(action.context)
            is ARAction.SetInfoLayer -> setInfoLayer(action.layer)

            is ARAction.SaveAirReport -> saveAirReport(action.listId)
            is ARAction.SaveAirReportToNewList -> saveAirReportToNewList(action.listName)
            is ARAction.SaveSoilReport -> saveSoilReport(action.listId)
            is ARAction.SaveSoilReportToNewList -> saveSoilReportToNewList(action.listName)
            is ARAction.SaveWaterReport -> saveWaterReport(action.listId)
            is ARAction.SaveWaterReportToNewList -> saveWaterReportToNewList(action.listName)
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchReportBundle(context: Context) {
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
                _events.send(AREvent.FetchReportFailure(stringProvider.provide(R.string.error_fetching_location)))
                return@launch
            }

            weatherDataRepository.getReportBundleForLocation(latitude, longitude)
                .onSuccess { report ->
                    _uiState.update {
                        it.copy(
                            loadedReportBundle = report
                        )
                    }

                    setInfoLayer(uiState.value.infoLayer)
                }
                .onFailure {
                    _events.send(AREvent.FetchReportFailure(it.message))
                }
        }
    }

    private fun setInfoLayer(layer: InfoLayer) {
        _uiState.update {
            it.copy(
                infoLayer = layer,
                displayedValue = when (layer) {
                    // AIR
                    InfoLayer.A_TEMPERATURE -> it.loadedReportBundle?.air?.temperature
                    InfoLayer.A_HUMIDITY -> it.loadedReportBundle?.air?.humidity?.toFloat()
                    InfoLayer.A_PRESSURE -> it.loadedReportBundle?.air?.pressure?.toFloat()
                    InfoLayer.A_WIND_SPEED -> it.loadedReportBundle?.air?.windSpeed
                    InfoLayer.A_WIND_DEGREE -> it.loadedReportBundle?.air?.windDegrees?.toFloat()
                    InfoLayer.A_AQI -> it.loadedReportBundle?.air?.aqi?.toFloat()
                    InfoLayer.A_PM2_5 -> it.loadedReportBundle?.air?.pm2point5
                    InfoLayer.A_PM10 -> it.loadedReportBundle?.air?.pm10
                    InfoLayer.A_NO2 -> it.loadedReportBundle?.air?.no2
                    InfoLayer.A_O3 -> it.loadedReportBundle?.air?.o3
                    InfoLayer.A_CO -> it.loadedReportBundle?.air?.co

                    // SOIL
                    InfoLayer.S_PH -> it.loadedReportBundle?.soil?.ph
                    InfoLayer.S_CLAY -> it.loadedReportBundle?.soil?.clay
                    InfoLayer.S_NITROGEN -> it.loadedReportBundle?.soil?.nitrogen
                    InfoLayer.S_ORGANIC_CARBON -> it.loadedReportBundle?.soil?.organicCarbon
                    InfoLayer.S_SAND -> it.loadedReportBundle?.soil?.sand
                    InfoLayer.S_SILT -> it.loadedReportBundle?.soil?.silt

                    // WATER
                    InfoLayer.W_RAIN -> it.loadedReportBundle?.water?.rain3d
                    InfoLayer.W_TEMPERATURE -> it.loadedReportBundle?.water?.avgMaxTemp7d
                    InfoLayer.W_RISK_INDEX -> it.loadedReportBundle?.water?.riskIndex?.toFloat()
                }
            )
        }
    }

    private fun saveAirReport(listId: String) {
        uiState.value.loadedReportBundle?.air?.let { report ->
            viewModelScope.launch {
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
                    }
            }
        }
    }

    private fun saveAirReportToNewList(listName: String) {
        uiState.value.loadedReportBundle?.air?.let { report ->
            viewModelScope.launch {
                airReportsRepository.saveReportToNewList(listName, report)
                    .onSuccess { newList ->
                        _uiState.update {
                            it.copy(
                                airReportsLists = (it.airReportsLists + newList).toPersistentList()
                            )
                        }
                    }
            }
        }
    }

    private fun saveSoilReport(listId: String) {
        uiState.value.loadedReportBundle?.soil?.let { report ->
            viewModelScope.launch {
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
                    }
            }
        }
    }

    private fun saveSoilReportToNewList(listName: String) {
        uiState.value.loadedReportBundle?.soil?.let { report ->
            viewModelScope.launch {
                soilReportsRepository.saveReportToNewList(listName, report)
                    .onSuccess { newList ->
                        _uiState.update {
                            it.copy(
                                soilReportsLists = (it.soilReportsLists + newList).toPersistentList()
                            )
                        }
                    }
            }
        }
    }

    private fun saveWaterReport(listId: String) {
        uiState.value.loadedReportBundle?.water?.let { report ->
            viewModelScope.launch {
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
                    }
            }
        }
    }

    private fun saveWaterReportToNewList(listName: String) {
        uiState.value.loadedReportBundle?.water?.let { report ->
            viewModelScope.launch {
                waterReportsRepository.saveReportToNewList(listName, report)
                    .onSuccess { newList ->
                        _uiState.update {
                            it.copy(
                                waterReportsLists = (it.waterReportsLists + newList).toPersistentList()
                            )
                        }
                    }
            }
        }
    }
}