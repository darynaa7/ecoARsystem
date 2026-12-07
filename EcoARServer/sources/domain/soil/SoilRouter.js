const Router = require("express");
const router = new Router();

const soilController = require("../soil/SoilController");
const { getSoilData } = require("../soil/SoilServiсe");
const SoilList = require("../../model/dataModels/SoilList");
const { createListService } = require("../lists/ListService");
const { registerListRoutes } = require("../lists/ListRoutes");
const { soilCondition } = require("../condition/ConditionService");

router.post("/fetch", soilController.fetchByLocation);

registerListRoutes(router, createListService({
    type: "soil",
    model: SoilList,
    fetchData: getSoilData,
    condition: soilCondition
}));

module.exports = router;



