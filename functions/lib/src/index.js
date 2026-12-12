"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.api = void 0;
const functions = require("firebase-functions");
const express = require("express");
const cors = require("cors");
const authController_1 = require("./authController");
const validationMiddleware_1 = require("./middleware/validationMiddleware");
const rateLimiter_1 = require("./middleware/rateLimiter");
const app = express();
app.use(cors({ origin: true }));
app.use(express.json());
// Hardened Endpoints with Distributed Rate Limiting & Validation
app.post('/auth/login', (0, rateLimiter_1.distributedRateLimiter)(5, 60 * 1000), validationMiddleware_1.validateLoginRequest, authController_1.handleLogin);
app.post('/auth/register', (0, rateLimiter_1.distributedRateLimiter)(3, 60 * 1000), validationMiddleware_1.validateRegisterRequest, authController_1.handleRegister);
app.post('/auth/password-reset', (0, rateLimiter_1.distributedRateLimiter)(3, 60 * 1000), validationMiddleware_1.validatePasswordResetRequest, authController_1.handlePasswordResetRequest);
app.post('/auth/password-verify-reset', (0, rateLimiter_1.distributedRateLimiter)(5, 60 * 1000), authController_1.handleVerifyAndResetPassword);
app.get('/auth/health', authController_1.handleHealthCheck);
exports.api = functions.https.onRequest(app);
// Standalone Server Support (e.g. Render.com / VPS / Container)
const PORT = process.env.PORT || 8080;
if (process.env.NODE_ENV !== 'test' && !process.env.FUNCTION_NAME && !process.env.K_SERVICE) {
    app.listen(PORT, () => {
        console.log(`UDBHASH Auth Server running on port ${PORT}`);
    });
}
//# sourceMappingURL=index.js.map