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
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.ui.components.buttons.TextButton
import diploma.project.eco_ar.core.ui.components.card.Card
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle

@Composable
fun SoilReportCard(
    modifier: Modifier = Modifier,
    report: SoilReport?,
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
                text = "Ґрунт",
                style = robotoTextStyle(20.sp, FontWeight.Bold),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "Координати: ${report.coordinates.first}, ${report.coordinates.second}",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "pH: %.1f".format(report.ph),
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark
            )
            Text(
                text = "Пісок: %.1f".format(report.sand) + "%",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Мул: %.1f".format(report.silt) + "%",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Глина: %.1f".format(report.clay) + "%",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Азот: %.1f".format(report.nitrogen) + "%",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Органічний вуглець: %.1f".format(report.organicCarbon) + "%",
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark,
                textAlign = TextAlign.Center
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