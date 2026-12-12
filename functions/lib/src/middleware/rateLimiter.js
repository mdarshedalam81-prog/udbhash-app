"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.distributedRateLimiter = distributedRateLimiter;
const firebaseInit_1 = require("../firebaseInit");
// Distributed rate limiter using Firestore transactions across multiple Cloud Functions instances
function distributedRateLimiter(maxAttempts = 5, windowMs = 60 * 1000) {
    return async (req, res, next) => {
        try {
            const ip = (req.ip || req.headers['x-forwarded-for'] || 'unknown-ip').toString();
            const path = req.path || 'auth';
            const rawKey = `${ip}_${path}`;
            const key = Buffer.from(rawKey).toString('base64').replace(/[/+=]/g, '_');
            const now = Date.now();
            const ref = firebaseInit_1.db.collection('rate_limits').doc(key);
            const limited = await firebaseInit_1.db.runTransaction(async (transaction) => {
                const doc = await transaction.get(ref);
                let count = 1;
                let resetTime = now + windowMs;
                if (doc.exists) {
                    const data = doc.data() || {};
                    if (now < data.resetTime) {
                        if (data.count >= maxAttempts) {
                            return true; // Rate limited
                        }
                        count = data.count + 1;
                        resetTime = data.resetTime;
                    }
                }
                transaction.set(ref, { count, resetTime });
                return false;
            });
            if (limited) {
                res.status(429).json({
                    message: 'অনেকবার চেষ্টা করা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন। (Too many attempts. Please try again later.)'
                });
                return;
            }
            next();
        }
        catch (error) {
            // Fail open if rate limit storage has transient error, but proceed
            console.error('Rate limiter error:', error);
            next();
        }
    };
}
//# sourceMappingURL=rateLimiter.js.map