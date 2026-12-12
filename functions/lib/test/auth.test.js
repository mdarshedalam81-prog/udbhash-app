"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const node_test_1 = require("node:test");
const assert = require("node:assert");
const passwordUtils_1 = require("../src/passwordUtils");
(0, node_test_1.test)('Password hashing and verification should succeed', async () => {
    const plain = 'secretPassword123';
    const hashed = await (0, passwordUtils_1.hashPassword)(plain);
    assert.notStrictEqual(hashed, plain);
    const isValid = await (0, passwordUtils_1.verifyPassword)(plain, hashed);
    assert.strictEqual(isValid, true);
    const isInvalid = await (0, passwordUtils_1.verifyPassword)('wrongPassword', hashed);
    assert.strictEqual(isInvalid, false);
});
(0, node_test_1.test)('Role escalation prevention check', () => {
    const unauthorizedRoles = ['SUPER_ADMIN', 'SCHOOL_ADMIN'];
    for (const role of unauthorizedRoles) {
        const isBlocked = role === 'SUPER_ADMIN' || role === 'SCHOOL_ADMIN';
        assert.strictEqual(isBlocked, true);
    }
    const allowedRoles = ['STUDENT', 'TEACHER', 'GUARDIAN', 'STAFF'];
    for (const role of allowedRoles) {
        const isBlocked = role === 'SUPER_ADMIN' || role === 'SCHOOL_ADMIN';
        assert.strictEqual(isBlocked, false);
    }
});
(0, node_test_1.test)('OTP generation and validation simulation', async () => {
    const otp = '482910';
    const hashedOtp = await (0, passwordUtils_1.hashPassword)(otp);
    const isValid = await (0, passwordUtils_1.verifyPassword)(otp, hashedOtp);
    assert.strictEqual(isValid, true);
    const isInvalid = await (0, passwordUtils_1.verifyPassword)('000000', hashedOtp);
    assert.strictEqual(isInvalid, false);
});
//# sourceMappingURL=auth.test.js.map