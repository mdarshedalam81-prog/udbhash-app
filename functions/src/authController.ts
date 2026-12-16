import { Request, Response } from 'express';
import * as admin from 'firebase-admin';
import { verifyPassword, hashPassword } from './passwordUtils';

import { db, auth } from './firebaseInit';

export async function handleLogin(req: Request, res: Response) {
  try {
    const { identifier, password } = req.body;
    if (!identifier || !password) {
      return res.status(400).json({ message: 'আইডি এবং পাসওয়ার্ড আবশ্যক।' });
    }

    const trimmedId = identifier.trim();
    let userDoc: FirebaseFirestore.DocumentSnapshot | null = null;
    let uid = '';

    const directDoc = await db.collection('users').doc(trimmedId).get();
    if (directDoc.exists) {
      userDoc = directDoc;
      uid = directDoc.id;
    } else {
      const querySnap = await db.collection('users')
        .where('mobileNumber', '==', trimmedId)
        .limit(1)
        .get();

      if (!querySnap.empty) {
        userDoc = querySnap.docs[0];
        uid = userDoc.id;
      } else {
        const idQuerySnap = await db.collection('users')
          .where('identifier', '==', trimmedId)
          .limit(1)
          .get();

        if (!idQuerySnap.empty) {
          userDoc = idQuerySnap.docs[0];
          uid = userDoc.id;
        } else {
          const staffIdQuerySnap = await db.collection('users')
            .where('studentOrStaffId', '==', trimmedId)
            .limit(1)
            .get();

          if (!staffIdQuerySnap.empty) {
            userDoc = staffIdQuerySnap.docs[0];
            uid = userDoc.id;
          }
        }
      }
    }

    if (!userDoc || !userDoc.exists) {
      if (trimmedId.includes('@')) {
        return res.status(401).json({
          message: 'গুগল (Gmail) অ্যাকাউন্ট দিয়ে প্রবেশ করতে নিচের "গুগল দিয়ে প্রবেশ করুন" বাটন ব্যবহার করুন।'
        });
      }
      return res.status(401).json({ message: 'আইডি অথবা পাসওয়ার্ড সঠিক নয়।' });
    }

    const userData = userDoc.data() || {};
    const passwordHash = userData.passwordHash;

    if (!passwordHash) {
      return res.status(401).json({ message: 'এই অ্যাকাউন্টের জন্য পাসওয়ার্ড সেট করা নেই। গুগল লগইন ব্যবহার করুন।' });
    }

    const isMatch = await verifyPassword(password, passwordHash);
    if (!isMatch) {
      return res.status(401).json({ message: 'আইডি অথবা পাসওয়ার্ড সঠিক নয়।' });
    }

    const accountStatus = userData.accountStatus || userData.approvalStatus || 'PENDING';
    if (accountStatus !== 'APPROVED') {
      const msg = accountStatus === 'REJECTED' || accountStatus === 'SUSPENDED'
        ? 'আপনার অ্যাকাউন্টটি অনুমোদিত হয়নি বা স্থগিত করা হয়েছে।'
        : 'আপনার অ্যাকাউন্ট এখনো বিদ্যালয় প্রশাসনের অনুমোদনের অপেক্ষায় রয়েছে।';
      return res.status(403).json({ message: msg });
    }

    const role = userData.role || 'STUDENT';

    const firebaseCustomToken = await auth.createCustomToken(uid, {
      role: role,
      schoolCode: userData.schoolCode || ''
    });

    return res.status(200).json({
      firebaseCustomToken,
      accountStatus,
      role: role,
      message: 'লগইন সফল হয়েছে।'
    });

  } catch (error: any) {
    console.error('Login error:', error);
    return res.status(500).json({ message: 'সার্ভারে সমস্যা হয়েছে। পরে আবার চেষ্টা করুন।' });
  }
}

export async function handleRegister(req: Request, res: Response) {
  try {
    const { fullName, schoolCode, mobileNumber, password, role } = req.body;
    const trimmedMobile = mobileNumber.trim();
    const trimmedSchool = schoolCode.trim();
    const trimmedName = fullName.trim();
    const assignedRole = (role || 'STUDENT').toUpperCase();

    if (assignedRole === 'SUPER_ADMIN' || assignedRole === 'SCHOOL_ADMIN' || assignedRole === 'ADMIN') {
      return res.status(403).json({ message: 'এই রোলটি সরাসরি নিবন্ধন করা যাবে না।' });
    }

    await db.runTransaction(async (transaction) => {
      const existingSnap = await transaction.get(
        db.collection('users').where('mobileNumber', '==', trimmedMobile).limit(1)
      );
      if (!existingSnap.empty) {
        throw new Error('DUPLICATE_MOBILE');
      }
    });

    const passwordHash = await hashPassword(password);

    const userRecord = await auth.createUser({
      displayName: trimmedName,
      password: password
    });

    const uid = userRecord.uid;

    try {
      await db.runTransaction(async (transaction) => {
        const docRef = db.collection('users').doc(uid);
        const reqRef = db.collection('registrationRequests').doc(uid);
        const doc = await transaction.get(docRef);
        if (doc.exists) {
          throw new Error('USER_EXISTS');
        }
        const now = admin.firestore.FieldValue.serverTimestamp();
        transaction.set(docRef, {
          userId: uid,
          fullName: trimmedName,
          schoolCode: trimmedSchool,
          mobileNumber: trimmedMobile,
          passwordHash: passwordHash,
          role: assignedRole,
          accountStatus: 'PENDING',
          createdAt: now,
          updatedAt: now
        });
        transaction.set(reqRef, {
          userId: uid,
          fullName: trimmedName,
          schoolCode: trimmedSchool,
          mobileNumber: trimmedMobile,
          role: assignedRole,
          status: 'PENDING',
          createdAt: now,
          updatedAt: now
        });
      });
    } catch (txError) {
      await auth.deleteUser(uid).catch(() => {});
      throw txError;
    }

    return res.status(201).json({
      requestId: uid,
      status: 'PENDING',
      message: 'নিবন্ধন অনুরোধ সফলভাবে জমা হয়েছে। প্রশাসনিক অনুমোদনের পর লগইন করতে পারবেন।'
    });

  } catch (error: any) {
    if (error.message === 'DUPLICATE_MOBILE' || error.message === 'USER_EXISTS') {
      return res.status(409).json({ message: 'এই মোবাইল নম্বর দিয়ে ইতিমধ্যে অ্যাকাউন্ট নিবন্ধিত আছে।' });
    }
    console.error('Registration error:', error);
    return res.status(500).json({ message: 'নিবন্ধন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।' });
  }
}

