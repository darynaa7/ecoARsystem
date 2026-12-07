const { getEnvironmentData } = require("../air/EnvironmentService");
const { getAirQuality } = require("../mapData/MapService");
const { getSoilData } = require("../soil/SoilServiсe");
const { getWaterData } = require("../water/WaterService");

const SoilData = require("../../model/dataModels/SoilData");
const WaterData = require("../../model/dataModels/WaterData");
const EnvironmentData = require("../../model/dataModels/AirData");

const { airCondition, soilCondition, waterCondition } = require("../condition/ConditionService");

const SOURCE_TIMEOUT_MS = 40000; // water (Overpass) is the slowest one

function withTimeout(promise, ms, name) {
    let timer;
    const timeout = new Promise((_, reject) => {
        timer = setTimeout(() => reject(new Error(`${name} timed out after ${ms / 1000}s`)), ms);
    });
    return Promise.race([promise, timeout]).finally(() => clearTimeout(timer));
}

function errorMessage(error) {
    const apiError = error?.response?.data;
    if (apiError) {
        return typeof apiError === "string" ? apiError : (apiError.message || JSON.stringify(apiError));
    }
    return error?.message || "Unknown error";
}

async function trySave(Model, lat, lon, data, name) {
    try {
        const saved = await Model.create({ lat, lon, ...data });
        return saved.toJSON ? saved.toJSON() : saved;
    } catch (e) {
        console.error(`${name}: DB save failed, returning unsaved data:`, e.message);
        return { lat, lon, ...data };
    }
}
async function fetchAir(lat, lon) {
    let payload;

    try {
        const data = await getEnvironmentData(lat, lon);
        payload = { provider: "openweather", ...data };
    } catch (primaryError) {
        console.error("Air: OpenWeather failed, trying IQAir:", errorMessage(primaryError));

        try {
            const d = await getAirQuality(lat, lon);
            payload = {
                provider: "iqair",
                city: d.city,
                state: d.state,
                country: d.country,
                aqi: d.current.pollution.aqius,
                main: d.current.pollution.mainus,
                temperature: d.current.weather.tp,
                humidity: d.current.weather.hu,
                windSpeed: d.current.weather.ws
            };
        } catch (fallbackError) {
            throw new Error(
                `OpenWeather: ${errorMessage(primaryError)}; IQAir: ${errorMessage(fallbackError)}`
            );
        }
    }

    return trySave(EnvironmentData, lat, lon, payload, "Air");
}

async function fetchAir2(lat, lon) {
    try {
        const data = await getEnvironmentData(lat, lon);
        return { lat, lon, provider: "openweather", ...data };
    } catch (primaryError) {
        console.error("Air: OpenWeather failed, trying IQAir:", errorMessage(primaryError));

        try {
            const d = await getAirQuality(lat, lon);
            return {
                lat,
                lon,
                provider: "iqair",
                city: d.city,
                state: d.state,
                country: d.country,
                aqi: d.current.pollution.aqius,
                main: d.current.pollution.mainus,
                temperature: d.current.weather.tp,
                humidity: d.current.weather.hu,
                windSpeed: d.current.weather.ws
            };
        } catch (fallbackError) {
            throw new Error(
                `OpenWeather: ${errorMessage(primaryError)}; IQAir: ${errorMessage(fallbackError)}`
            );
        }
    }
    return trySave(EnvironmentData, lat, lon, d, "Air");
}

async function fetchAir1(lat, lon) {
    const data = await fetchByLocation(lat, lon);
    return trySave(EnvironmentData, lat, lon, data, "Air");
}

async function fetchSoil(lat, lon) {
    const data = await getSoilData(lat, lon);
    return trySave(SoilData, lat, lon, data, "Soil");
}

async function fetchWater(lat, lon) {
    const data = await getWaterData(lat, lon);
    return trySave(WaterData, lat, lon, data, "Water");
}

function toResult(settled, name, conditionFn) {
    if (settled.status === "fulfilled") {
        return { success: true, data: settled.value, condition: conditionFn(settled.value), error: null };
    }
    console.error(`${name} failed:`, errorMessage(settled.reason));
    return { success: false, data: null, condition: conditionFn(null), error: errorMessage(settled.reason) };
}

async function fetchAll(req, res) {
    const lat = Number(req.body?.lat);
    const lon = Number(req.body?.lon);

    if (
        req.body?.lat == null || req.body?.lon == null ||
        !Number.isFinite(lat) || !Number.isFinite(lon) ||
        Math.abs(lat) > 90 || Math.abs(lon) > 180
    ) {
        return res.status(400).json({
            success: false,
            message: "valid lat (-90..90) and lon (-180..180) required"
        });
    }

    try {
        const [airRes, soilRes, waterRes] = await Promise.allSettled([
            withTimeout(fetchAir(lat, lon), SOURCE_TIMEOUT_MS, "air"),
            withTimeout(fetchSoil(lat, lon), SOURCE_TIMEOUT_MS, "soil"),
            withTimeout(fetchWater(lat, lon), SOURCE_TIMEOUT_MS, "water")
        ]);

        const air = toResult(airRes, "air", airCondition);
        const soil = toResult(soilRes, "soil", soilCondition);
        const water = toResult(waterRes, "water", waterCondition);

        const failed = Object.entries({ air, soil, water })
            .filter(([, r]) => !r.success)
            .map(([key]) => key);

        return res.json({
            success: true,
            lat,
            lon,
            partial: failed.length > 0,
            failed,
            air,
            soil,
            water
        });
    } catch (e) {
        console.error("fetchAll unexpected error:", e);
        const failedResult = { success: false, data: null, condition: airCondition(null), error: errorMessage(e) };
        return res.json({
            success: true,
            lat,
            lon,
            partial: true,
            failed: ["air", "soil", "water"],
            air: failedResult,
            soil: failedResult,
            water: failedResult
        });
    }
}

module.exports = { fetchAll };







