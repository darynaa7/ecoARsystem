const { getAirQuality } = require("../mapData/MapService");
const { getSoilData } = require("../soil/SoilServiсe");
const { airCondition, soilCondition } = require("../condition/ConditionService");

function convertSoil(s) {
    const div = (v, d) => (v == null ? null : Math.round((v / d) * 100) / 100);
    return {
        ph: div(s.ph, 10),
        organicCarbonPercent: div(s.organicCarbon, 100),
        nitrogenPercent: div(s.nitrogen, 1000),
        clayPercent: div(s.clay, 10)
    };
}

class MapController {

    async fetchAirQuality(req, res) {
        try {
            const { lat, lon } = req.body;

            if (lat == null || lon == null) {
                return res.status(400).json({
                    message: 'lat and lon required'
                });
            }

            const [airRes, soilRes] = await Promise.allSettled([
                getAirQuality(lat, lon),
                getSoilData(lat, lon)
            ]);

            if (airRes.status === 'rejected') {
                throw airRes.reason;
            }

            const data = airRes.value;

            let soil;
            if (soilRes.status === 'fulfilled') {
                soil = {
                    available: true,
                    ...convertSoil(soilRes.value),
                    condition: soilCondition(soilRes.value)
                };
            } else {
                console.error('Soil error:', soilRes.reason?.message);
                soil = {
                    available: false,
                    error: soilRes.reason?.message || 'Soil data unavailable'
                };
            }

            const result = {
                location: {
                    city: data.city,
                    state: data.state,
                    country: data.country,
                    coordinates: {
                        lat: data.location.coordinates[1],
                        lon: data.location.coordinates[0]
                    }
                },
                pollution: {
                    aqi: data.current.pollution.aqius,
                    main: data.current.pollution.mainus,
                    condition: airCondition({ provider: "iqair", aqi: data.current.pollution.aqius })
                },
                weather: {
                    temperature: data.current.weather.tp,
                    humidity: data.current.weather.hu,
                    windSpeed: data.current.weather.ws
                },
                soil
            };

            return res.json(result);

        } catch (error) {
            console.error('IQAir error:', error.response?.data || error.message);

            return res.status(500).json({
                message: 'Failed to fetch air quality',
                error: error.response?.data || error.message
            });
        }
    }
}

module.exports = new MapController();

