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

// Hardened Endpoints with Distributed Rate Limiting & Validation
app.post('/auth/login', distributedRateLimiter(5, 60 * 1000), validateLoginRequest, handleLogin);
app.post('/auth/register', distributedRateLimiter(3, 60 * 1000), validateRegisterRequest, handleRegister);
app.post('/auth/password-reset', distributedRateLimiter(3, 60 * 1000), validatePasswordResetRequest, handlePasswordResetRequest);
app.post('/auth/password-verify-reset', distributedRateLimiter(5, 60 * 1000), handleVerifyAndResetPassword);
app.get('/auth/health', handleHealthCheck);

export const api = functions.https.onRequest(app);

// Standalone Server Support (e.g. Render.com / VPS / Container)
const PORT = process.env.PORT || 8080;
if (process.env.NODE_ENV !== 'test' && !process.env.FUNCTION_NAME && !process.env.K_SERVICE) {
  app.listen(PORT, () => {
    console.log(`UDBHASH Auth Server running on port ${PORT}`);
  });
}
