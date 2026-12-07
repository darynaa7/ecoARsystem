package diploma.project.eco_ar.core.domain.model.recommendations

import androidx.compose.runtime.Immutable

@Immutable
data class RecommendationBundle(
    val air: Recommendation,
    val soil: Recommendation,
    val water: Recommendation
)
