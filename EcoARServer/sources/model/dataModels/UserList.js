const { DataTypes } = require("sequelize");
const db = require("../../data/DBase");
const User = require("./User");


const UserList = db.define("UserList", {
    id: { type: DataTypes.UUID, defaultValue: DataTypes.UUIDV4, primaryKey: true },

    userId: {
        type: DataTypes.UUID,
        allowNull: false,
        references: { model: User, key: "id" },
        onDelete: "CASCADE"
    },
    type: {
        type: DataTypes.ENUM("air", "soil", "water"),
        allowNull: false
    },
    name: { type: DataTypes.STRING(100), allowNull: false }
}, {
    tableName: "UserLists",
    timestamps: true,
    indexes: [{ unique: true, fields: ["userId", "type", "name"] }]
});

module.exports = UserList;
