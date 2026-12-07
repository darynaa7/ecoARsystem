package diploma.project.eco_ar.core.data.mappers

import diploma.project.eco_ar.core.data.remote.dto.AirDataDTO
import diploma.project.eco_ar.core.data.remote.dto.AirReportDTO
import diploma.project.eco_ar.core.data.remote.dto.ReportsListDTO
import diploma.project.eco_ar.core.data.remote.dto.SoilDataDTO
import diploma.project.eco_ar.core.data.remote.dto.SoilReportDTO
import diploma.project.eco_ar.core.data.remote.dto.WaterDataDTO
import diploma.project.eco_ar.core.data.remote.dto.WaterReportDTO
import diploma.project.eco_ar.core.data.remote.dto.responses.MapDataForLocationResponseDTO
import diploma.project.eco_ar.core.data.remote.dto.responses.ReportBundleForLocationResponseDTO
import diploma.project.eco_ar.core.domain.model.Condition
import diploma.project.eco_ar.core.domain.model.reports.AirReport
import diploma.project.eco_ar.core.domain.model.reports.MapAirSoilReport
import diploma.project.eco_ar.core.domain.model.reports.ReportBundle
import diploma.project.eco_ar.core.domain.model.reports.list.ReportsList
import diploma.project.eco_ar.core.domain.model.reports.SoilReport
import diploma.project.eco_ar.core.domain.model.reports.WaterReport
import java.time.Instant
import java.time.ZoneId

class ReportsMapper {

    fun bundleDtoToBundleModel(dto: ReportBundleForLocationResponseDTO): ReportBundle {
        return ReportBundle(
            air = airDtoToAirModel(dto.air),
            soil = soilDtoToSoilModel(dto.soil),
            water = waterDtoToWaterModel(dto.water)
        )
    }

    fun reportsListDtoToReportsList(dto: ReportsListDTO): ReportsList {
        return ReportsList(
            id = dto.id,
            name = dto.name,
            reportsSize = dto.reportsSize
        )
    }

    fun airDtoToAirModel(dto: AirReportDTO): AirReport {
        val data = dto.data

        return AirReport(
            id = data.id,
            coordinates = Pair(data.latitude, data.longitude),
            condition = dto.condition,
            temperature = data.temperature,
            humidity = data.humidity,
            pressure = data.pressure,
            windSpeed = data.windSpeed,
            windDegrees = data.windDegrees,
            aqi = data.aqi,
            pm2point5 = data.pm2point5,
            pm10 = data.pm10,
            no2 = data.no2,
            o3 = data.o3,
            co = data.co,
            dateTime = Instant.parse(data.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }

    fun airDtoToAirModel(dto: AirDataDTO): AirReport {
        return AirReport(
            id = dto.id,
            coordinates = Pair(dto.latitude, dto.longitude),
            condition = dto.condition ?: Condition.UNKNOWN,
            temperature = dto.temperature,
            humidity = dto.humidity,
            pressure = dto.pressure,
            windSpeed = dto.windSpeed,
            windDegrees = dto.windDegrees,
            aqi = dto.aqi,
            pm2point5 = dto.pm2point5,
            pm10 = dto.pm10,
            no2 = dto.no2,
            o3 = dto.o3,
            co = dto.co,
            dateTime = Instant.parse(dto.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }

    fun soilDtoToSoilModel(dto: SoilReportDTO?): SoilReport? {
        val data = dto?.data ?: return null

        return SoilReport(
            id = data.id,
            coordinates = Pair(data.latitude, data.longitude),
            condition = dto.condition,
            ph = (data.ph ?: 0) / 10f,
            clay = (data.clay ?: 0) / 100f,
            nitrogen = (data.nitrogen ?: 0) / 100f,
            organicCarbon = (data.organicCarbon ?: 0) / 100f,
            sand = (data.sand ?: 0) / 100f,
            silt = (data.silt ?: 0) / 100f,
            dateTime = Instant.parse(data.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }

    fun soilDtoToSoilModel(dto: SoilDataDTO?): SoilReport? {
        if (dto == null) return null

        return SoilReport(
            id = dto.id,
            coordinates = Pair(dto.latitude, dto.longitude),
            condition = dto.condition ?: Condition.UNKNOWN,
            ph = (dto.ph ?: 0) / 10f,
            clay = (dto.clay ?: 0) / 100f,
            nitrogen = (dto.nitrogen ?: 0) / 100f,
            organicCarbon = (dto.organicCarbon ?: 0) / 100f,
            sand = (dto.sand ?: 0) / 100f,
            silt = (dto.silt ?: 0) / 100f,
            dateTime = Instant.parse(dto.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }

    fun waterDtoToWaterModel(dto: WaterReportDTO?): WaterReport? {
        val data = dto?.data ?: return null

        return WaterReport(
            id = data.id,
            coordinates = Pair(data.latitude, data.longitude),
            condition = dto.condition,
            waterName = data.waterName,
            waterType = data.waterType,
            status = data.status,
            riskIndex = data.riskIndex ?: 0,
            avgMaxTemp7d = data.avgMaxTemp7d?.toFloat() ?: 0f,
            rain3d = data.rain3d?.toFloat() ?: 0f,
            distanceKm = data.distanceKm?.toFloat() ?: 0f,
            farmlandAreas = data.farmlandAreas,
            farmyards = data.farmyards,
            fuelStations = data.fuelStations,
            industrialAreas = data.industrialAreas,
            landfills = data.landfills,
            quarries = data.quarries,
            score = data.score,
            wastewaterPlants = data.wastewaterPlants,
            waterLat = data.waterLat,
            waterLon = data.waterLon,
            dateTime = Instant.parse(data.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }

    fun waterDtoToWaterModel(dto: WaterDataDTO?): WaterReport? {
        if (dto == null) return null

        return WaterReport(
            id = dto.id,
            coordinates = Pair(dto.latitude, dto.longitude),
            condition = dto.condition ?: Condition.UNKNOWN,
            waterName = dto.waterName,
            waterType = dto.waterType,
            status = dto.status,
            riskIndex = dto.riskIndex ?: 0,
            avgMaxTemp7d = dto.avgMaxTemp7d?.toFloat() ?: 0f,
            rain3d = dto.rain3d?.toFloat() ?: 0f,
            distanceKm = dto.distanceKm?.toFloat() ?: 0f,
            farmlandAreas = dto.farmlandAreas,
            farmyards = dto.farmyards,
            fuelStations = dto.fuelStations,
            industrialAreas = dto.industrialAreas,
            landfills = dto.landfills,
            quarries = dto.quarries,
            score = dto.score,
            wastewaterPlants = dto.wastewaterPlants,
            waterLat = dto.waterLat,
            waterLon = dto.waterLon,
            dateTime = Instant.parse(dto.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }

    fun mapDataDtoToMapDataModel(latitude: Double, longitude: Double, dto: MapDataForLocationResponseDTO): MapAirSoilReport {
        return MapAirSoilReport(
            location = "${dto.location.country}, ${dto.location.state}, ${dto.location.city}",
            coordinates = Pair(latitude, longitude),
            temperature = dto.weather.temperature.toFloat(),
            humidity = dto.weather.humidity,
            windSpeed = dto.weather.windSpeed,
            aqi = dto.pollution.aqi,
            soilAvailable = dto.soil?.ph != null,
            ph = dto.soil?.ph ?: 0f,
            organicCarbon = dto.soil?.organicCarbonPercent ?: 0f,
            nitrogen = dto.soil?.nitrogenPercent ?: 0f,
            clay = dto.soil?.clayPercent ?: 0f
        )
    }
}