package diploma.project.eco_ar.feature_profile.domain.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import diploma.project.eco_ar.core.domain.string.StringProvider
import diploma.project.eco_ar.feature_profile.R
import java.io.File

class PDFReportsExporter(
    private val stringProvider: StringProvider
) {

    fun exportAirToPDF(
        context: Context,
        reports: List<AirReport>,
        onError: ((Exception) -> Unit)? = null
    ) {
        try {
            val pdfDocument = PdfDocument()
            val titlePaint = Paint().apply { isFakeBoldText = true; textSize = 18f; color = Color.BLACK }
            val headerPaint = Paint().apply { isFakeBoldText = true; textSize = 14f; color = Color.DKGRAY }
            val textPaint = Paint().apply { textSize = 12f; color = Color.BLACK }

            val pageWith = 595
            val pageHeight = 842
            var pageNumber = 1

            var pageInfo = PdfDocument.PageInfo.Builder(pageWith, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var yPosition = 50f

            canvas.drawText("Детальний звіт по якості повітря", 40f, yPosition, titlePaint)
            yPosition += 40f

            reports.forEach { report ->
                if (yPosition > 720f) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWith, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = 50f
                }

                canvas.drawText("Звіт #${report.id} від ${report.dateTimeFormatted()}", 40f, yPosition, headerPaint)
                yPosition += 20f

                canvas.drawText(
                    "Loc: ${report.coordinates.first}, ${report.coordinates.second} | Temp: ${report.temperature}°C | Hum: ${report.humidity}%",
                    50f, yPosition, textPaint
                )
                yPosition += 18f

                canvas.drawText(
                    "AQI: ${report.aqi} | PM2.5: ${report.pm2point5} | PM10: ${report.pm10} | CO: ${report.co}",
                    50f, yPosition, textPaint
                )
                yPosition += 18f

                canvas.drawText(
                    "NO2: ${report.no2} | O3: ${report.o3} | Wind: ${report.windSpeed}m/s (${report.windDegrees}°)",
                    50f, yPosition, textPaint
                )
                yPosition += 30f
            }

            pdfDocument.finishPage(page)

            val fileName = "reports_${System.currentTimeMillis()}.pdf"
            val tempFile = File(context.cacheDir, fileName)
            pdfDocument.writeTo(tempFile.outputStream())
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(intent, stringProvider.provide(R.string.send_report_via))
            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            onError?.invoke(e)
        }
    }

    fun exportSoilToPDF(
        context: Context,
        reports: List<SoilReport>,
        onError: ((Exception) -> Unit)? = null
    ) {
        try {
            val pdfDocument = PdfDocument()
            val titlePaint = Paint().apply { isFakeBoldText = true; textSize = 18f; color = Color.BLACK }
            val headerPaint = Paint().apply { isFakeBoldText = true; textSize = 14f; color = Color.DKGRAY }
            val textPaint = Paint().apply { textSize = 12f; color = Color.BLACK }

            val pageWith = 595
            val pageHeight = 842
            var pageNumber = 1

            var pageInfo = PdfDocument.PageInfo.Builder(pageWith, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var yPosition = 50f

            canvas.drawText("Детальний звіт по аналізу ґрунту", 40f, yPosition, titlePaint)
            yPosition += 40f

            reports.forEach { report ->
                if (yPosition > 720f) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWith, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = 50f
                }

                canvas.drawText("Звіт #${report.id}", 40f, yPosition, headerPaint)
                yPosition += 20f

                canvas.drawText(
                    "Loc: ${report.coordinates.first}, ${report.coordinates.second} | pH: ${report.ph}",
                    50f, yPosition, textPaint
                )
                yPosition += 18f

                canvas.drawText(
                    "Sand: ${report.sand} | Silt: ${report.silt} | Clay: ${report.clay}",
                    50f, yPosition, textPaint
                )
                yPosition += 18f

                canvas.drawText(
                    "Nitrogen: ${report.nitrogen} | Organic Carbon: ${report.organicCarbon}",
                    50f, yPosition, textPaint
                )
                yPosition += 30f
            }

            pdfDocument.finishPage(page)

            val fileName = "reports_soil_${System.currentTimeMillis()}.pdf"
            val tempFile = File(context.cacheDir, fileName)
            pdfDocument.writeTo(tempFile.outputStream())
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(intent, stringProvider.provide(R.string.send_report_via))
            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            onError?.invoke(e)
        }
    }

    fun exportWaterToPDF(
        context: Context,
        reports: List<WaterReport>,
        onError: ((Exception) -> Unit)? = null
    ) {
        try {
            val pdfDocument = PdfDocument()
            val titlePaint = Paint().apply { isFakeBoldText = true; textSize = 18f; color = Color.BLACK }
            val headerPaint = Paint().apply { isFakeBoldText = true; textSize = 14f; color = Color.DKGRAY }
            val textPaint = Paint().apply { textSize = 12f; color = Color.BLACK }

            val pageWith = 595
            val pageHeight = 842
            var pageNumber = 1

            var pageInfo = PdfDocument.PageInfo.Builder(pageWith, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var yPosition = 50f

            canvas.drawText("Детальний звіт по водоймах", 40f, yPosition, titlePaint)
            yPosition += 40f

            reports.forEach { report ->
                if (yPosition > 720f) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWith, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = 50f
                }

                val waterName = report.waterName ?: "Водойма"
                canvas.drawText("$waterName (Score: ${report.score ?: "N/A"})", 40f, yPosition, headerPaint)
                yPosition += 20f

                canvas.drawText(
                    "Loc: ${report.coordinates.first}, ${report.coordinates.second} | Risk Index: ${report.riskIndex} | Status: ${report.status ?: "N/A"}",
                    50f, yPosition, textPaint
                )
                yPosition += 18f

                canvas.drawText(
                    "Temp (7d): ${report.avgMaxTemp7d}°C | Rain (3d): ${report.rain3d}mm | Dist: ${report.distanceKm}km",
                    50f, yPosition, textPaint
                )
                yPosition += 18f

                canvas.drawText(
                    "Industrial: ${report.industrialAreas ?: 0} | Landfills: ${report.landfills ?: 0} | Fuel Stations: ${report.fuelStations ?: 0}",
                    50f, yPosition, textPaint
                )
                yPosition += 30f
            }

            pdfDocument.finishPage(page)

            val fileName = "reports_water_${System.currentTimeMillis()}.pdf"
            val tempFile = File(context.cacheDir, fileName)
            pdfDocument.writeTo(tempFile.outputStream())
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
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