package diploma.project.eco_ar.feature_ar.ui.viewModel.ar

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.reports.ReportBundle
import diploma.project.eco_ar.core.domain.model.reports.list.ReportsList
import diploma.project.eco_ar.feature_ar.domain.InfoLayer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ARUiState(
    val infoLayer: InfoLayer = InfoLayer.A_TEMPERATURE,
    val displayedValue: Float? = null,
    val loadedReportBundle: ReportBundle? = null,
    val airReportsLists: ImmutableList<ReportsList> = persistentListOf(),
    val soilReportsLists: ImmutableList<ReportsList> = persistentListOf(),
    val waterReportsLists: ImmutableList<ReportsList> = persistentListOf()
)
