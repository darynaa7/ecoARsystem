package diploma.project.eco_ar.feature_profile.ui.viewModel.reports

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.domain.model.reports.list.AirReportsList
import diploma.project.eco_ar.core.domain.model.reports.list.SoilReportsList
import diploma.project.eco_ar.core.domain.model.reports.list.WaterReportsList
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ReportsUiState(
    // COMMON
    val reportsType: SuperInfoLayer,
    // AIR
    val loadingAirLists: Boolean = false,
    val airLists: ImmutableList<AirReportsList> = persistentListOf(),
    // SOIL
    val loadingSoilLists: Boolean = false,
    val soilLists: ImmutableList<SoilReportsList> = persistentListOf(),
    // WATER
    val loadingWaterLists: Boolean = false,
    val waterLists: ImmutableList<WaterReportsList> = persistentListOf()
)