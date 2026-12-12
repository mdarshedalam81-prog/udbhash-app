"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.hashPassword = hashPassword;
exports.verifyPassword = verifyPassword;
const bcrypt = require("bcryptjs");
const SALT_ROUNDS = 12;
async function hashPassword(plainText) {
    const salt = await bcrypt.genSalt(SALT_ROUNDS);
    return bcrypt.hash(plainText, salt);
}
async function verifyPassword(plainText, hash) {
    return bcrypt.compare(plainText, hash);
}
//# sourceMappingURL=passwordUtils.js.map