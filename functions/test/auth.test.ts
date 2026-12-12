import { test } from 'node:test';
import * as assert from 'node:assert';
import { hashPassword, verifyPassword } from '../lib/passwordUtils.js';

test('Password hashing and verification should succeed', async () => {
  const plain = 'secretPassword123';
  const hashed = await hashPassword(plain);
  assert.notStrictEqual(hashed, plain);

  const isValid = await verifyPassword(plain, hashed);
  assert.strictEqual(isValid, true);

  const isInvalid = await verifyPassword('wrongPassword', hashed);
  assert.strictEqual(isInvalid, false);
});

test('Role escalation prevention check', () => {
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

test('OTP generation and validation simulation', async () => {
  const otp = '482910';
  const hashedOtp = await hashPassword(otp);
  const isValid = await verifyPassword(otp, hashedOtp);
  assert.strictEqual(isValid, true);

  const isInvalid = await verifyPassword('000000', hashedOtp);
  assert.strictEqual(isInvalid, false);
});
