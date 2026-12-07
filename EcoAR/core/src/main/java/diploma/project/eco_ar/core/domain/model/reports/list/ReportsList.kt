package diploma.project.eco_ar.core.domain.model.reports.list

import androidx.compose.runtime.Immutable

@Immutable
data class ReportsList(
    val id: String,
    val name: String,
    val reportsSize: Int
)