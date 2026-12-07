const { Op, fn, col, UniqueConstraintError } = require("sequelize");
const UserList = require("../../model/dataModels/UserList");

class HttpError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

const UUID_RE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const MAX_LIMIT = 1000;

const round5 = (v) => Math.round(v * 1e5) / 1e5;

function cleanName(name, field = "name") {
    const value = typeof name === "string" ? name.trim() : "";
    if (!value || value.length > 100) throw new HttpError(400, `${field} must be 1..100 characters`);
    return value;
}

function parseCoords(lat, lon) {
    const la = Number(lat);
    const lo = Number(lon);
    if (lat == null || lon == null || !Number.isFinite(la) || !Number.isFinite(lo) ||
        Math.abs(la) > 90 || Math.abs(lo) > 180) {
        throw new HttpError(400, "valid lat (-90..90) and lon (-180..180) required");
    }
    return { lat: round5(la), lon: round5(lo) };
}

function parseDate(value, field) {
    const d = new Date(value);
    if (Number.isNaN(d.getTime())) throw new HttpError(400, `${field} is not a valid date`);
    return d;
}

function createListService({ type, model, fetchData, condition, listModel = UserList }) {
    const withCondition = (row) => {
        const data = row.toJSON();
        return { ...data, condition: condition(data) };
    };

    async function ownedList(userId, listId, options = {}) {
        if (typeof listId !== "string" || !UUID_RE.test(listId)) throw new HttpError(404, "list not found");
        const list = await listModel.findOne({ where: { id: listId, userId, type }, ...options });
        if (!list) throw new HttpError(404, "list not found");
        return list;
    }

    const listJson = (list, stats = {}) => ({
        id: list.id,
        name: list.name,
        recordsCount: stats.recordsCount || 0,
        lastSavedAt: stats.lastSavedAt || null,
        createdAt: list.createdAt
    });

    async function createList(userId, name) {
        try {
            const list = await listModel.create({ userId, type, name: cleanName(name) });
            return listJson(list);
        } catch (e) {
            if (e instanceof UniqueConstraintError) throw new HttpError(409, "list with this name already exists");
            throw e;
        }
    }

    async function getLists(userId) {
        const lists = await listModel.findAll({ where: { userId, type }, order: [["name", "ASC"]] });
        if (!lists.length) return [];

        const stats = await model.findAll({
            attributes: [
                "listId",
                [fn("COUNT", col("id")), "recordsCount"],
                [fn("MAX", col("createdAt")), "lastSavedAt"]
            ],
            where: { listId: lists.map((l) => l.id) },
            group: ["listId"],
            raw: true
        });
        const byId = new Map(stats.map((s) => [s.listId, {
            recordsCount: Number(s.recordsCount),
            lastSavedAt: s.lastSavedAt
        }]));

        return lists.map((l) => listJson(l, byId.get(l.id)));
    }

    async function renameList(userId, listId, newName) {
        const list = await ownedList(userId, listId);
        try {
            list.name = cleanName(newName, "name");
            await list.save();
            return { id: list.id, name: list.name };
        } catch (e) {
            if (e instanceof UniqueConstraintError) throw new HttpError(409, "list with this name already exists");
            throw e;
        }
    }

    async function deleteList(userId, listId) {
        const list = await ownedList(userId, listId);
        const removed = await list.sequelize.transaction(async (transaction) => {
            const count = await model.destroy({ where: { listId: list.id }, transaction });
            await list.destroy({ transaction });
            return count;
        });
        return { success: true, removedRecords: removed };
    }

    async function save({ userId, listId, lat, lon }) {
        const list = await ownedList(userId, listId);
        const point = parseCoords(lat, lon);

        const data = await fetchData(point.lat, point.lon);
        const row = await model.create({ userId, listId: list.id, ...point, ...data });

        return { list: { id: list.id, name: list.name }, record: withCondition(row) };
    }

    async function history({ userId, listId, lat, lon, from, to, order, limit }) {
        const list = await ownedList(userId, listId);
        const where = { listId: list.id };

        if ((lat != null) !== (lon != null)) throw new HttpError(400, "pass both lat and lon");
        if (lat != null) {
            const point = parseCoords(lat, lon);
            where.lat = point.lat;
            where.lon = point.lon;
        }

        if (from || to) {
            where.createdAt = {};
            if (from) where.createdAt[Op.gte] = parseDate(from, "from");
            if (to) where.createdAt[Op.lte] = parseDate(to, "to");
        }

        let max = limit == null ? MAX_LIMIT : Number(limit);
        if (!Number.isInteger(max) || max < 1) throw new HttpError(400, "limit must be a positive integer");
        max = Math.min(max, MAX_LIMIT);

        const rows = await model.findAll({
            where,
            order: [["createdAt", String(order).toLowerCase() === "asc" ? "ASC" : "DESC"]],
            limit: max
        });

        return rows.map(withCondition);
    }

    async function deleteRecord(userId, recordId) {
        if (typeof recordId !== "string" || !UUID_RE.test(recordId)) throw new HttpError(404, "record not found");
        const removed = await model.destroy({ where: { id: recordId, userId } });
        if (!removed) throw new HttpError(404, "record not found");
        return { success: true };
    }

    return { createList, getLists, renameList, deleteList, save, history, deleteRecord };
}

module.exports = { createListService, HttpError };
