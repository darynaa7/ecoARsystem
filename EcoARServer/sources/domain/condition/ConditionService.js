
const CONDITIONS = ["excellent", "average", "degraded", "severe", "unknown"];

const make = (level) => (CONDITIONS.includes(level) ? level : "unknown");

const isNum = (v) => typeof v === "number" && Number.isFinite(v);


const OPENWEATHER_AQI_LEVEL = { 1: "excellent", 2: "average", 3: "degraded", 4: "severe", 5: "severe" };

function iqairLevel(aqi) {
    if (aqi <= 50) return "excellent";
    if (aqi <= 100) return "average";
    if (aqi <= 150) return "degraded";
    return "severe";
}


function airCondition(air) {
    if (!air || !isNum(air.aqi)) return make("unknown");

    const level = air.provider === "iqair"
        ? iqairLevel(air.aqi)
        : OPENWEATHER_AQI_LEVEL[Math.round(air.aqi)];

    return make(level);
}


const WATER_SCORE_LEVEL = { 5: "excellent", 4: "average", 3: "degraded", 2: "severe", 1: "severe" };

function waterCondition(water) {
    if (!water || !isNum(water.score)) return make("unknown");

    return make(WATER_SCORE_LEVEL[Math.round(water.score)]);
}



function normalizeSoil(s) {
    const div = (v, d) => (isNum(v) ? v / d : null);
    return {
        ph: isNum(s.ph) ? (s.ph > 14 ? s.ph / 10 : s.ph) : null,
        organicCarbon: div(s.organicCarbon, 100),
        nitrogen: div(s.nitrogen, 1000),
        clay: div(s.clay, 10),
        sand: div(s.sand, 10)
    };
}


function soilCondition(soil) {
    if (!soil) return make("unknown");

    const s = normalizeSoil(soil);
    let points = 0;
    let max = 0;

    if (s.ph != null) {
        max += 2;
        if (s.ph >= 6 && s.ph <= 7.5) points += 2;
        else if (s.ph >= 5.5 && s.ph <= 8) points += 1;
    }

    if (s.organicCarbon != null) {
        max += 2;
        if (s.organicCarbon >= 2) points += 2;
        else if (s.organicCarbon >= 1) points += 1;
    }

    if (s.nitrogen != null) {
        max += 2;
        if (s.nitrogen >= 0.15) points += 2;
        else if (s.nitrogen >= 0.08) points += 1;
    }

    if (s.clay != null && s.sand != null) {
        max += 2;
        if (s.sand >= 85 || s.clay > 50) points += 0; // піщаний або дуже глинистий ґрунт
        else if (s.clay >= 10 && s.clay <= 40 && s.sand < 70) points += 2;
        else points += 1;
    }

    if (max < 4) return make("unknown");

    const ratio = points / max;
    let level;
    if (ratio >= 0.8) level = "excellent";
    else if (ratio >= 0.55) level = "average";
    else if (ratio >= 0.3) level = "degraded";
    else level = "severe";

    return make(level);
}

module.exports = { CONDITIONS, airCondition, waterCondition, soilCondition };