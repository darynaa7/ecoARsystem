package diploma.project.eco_ar.feature_statistics.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.ui.components.card.Card
import diploma.project.eco_ar.core.ui.components.card.SelectionCard
import diploma.project.eco_ar.core.ui.components.miscellaneous.BoxScreen
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.components.miscellaneous.SpacerStatusBar
import diploma.project.eco_ar.core.ui.components.topBar.TopBar
import diploma.project.eco_ar.core.ui.modifier.shadow
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import diploma.project.eco_ar.feature_statistics.R
import diploma.project.eco_ar.feature_statistics.domain.AirReportInfo
import diploma.project.eco_ar.feature_statistics.domain.DataTimeRange
import diploma.project.eco_ar.feature_statistics.domain.SoilReportInfo
import diploma.project.eco_ar.feature_statistics.domain.WaterReportInfo
import diploma.project.eco_ar.feature_statistics.domain.XAxisValue.Companion.getXAxisValues
import diploma.project.eco_ar.feature_statistics.domain.YAxisValue.Companion.getYAxisValues
import diploma.project.eco_ar.feature_statistics.ui.components.ColumnChart
import diploma.project.eco_ar.feature_statistics.ui.viewModel.StatisticsAction
import diploma.project.eco_ar.feature_statistics.ui.viewModel.StatisticsUiState

// TODO export resources

