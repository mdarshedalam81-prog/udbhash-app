"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.handleLogin = handleLogin;
exports.handleRegister = handleRegister;
exports.handlePasswordReset = handlePasswordReset;
exports.handleHealthCheck = handleHealthCheck;
const admin = require("firebase-admin");
const passwordUtils_1 = require("./passwordUtils");
// Initialize Firebase Admin if not already initialized
if (!admin.apps.length) {
    admin.initializeApp();
}
const db = admin.firestore();
const auth = admin.auth();
async function handleLogin(req, res) {
    try {
        const { identifier, password } = req.body;
        const trimmedId = identifier.trim();
        let userDoc = null;
        let uid = '';
        const directDoc = await db.collection('users').doc(trimmedId).get();
        if (directDoc.exists) {
            userDoc = directDoc;
            uid = directDoc.id;
        }
        else {
            const querySnap = await db.collection('users')
                .where('mobileNumber', '==', trimmedId)
                .limit(1)
                .get();
            if (!querySnap.empty) {
                userDoc = querySnap.docs[0];
                uid = userDoc.id;
            }
            else {
                const idQuerySnap = await db.collection('users')
                    .where('identifier', '==', trimmedId)
                    .limit(1)
                    .get();
                if (!idQuerySnap.empty) {
                    userDoc = idQuerySnap.docs[0];
                    uid = userDoc.id;
                }
            }
        }
        if (!userDoc || !userDoc.exists) {
            return res.status(401).json({ message: 'আইডি অথবা পাসওয়ার্ড সঠিক নয়।' });
        }
        const userData = userDoc.data() || {};
        const passwordHash = userData.passwordHash;
        if (!passwordHash) {
            return res.status(401).json({ message: 'এই অ্যাকাউন্টের জন্য পাসওয়ার্ড সেট করা নেই। গুগল লগইন ব্যবহার করুন।' });
        }
        const isMatch = await (0, passwordUtils_1.verifyPassword)(password, passwordHash);
        if (!isMatch) {
            return res.status(401).json({ message: 'আইডি অথবা পাসওয়ার্ড সঠিক নয়।' });
        }
        const approvalStatus = userData.approvalStatus || 'PENDING';
        if (approvalStatus !== 'APPROVED') {
            return res.status(403).json({
                message: 'আপনার অ্যাকাউন্ট এখনো বিদ্যালয় প্রশাসনের অনুমোদনের অপেক্ষায় রয়েছে।'
            });
        }
        const role = userData.role || 'STUDENT';
        const firebaseCustomToken = await auth.createCustomToken(uid, {
            role: role,
            schoolCode: userData.schoolCode || ''
        });
        return res.status(200).json({
            firebaseCustomToken,
            accountStatus: approvalStatus,
            role: role,
            message: 'লগইন সফল হয়েছে।'
        });
    }
    catch (error) {
        console.error('Login error:', error);
        return res.status(500).json({ message: 'সার্ভারে সমস্যা হয়েছে। পরে আবার চেষ্টা করুন।' });
    }
}
async function handleRegister(req, res) {
    try {
        const { fullName, schoolCode, mobileNumber, password, role } = req.body;
        const trimmedMobile = mobileNumber.trim();
        const trimmedSchool = schoolCode.trim();
        const existingSnap = await db.collection('users')
            .where('mobileNumber', '==', trimmedMobile)
            .limit(1)
            .get();
        if (!existingSnap.empty) {
            return res.status(409).json({
                message: 'এই মোবাইল নম্বর দিয়ে ইতিমধ্যে অ্যাকাউন্ট নিবন্ধিত আছে।'
            });
        }
        const passwordHash = await (0, passwordUtils_1.hashPassword)(password);
        const assignedRole = (role || 'STUDENT').toUpperCase();
        const userRecord = await auth.createUser({
            displayName: fullName.trim(),
            password: password
        }).catch(async () => {
            return await auth.createUser({
                displayName: fullName.trim(),
                password: password
            });
        });
        const uid = userRecord.uid;
        await db.collection('users').doc(uid).set({
            fullName: fullName.trim(),
            schoolCode: trimmedSchool,
            mobileNumber: trimmedMobile,
            passwordHash: passwordHash,
            role: assignedRole,
            approvalStatus: 'PENDING',
            createdAt: admin.firestore.FieldValue.serverTimestamp()
        });
        return res.status(201).json({
            requestId: uid,
            status: 'PENDING',
            message: 'নিবন্ধন অনুরোধ সফলভাবে জমা হয়েছে। প্রশাসনিক অনুমোদনের পর লগইন করতে পারবেন।'
        });
    }
    catch (error) {
        console.error('Registration error:', error);
        return res.status(500).json({ message: 'নিবন্ধন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।' });
    }
}
async function handlePasswordReset(req, res) {
    try {
        const { identifier, schoolCode, mobileNumber } = req.body;
        const trimmedId = (identifier || '').trim();
        const trimmedMobile = (mobileNumber || '').trim();
        const trimmedSchool = (schoolCode || '').trim();
        let querySnap = null;
        if (trimmedMobile) {
            querySnap = await db.collection('users')
                .where('schoolCode', '==', trimmedSchool)
                .where('mobileNumber', '==', trimmedMobile)
                .limit(1)
                .get();
        }
        if ((!querySnap || querySnap.empty) && trimmedId) {
            querySnap = await db.collection('users')
                .where('schoolCode', '==', trimmedSchool)
                .where('identifier', '==', trimmedId)
                .limit(1)
                .get();
        }
        if (!querySnap || querySnap.empty) {
            return res.status(404).json({ message: 'প্রদত্ত তথ্যের সাথে কোনো অ্যাকাউন্ট পাওয়া যায়নি।' });
        }
        return res.status(200).json({
            status: 'SUBMITTED',
            message: 'পাসওয়ার্ড রিসেট অনুরোধ গৃহীত হয়েছে। যাচাইয়ের পর নির্দেশনা পাঠানো হবে।'
        });
    }
    catch (error) {
        console.error('Password reset error:', error);
        return res.status(500).json({ message: 'অনুরোধ প্রক্রিয়াকরণ করা যায়নি।' });
    }
}
async function handleHealthCheck(req, res) {
    return res.status(200).json({ status: 'OK', service: 'UDBHASH Secure Auth Cloud Function' });
}
//# sourceMappingURL=authController.js.map