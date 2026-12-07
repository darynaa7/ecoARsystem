const { getEnvironmentData } = require('.//EnvironmentService');
const EnvironmentData = require('../../model/dataModels/AirData');
const { airCondition } = require('../condition/ConditionService');


async function fetchByLocation(req, res) {
    try {
        const { lat, lon } = req.body;
        if (!lat || !lon) {
            return res.status(400).json({ message: 'lat and lon required' });
        }

        const data = await getEnvironmentData(lat, lon);

        const saved = await EnvironmentData.create({
            lat,
            lon,
            ...data
        });

        res.json({ ...saved.toJSON(), condition: airCondition(saved) });

    } catch (error) {
        console.error(error.message);

        res.status(500).json({
            message: error.message || 'Server error'
        });
    }
}

module.exports = {
    fetchByLocation
};

