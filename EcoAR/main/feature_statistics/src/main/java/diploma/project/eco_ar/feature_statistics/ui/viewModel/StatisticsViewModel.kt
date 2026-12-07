package diploma.project.eco_ar.feature_statistics.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import diploma.project.eco_ar.core.data.repository.AirReportsRepository
import diploma.project.eco_ar.core.data.repository.SoilReportsRepository
import diploma.project.eco_ar.core.data.repository.WaterReportsRepository
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.feature_statistics.domain.DataTimeRange
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatisticsViewModel(
    private val airReportsRepository: AirReportsRepository,
    private val soilReportsRepository: SoilReportsRepository,
    private val waterReportsRepository: WaterReportsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    airLists = airReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf(),
                    soilLists = soilReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf(),
                    waterLists = waterReportsRepository.getReportsLists().getOrNull()?.toPersistentList() ?: persistentListOf()
                )
            }

            loadAndFilterReports(loadAirReports = true, loadSoilReports = true, loadWaterReports = true)
        }
    }

    fun onAction(action: StatisticsAction) {
        when (action) {
            is StatisticsAction.SetSuperInfoLayer -> setSuperInfoLayer(action.layer)
            is StatisticsAction.SetTimeRange -> setTimeRange(action.range)

            is StatisticsAction.SetAirReportsList -> setAirReportsList(action.index)
            is StatisticsAction.SetSoilReportsList -> setSoilReportsList(action.index)
            is StatisticsAction.SetWaterReportsList -> setWaterReportsList(action.index)

            StatisticsAction.RefreshData -> refreshData()
        }
    }

    private fun setSuperInfoLayer(layer: SuperInfoLayer) {
        _uiState.update {
            it.copy(
                superInfoLayer = layer
            )
        }

        loadAndFilterReports()
    }

    private fun setTimeRange(range: DataTimeRange) {
        _uiState.update {
            it.copy(
                timeRange = range
            )
        }

        loadAndFilterReports()
    }

    private fun setAirReportsList(index: Int) {
        _uiState.update {
            it.copy(
                airListIndex = index
            )
        }

        loadAndFilterAirReports()
    }

    private fun setSoilReportsList(index: Int) {
        _uiState.update {
            it.copy(
                soilListIndex = index
            )
        }

        loadAndFilterSoilReports()
    }

    private fun setWaterReportsList(index: Int) {
        _uiState.update {
            it.copy(
                waterListIndex = index
            )
        }

        loadAndFilterWaterReports()
    }

    private fun refreshData() {
        loadAndFilterReports()
    }

    private fun loadAndFilterReports(
        loadAirReports: Boolean = uiState.value.superInfoLayer == SuperInfoLayer.AIR,
        loadSoilReports: Boolean = uiState.value.superInfoLayer == SuperInfoLayer.SOIL,
        loadWaterReports: Boolean = uiState.value.superInfoLayer == SuperInfoLayer.WATER,
        shouldRetry: Boolean = true
    ) {
       if (loadAirReports) loadAndFilterAirReports(shouldRetry)
       if (loadSoilReports) loadAndFilterSoilReports(shouldRetry)
       if (loadWaterReports) loadAndFilterWaterReports(shouldRetry)
    }

    private fun loadAndFilterAirReports(shouldRetry: Boolean = true) {
        viewModelScope.launch {
            val reportsList = uiState.value.airLists.getOrNull(uiState.value.airListIndex) ?: return@launch

            _uiState.update {
                it.copy(
                    isLoadingData = true
                )
            }

            airReportsRepository.getReportsForList(reportsList.id)
                .onSuccess { reports ->
                    if (shouldRetry && reports.isEmpty()) {
                        loadAndFilterAirReports(false)
                        return@launch
                    }

                    val reports = when (uiState.value.timeRange) {
                        DataTimeRange.WEEK -> airReportsRepository.getLastWeekReports()
                        DataTimeRange.MONTH -> airReportsRepository.getLastMonthReports()
                        DataTimeRange.YEAR -> airReportsRepository.getLastYearReports()
                    }

                    _uiState.update { state ->
                        state.copy(
                            airReports = reports.toPersistentList()
                        )
                    }
                }

            _uiState.update {
                it.copy(
                    isLoadingData = false
                )
            }
        }
    }

    private fun loadAndFilterSoilReports(shouldRetry: Boolean = true) {
        viewModelScope.launch {
            val reportsList = uiState.value.soilLists.getOrNull(uiState.value.soilListIndex) ?: return@launch

            _uiState.update {
                it.copy(
                    isLoadingData = true
                )
            }

            soilReportsRepository.getReportsForList(reportsList.id)
                .onSuccess { reports ->
                    if (shouldRetry && reports.isEmpty()) {
                        loadAndFilterSoilReports(false)
                        return@launch
                    }

                    val reports = when (uiState.value.timeRange) {
                        DataTimeRange.WEEK -> soilReportsRepository.getLastWeekReports()
                        DataTimeRange.MONTH -> soilReportsRepository.getLastMonthReports()
                        DataTimeRange.YEAR -> soilReportsRepository.getLastYearReports()
                    }

                    _uiState.update { state ->
                        state.copy(
                            soilReports = reports.toPersistentList()
                        )
                    }
                }

            _uiState.update {
                it.copy(
                    isLoadingData = false
                )
            }
        }
    }

    private fun loadAndFilterWaterReports(shouldRetry: Boolean = true) {
        viewModelScope.launch {
            val reportsList = uiState.value.waterLists.getOrNull(uiState.value.waterListIndex) ?: return@launch

            _uiState.update {
                it.copy(
                    isLoadingData = true
                )
            }

            waterReportsRepository.getReportsForList(reportsList.id)
                .onSuccess { reports ->
                    if (shouldRetry && reports.isEmpty()) {
                        loadAndFilterWaterReports(false)
                        return@launch
                    }

                    val reports = when (uiState.value.timeRange) {
                        DataTimeRange.WEEK -> waterReportsRepository.getLastWeekReports()
                        DataTimeRange.MONTH -> waterReportsRepository.getLastMonthReports()
                        DataTimeRange.YEAR -> waterReportsRepository.getLastYearReports()
                    }

                    _uiState.update { state ->
                        state.copy(
                            waterReports = reports.toPersistentList()
                        )
                    }
                }

            _uiState.update {
                it.copy(
                    isLoadingData = false
                )
            }
        }
    }
}