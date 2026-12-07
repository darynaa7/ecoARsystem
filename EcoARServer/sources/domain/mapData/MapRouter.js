const Router = require("express");
const router = new Router();
const mapController = require('./MapController');

router.post('/data', mapController.fetchAirQuality);

module.exports = router;