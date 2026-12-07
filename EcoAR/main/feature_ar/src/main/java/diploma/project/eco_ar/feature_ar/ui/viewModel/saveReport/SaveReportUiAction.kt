package diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport

sealed interface SaveReportUiAction {
    data object NavigateBack : SaveReportUiAction
}