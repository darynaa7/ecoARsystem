package diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.domain.model.reports.ReportBundle
import diploma.project.eco_ar.core.domain.model.reports.list.ReportsList
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class SaveReportUiState(
    val toSaveType: SuperInfoLayer,
    val loadedReportBundle: ReportBundle? = null,
    val isLoadingAirReportsLists: Boolean = true,
    val airReportsLists: ImmutableList<ReportsList> = persistentListOf(),
    val isLoadingSoilReportsLists: Boolean = true,
    val soilReportsLists: ImmutableList<ReportsList> = persistentListOf(),
    val isLoadingWaterReportsLists: Boolean = true,
    val waterReportsLists: ImmutableList<ReportsList> = persistentListOf()
)
