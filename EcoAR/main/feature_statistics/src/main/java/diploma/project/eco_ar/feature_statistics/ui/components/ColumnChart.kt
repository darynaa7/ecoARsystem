package diploma.project.eco_ar.feature_statistics.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import diploma.project.eco_ar.feature_statistics.domain.XAxisValue
import diploma.project.eco_ar.feature_statistics.domain.YAxisValue
import kotlinx.collections.immutable.ImmutableList

@Composable
fun ColumnChart(
    modifier: Modifier = Modifier,
    yAxisTitle: String,
    xAxisTitle: String,
    yAxisValues: ImmutableList<YAxisValue>,
    xAxisValues: ImmutableList<XAxisValue>,
    textColor: Color = Color.Black,
    columnColor: Color
) {
    val titleTextStyle = robotoTextStyle(16.sp)
    val defaultTextStyle = robotoTextStyle(12.sp)
    val smallerTextStyle = robotoTextStyle(10.sp)
    val evenSmallerTextStyle = robotoTextStyle(8.sp)

    val textMeasurer = rememberTextMeasurer()
    val yAxisTextLayout = textMeasurer.measure(
        text = yAxisTitle,
        style = titleTextStyle
    )
    val xAxisTextLayout = textMeasurer.measure(
        text = xAxisTitle,
        style = titleTextStyle
    )

    val data = remember(xAxisValues, yAxisValues) { xAxisValues.zip(yAxisValues) }
    if (data.isEmpty()) return

    val heightPaddingValue = 1.2f
    val minYValue = remember(data) { data.minOf { it.second.value * heightPaddingValue } }
    val maxYValue = remember(data) { data.maxOf { it.second.value * heightPaddingValue } }

    val dataTextLayouts = remember(data) {
        data.map { (x, y) ->
            Pair(
                textMeasurer.measure(
                    text = x.label,
                    style = if (xAxisValues.size > 20) evenSmallerTextStyle else defaultTextStyle
                ),
                textMeasurer.measure(
                    text = y.label,
                    style = if (xAxisValues.size > 20) smallerTextStyle else defaultTextStyle
                )
            )
        }
    }

    Canvas(
        modifier = modifier.height(240.dp)
    ) {
        val leftTextsArea = Size(size.width * 0.08f, size.height * 0.9f)
        val bottomTextsArea = Size(size.width * 0.9f, size.height * 0.1f)

        val columnsDrawableHeight = size.height - bottomTextsArea.height - xAxisTextLayout.size.height * 1.5f
        val maxLength = if (minYValue < 0) maxYValue - minYValue else maxYValue
        val xAxisLineYPos = (columnsDrawableHeight * maxYValue / maxLength).coerceIn(0f, columnsDrawableHeight)

        // Background
        drawRoundRect(
            color = columnColor,
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            alpha = 0.1f,
        )

        inset(
            left = 0f,
            top = xAxisTextLayout.size.height * 1.5f,
            right = 0f,
            bottom = 0f
        ) {
            // Data and Data Texts
            inset(
                left = leftTextsArea.width * 1.25f,
                top = 0f,
                right = leftTextsArea.width * 0.25f,
                bottom = 0f
            ) {
                val columnWidth = size.width / (data.size + 1)
                val columnHorizontalPadding = columnWidth / data.size / 2f

                data.forEachIndexed { index, (x, y) ->
                    val columnHeight = columnsDrawableHeight / heightPaddingValue * y.value / maxLength
                    val columnX = columnHorizontalPadding + index * (columnHorizontalPadding * 2f + columnWidth)

                    val xTextLayout = dataTextLayouts[index].first
                    val yTextLayout = dataTextLayouts[index].second

                    val xTextPosition = Offset(
                        x = columnX + columnWidth / 2f - xTextLayout.size.width / 2f,
                        y = size.height - bottomTextsArea.height / 2f - xTextLayout.size.height / 2f
                    )
                    val yTextPosition = Offset(
                        x = columnX + columnWidth / 2f - yTextLayout.size.width / 2f,
                        y = xAxisLineYPos - columnHeight - (if (y.value >= 0f) yTextLayout.size.height * 1.2f else -yTextLayout.size.height * 0.2f)
                    )

                    drawRect(
                        color = columnColor,
                        topLeft = Offset(
                            x = columnX,
                            y = xAxisLineYPos - columnHeight
                        ),
                        size = Size(
                            width = columnWidth,
                            height = columnHeight
                        )
                    )

                    if (x.value != 0f) {
                        drawText(
                            textLayoutResult = xTextLayout,
                            topLeft = xTextPosition,
                            color = textColor
                        )
                    }
                    if (y.value != 0f) {
                        val shouldRotate = when {
                            xAxisValues.size < 12 && y.label.replace("-", "").length > 6 -> true
                            xAxisValues.size == 12 && y.label.replace("-", "").length > 4 -> true
                            xAxisValues.size > 12 && y.label.replace("-", "").length > 1 -> true
                            else -> false
                        }

                        if (shouldRotate) {
                            translate(
                                top = if (y.value > 0f) {
                                    -yTextLayout.size.width / 2f + 12f
                                } else {
                                    yTextLayout.size.width / 2f - 12f
                                },
                            ) {
                                rotate(
                                    degrees = -90f,
                                    pivot = Offset(
                                        x = yTextPosition.x + yTextLayout.size.width / 2f,
                                        y = yTextPosition.y + yTextLayout.size.height / 2f
                                    )
                                ) {
                                    drawText(
                                        textLayoutResult = yTextLayout,
                                        topLeft = yTextPosition,
                                        color = textColor
                                    )
                                }
                            }
                        } else {
                            drawText(
                                textLayoutResult = yTextLayout,
                                topLeft = yTextPosition,
                                color = textColor
                            )
                        }
                    }
                }
            }

            // Axis Lines
            // Y
            drawLine(
                color = textColor,
                start = Offset(leftTextsArea.width, -yAxisTextLayout.size.height * 1.5f),
                end = Offset(leftTextsArea.width, size.height),
                strokeWidth = 3f
            )
            // X - Columns are based on it
            drawLine(
                color = textColor,
                start = Offset(leftTextsArea.width, xAxisLineYPos),
                end = Offset(size.width, xAxisLineYPos),
                strokeWidth = 3f
            )
            // X
            drawLine(
                color = textColor,
                start = Offset(0f, size.height - bottomTextsArea.height),
                end = Offset(size.width, size.height - bottomTextsArea.height),
                strokeWidth = 3f
            )

            // Axis Texts
            // Y
            rotate(
                degrees = -90f,
                pivot = leftTextsArea.center - Offset(0f, bottomTextsArea.height)
            ) {
                drawText(
                    textLayoutResult = yAxisTextLayout,
                    topLeft = Offset(
                        x = leftTextsArea.width / 2f - yAxisTextLayout.size.width / 2f,
                        y = leftTextsArea.height / 2f - yAxisTextLayout.size.height / 2f - bottomTextsArea.height
                    ),
                    color = textColor
                )
            }
            // X
            drawText(
                textLayoutResult = xAxisTextLayout,
                topLeft = Offset(
                    x = leftTextsArea.width + bottomTextsArea.width / 2f - xAxisTextLayout.size.width / 2f,
                    y = -xAxisTextLayout.size.height * 1.15f
                ),
                color = textColor
            )
        }
    }
}