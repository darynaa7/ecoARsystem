package diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport

sealed interface SaveReportEvent {
    data class FetchReportFailure(val message: String? = null) : SaveReportEvent

    data class ReportSaveFailure(val message: String? = null) : SaveReportEvent
    data object ReportSaveSuccess : SaveReportEvent
}