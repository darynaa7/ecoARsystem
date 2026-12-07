package diploma.project.eco_ar.feature_ar.ui.viewModel.ar

sealed interface ARUiAction {
    data object NavigateBack : ARUiAction
    data object NavigateToInfo : ARUiAction
}