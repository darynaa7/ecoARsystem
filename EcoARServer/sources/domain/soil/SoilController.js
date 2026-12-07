
const { getSoilData } = require("../soil/SoilServiсe");
const SoilData = require("../../model/dataModels/SoilData");
const { soilCondition } = require("../condition/ConditionService");

async function fetchByLocation(req, res) {
    try {
        const { lat, lon } = req.body;

        if (!lat || !lon) {
            return res.status(400).json({
                message: "lat and lon required"
            });
        }

        const data = await getSoilData(lat, lon);

        const saved = await SoilData.create({
            lat,
            lon,
            ...data
        });

        return res.json({ ...saved.toJSON(), condition: soilCondition(saved) });

    } catch (error) {

        console.error(error.message);

        return res.status(500).json({
            message: error.message || "Server error"
        });

    }
}

module.exports = {
    fetchByLocation
};

