package diploma.project.eco_ar.feature_home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.domain.model.recommendations.Recommendation
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import diploma.project.eco_ar.core.ui.components.card.Card
import diploma.project.eco_ar.core.ui.components.miscellaneous.LoadingText
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import diploma.project.eco_ar.feature_home.R

@Composable
fun WaterReport(
    modifier: Modifier = Modifier,
    report: WaterReport? = null,
    recommendation: Recommendation? = null,
    onGetRecommendations: () -> Unit
) {
    if (report == null) return

    val colorTheme = LocalColorTheme.current

    val riskFactors = remember(report) {
        listOf(
            "Індекс ризику: ${report.riskIndex}",
            "Промислові зони: ${report.industrialAreas ?: 0}",
            "Очисні споруди: ${report.wastewaterPlants ?: 0}",
            "Сміттєзвалища: ${report.landfills ?: 0}",
            "Автозаправки: ${report.fuelStations ?: 0}",
            "Сільськогосподарські угіддя: ${report.farmlandAreas ?: 0}"
        )
    }

    var isRecommendationsShown by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = report.waterName ?: "Водойма",
                        style = robotoTextStyle(24.sp, FontWeight.Bold),
                        color = colorTheme.colorTextDark
                    )
                    Text(
                        modifier = Modifier
                            .background(report.condition.backgroundColor, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        text = report.condition.toString(),
                        style = robotoTextStyle(16.sp),
                        color = report.condition.contentColor
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${report.score ?: 0}",
                        style = robotoTextStyle(32.sp, FontWeight.Bold),
                        color = colorTheme.colorTextDark
                    )
                    Text(
                        text = "Оцінка",
                        style = robotoTextStyle(16.sp),
                        color = colorTheme.colorTextDark,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(16.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Тепло, °C",
                        style = robotoTextStyle(12.sp),
                        color = colorTheme.colorTextDark
                    )
                    Text(
                        text = "%.2f".format(report.avgMaxTemp7d),
                        style = robotoTextStyle(28.sp),
                        color = colorTheme.colorTextDark
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Опади",
                        style = robotoTextStyle(12.sp),
                        color = colorTheme.colorTextDark
                    )
                    Text(
                        text = "${report.rain3d} мм",
                        style = robotoTextStyle(28.sp),
                        color = colorTheme.colorTextDark
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Відстань",
                        style = robotoTextStyle(12.sp),
                        color = colorTheme.colorTextDark
                    )
                    Text(
                        text = "%.2f км".format(report.distanceKm),
                        style = robotoTextStyle(28.sp),
                        color = colorTheme.colorTextDark
                    )
                }
            }
            Spacer(16.dp)
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "Інфраструктура та ризики",
                style = robotoTextStyle(20.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Spacer(8.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                riskFactors.forEach { factor ->
                    Text(
                        text = factor,
                        style = robotoTextStyle(16.sp),
                        color = colorTheme.colorTextDark
                    )
                }
            }
            Spacer(16.dp)

            if (isRecommendationsShown) {
                if (recommendation == null) {
                    LoadingText(
                        modifier = Modifier.fillMaxWidth(),
                        style = robotoTextStyle(20.sp)
                    )
                } else {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.recommendations),
                        style = robotoTextStyle(20.sp),
                        color = colorTheme.colorTextDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(8.dp)
                    Text(
                        text = "Статус: ${recommendation.title}",
                        style = robotoTextStyle(16.sp),
                        color = colorTheme.colorTextDark
                    )
                    Spacer(8.dp)
                    Text(
                        text = "Опис: ${recommendation.text}",
                        style = robotoTextStyle(16.sp),
                        color = colorTheme.colorTextDark
                    )
                }
            } else {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = null,
                            indication = ripple(color = colorTheme.colorTextDark),
                            onClick = {
                                if (!isRecommendationsShown) {
                                    onGetRecommendations()
                                    isRecommendationsShown = true
                                }
                            }
                        )
                        .padding(vertical = 4.dp),
                    text = "Отримати рекомендації",
                    style = robotoTextStyle(24.sp),
                    color = colorTheme.colorTextDark,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}