const { DataTypes } = require("sequelize");
const db = require("../../data/DBase");
const User = require("./User");
const UserList = require("./UserList");

const SoilList = db.define("SoilList", {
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

    ph: DataTypes.FLOAT,
    organicCarbon: DataTypes.FLOAT,
    nitrogen: DataTypes.FLOAT,
    clay: DataTypes.FLOAT,
    sand: DataTypes.FLOAT,
    silt: DataTypes.FLOAT
}, {
    tableName: "SoilLists",
    timestamps: true,
    indexes: [{ fields: ["listId", "createdAt"] }]
});

module.exports = SoilList;
