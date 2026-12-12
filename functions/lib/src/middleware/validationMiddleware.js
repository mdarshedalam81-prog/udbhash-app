"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.validateLoginRequest = validateLoginRequest;
exports.validateRegisterRequest = validateRegisterRequest;
exports.validatePasswordResetRequest = validatePasswordResetRequest;
function validateLoginRequest(req, res, next) {
    const { identifier, password } = req.body || {};
    if (!identifier || typeof identifier !== 'string' || identifier.trim() === '') {
        res.status(400).json({ message: 'বৈধ আইডি বা মোবাইল নম্বর প্রদান করুন।' });
        return;
    }
    if (!password || typeof password !== 'string' || password.length < 6) {
        res.status(400).json({ message: 'পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।' });
        return;
    }
    next();
}
function validateRegisterRequest(req, res, next) {
    const { fullName, schoolCode, mobileNumber, password, role } = req.body || {};
    if (!fullName || typeof fullName !== 'string' || fullName.trim() === '') {
        res.status(400).json({ message: 'পূর্ণ নাম আবশ্যক।' });
        return;
    }
    if (!schoolCode || typeof schoolCode !== 'string' || schoolCode.trim() === '') {
        res.status(400).json({ message: 'স্কুল কোড আবশ্যক।' });
        return;
    }
    if (!mobileNumber || typeof mobileNumber !== 'string' || mobileNumber.trim() === '') {
        res.status(400).json({ message: 'মোবাইল নম্বর আবশ্যক।' });
        return;
    }
    if (!password || typeof password !== 'string' || password.length < 6) {
        res.status(400).json({ message: 'পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।' });
        return;
    }
    const requestedRole = (role || 'STUDENT').toUpperCase();
    if (requestedRole === 'SUPER_ADMIN' || requestedRole === 'SCHOOL_ADMIN') {
        res.status(403).json({ message: 'এই রোলটি সরাসরি নিবন্ধন করা যাবে না।' });
        return;
    }
    next();
}
function validatePasswordResetRequest(req, res, next) {
    const { identifier, schoolCode, mobileNumber } = req.body || {};
    if (!identifier && !mobileNumber) {
        res.status(400).json({ message: 'আইডি অথবা মোবাইল নম্বর প্রদান করুন।' });
        return;
    }
    if (!schoolCode) {
        res.status(400).json({ message: 'স্কুল কোড আবশ্যক।' });
        return;
    }
    next();
}
//# sourceMappingURL=validationMiddleware.js.map