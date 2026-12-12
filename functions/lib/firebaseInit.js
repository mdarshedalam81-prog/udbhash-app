"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.auth = exports.db = exports.getAuth = exports.getDb = void 0;
const admin = require("firebase-admin");
if (!admin.apps.length) {
    if (process.env.FIREBASE_SERVICE_ACCOUNT) {
        try {
            const creds = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT);
            admin.initializeApp({
                credential: admin.credential.cert(creds)
            });
        }
        catch (e) {
            console.error('Failed to parse FIREBASE_SERVICE_ACCOUNT:', e);
        }
    }
    else {
        try {
            admin.initializeApp();
        }
        catch {
            console.warn('Firebase credentials not detected on startup. Server running in standby mode.');
        }
    }
}
const getDb = () => {
    if (!admin.apps.length) {
        throw new Error('Firebase Admin not initialized. Please set FIREBASE_SERVICE_ACCOUNT in Render Environment Variables.');
    }
    return admin.firestore();
};
exports.getDb = getDb;
const getAuth = () => {
    if (!admin.apps.length) {
        throw new Error('Firebase Admin not initialized. Please set FIREBASE_SERVICE_ACCOUNT in Render Environment Variables.');
    }
    return admin.auth();
};
exports.getAuth = getAuth;
exports.db = new Proxy({}, {
    get: (_target, prop) => {
        return (0, exports.getDb)()[prop];
    }
});
exports.auth = new Proxy({}, {
    get: (_target, prop) => {
        return (0, exports.getAuth)()[prop];
    }
});
exports.default = admin;
//# sourceMappingURL=firebaseInit.js.map