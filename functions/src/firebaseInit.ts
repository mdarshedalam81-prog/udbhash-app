import * as admin from 'firebase-admin';

if (!admin.apps.length) {
  if (process.env.FIREBASE_SERVICE_ACCOUNT) {
    try {
      const creds = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT);
      admin.initializeApp({
        credential: admin.credential.cert(creds)
      });
    } catch (e) {
      console.error('Failed to parse FIREBASE_SERVICE_ACCOUNT:', e);
    }
  } else {
    try {
      admin.initializeApp();
    } catch {
      console.warn('Firebase credentials not detected on startup. Server running in standby mode.');
    }
  }
}

export const getDb = (): FirebaseFirestore.Firestore => {
  if (!admin.apps.length) {
    throw new Error('Firebase Admin not initialized. Please set FIREBASE_SERVICE_ACCOUNT in Render Environment Variables.');
  }
  return admin.firestore();
};

export const getAuth = (): admin.auth.Auth => {
  if (!admin.apps.length) {
    throw new Error('Firebase Admin not initialized. Please set FIREBASE_SERVICE_ACCOUNT in Render Environment Variables.');
  }
  return admin.auth();
};

export const db: FirebaseFirestore.Firestore = new Proxy({} as FirebaseFirestore.Firestore, {
  get: (_target, prop) => {
    return (getDb() as any)[prop];
  }
});

export const auth: admin.auth.Auth = new Proxy({} as admin.auth.Auth, {
  get: (_target, prop) => {
    return (getAuth() as any)[prop];
  }
});

export default admin;
