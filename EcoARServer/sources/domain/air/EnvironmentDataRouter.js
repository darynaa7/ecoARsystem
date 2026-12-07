const express = require('express');
const router = express.Router();
const EnvironmentController = require('./EnvironmentDataController');
const { getEnvironmentData } = require('./EnvironmentService');
const AirList = require('../../model/dataModels/AirList');
const { createListService } = require('../lists/ListService');
const { registerListRoutes } = require('../lists/ListRoutes');
const { airCondition } = require('../condition/ConditionService');

router.post('/fetch', EnvironmentController.fetchByLocation);

registerListRoutes(router, createListService({
    type: "air",
    model: AirList,
    fetchData: getEnvironmentData,
    condition: airCondition
}));

module.exports = router;

