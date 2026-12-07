package diploma.project.eco_ar.feature_home.ui.viewModel

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.recommendations.Recommendation
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.domain.model.reports.WaterReport

@Immutable
data class HomeUiState(
    val airReport: AirReport? = null,
    val airRecommendation: Recommendation? = null,
    val soilReport: SoilReport? = null,
    val soilRecommendation: Recommendation? = null,
    val waterReport: WaterReport? = null,
    val waterRecommendation: Recommendation? = null
)
