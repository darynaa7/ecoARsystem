const { DataTypes } = require("sequelize");
const db = require("../../data/DBase");
const User = require("./User");
const UserList = require("./UserList");

const WaterList = db.define("WaterList", {
    id: { type: DataTypes.UUID, defaultValue: DataTypes.UUIDV4, primaryKey: true },

    userId: {
        type: DataTypes.UUID,
        allowNull: false,
        references: { model: User, key: "id" },
        onDelete: "CASCADE"
    },
    listId: {
        type: DataTypes.UUID,
        allowNull: false,
        references: { model: UserList, key: "id" },
        onDelete: "CASCADE"
    },

    lat: { type: DataTypes.FLOAT, allowNull: false },
    lon: { type: DataTypes.FLOAT, allowNull: false },

    waterName: DataTypes.STRING,
    waterType: DataTypes.STRING,
    distanceKm: DataTypes.FLOAT,
    waterLat: DataTypes.FLOAT,
    waterLon: DataTypes.FLOAT,

    score: DataTypes.INTEGER,
    status: DataTypes.STRING,
    riskIndex: DataTypes.INTEGER,

    wastewaterPlants: DataTypes.INTEGER,
    industrialAreas: DataTypes.INTEGER,
    landfills: DataTypes.INTEGER,
    quarries: DataTypes.INTEGER,
    farmlandAreas: DataTypes.INTEGER,
    farmyards: DataTypes.INTEGER,
    fuelStations: DataTypes.INTEGER,

    riverDischarge: DataTypes.FLOAT,
    dischargeRatio: DataTypes.FLOAT,
    rain3d: DataTypes.FLOAT,
    avgMaxTemp7d: DataTypes.FLOAT,

    factors: DataTypes.JSONB
}, {
    tableName: "WaterLists",
    timestamps: true,
    indexes: [{ fields: ["listId", "createdAt"] }]
});

module.exports = WaterList;
