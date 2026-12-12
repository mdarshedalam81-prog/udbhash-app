"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.auth = exports.db = void 0;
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
            console.warn('Failed to parse FIREBASE_SERVICE_ACCOUNT, falling back to default credentials:', e);
            admin.initializeApp();
        }
    }
    else {
        admin.initializeApp();
    }
}
exports.db = admin.firestore();
exports.auth = admin.auth();
exports.default = admin;
//# sourceMappingURL=firebaseInit.js.map