const AuthManager = require("../authentification/AuthManager");
const { HttpError } = require("./ListService");

function wrap(fn) {
    return async (req, res) => {
        try {
            const result = await fn(req, res);
            if (!res.headersSent) res.json(result);
        } catch (e) {
            if (e instanceof HttpError) return res.status(e.status).json({ message: e.message });
            console.error(e);
            return res.status(500).json({ message: e.message || "Server error" });
        }
    };
}


function registerListRoutes(router, service) {
    const auth = AuthManager.authMiddleware;

    router.get("/user/lists", auth, wrap((req) => service.getLists(req.user.id)));

    router.post("/user/lists", auth, wrap(async (req, res) => {
        const list = await service.createList(req.user.id, req.body?.name);
        res.status(201).json(list);
    }));

    router.patch("/user/lists/:listId", auth, wrap((req) =>
        service.renameList(req.user.id, req.params.listId, req.body?.name)));

    router.delete("/user/lists/:listId", auth, wrap((req) =>
        service.deleteList(req.user.id, req.params.listId)));

    router.post("/user/save", auth, wrap(async (req, res) => {
        const result = await service.save({ userId: req.user.id, ...req.body });
        res.status(201).json(result);
    }));

    router.get("/user/history", auth, wrap((req) =>
        service.history({ userId: req.user.id, ...req.query })));

    router.delete("/user/history/:recordId", auth, wrap((req) =>
        service.deleteRecord(req.user.id, req.params.recordId)));
}

module.exports = { registerListRoutes };
