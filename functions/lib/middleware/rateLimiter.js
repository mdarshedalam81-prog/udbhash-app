"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.authRateLimiter = authRateLimiter;
const ipRequestMap = new Map();
// Simple in-memory rate limiter (5 attempts per minute per IP for auth endpoints)
function authRateLimiter(maxAttempts = 5, windowMs = 60 * 1000) {
    return (req, res, next) => {
        const ip = req.ip || req.headers['x-forwarded-for'] || 'unknown-ip';
        const key = `${ip}`;
        const now = Date.now();
        let entry = ipRequestMap.get(key);
        if (!entry || now > entry.resetTime) {
            entry = { count: 1, resetTime: now + windowMs };
            ipRequestMap.set(key, entry);
            return next();
        }
        entry.count++;
        if (entry.count > maxAttempts) {
            return res.status(429).json({
                message: 'অনেকবার চেষ্টা করা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন। (Too many attempts. Please try again later.)'
            });
        }
        next();
    };
}
//# sourceMappingURL=rateLimiter.js.map