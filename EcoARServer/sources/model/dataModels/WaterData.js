const { DataTypes } = require("sequelize");
const db = require("../../data/DBase");

const WaterData = db.define("WaterData", {

    id: {
        type: DataTypes.UUID,
        defaultValue: DataTypes.UUIDV4,
        primaryKey: true,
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
    timestamps: true
});

module.exports = WaterData;