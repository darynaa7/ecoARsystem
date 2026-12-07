package diploma.project.eco_ar.feature_statistics.domain

import androidx.compose.runtime.Immutable
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

@Immutable
data class YAxisValue(
    val value: Float,
    val label: String
) {
    companion object {
        fun getYAxisValues(
            reportInfo: AirReportInfo,
            airReports: List<AirReport>,
            xAxisValues: List<XAxisValue>
        ): ImmutableList<YAxisValue> {
            return xAxisValues
                .map { xAxis ->
                    val reportsInPoint = airReports.filter { report ->
                        xAxis.datePredicate(report.dateTime)
                    }

                    val yValue = if (reportsInPoint.isNotEmpty()) {
                        reportsInPoint
                            .map { report ->
                                when (reportInfo) {
                                    AirReportInfo.TEMPERATURE -> report.temperature
                                    AirReportInfo.HUMIDITY -> report.humidity.toFloat()
                                    AirReportInfo.PRESSURE -> report.pressure.toFloat()
                                    AirReportInfo.WIND_SPEED -> report.windSpeed
                                    AirReportInfo.WIND_DEGREE -> report.windDegrees.toFloat()
                                    AirReportInfo.AQI -> report.aqi.toFloat()
                                    AirReportInfo.PM2_5 -> report.pm2point5
                                    AirReportInfo.PM10 -> report.pm10
                                    AirReportInfo.NO2 -> report.no2
                                    AirReportInfo.O3 -> report.o3
                                    AirReportInfo.CO -> report.co
                                }
                            }
                            .average()
                            .toFloat()
                    } else {
                        0f
                    }

                    YAxisValue(
                        value = yValue,
                        label = "%.02f"
                            .format(yValue)
                            .replace(Regex("0+$"), "")
                            .replace(Regex("\\.$"), "")
                    )
                }
                .toPersistentList()
        }

        fun getYAxisValues(
            reportInfo: SoilReportInfo,
            airReports: List<SoilReport>,
            xAxisValues: List<XAxisValue>
        ): ImmutableList<YAxisValue> {
            return xAxisValues
                .map { xAxis ->
                    val reportsInPoint = airReports.filter { report ->
                        xAxis.datePredicate(report.dateTime)
                    }

                    val yValue = if (reportsInPoint.isNotEmpty()) {
                        reportsInPoint
                            .map { report ->
                                when (reportInfo) {
                                    SoilReportInfo.PH -> report.ph
                                    SoilReportInfo.CLAY -> report.clay
                                    SoilReportInfo.NITROGEN -> report.nitrogen
                                    SoilReportInfo.ORGANIC_CARBON -> report.organicCarbon
                                    SoilReportInfo.SAND -> report.sand
                                    SoilReportInfo.SILT -> report.silt
                                }
                            }
                            .average()
                            .toFloat()
                    } else {
                        0f
                    }

                    YAxisValue(value = yValue, label = "%.02f".format(yValue))
                }
                .toPersistentList()
        }

        fun getYAxisValues(
            reportInfo: WaterReportInfo,
            airReports: List<WaterReport>,
            xAxisValues: List<XAxisValue>
        ): ImmutableList<YAxisValue> {
            return xAxisValues
                .map { xAxis ->
                    val reportsInPoint = airReports.filter { report ->
                        xAxis.datePredicate(report.dateTime)
                    }

                    val yValue = if (reportsInPoint.isNotEmpty()) {
                        reportsInPoint
                            .map { report ->
                                when (reportInfo) {
                                    WaterReportInfo.RAIN -> report.rain3d
                                    WaterReportInfo.TEMPERATURE -> report.avgMaxTemp7d
                                    WaterReportInfo.RISK_INDEX -> report.riskIndex.toFloat()
                                }
                            }
                            .average()
                            .toFloat()
                    } else {
                        0f
                    }

                    YAxisValue(value = yValue, label = "%.02f".format(yValue))
                }
                .toPersistentList()
        }
    }
}