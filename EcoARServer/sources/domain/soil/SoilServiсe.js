

const axios = require("axios");


const PROVIDERS = [
    {
        name: "openepi",
        url: "https://api.openepi.io/soil/property",
        params: (lat, lon) => [
            ["lat", lat], ["lon", lon],
            ["depths", "0-5cm"], ["values", "mean"],
            ...PROPERTIES.map(p => ["properties", p])
        ]
    },
    {
        name: "isric",
        url: "https://rest.isric.org/soilgrids/v2.0/properties/query",
        params: (lat, lon) => [
            ["lat", lat], ["lon", lon],
            ["depth", "0-5cm"], ["value", "mean"],
            ...PROPERTIES.map(p => ["property", p])
        ]
    }
];

const PROPERTIES = ["phh2o", "soc", "nitrogen", "clay", "sand", "silt"];
const REQUEST_TIMEOUT_MS = 15000;


const NEIGHBOR_SEARCH = true;
const NEIGHBOR_DISTANCES_M = [300, 700];


function buildUrl(provider, lat, lon) {
    const query = new URLSearchParams();
    for (const [key, value] of provider.params(lat, lon)) {
        query.append(key, String(value));
    }
    return `${provider.url}?${query.toString()}`;
}

function parseLayers(data) {
    const layers = data?.properties?.layers;

    if (!Array.isArray(layers)) {
        throw new Error("Unexpected soil API response");
    }

    const getValue = (name) => {
        const layer = layers.find(l => l.name === name);
        const depth = layer?.depths?.find(d => d.label === "0-5cm") ?? layer?.depths?.[0];
        const value = depth?.values?.mean;

        return typeof value === "number" && Number.isFinite(value) ? value : null;
    };

    return {
        ph: getValue("phh2o"),
        organicCarbon: getValue("soc"),
        nitrogen: getValue("nitrogen"),
        clay: getValue("clay"),
        sand: getValue("sand"),
        silt: getValue("silt")
    };
}

function isEmpty(result) {
    return Object.values(result).every(v => v === null);
}

function errorText(error) {
    const apiError = error?.response?.data;
    if (apiError) {
        return typeof apiError === "string" ? apiError : JSON.stringify(apiError);
    }
    return error?.message || "Unknown error";
}


async function fetchPoint(lat, lon) {
    const errors = [];

    for (const provider of PROVIDERS) {
        try {
            const response = await axios.get(buildUrl(provider, lat, lon), { timeout: REQUEST_TIMEOUT_MS });
            return parseLayers(response.data);
        } catch (error) {
            errors.push(`${provider.name}: ${errorText(error)}`);
        }
    }

    throw new Error(`Soil data unavailable (${errors.join("; ")})`);
}

function ringPoints(lat, lon, distanceM) {
    const dLat = distanceM / 111320;
    const dLon = distanceM / (111320 * Math.max(Math.cos(lat * Math.PI / 180), 0.01));
    const clampLat = v => Math.max(-89.99, Math.min(89.99, v));

    return [
        { lat: clampLat(lat + dLat), lon },
        { lat, lon: lon + dLon },
        { lat: clampLat(lat - dLat), lon },
        { lat, lon: lon - dLon }
    ];
}

async function getSoilData(lat, lon) {
    const center = await fetchPoint(lat, lon);

    if (!isEmpty(center) || !NEIGHBOR_SEARCH) {
        return center;
    }

    for (const distanceM of NEIGHBOR_DISTANCES_M) {
        const results = await Promise.allSettled(
            ringPoints(lat, lon, distanceM).map(p => fetchPoint(p.lat, p.lon))
        );

        const hit = results.find(r => r.status === "fulfilled" && !isEmpty(r.value));

        if (hit) {
            console.log(`Soil: no data at ${lat},${lon}, used nearest pixel ~${distanceM} m away`);
            return hit.value;
        }
    }

    return center;
}

module.exports = {
    getSoilData
};

