package diploma.project.eco_ar.feature_ar.ui.viewModel.info

import diploma.project.eco_ar.core.domain.model.SuperInfoLayer

sealed interface InfoUiAction {
    data object NavigateBack : InfoUiAction
    data class NavigateToSaveReport(val toSaveType: SuperInfoLayer) : InfoUiAction
}