@Composable
fun StatisticsScreen(
    uiState: StatisticsUiState,
    onAction: (StatisticsAction) -> Unit
) {
    val colorTheme = LocalColorTheme.current

    val pullToRefreshState = rememberPullToRefreshState()

    val xAxisValues = remember(uiState.timeRange) { getXAxisValues(uiState.timeRange) }

    val daysString = stringResource(R.string.days)
    val monthsString = stringResource(R.string.months)
    val xTitle = remember(uiState.timeRange) {
        when (uiState.timeRange) {
            DataTimeRange.WEEK -> daysString
            DataTimeRange.MONTH -> daysString
            DataTimeRange.YEAR -> monthsString
        }
    }

    BoxScreen {
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            state = pullToRefreshState,
            isRefreshing = uiState.isLoadingData,
            onRefresh = {
                onAction(StatisticsAction.RefreshData)
            },
            indicator = {
                Indicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    state = pullToRefreshState,
                    isRefreshing = uiState.isLoadingData,
                    color = colorTheme.colorTextDark,
                    containerColor = colorTheme.colorWhite
                )
            }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 56.dp, end = 16.dp, bottom = 124.dp + 20.dp + 40.dp + 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    SpacerStatusBar()
                }
                when (uiState.superInfoLayer) {
                    SuperInfoLayer.AIR -> {
                        if (uiState.airReports.isEmpty()) {
                            item(
                                key = "Data is absent"
                            ) {
                                Text(
                                    modifier = Modifier
                                        .padding(top = 48.dp)
                                        .animateItem(),
                                    text = stringResource(R.string.data_is_absent),
                                    style = robotoTextStyle(20.sp, FontWeight.Normal),
                                    color = colorTheme.colorTextDark
                                )
                            }
                        } else {
                            item(
                                key = "air_stats_1"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.temperature),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.TEMPERATURE, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorTemperatures
                                )
                            }
                            item(
                                key = "air_stats_2"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.humidity),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.HUMIDITY, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorHumidities
                                )
                            }
                            item(
                                key = "air_stats_3"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.pressure),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.PRESSURE, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorPressures
                                )
                            }
                            item(
                                key = "air_stats_4"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.wind_speed),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.WIND_SPEED, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorWindSpeeds
                                )
                            }
                            item(
                                key = "air_stats_5"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.wind_direction),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.WIND_DEGREE, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorWindDegrees
                                )
                            }
                            item(
                                key = "air_stats_6"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.air_quality_index),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.AQI, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorAQIs
                                )
                            }
                            item(
                                key = "air_stats_7"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.small_dust),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.PM2_5, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorPM2point5s
                                )
                            }
                            item(
                                key = "air_stats_8"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.dust),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.PM10, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorPM10s
                                )
                            }
                            item(
                                key = "air_stats_9"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.nitrogen),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.NO2, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorNO2s
                                )
                            }
                            item(
                                key = "air_stats_10"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.ozone),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.O3, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorO3s
                                )
                            }
                            item(
                                key = "air_stats_11"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = stringResource(R.string.co),
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.airReports) { getYAxisValues(AirReportInfo.CO, uiState.airReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorCOs
                                )
                            }
                        }
                    }
                    SuperInfoLayer.SOIL -> {
                        if (uiState.soilReports.isEmpty()) {
                            item(
                                key = "Data is absent"
                            ) {
                                Text(
                                    modifier = Modifier
                                        .padding(top = 48.dp)
                                        .animateItem(),
                                    text = stringResource(R.string.data_is_absent),
                                    style = robotoTextStyle(20.sp, FontWeight.Normal),
                                    color = colorTheme.colorTextDark
                                )
                            }
                        } else {
                            item(
                                key = "soil_stats_1"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "PH",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.soilReports) { getYAxisValues(SoilReportInfo.PH, uiState.soilReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorPhs
                                )
                            }
                            item(
                                key = "soil_stats_2"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Глина",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.soilReports) { getYAxisValues(SoilReportInfo.CLAY, uiState.soilReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorClays
                                )
                            }
                            item(
                                key = "soil_stats_3"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Азот",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.soilReports) { getYAxisValues(SoilReportInfo.NITROGEN, uiState.soilReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorNitrogen
                                )
                            }
                            item(
                                key = "soil_stats_4"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Органічний вуглець",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.soilReports) { getYAxisValues(SoilReportInfo.ORGANIC_CARBON, uiState.soilReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorOrganic
                                )
                            }
                            item(
                                key = "soil_stats_5"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Пісок",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.soilReports) { getYAxisValues(SoilReportInfo.SAND, uiState.soilReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorSands
                                )
                            }
                            item(
                                key = "soil_stats_6"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Мул",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.soilReports) { getYAxisValues(SoilReportInfo.SILT, uiState.soilReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorSilts
                                )
                            }
                        }
                    }
                    SuperInfoLayer.WATER -> {
                        if (uiState.waterReports.isEmpty()) {
                            item(
                                key = "Data is absent"
                            ) {
                                Text(
                                    modifier = Modifier
                                        .padding(top = 48.dp)
                                        .animateItem(),
                                    text = stringResource(R.string.data_is_absent),
                                    style = robotoTextStyle(20.sp, FontWeight.Normal),
                                    color = colorTheme.colorTextDark
                                )
                            }
                        } else {
                            item(
                                key = "water_stats_1"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Опади",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.waterReports) { getYAxisValues(WaterReportInfo.RAIN, uiState.waterReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorTemperatures
                                )
                            }
                            item(
                                key = "water_stats_2"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Температура",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.waterReports) { getYAxisValues(WaterReportInfo.TEMPERATURE, uiState.waterReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorHumidities
                                )
                            }
                            item(
                                key = "water_stats_3"
                            ) {
                                ColumnChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                        .shadow(RoundedCornerShape(16.dp))
                                        .background(
                                            colorTheme.colorBackground,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .animateItem(),
                                    yAxisTitle = "Індекс ризику",
                                    xAxisTitle = xTitle,
                                    yAxisValues = remember(xAxisValues, uiState.waterReports) { getYAxisValues(WaterReportInfo.RISK_INDEX, uiState.waterReports, xAxisValues) },
                                    xAxisValues = xAxisValues,
                                    columnColor = colorTheme.colorPressures
                                )
                            }
                        }
                    }
                }
            }
        }
        TopBar(
            modifier = Modifier.align(Alignment.TopCenter),
            title = if (uiState.isLoadingData) "" else stringResource(R.string.statistics),
            overlayContent = {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp),
                    text = when (uiState.timeRange) {
                        DataTimeRange.WEEK -> "Тиждень"
                        DataTimeRange.MONTH -> "Місяць"
                        DataTimeRange.YEAR -> "Рік"
                    },
                    style = robotoTextStyle(16.sp),
                    color = colorTheme.colorTextDark
                )
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp),
                    text = when (uiState.superInfoLayer) {
                        SuperInfoLayer.AIR -> "Повітря"
                        SuperInfoLayer.SOIL -> "Ґрунт"
                        SuperInfoLayer.WATER -> "Вода"
                    },
                    style = robotoTextStyle(16.sp),
                    color = colorTheme.colorTextDark
                )
            }
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 84.dp)
        ) {
            Crossfade(
                modifier = Modifier.fillMaxWidth(),
                targetState = uiState.superInfoLayer
            ) { layer ->
                SelectionCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    selectedIndex = when (layer) {
                        SuperInfoLayer.AIR -> uiState.airListIndex
                        SuperInfoLayer.SOIL -> uiState.soilListIndex
                        SuperInfoLayer.WATER -> uiState.waterListIndex
                    },
                    values = when (layer) {
                        SuperInfoLayer.AIR -> uiState.airLists
                        SuperInfoLayer.SOIL -> uiState.soilLists
                        SuperInfoLayer.WATER -> uiState.waterLists
                    },
                    onSelected = { index ->
                        when (layer) {
                            SuperInfoLayer.AIR -> onAction(StatisticsAction.SetAirReportsList(index))
                            SuperInfoLayer.SOIL -> onAction(StatisticsAction.SetSoilReportsList(index))
                            SuperInfoLayer.WATER -> onAction(StatisticsAction.SetWaterReportsList(index))
                        }
                    }
                )
            }
            Spacer(4.dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(50),
                paddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DataTimeRange.entries.forEach { dtr ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(
                                    shape = RoundedCornerShape(50),
                                    offset = DpOffset(0.dp, 1.dp),
                                    radius = 2.dp
                                )
                                .clip(RoundedCornerShape(50))
                                .background(
                                    color = if (uiState.timeRange == dtr) {
                                        colorTheme.colorGreenMain.copy(0.2f)
                                            .compositeOver(colorTheme.colorWhite)
                                    } else {
                                        colorTheme.colorWhite
                                    }
                                )
                                .clickable(
                                    interactionSource = null,
                                    indication = ripple(color = colorTheme.colorGreenMain),
                                    onClick = {
                                        onAction(StatisticsAction.SetTimeRange(dtr))
                                    }
                                )
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                imageVector = ImageVector.vectorResource(
                                    id = when (dtr) {
                                        DataTimeRange.WEEK -> diploma.project.eco_ar.core.R.drawable.icon_week
                                        DataTimeRange.MONTH -> diploma.project.eco_ar.core.R.drawable.icon_month
                                        DataTimeRange.YEAR -> diploma.project.eco_ar.core.R.drawable.icon_year
                                    }
                                ),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                colorFilter = ColorFilter.tint(colorTheme.colorGreenMain, BlendMode.SrcIn)
                            )
                        }
                        Spacer(8.dp)
                    }
                    Text(
                        text = "Час",
                        style = robotoTextStyle(16.sp, FontWeight.Bold),
                        color = colorTheme.colorTextDark
                    )
                    Spacer(1f)
                    VerticalDivider(
                        modifier = Modifier.height(28.dp)
                    )
                    Spacer(1f)
                    Text(
                        text = "Тип",
                        style = robotoTextStyle(16.sp, FontWeight.Bold),
                        color = colorTheme.colorTextDark
                    )
                    SuperInfoLayer.entries.forEach { sil ->
                        Spacer(8.dp)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(
                                    shape = RoundedCornerShape(50),
                                    offset = DpOffset(0.dp, 1.dp),
                                    radius = 2.dp
                                )
                                .clip(RoundedCornerShape(50))
                                .background(
                                    color = if (uiState.superInfoLayer == sil) {
                                        colorTheme.colorGreenMain.copy(0.2f)
                                            .compositeOver(colorTheme.colorWhite)
                                    } else {
                                        colorTheme.colorWhite
                                    }
                                )
                                .clickable(
                                    interactionSource = null,
                                    indication = ripple(color = colorTheme.colorGreenMain),
                                    onClick = {
                                        onAction(StatisticsAction.SetSuperInfoLayer(sil))
                                    }
                                )
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                imageVector = ImageVector.vectorResource(
                                    id = when (sil) {
                                        SuperInfoLayer.AIR -> diploma.project.eco_ar.core.R.drawable.icon_air
                                        SuperInfoLayer.SOIL -> diploma.project.eco_ar.core.R.drawable.icon_soil
                                        SuperInfoLayer.WATER -> diploma.project.eco_ar.core.R.drawable.icon_water
                                    }
                                ),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                colorFilter = ColorFilter.tint(colorTheme.colorGreenMain, BlendMode.SrcIn)
                            )
                        }
                    }
                }
            }
        }
    }
}