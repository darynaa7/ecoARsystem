// sources/domain/all/AllDataRouter.js
const Router = require("express");
const router = new Router();

const allController = require("./AllDataController");

router.post("/fetch", allController.fetchAll);

module.exports = router;
