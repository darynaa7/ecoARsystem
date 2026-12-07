const { getEnvironmentData } = require("../air/EnvironmentService");
const { getSoilData } = require("../soil/SoilServiсe");
const { getWaterData } = require("../water/WaterService");
const { getRecommendations } = require("./AiService");

async function recommend(req, res) {
    try {
        const { lat, lon, lang = "uk" } = req.body;
        let { air, weather, soil, water } = req.body;

        if (lat == null || lon == null) {
            return res.status(400).json({ message: "lat and lon required" });
        }

        const [env, soilRes, waterRes] = await Promise.allSettled([
            air && weather ? null : getEnvironmentData(lat, lon),
            soil ? null : getSoilData(lat, lon),
            water ? null : getWaterData(lat, lon)
        ]);

        if (env.status === "fulfilled" && env.value) {
            const e = env.value;
            air = air || { aqi: e.aqi, pm2_5: e.pm2_5, pm10: e.pm10, no2: e.no2, o3: e.o3, so2: e.so2, co: e.co };
            weather = weather || { temperature: e.temperature, humidity: e.humidity, windSpeed: e.windSpeed };
        } else if (env.status === "rejected") console.error("env:", env.reason.message);

        if (soilRes.status === "fulfilled" && soilRes.value) soil = soilRes.value;
        else if (soilRes.status === "rejected") console.error("soil:", soilRes.reason.message);

        if (waterRes.status === "fulfilled" && waterRes.value) {
            const w = waterRes.value;
            water = {
                name: w.waterName,
                type: w.waterType,
                distanceKm: w.distanceKm,
                score: w.score,
                status: w.status,
                factors: w.factors
            };
        } else if (waterRes.status === "rejected") console.error("water:", waterRes.reason.message);

        const result = await getRecommendations({ air, weather, soil, water }, lang);
        return res.json(result);
    } catch (e) {
        console.error(e);
        return res.status(500).json({ message: e.message });
    }
}

module.exports = { recommend };