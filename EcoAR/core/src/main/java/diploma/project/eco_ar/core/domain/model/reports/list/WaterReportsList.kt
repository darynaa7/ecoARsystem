package diploma.project.eco_ar.core.domain.model.reports.list

import androidx.compose.runtime.Stable
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Stable
data class WaterReportsList(
    val id: String,
    val name: String,
    val reportsSize: Int
) {
    private val _reports = MutableStateFlow<List<WaterReport>?>(null)
    val reports = _reports.asStateFlow()

    fun loadReports(reports: List<WaterReport>?) {
        _reports.update { reports }
    }
}