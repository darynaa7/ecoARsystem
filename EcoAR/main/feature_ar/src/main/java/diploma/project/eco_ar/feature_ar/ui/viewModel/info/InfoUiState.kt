package diploma.project.eco_ar.feature_ar.ui.viewModel.info

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.reports.ReportBundle

@Immutable
data class InfoUiState(
    val loadedReportBundle: ReportBundle? = null
)
