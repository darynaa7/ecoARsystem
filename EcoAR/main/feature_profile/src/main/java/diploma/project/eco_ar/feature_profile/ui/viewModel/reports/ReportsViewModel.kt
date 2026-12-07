package diploma.project.eco_ar.feature_profile.ui.viewModel.reports

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import diploma.project.eco_ar.core.data.repository.AirReportsRepository
import diploma.project.eco_ar.core.data.repository.SoilReportsRepository
import diploma.project.eco_ar.core.data.repository.WaterReportsRepository
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.domain.model.reports.list.AirReportsList
import diploma.project.eco_ar.core.domain.model.reports.list.SoilReportsList
import diploma.project.eco_ar.core.domain.model.reports.list.WaterReportsList
import diploma.project.eco_ar.feature_profile.domain.export.CSVReportsExporter
import diploma.project.eco_ar.feature_profile.domain.export.PDFReportsExporter
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReportsViewModel(
    reportsType: SuperInfoLayer,
    private val airReportsRepository: AirReportsRepository,
    private val soilReportsRepository: SoilReportsRepository,
    private val waterReportsRepository: WaterReportsRepository,
    private val csvReportsExporter: CSVReportsExporter,
    private val pdfReportsExporter: PDFReportsExporter
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState(reportsType = reportsType))
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ReportsEvent>()
    val events = _events.receiveAsFlow()

    init {
        when (uiState.value.reportsType) {
            SuperInfoLayer.AIR -> {
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            loadingAirLists = true
                        )
                    }

                    airReportsRepository.getReportsLists()
                        .onSuccess { lists ->
                            _uiState.update {
                                it.copy(
                                    airLists = lists
                                        .map { list -> AirReportsList(list.id, list.name, list.reportsSize) }
                                        .toImmutableList()
                                )
                            }
                        }

                    _uiState.update {
                        it.copy(
                            loadingAirLists = false
                        )
                    }
                }
            }
            SuperInfoLayer.SOIL -> {
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            loadingSoilLists = true
                        )
                    }

                    soilReportsRepository.getReportsLists()
                        .onSuccess { lists ->
                            _uiState.update {
                                it.copy(
                                    soilLists = lists
                                        .map { list -> SoilReportsList(list.id, list.name, list.reportsSize) }
                                        .toImmutableList()
                                )
                            }
                        }

                    _uiState.update {
                        it.copy(
                            loadingSoilLists = false
                        )
                    }
                }
            }
            SuperInfoLayer.WATER -> {
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            loadingWaterLists = true
                        )
                    }

                    waterReportsRepository.getReportsLists()
                        .onSuccess { lists ->
                            _uiState.update {
                                it.copy(
                                    waterLists = lists
                                        .map { list -> WaterReportsList(list.id, list.name, list.reportsSize) }
                                        .toImmutableList()
                                )
                            }
                        }

                    _uiState.update {
                        it.copy(
                            loadingWaterLists = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: ReportsAction) {
        when (action) {
            is ReportsAction.LoadReportsForList -> loadReportsForList(action.listId)

            is ReportsAction.ExportToCSV -> exportToCSV(action.context, action.listId)
            is ReportsAction.ExportToPDF -> exportAirReportsToPDF(action.context, action.listId)
        }
    }

    private fun loadReportsForList(listId: String) {
        when (uiState.value.reportsType) {
            SuperInfoLayer.AIR -> {
                uiState.value.airLists.find { it.id == listId }?.let { list ->
                    viewModelScope.launch {
                        list.loadReports(airReportsRepository.getReportsForList(listId).getOrNull())
                    }
                }
            }
            SuperInfoLayer.SOIL -> {
                uiState.value.soilLists.find { it.id == listId }?.let { list ->
                    viewModelScope.launch {
                        list.loadReports(soilReportsRepository.getReportsForList(listId).getOrNull())
                    }
                }
            }
            SuperInfoLayer.WATER -> {
                uiState.value.waterLists.find { it.id == listId }?.let { list ->
                    viewModelScope.launch {
                        list.loadReports(waterReportsRepository.getReportsForList(listId).getOrNull())
                    }
                }
            }
        }
    }

    private fun exportAirReportsToPDF(context: Context, listId: String) {
        when (uiState.value.reportsType) {
            SuperInfoLayer.AIR -> {
                pdfReportsExporter.exportAirToPDF(
                    context = context,
                    reports = uiState.value.airLists.find { it.id == listId }?.reports?.value ?: return,
                    onError = { e ->
                        _events.trySend(ReportsEvent.ExportToPDFFailure(e.message))
                    }
                )
            }
            SuperInfoLayer.SOIL -> {
                pdfReportsExporter.exportSoilToPDF(
                    context = context,
                    reports = uiState.value.soilLists.find { it.id == listId }?.reports?.value ?: return,
                    onError = { e ->
                        _events.trySend(ReportsEvent.ExportToPDFFailure(e.message))
                    }
                )
            }
            SuperInfoLayer.WATER -> {
                pdfReportsExporter.exportWaterToPDF(
                    context = context,
                    reports = uiState.value.waterLists.find { it.id == listId }?.reports?.value ?: return,
                    onError = { e ->
                        _events.trySend(ReportsEvent.ExportToPDFFailure(e.message))
                    }
                )
            }
        }
    }

    private fun exportToCSV(context: Context, listId: String) {
        when (uiState.value.reportsType) {
            SuperInfoLayer.AIR -> {
                csvReportsExporter.exportAirToCSV(
                    context = context,
                    reports = uiState.value.airLists.find { it.id == listId }?.reports?.value ?: return,
                    onError = { e ->
                        _events.trySend(ReportsEvent.ExportToCSVFailure(e.message))
                    }
                )
            }
            SuperInfoLayer.SOIL -> {
                csvReportsExporter.exportSoilToCSV(
                    context = context,
                    reports = uiState.value.soilLists.find { it.id == listId }?.reports?.value ?: return,
                    onError = { e ->
                        _events.trySend(ReportsEvent.ExportToCSVFailure(e.message))
                    }
                )
            }
            SuperInfoLayer.WATER -> {
                csvReportsExporter.exportWaterToCSV(
                    context = context,
                    reports = uiState.value.waterLists.find { it.id == listId }?.reports?.value ?: return,
                    onError = { e ->
                        _events.trySend(ReportsEvent.ExportToCSVFailure(e.message))
                    }
                )
            }
        }
    }
}