// const { getWaterData } = require("./WaterService");
// const WaterData = require("../../model/dataModels/WaterData");
// const UserWaterData = require("../../model/dataModels/SavedWaterData");
// const { Op } = require("sequelize");
//
// async function fetchByLocation(req, res) {
//     try {
//         const { lat, lon } = req.body;
//
//         if (lat == null || lon == null) {
//             return res.status(400).json({
//                 message: "lat and lon required"
//             });
//         }
//
//         const data = await getWaterData(lat, lon);
//
//         const saved = await WaterData.create({
//             lat,
//             lon,
//             ...data
//         });
//
//         return res.json(saved);
//
//     } catch (error) {
//
//         console.error(error.message);
//
//         return res.status(500).json({
//             message: error.message || "Server error"
//         });
//
//     }
// }
//
//
// async function SaveForUser(req, res) {
//     try {
//
//         const userId = req.user?.id;
//
//         const { lat, lon } = req.body;
//
//         if (lat == null || lon == null) {
//             return res.status(400).json({
//                 message: "lat/lon required"
//             });
//         }
//
//         const data = await getWaterData(lat, lon);
//
//         const saved = await UserWaterData.create({
//             userId,
//             lat,
//             lon,
//             ...data
//         });
//
//         return res.json(saved);
//
//     } catch (e) {
//
//         console.error(e);
//
//         return res.status(500).json({
//             message: "error",
//             error: e.message
//         });
//
//     }
// }
//
//
// async function getUserHistory(req, res) {
//     try {
//
//         const userId = req.user?.id;
//
//         const { lat, lon, from, to } = req.query;
//
//         const where = {
//             userId
//         };
//
//         if (lat && lon) {
//             where.lat = lat;
//             where.lon = lon;
//         }
//
//         if (from && to) {
//             where.createdAt = {
//                 [Op.between]: [
//                     new Date(from),
//                     new Date(to)
//                 ]
//             };
//         }
//
//         const data = await UserWaterData.findAll({
//             where,
//             order: [["createdAt", "DESC"]]
//         });
//
//         return res.json(data);
//
//     } catch (e) {
//
//         console.error(e);
//
//         return res.status(500).json({
//             message: "error"
//         });
//
//     }
// }
//
// module.exports = {
//     fetchByLocation,
//     SaveForUser,
//     getUserHistory
// };


const { getWaterData } = require("./WaterService");
const WaterData = require("../../model/dataModels/WaterData");
const { waterCondition } = require("../condition/ConditionService");

async function fetchByLocation(req, res) {
    try {
        const { lat, lon } = req.body;

        if (lat == null || lon == null) {
            return res.status(400).json({
                message: "lat and lon required"
            });
        }

        const data = await getWaterData(lat, lon);

        const saved = await WaterData.create({
            lat,
            lon,
            ...data
        });

        return res.json({ ...saved.toJSON(), condition: waterCondition(saved) });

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
