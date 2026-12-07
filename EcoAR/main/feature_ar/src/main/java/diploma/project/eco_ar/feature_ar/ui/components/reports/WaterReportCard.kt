package diploma.project.eco_ar.feature_ar.ui.components.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import diploma.project.eco_ar.core.ui.components.buttons.TextButton
import diploma.project.eco_ar.core.ui.components.card.Card
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle

@Composable
fun WaterReportCard(
    modifier: Modifier = Modifier,
    report: WaterReport?,
    onSaveReport: () -> Unit
) {
    if (report == null) return

    val colorTheme = LocalColorTheme.current

    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = report.waterName ?: "Водойма",
                style = robotoTextStyle(20.sp, FontWeight.Bold),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "Координати: ${report.coordinates.first}, ${report.coordinates.second}",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "Оцінка (Score): ${report.score ?: "N/A"}",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "Індекс ризику: ${report.riskIndex}",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Температура (7д): %.1f °C".format(report.avgMaxTemp7d),
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Опади (3д): %.1f мм".format(report.rain3d),
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Відстань: %.1f км".format(report.distanceKm),
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Промислові зони: ${report.industrialAreas ?: 0} | Сміттєзвалища: ${report.landfills ?: 0}",
                style = robotoTextStyle(14.sp),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "Дата та час: ${report.dateTimeFormatted()}",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark
            )
            Spacer(8.dp)
            TextButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                text = "Зберегти у звіт",
                onClick = onSaveReport
            )
        }
    }
}