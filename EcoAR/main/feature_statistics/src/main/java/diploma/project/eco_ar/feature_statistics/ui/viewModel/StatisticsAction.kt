package diploma.project.eco_ar.feature_statistics.ui.viewModel

import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.feature_statistics.domain.DataTimeRange

sealed interface StatisticsAction {
    data class SetSuperInfoLayer(val layer: SuperInfoLayer) : StatisticsAction
    data class SetTimeRange(val range: DataTimeRange) : StatisticsAction

    data class SetAirReportsList(val index: Int) : StatisticsAction
    data class SetSoilReportsList(val index: Int) : StatisticsAction
    data class SetWaterReportsList(val index: Int) : StatisticsAction

    data object RefreshData : StatisticsAction
}