package diploma.project.eco_ar.feature_statistics.ui.viewModel

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.list.ReportsList
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import diploma.project.eco_ar.feature_statistics.domain.DataTimeRange
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class StatisticsUiState(
    // COMMON
    val timeRange: DataTimeRange = DataTimeRange.WEEK,
    val superInfoLayer: SuperInfoLayer = SuperInfoLayer.AIR,
    val isLoadingData: Boolean = true,
    // AIR
    val airListIndex: Int = 0,
    val airLists: ImmutableList<ReportsList> = persistentListOf(),
    val airReports: ImmutableList<AirReport> = persistentListOf(),
    // SOIL
    val soilListIndex: Int = 0,
    val soilLists: ImmutableList<ReportsList> = persistentListOf(),
    val soilReports: ImmutableList<SoilReport> = persistentListOf(),
    // WATER
    val waterListIndex: Int = 0,
    val waterLists: ImmutableList<ReportsList> = persistentListOf(),
    val waterReports: ImmutableList<WaterReport> = persistentListOf()
)
