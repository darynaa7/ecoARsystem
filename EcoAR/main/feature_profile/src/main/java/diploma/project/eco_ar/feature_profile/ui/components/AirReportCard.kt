package diploma.project.eco_ar.feature_profile.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.R
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle

// TODO extract string resources

@Composable
fun AirReportCard(
    modifier: Modifier = Modifier,
    index: Int,
    isLast: Boolean,
    report: AirReport
) {
    val colorTheme = LocalColorTheme.current

    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clickable(
                interactionSource = null,
                indication = ripple(color = colorTheme.colorTextDark),
                onClick = {
                    isExpanded = !isExpanded
                }
            )
            .drawBehind {
                val strokeWidth = 1.25.dp.toPx()
                val lineHeight = 10.dp.toPx()

                val topPadding = 14.dp.toPx()
                val endPadding = 18.dp.toPx()

                drawLine(
                    color = colorTheme.colorTextDark,
                    start = Offset(size.width - endPadding, 0f),
                    end = Offset(size.width - endPadding, if (isLast) topPadding else size.height),
                    strokeWidth = strokeWidth
                )
                drawLine(
                    color = colorTheme.colorTextDark,
                    start = Offset(size.width - endPadding, topPadding),
                    end = Offset(size.width - endPadding - lineHeight, topPadding),
                    strokeWidth = strokeWidth
                )
            }
            .padding(start = 8.dp, top = 4.dp, end = 28.dp, bottom = 4.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Запис №${index + 1}")
                    }
                    append(" • ")
                    append("(${report.coordinates.first}; ${report.coordinates.second})")
                },
                style = robotoTextStyle(16.sp),
                color = colorTheme.colorTextDark
            )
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
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Темп: ")
                        }
                        append("${report.temperature}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Вол: ")
                        }
                        append("${report.humidity}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Тиск: ")
                        }
                        append("${report.pressure}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Віт: ")
                        }
                        append("${report.windSpeed} м/с, ${report.windDegrees}°")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("AQI: ")
                        }
                        append("${report.aqi}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("PM2.5: ")
                        }
                        append("${report.pm2point5}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {

                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("PM10: ")
                        }
                        append("${report.pm10}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("NO₂: ")
                        }
                        append("${report.no2}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("O₃: ")
                        }
                        append("${report.o3}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("CO: ")
                        }
                        append("${report.co}")
                    },
                    style = robotoTextStyle(11.sp),
                    color = colorTheme.colorTextDark
                )
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Дата та час: ")
                    }
                    append(report.dateTimeFormatted())
                },
                style = robotoTextStyle(11.sp),
                color = colorTheme.colorTextDark
            )
        }
    }
}