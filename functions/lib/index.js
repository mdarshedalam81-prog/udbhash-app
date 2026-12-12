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
// Auth Endpoints matching Android Retrofit client
app.post('/auth/login', (0, rateLimiter_1.authRateLimiter)(5, 60 * 1000), validationMiddleware_1.validateLoginRequest, authController_1.handleLogin);
app.post('/auth/register', (0, rateLimiter_1.authRateLimiter)(3, 60 * 1000), validationMiddleware_1.validateRegisterRequest, authController_1.handleRegister);
app.post('/auth/password-reset', (0, rateLimiter_1.authRateLimiter)(3, 60 * 1000), validationMiddleware_1.validatePasswordResetRequest, authController_1.handlePasswordReset);
app.get('/auth/health', authController_1.handleHealthCheck);
// Export as Firebase HTTPS Function named 'api'
exports.api = functions.https.onRequest(app);
//# sourceMappingURL=index.js.map