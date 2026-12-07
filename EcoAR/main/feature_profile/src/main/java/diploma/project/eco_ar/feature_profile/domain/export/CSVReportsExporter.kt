package diploma.project.eco_ar.feature_profile.domain.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import diploma.project.eco_ar.core.domain.string.StringProvider
import diploma.project.eco_ar.feature_profile.R
import java.io.File

class CSVReportsExporter(
    private val stringProvider: StringProvider
) {

    fun exportAirToCSV(
        context: Context,
        reports: List<AirReport>,
        onError: ((Exception) -> Unit)? = null
    ) {
        try {
            val sb = StringBuilder()

            sb.append("ID,Latitude,Longitude,Temperature,Humidity,Pressure,WindSpeed,WindDegrees,AQI,PM2,PM10,NO2,O3,CO,Date-Time\n")

            reports.forEach { report ->
                sb.append("${report.id},")
                sb.append("${report.coordinates.first},")
                sb.append("${report.coordinates.second},")
                sb.append("${report.temperature},")
                sb.append("${report.humidity},")
                sb.append("${report.pressure},")
                sb.append("${report.windSpeed},")
                sb.append("${report.windDegrees},")
                sb.append("${report.aqi},")
                sb.append("${report.pm2point5},")
                sb.append("${report.pm10},")
                sb.append("${report.no2},")
                sb.append("${report.o3},")
                sb.append("${report.co},")
                sb.append("${report.dateTime}")
            }

            val csvData = sb.toString()

            val fileName = "reports_${System.currentTimeMillis()}.csv"

            val tempFile = File(context.cacheDir, fileName)
            tempFile.writeText(csvData)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(intent, stringProvider.provide(R.string.send_report_via))

            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            onError?.invoke(e)
        }
    }

    fun exportSoilToCSV(
        context: Context,
        reports: List<SoilReport>,
        onError: ((Exception) -> Unit)? = null
    ) {
        try {
            val sb = StringBuilder()

            sb.append("ID,Latitude,Longitude,Clay,Nitrogen,OrganicCarbon,pH,Sand,Silt,Date-Time\n")

            reports.forEach { report ->
                sb.append("${report.id},")
                sb.append("${report.coordinates.first},")
                sb.append("${report.coordinates.second},")
                sb.append("${report.clay},")
                sb.append("${report.nitrogen},")
                sb.append("${report.organicCarbon},")
                sb.append("${report.ph},")
                sb.append("${report.sand},")
                sb.append("${report.silt},")
                sb.append("${report.dateTime}\n")
            }

            val csvData = sb.toString()

            val fileName = "reports_${System.currentTimeMillis()}.csv"

            val tempFile = File(context.cacheDir, fileName)
            tempFile.writeText(csvData)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(intent, stringProvider.provide(R.string.send_report_via))

            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            onError?.invoke(e)
        }
    }

    fun exportWaterToCSV(
        context: Context,
        reports: List<WaterReport>,
        onError: ((Exception) -> Unit)? = null
    ) {
        try {
            val sb = StringBuilder()

            sb.append("ID,Latitude,Longitude,AvgMaxTemp7d,DistanceKm,FarmlandAreas,Farmyards,FuelStations,IndustrialAreas,Landfills,Quarries,Rain3d,RiskIndex,Score,Status,WastewaterPlants,WaterLat,WaterLon,WaterName,WaterType,Date-Time\n")

            reports.forEach { report ->
                sb.append("${report.id},")
                sb.append("${report.coordinates.first},")
                sb.append("${report.coordinates.second},")
                sb.append("${report.avgMaxTemp7d},")
                sb.append("${report.distanceKm},")
                sb.append("${report.farmlandAreas},")
                sb.append("${report.farmyards},")
                sb.append("${report.fuelStations},")
                sb.append("${report.industrialAreas},")
                sb.append("${report.landfills},")
                sb.append("${report.quarries},")
                sb.append("${report.rain3d},")
                sb.append("${report.riskIndex},")
                sb.append("${report.score},")
                sb.append("${report.status},")
                sb.append("${report.wastewaterPlants},")
                sb.append("${report.waterLat},")
                sb.append("${report.waterLon},")
                sb.append("${report.waterName ?: ""},")
                sb.append("${report.waterType ?: ""},")
                sb.append("${report.dateTime}\n")
            }

            val csvData = sb.toString()

            val fileName = "reports_${System.currentTimeMillis()}.csv"

            val tempFile = File(context.cacheDir, fileName)
            tempFile.writeText(csvData)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(intent, stringProvider.provide(R.string.send_report_via))

            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            onError?.invoke(e)
        }
    }
}