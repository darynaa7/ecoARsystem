// sources/domain/recommendation/RecommendationService.js
// Replaces AiService.js from the previous step.
const axios = require("axios");
const crypto = require("crypto");

async function callAi(prompt) {
    const { data } = await axios.post(
        process.env.AI_API_URL,
        {
            model: process.env.AI_MODEL,
            messages: [
                { role: "system", content: "You are an environmental and agronomy expert. Reply with valid JSON only, no markdown." },
                { role: "user", content: prompt }
            ],
            temperature: 0.3,
            max_tokens: 900
        },
        { headers: { Authorization: `Bearer ${process.env.AI_API_KEY}` }, timeout: 30000 }
    );
    return data.choices[0].message.content;
}

function extractJson(text) {
    const start = text.indexOf("{");
    const end = text.lastIndexOf("}");
    if (start === -1 || end === -1) throw new Error("AI did not return JSON");
    return JSON.parse(text.slice(start, end + 1));
}

function buildPrompt({ air, weather, soil, water }, lang) {
    return `Data shown on the main screen of an ecology app (null or missing = no data):
${JSON.stringify({ air, weather, soil, water }, null, 1)}

Notes: air.aqi uses the OpenWeather scale 1 (best) to 5 (worst). "score" fields are the app rating 1-5, where 5 is best.
Soil values: ph, organicCarbon (g/kg), nitrogen (g/kg), clay/sand/silt (%), moisture (%), type.
Water: nearest water body, distance in km.

Write recommendations in language "${lang}" for three sections: air, soil, water.
Return ONLY this JSON:
{
 "air":   {"status": "good|moderate|bad|unknown", "title": "<2-3 word status>", "text": "<2-3 sentences of practical advice>"},
 "soil":  {"status": "...", "title": "...", "text": "..."},
 "water": {"status": "...", "title": "...", "text": "..."}
}
Rules: base advice only on the given data, never invent numbers, max 40 words per text.
Air = outdoor activity, windows, masks. Soil = suitable crops, pH/fertilizer, watering. Water = safe or unsafe for drinking, swimming, irrigation.
If a section has no data use status "unknown" and say data is unavailable.`;
}

// ---- rule-based fallback (used when the AI is down or rate-limited) -----------
function fallbackRecommendations({ air, soil, water }) {
    const out = {};

    if (air?.aqi == null) out.air = { status: "unknown", title: "Немає даних", text: "Дані про якість повітря недоступні." };
    else if (air.aqi <= 2) out.air = { status: "good", title: "Добрий стан", text: "Якість повітря добра. Умови сприятливі для перебування на відкритому повітрі та фізичної активності." };
    else if (air.aqi === 3) out.air = { status: "moderate", title: "Помірний стан", text: "Чутливим людям варто обмежити тривалі навантаження на вулиці." };
    else out.air = { status: "bad", title: "Поганий стан", text: "Повітря забруднене. Обмежте перебування надворі та провітрювання, за потреби використовуйте маску." };

    if (soil?.ph == null) out.soil = { status: "unknown", title: "Немає даних", text: "Дані про ґрунт недоступні." };
    else if (soil.ph >= 6 && soil.ph <= 7.5) out.soil = { status: "good", title: "Добрий стан", text: "Кислотність ґрунту оптимальна для більшості рослин." };
    else if (soil.ph < 6) out.soil = { status: "moderate", title: "Кислий ґрунт", text: "Ґрунт кислуватий. Розгляньте вапнування та внесення органічних добрив." };
    else out.soil = { status: "moderate", title: "Лужний ґрунт", text: "Ґрунт лужний. Додайте органіку або торф, добирайте стійкі культури." };

    if (!water || water.score == null) out.water = { status: "unknown", title: "Немає даних", text: "Дані про якість води недоступні." };
    else if (water.score >= 4) out.water = { status: "good", title: "Добрий стан", text: "Показники води в нормі." };
    else if (water.score === 3) out.water = { status: "moderate", title: "Задовільний стан", text: "Використовуйте воду обережно, краще з додатковою перевіркою." };
    else out.water = { status: "bad", title: "Поганий стан", text: "Виявлено несприятливі показники якості води. Рекомендується уникати використання води без додаткового очищення та перевірки." };

    return out;
}

const cache = new Map();
const TTL_MS = 30 * 60 * 1000;

async function getRecommendations(input, lang = "uk") {
    const key = crypto.createHash("sha1").update(JSON.stringify([input, lang])).digest("hex");
    const hit = cache.get(key);
    if (hit && Date.now() - hit.time < TTL_MS) return { ...hit.value, cached: true };

    let value;
    try {
        const parsed = extractJson(await callAi(buildPrompt(input, lang)));
        const fb = fallbackRecommendations(input);
        value = { source: "ai" };
        for (const k of ["air", "soil", "water"]) {
            value[k] = parsed[k]?.text ? parsed[k] : fb[k]; // fill any missing section
        }
    } catch (e) {
        console.error("AI recommendation failed:", e.response?.data || e.message);
        value = { source: "fallback", ...fallbackRecommendations(input) };
    }

    cache.set(key, { time: Date.now(), value });
    return value;
}

module.exports = { getRecommendations };