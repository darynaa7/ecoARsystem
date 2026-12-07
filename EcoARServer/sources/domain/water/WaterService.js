

const axios = require("axios");

const OVERPASS_URLS1 = [
    "https://overpass-api.de/api/interpreter",
    "https://overpass.kumi.systems/api/interpreter"
];
const OVERPASS_URLS = [
    "https://ovp.dresel.systems/api/interpreter",
    "https://overpass-api.de/api/interpreter"
];

const SEARCH_STEPS = [
    { radius: 3000, namedOnly: false },
    { radius: 10000, namedOnly: true },
    { radius: 30000, namedOnly: true }
];

const SOURCE_RADIUS = 3000;
const SKIP_WATER_TYPES = ["wastewater", "basin", "fountain", "pool", "swimming_pool"];
const RIVER_TYPES = ["river", "canal", "stream"];
const HEADERS = { "User-Agent": "EcoApp/1.0 (ecology student project)" };


function haversineKm(lat1, lon1, lat2, lon2) {
    const R = 6371;
    const rad = (x) => (x * Math.PI) / 180;
    const dLat = rad(lat2 - lat1);
    const dLon = rad(lon2 - lon1);
    const a = Math.sin(dLat / 2) ** 2 +
        Math.cos(rad(lat1)) * Math.cos(rad(lat2)) * Math.sin(dLon / 2) ** 2;
    return 2 * R * Math.asin(Math.sqrt(a));
}

const avg = (arr) => (arr.length ? arr.reduce((s, v) => s + v, 0) / arr.length : null);

async function overpass(query) {
    let lastError;
    for (const url of OVERPASS_URLS) {
        try {
            const { data } = await axios.post(url, "data=" + encodeURIComponent(query), {
                headers: { ...HEADERS, "Content-Type": "application/x-www-form-urlencoded" },
                timeout: 35000
            });
            return data;
        } catch (error) {
            lastError = error;
            console.error("Overpass error:", url, error.response?.status || error.message);
        }
    }
    throw lastError;
}


async function findNearestWater(lat, lon) {
    for (const { radius, namedOnly } of SEARCH_STEPS) {
        const dLat = radius / 111000;
        const dLon = radius / (111000 * Math.cos((lat * Math.PI) / 180));
        const bbox = [lat - dLat, lon - dLon, lat + dLat, lon + dLon].join(",");
        const named = namedOnly ? '["name"]' : "";
        const around = `(around:${radius},${lat},${lon})`;


        const query = `[out:json][timeout:30];
(
  way${around}["waterway"~"^(river|canal|stream)$"]${named};
  way${around}["natural"="water"]${named};
  relation${around}["natural"="water"]${named};
);
out geom(${bbox});`;

        const data = await overpass(query);

        let best = null;
        for (const el of data.elements || []) {
            const tags = el.tags || {};
            if (SKIP_WATER_TYPES.includes(tags.water)) continue;

            const points = [
                ...(el.geometry || []),
                ...(el.members || []).flatMap((m) => m.geometry || [])
            ].filter(Boolean);

            for (const p of points) {
                const d = haversineKm(lat, lon, p.lat, p.lon);
                if (!best || d < best.distanceKm) {
                    best = {
                        name: tags["name:uk"] || tags.name || null,
                        type: tags.waterway || tags.water || "lake",
                        lat: p.lat,
                        lon: p.lon,
                        distanceKm: d
                    };
                }
            }
        }
        if (best) return best;
    }
    return null;
}


async function countSources(lat, lon) {
    const a = `(around:${SOURCE_RADIUS},${lat},${lon})`;
    const query = `[out:json][timeout:30];
nwr${a}["man_made"="wastewater_plant"];out count;
nwr${a}["landuse"="industrial"];out count;
(nwr${a}["landuse"="landfill"];nwr${a}["amenity"="waste_disposal"];);out count;
nwr${a}["landuse"="quarry"];out count;
nwr${a}["landuse"="farmland"];out count;
nwr${a}["landuse"="farmyard"];out count;
nwr${a}["amenity"="fuel"];out count;`;

    const data = await overpass(query);
    const c = (data.elements || [])
        .filter((e) => e.type === "count")
        .map((e) => Number(e.tags?.total || 0));

    return {
        wastewaterPlants: c[0] || 0,
        industrialAreas: c[1] || 0,
        landfills: c[2] || 0,
        quarries: c[3] || 0,
        farmlandAreas: c[4] || 0,
        farmyards: c[5] || 0,
        fuelStations: c[6] || 0
    };
}


async function getHydrology(lat, lon) {
    const { data } = await axios.get("https://flood-api.open-meteo.com/v1/flood", {
        params: { latitude: lat, longitude: lon, daily: "river_discharge", past_days: 30, forecast_days: 1 },
        timeout: 15000
    });

    const values = (data.daily?.river_discharge || []).filter((v) => v != null);
    if (values.length < 5) return null;

    const current = values[values.length - 1];
    const mean = avg(values.slice(0, -1));

    return {
        riverDischarge: current,
        dischargeRatio: mean > 0 ? current / mean : null
    };
}


