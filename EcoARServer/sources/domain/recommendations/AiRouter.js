// sources/domain/recommendation/RecommendationRouter.js
const Router = require("express");
const router = new Router();
const controller = require("./AiController");

router.post("/", controller.recommend);

module.exports = router;
