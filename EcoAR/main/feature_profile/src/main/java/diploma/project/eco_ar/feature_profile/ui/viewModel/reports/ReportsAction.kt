package diploma.project.eco_ar.feature_profile.ui.viewModel.reports

import android.content.Context

sealed interface ReportsAction {
    data class LoadReportsForList(val listId: String) : ReportsAction

    data class ExportToCSV(val context: Context, val listId: String) : ReportsAction
    data class ExportToPDF(val context: Context, val listId: String) : ReportsAction
}