const { DataTypes } = require("sequelize");
const db = require('../../data/DBase');

const SoilData = db.define("SoilData", {

    id: {
        type: DataTypes.UUID,
        defaultValue: DataTypes.UUIDV4,
        primaryKey: true,
    },

    lat: {
        type: DataTypes.FLOAT,
        allowNull: false
    },

    lon: {
        type: DataTypes.FLOAT,
        allowNull: false
    },

    ph: DataTypes.FLOAT,

    organicCarbon: DataTypes.FLOAT,

    nitrogen: DataTypes.FLOAT,

    clay: DataTypes.FLOAT,

    sand: DataTypes.FLOAT,

    silt: DataTypes.FLOAT

}, {
    timestamps: true
});


module.exports = SoilData;