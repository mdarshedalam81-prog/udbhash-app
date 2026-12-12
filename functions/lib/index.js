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
// Root & Health Checks for Render and browsers
app.get('/', (_req, res) => {
    res.status(200).json({
        status: 'ONLINE',
        service: 'UDBHASH Authentication API',
        uptime: process.uptime()
    });
});
app.get('/healthz', (_req, res) => {
    res.status(200).send('OK');
});
// Hardened Endpoints with Distributed Rate Limiting & Validation
app.post('/auth/login', (0, rateLimiter_1.distributedRateLimiter)(5, 60 * 1000), validationMiddleware_1.validateLoginRequest, authController_1.handleLogin);
app.post('/auth/register', (0, rateLimiter_1.distributedRateLimiter)(3, 60 * 1000), validationMiddleware_1.validateRegisterRequest, authController_1.handleRegister);
app.post('/auth/password-reset', (0, rateLimiter_1.distributedRateLimiter)(3, 60 * 1000), validationMiddleware_1.validatePasswordResetRequest, authController_1.handlePasswordResetRequest);
app.post('/auth/password-verify-reset', (0, rateLimiter_1.distributedRateLimiter)(5, 60 * 1000), authController_1.handleVerifyAndResetPassword);
app.get('/auth/health', authController_1.handleHealthCheck);
// Export for Firebase Cloud Functions
exports.api = functions.https.onRequest(app);
// Standalone Server Support for Render.com, Containers, or VPS
const PORT = Number(process.env.PORT) || 8080;
app.listen(PORT, '0.0.0.0', () => {
    console.log(`UDBHASH Auth Server successfully running on port ${PORT}`);
});
//# sourceMappingURL=index.js.map