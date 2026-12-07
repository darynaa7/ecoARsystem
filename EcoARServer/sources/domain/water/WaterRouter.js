

const Router = require("express");
const router = new Router();

const waterController = require("../water/WaterController");
const { getWaterData } = require("./WaterService");
const WaterList = require("../../model/dataModels/WaterList");
const { createListService } = require("../lists/ListService");
const { registerListRoutes } = require("../lists/ListRoutes");
const { waterCondition } = require("../condition/ConditionService");

router.post("/fetch", waterController.fetchByLocation);

registerListRoutes(router, createListService({
    type: "water",
    model: WaterList,
    fetchData: getWaterData,
    condition: waterCondition
}));

module.exports = router;
