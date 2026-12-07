package diploma.project.eco_ar.feature_profile.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import diploma.project.eco_ar.core.R
import diploma.project.eco_ar.core.domain.model.reports.list.WaterReportsList
import diploma.project.eco_ar.core.ui.components.card.Card
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.interTextStyle
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle

@Composable
fun WaterReportsList(
    modifier: Modifier = Modifier,
    list: WaterReportsList,
    onLoadDataRequest: () -> Unit,
    onExportToCSV: () -> Unit,
    onExportToPDF: () -> Unit
) {
    val colorTheme = LocalColorTheme.current

    val reports by list.reports.collectAsStateWithLifecycle()

    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier,
        paddingValues = PaddingValues(vertical = 8.dp),
        onClick = {
            isExpanded = !isExpanded

            if (isExpanded && reports.isNullOrEmpty()) {
                onLoadDataRequest()
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = list.name,
                style = robotoTextStyle(20.sp, FontWeight.Bold),
                color = colorTheme.colorTextDark
            )
            Spacer(4.dp)
            Text(
                text = "•",
                style = robotoTextStyle(20.sp),
                color = colorTheme.colorTextDark
            )
            Spacer(4.dp)
            Text(
                text = if (list.reportsSize in 1..4) {
                    "${list.reportsSize} входження"
                } else {
                    "${list.reportsSize} входжень"
                },
                style = robotoTextStyle(20.sp),
                color = colorTheme.colorTextDark
            )
            Spacer(1f)
            if (isExpanded && reports.isNullOrEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = colorTheme.colorTextDark
                )
            } else {
                Image(
                    modifier = Modifier.size(20.dp),
                    imageVector = ImageVector.vectorResource(
                        id = if (isExpanded) {
                            R.drawable.icon_arrow_drop_up
                        } else {
                            R.drawable.icon_arrow_drop_down
                        }
                    ),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colorTheme.colorTextDark, BlendMode.SrcAtop)
                )
            }
        }
        if (isExpanded && !reports.isNullOrEmpty()) {
            Spacer(4.dp)
            reports?.forEachIndexed { index, report ->
                WaterReportCard(
                    modifier = Modifier.fillMaxWidth(),
                    index = index,
                    isLast = index == reports?.lastIndex,
                    report = report
                )
            }
            Spacer(8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(colorTheme.colorGreenMain, RoundedCornerShape(bottomEnd = 4.dp, bottomStart = 16.dp, topStart = 4.dp, topEnd = 4.dp))
                        .clip(RoundedCornerShape(bottomEnd = 4.dp, bottomStart = 16.dp, topStart = 4.dp, topEnd = 4.dp))
                        .clickable(
                            interactionSource = null,
                            indication = ripple(color = colorTheme.colorWhite),
                            enabled = !reports.isNullOrEmpty(),
                            onClick = onExportToCSV
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(diploma.project.eco_ar.feature_profile.R.string.export_to_csv),
                        style = interTextStyle(12.sp, FontWeight.Bold),
                        color = colorTheme.colorWhite
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(colorTheme.colorGreenMain, RoundedCornerShape(bottomEnd = 16.dp, bottomStart = 4.dp, topStart = 4.dp, topEnd = 4.dp))
                        .clip(RoundedCornerShape(bottomEnd = 16.dp, bottomStart = 4.dp, topStart = 4.dp, topEnd = 4.dp))
                        .clickable(
                            interactionSource = null,
                            indication = ripple(color = colorTheme.colorWhite),
                            enabled = !reports.isNullOrEmpty(),
                            onClick = onExportToPDF
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(diploma.project.eco_ar.feature_profile.R.string.export_to_pdf),
                        style = interTextStyle(12.sp, FontWeight.Bold),
                        color = colorTheme.colorWhite
                    )
                }
            }
        }
    }
}