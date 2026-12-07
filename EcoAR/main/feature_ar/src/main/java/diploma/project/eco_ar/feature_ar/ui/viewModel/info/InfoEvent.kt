package diploma.project.eco_ar.feature_ar.ui.viewModel.info

sealed interface InfoEvent {
    data class FetchReportFailure(val message: String? = null) : InfoEvent
}