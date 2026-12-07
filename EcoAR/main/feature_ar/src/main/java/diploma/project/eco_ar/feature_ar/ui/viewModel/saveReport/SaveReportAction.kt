package diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport

sealed interface SaveReportAction {
    data class SaveAirReport(val listId: String) : SaveReportAction
    data class SaveAirReportToNewList(val listName: String) : SaveReportAction
    data class SaveSoilReport(val listId: String) : SaveReportAction
    data class SaveSoilReportToNewList(val listName: String) : SaveReportAction
    data class SaveWaterReport(val listId: String) : SaveReportAction
    data class SaveWaterReportToNewList(val listName: String) : SaveReportAction
}