async function getRecentWeather(lat, lon) {
    const { data } = await axios.get("https://api.open-meteo.com/v1/forecast", {
        params: {
            latitude: lat,
            longitude: lon,
            daily: "precipitation_sum,temperature_2m_max",
            past_days: 7,
            forecast_days: 1,
            timezone: "auto"
        },
        timeout: 15000
    });

    const rain = (data.daily?.precipitation_sum || []).slice(0, -1).map((v) => v ?? 0); // past 7 days
    const temp = (data.daily?.temperature_2m_max || []).slice(0, -1).filter((v) => v != null);

    return {
        rain3d: rain.slice(-3).reduce((s, v) => s + v, 0),        // mm
        avgMaxTemp7d: avg(temp)                                   // °C
    };
}


function calculateRisk(sources, hydro, weather) {
    let risk = 0;
    const factors = [];
    const add = (key, points, value) => {
        if (points > 0) {
            risk += points;
            factors.push({ key, value: typeof value === "number" ? Math.round(value * 10) / 10 : value, points });
        }
    };

    add("wastewater_plants", Math.min(sources.wastewaterPlants, 3) * 12, sources.wastewaterPlants);
    add("industrial_areas", Math.min(sources.industrialAreas, 5) * 4, sources.industrialAreas);
    add("landfills", Math.min(sources.landfills, 2) * 8, sources.landfills);
    add("quarries", Math.min(sources.quarries, 3) * 3, sources.quarries);
    add("livestock_farms", Math.min(sources.farmyards, 3) * 3, sources.farmyards);
    add("fuel_stations", Math.min(sources.fuelStations, 3) * 2, sources.fuelStations);

    if (sources.farmlandAreas >= 10) add("farmland_runoff", 8, sources.farmlandAreas);
    else if (sources.farmlandAreas >= 3) add("farmland_runoff", 4, sources.farmlandAreas);

    if (hydro?.dischargeRatio != null) {
        if (hydro.dischargeRatio < 0.5) add("low_river_flow", 10, hydro.dischargeRatio);
        else if (hydro.dischargeRatio > 2) add("high_river_flow", 8, hydro.dischargeRatio);
    }

    if (weather) {
        if (weather.rain3d >= 20) add("heavy_rain_runoff", 10, weather.rain3d);
        else if (weather.rain3d >= 10) add("rain_runoff", 5, weather.rain3d);
        if (weather.avgMaxTemp7d != null && weather.avgMaxTemp7d >= 25) {
            add("heat_algae_bloom_risk", 6, weather.avgMaxTemp7d);
        }
    }

    risk = Math.min(100, risk);

    let score;
    if (risk <= 15) score = 5;
    else if (risk <= 30) score = 4;
    else if (risk <= 50) score = 3;
    else if (risk <= 70) score = 2;
    else score = 1;

    const status = score >= 4 ? "good" : score === 3 ? "moderate" : "bad";
    return { riskIndex: risk, score, status, factors };
}


const cache = new Map();
const TTL_MS = 6 * 60 * 60 * 1000;

async function getWaterData(lat, lon) {
    lat = Number(lat);
    lon = Number(lon);

    const key = `${lat.toFixed(3)},${lon.toFixed(3)}`;
    const hit = cache.get(key);
    if (hit && Date.now() - hit.time < TTL_MS) return hit.value;

    const water = await findNearestWater(lat, lon);

    let value;
    if (!water) {
        value = {
            waterName: null, waterType: null, distanceKm: null, waterLat: null, waterLon: null,
            score: null, status: "unknown", riskIndex: null,
            wastewaterPlants: null, industrialAreas: null, landfills: null, quarries: null,
            farmlandAreas: null, farmyards: null, fuelStations: null,
            riverDischarge: null, dischargeRatio: null, rain3d: null, avgMaxTemp7d: null,
            factors: []
        };
    } else {
        const isRiver = RIVER_TYPES.includes(water.type);

        const [sourcesRes, hydroRes, weatherRes] = await Promise.allSettled([
            countSources(water.lat, water.lon),
            isRiver ? getHydrology(water.lat, water.lon) : Promise.resolve(null),
            getRecentWeather(water.lat, water.lon)
        ]);

        if (sourcesRes.status === "rejected") throw sourcesRes.reason;
        if (hydroRes.status === "rejected") console.error("Hydrology error:", hydroRes.reason.message);
        if (weatherRes.status === "rejected") console.error("Weather error:", weatherRes.reason.message);

        const sources = sourcesRes.value;
        const hydro = hydroRes.status === "fulfilled" ? hydroRes.value : null;
        const weather = weatherRes.status === "fulfilled" ? weatherRes.value : null;

        const { riskIndex, score, status, factors } = calculateRisk(sources, hydro, weather);

        value = {
            waterName: water.name,
            waterType: water.type,
            distanceKm: Math.round(water.distanceKm * 10) / 10,
            waterLat: water.lat,
            waterLon: water.lon,
            score,
            status,
            riskIndex,
            ...sources,
            riverDischarge: hydro?.riverDischarge ?? null,
            dischargeRatio: hydro?.dischargeRatio ?? null,
            rain3d: weather?.rain3d ?? null,
            avgMaxTemp7d: weather?.avgMaxTemp7d ?? null,
            factors
        };
    }

    cache.set(key, { time: Date.now(), value });
    return value;
}

module.exports = { getWaterData };