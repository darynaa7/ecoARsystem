const { DataTypes } = require("sequelize");
const db = require("../../data/DBase");
const User = require("./User");
const UserList = require("./UserList");


const AirList = db.define("AirList", {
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

    temperature: DataTypes.FLOAT,
    humidity: DataTypes.FLOAT,
    pressure: DataTypes.FLOAT,

    windSpeed: DataTypes.FLOAT,
    windDeg: DataTypes.FLOAT,

    aqi: DataTypes.INTEGER,
    pm2_5: DataTypes.FLOAT,
    pm10: DataTypes.FLOAT,
    no2: DataTypes.FLOAT,
    o3: DataTypes.FLOAT,
    co: DataTypes.FLOAT,
    so2: DataTypes.FLOAT
}, {
    tableName: "AirLists",
    timestamps: true,
    indexes: [{ fields: ["listId", "createdAt"] }]
});

module.exports = AirList;
