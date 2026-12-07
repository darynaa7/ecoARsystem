package diploma.project.eco_ar.feature_ar.ui.viewModel.ar

import android.content.Context
import diploma.project.eco_ar.feature_ar.domain.InfoLayer

sealed interface ARAction {
    data class FetchReport(val context: Context) : ARAction
    data class SetInfoLayer(val layer: InfoLayer) : ARAction

    data class SaveAirReport(val listId: String) : ARAction
    data class SaveAirReportToNewList(val listName: String) : ARAction
    data class SaveSoilReport(val listId: String) : ARAction
    data class SaveSoilReportToNewList(val listName: String) : ARAction
    data class SaveWaterReport(val listId: String) : ARAction
    data class SaveWaterReportToNewList(val listName: String) : ARAction
}