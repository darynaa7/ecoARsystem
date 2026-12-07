package diploma.project.eco_ar.core.data.mappers

import diploma.project.eco_ar.core.data.remote.dto.responses.RecommendationBundleForLocationResponseDTO
import diploma.project.eco_ar.core.domain.model.recommendations.Recommendation
import diploma.project.eco_ar.core.domain.model.recommendations.RecommendationBundle

class RecommendationsMapper {

    fun bundleDtoToBundleModel(dto: RecommendationBundleForLocationResponseDTO): RecommendationBundle {
        val air = dto.air
        val soil = dto.soil
        val water = dto.water

        return RecommendationBundle(
            air = Recommendation(
                status = air.status,
                title = air.title,
                text = air.text
            ),
            soil = Recommendation(
                status = soil.status,
                title = soil.title,
                text = soil.text
            ),
            water = Recommendation(
                status = water.status,
                title = water.title,
                text = water.text
            )
        )
    }
}