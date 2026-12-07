package diploma.project.eco_ar.core.domain.model.recommendations

import androidx.compose.runtime.Immutable

@Immutable
data class Recommendation(
    val status: String,
    val title: String,
    val text: String
)
