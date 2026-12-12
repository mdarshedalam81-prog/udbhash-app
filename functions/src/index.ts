import * as functions from 'firebase-functions';
import * as express from 'express';
import * as cors from 'cors';
import { 
  handleLogin, 
  handleRegister, 
  handlePasswordResetRequest, 
  handleVerifyAndResetPassword, 
  handleHealthCheck 
} from './authController';
import { 
  validateLoginRequest, 
  validateRegisterRequest, 
  validatePasswordResetRequest 
} from './middleware/validationMiddleware';
import { distributedRateLimiter } from './middleware/rateLimiter';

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
app.post('/auth/login', distributedRateLimiter(5, 60 * 1000), validateLoginRequest, handleLogin);
app.post('/auth/register', distributedRateLimiter(3, 60 * 1000), validateRegisterRequest, handleRegister);
app.post('/auth/password-reset', distributedRateLimiter(3, 60 * 1000), validatePasswordResetRequest, handlePasswordResetRequest);
app.post('/auth/password-verify-reset', distributedRateLimiter(5, 60 * 1000), handleVerifyAndResetPassword);
app.get('/auth/health', handleHealthCheck);

// Export for Firebase Cloud Functions
export const api = functions.https.onRequest(app);

// Standalone Server Support for Render.com, Containers, or VPS
const PORT = Number(process.env.PORT) || 8080;
app.listen(PORT, '0.0.0.0', () => {
  console.log(`UDBHASH Auth Server successfully running on port ${PORT}`);
});