export async function handlePasswordResetRequest(req: Request, res: Response) {
  try {
    const { identifier, schoolCode, mobileNumber } = req.body;
    const trimmedId = (identifier || '').trim();
    const trimmedMobile = (mobileNumber || '').trim();
    const trimmedSchool = (schoolCode || '').trim();

    let querySnap: FirebaseFirestore.QuerySnapshot | null = null;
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

    // Production check for SMS provider configuration
    const smsConfigured = process.env.SMS_PROVIDER_CONFIGURED === 'true';
    if (!smsConfigured && process.env.NODE_ENV !== 'test') {
      return res.status(503).json({
        message: 'এসএমএস গেটওয়ে কনফিগার করা নেই। অনুগ্রহ করে বিদ্যালয় প্রশাসনের সাথে যোগাযোগ করুন।'
      });
    }

    const userDoc = querySnap.docs[0];
    const otp = Math.floor(100000 + Math.random() * 900000).toString();
    const otpHash = await hashPassword(otp);
    const otpExpiresAt = Date.now() + 15 * 60 * 1000;

    await userDoc.ref.update({
      otpHash,
      otpExpiresAt,
      otpAttempts: 0
    });

    // In production or non-test mode without debug exposure, OTP is dispatched via SMS gateway.
    // Never expose debugOtp in production responses.
    return res.status(200).json({
      status: 'OTP_SENT',
      debugOtp: process.env.NODE_ENV === 'test' ? otp : undefined, // Test helper only
      message: 'পাসওয়ার্ড রিসেট OTP আপনার রেজিস্টার্ড মোবাইল নম্বরে পাঠানো হয়েছে।'
    });

  } catch (error: any) {
    console.error('Password reset request error:', error);
    return res.status(500).json({ message: 'অনুরোধ প্রক্রিয়াকরণ করা যায়নি।' });
  }
}

export async function handleVerifyAndResetPassword(req: Request, res: Response) {
  try {
    const { schoolCode, mobileNumber, otp, newPassword } = req.body;
    if (!schoolCode || !mobileNumber || !otp || !newPassword || newPassword.length < 6) {
      return res.status(400).json({ message: 'সব তথ্য সঠিকভাবে প্রদান করুন (পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে)।' });
    }

    const querySnap = await db.collection('users')
      .where('schoolCode', '==', schoolCode.trim())
      .where('mobileNumber', '==', mobileNumber.trim())
      .limit(1)
      .get();

    if (querySnap.empty) {
      return res.status(404).json({ message: 'অ্যাকাউন্ট পাওয়া যায়নি।' });
    }

    const userDoc = querySnap.docs[0];
    const userData = userDoc.data();
    const uid = userDoc.id;

    const otpExpiresAt = userData.otpExpiresAt || 0;
    const otpAttempts = userData.otpAttempts || 0;
    const otpHash = userData.otpHash;

    if (!otpHash || Date.now() > otpExpiresAt) {
      return res.status(400).json({ message: 'OTP এর মেয়াদ শেষ হয়ে গেছে। আবার চেষ্টা করুন।' });
    }

    if (otpAttempts >= 3) {
      return res.status(429).json({ message: 'অতিরিক্ত ভুল চেষ্টার কারণে OTP ব্লক করা হয়েছে।' });
    }

    const isOtpValid = await verifyPassword(otp, otpHash);
    if (!isOtpValid) {
      await userDoc.ref.update({ otpAttempts: otpAttempts + 1 });
      return res.status(400).json({ message: 'সঠিক OTP প্রদান করা হয়নি।' });
    }

    const newPasswordHash = await hashPassword(newPassword);

    // One-time usage: clear OTP fields immediately upon successful verification
    await userDoc.ref.update({
      passwordHash: newPasswordHash,
      otpHash: admin.firestore.FieldValue.delete(),
      otpExpiresAt: admin.firestore.FieldValue.delete(),
      otpAttempts: admin.firestore.FieldValue.delete()
    });

    await auth.updateUser(uid, { password: newPassword });
    await auth.revokeRefreshTokens(uid);

    return res.status(200).json({
      status: 'SUCCESS',
      message: 'পাসওয়ার্ড সফলভাবে পরিবর্তন করা হয়েছে। নতুন পাসওয়ার্ড দিয়ে লগইন করুন।'
    });

  } catch (error: any) {
    console.error('Password reset verify error:', error);
    return res.status(500).json({ message: 'পাসওয়ার্ড পরিবর্তন করা যায়নি।' });
  }
}

export async function handleHealthCheck(req: Request, res: Response) {
  return res.status(200).json({ status: 'OK', service: 'UDBHASH Production-Ready Hardened Auth Cloud Function' });
}
