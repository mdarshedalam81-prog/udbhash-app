const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_UID = "student_101";
const STAFF_UID = "staff_505";
const OTHER_STAFF_UID = "staff_606";
const ADMIN_UID = "admin_999";
const ADMIN_EMAIL = "buddhirbari.7@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Staff can register with role STAFF and pending status", async () => {
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    staffDb.collection("users").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "Anisur Rahman",
      schoolCode: "SCH-UDB",
      designation: "Accountant",
      staffCategory: "ACCOUNTANT",
      department: "Finance",
      mobileNumber: "01719876543",
      role: "STAFF",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    staffDb.collection("registrationRequests").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "Anisur Rahman",
      schoolCode: "SCH-UDB",
      mobileNumber: "01719876543",
      role: "STAFF",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Staff attendance: can log own check-in, cross-staff access is denied", async () => {
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const otherStaffDb = testEnv.authenticatedContext(OTHER_STAFF_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Staff logs own attendance
  await assertSucceeds(
    staffDb.collection("users").doc(STAFF_UID).collection("attendance").doc("att_20261208").set({
      userId: STAFF_UID,
      date: "2026-12-08",
      checkInTime: "08:50 AM",
      status: "PRESENT",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Staff can read own attendance
  await assertSucceeds(
    staffDb.collection("users").doc(STAFF_UID).collection("attendance").doc("att_20261208").get()
  );

  // Other staff cannot read or write Staff A's attendance
  await assertFails(
    otherStaffDb.collection("users").doc(STAFF_UID).collection("attendance").doc("att_20261208").get()
  );
  await assertFails(
    otherStaffDb.collection("users").doc(STAFF_UID).collection("attendance").doc("att_hijack").set({
      userId: STAFF_UID,
      date: "2026-12-08",
      checkInTime: "09:00 AM",
      status: "LATE",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Staff leave application: can submit leave request with status PENDING", async () => {
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    staffDb.collection("users").doc(STAFF_UID).collection("leaveRequests").doc("leave_01").set({
      userId: STAFF_UID,
      leaveType: "CASUAL",
      startDate: "2026-12-10",
      endDate: "2026-12-11",
      daysCount: 2,
      reason: "Family event and urgent personal work",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot self-approve leave request
  await assertFails(
    staffDb.collection("users").doc(STAFF_UID).collection("leaveRequests").doc("leave_01").set({
      userId: STAFF_UID,
      leaveType: "CASUAL",
      startDate: "2026-12-10",
      endDate: "2026-12-11",
      daysCount: 2,
      reason: "Family event",
      status: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Salary records: read-only for staff, staff cannot forge or create salary records", async () => {
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Staff attempts to create salary record -> MUST FAIL
  await assertFails(
    staffDb.collection("users").doc(STAFF_UID).collection("salaryRecords").doc("sal_dec").set({
      userId: STAFF_UID,
      month: "December 2026",
      basicSalary: 35000,
      allowance: 5000,
      deductions: 1000,
      netSalary: 39000,
      paymentStatus: "PAID",
      paymentDate: "2026-12-01",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Seed salary record via admin context
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("users").doc(STAFF_UID).collection("salaryRecords").doc("sal_dec").set({
      userId: STAFF_UID,
      month: "December 2026",
      basicSalary: 35000,
      allowance: 5000,
      deductions: 1000,
      netSalary: 39000,
      paymentStatus: "PAID",
      paymentDate: "2026-12-01",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Staff can read own salary slip
  await assertSucceeds(
    staffDb.collection("users").doc(STAFF_UID).collection("salaryRecords").doc("sal_dec").get()
  );
});

test("School notices and official documents: approved users have read access, pending users are denied", async () => {
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const pendingDb = testEnv.authenticatedContext("pending_user_1").firestore();
  const now = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "Staff Reader",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01711112222",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc("pending_user_1").set({
      userId: "pending_user_1",
      fullName: "Pending Reader",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01711113333",
      role: "STUDENT",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Admin creates notice
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("schoolNotices").doc("notice_01").set({
      title: "Winter Vacation Schedule 2026",
      content: "All staff members are requested to complete end-of-year registers by Dec 18.",
      category: "STAFF",
      publishedDate: "2026-12-05",
      priority: "HIGH",
      createdAt: now,
    })
  );

  // Approved staff reads notice; pending user is denied
  await assertSucceeds(
    staffDb.collection("schoolNotices").doc("notice_01").get()
  );
  await assertSucceeds(
    staffDb.collection("schoolNotices").get()
  );
  await assertFails(
    pendingDb.collection("schoolNotices").doc("notice_01").get()
  );
  await assertFails(
    pendingDb.collection("officialDocuments").get()
  );
});

test("Class routines: only admin can CRUD/publish; non-admins can only read PUBLISHED slots", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const teacherDb = testEnv.authenticatedContext("teacher_101").firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  // Admin creates DRAFT slot mirroring RoutineSlotRecord.toCreateMap
  await assertSucceeds(
    adminDb.collection("class_routines").doc("rt_draft_1").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      weekday: "রবিবার",
      periodOrder: 1,
      periodName: "১ম পিরিয়ড",
      subjectName: "পদার্থবিজ্ঞান",
      teacherId: "TEA-01",
      teacherName: "আব্দুল্লাহ আল মামুন",
      startTime: "09:00 AM",
      endTime: "09:45 AM",
      roomNumber: "Room 301",
      isBreakPeriod: false,
      status: "DRAFT",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin creates PUBLISHED slot
  await assertSucceeds(
    adminDb.collection("class_routines").doc("rt_pub_1").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      weekday: "রবিবার",
      periodOrder: 2,
      periodName: "টিফিন বিরতি",
      subjectName: "টিফিন বিরতি (Break)",
      teacherId: "",
      teacherName: "",
      startTime: "09:45 AM",
      endTime: "10:15 AM",
      roomNumber: "",
      isBreakPeriod: true,
      status: "PUBLISHED",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unauthenticated access fails
  await assertFails(unauthDb.collection("class_routines").where("status", "==", "PUBLISHED").get());

  // Non-admin cannot read DRAFT slot or run unfiltered list query
  await assertFails(teacherDb.collection("class_routines").doc("rt_draft_1").get());
  await assertFails(teacherDb.collection("class_routines").get());

  // Non-admin CAN query PUBLISHED slots (matches RoutineCalendarRepository.getRoutinesFlow(includeDrafts = false))
  await assertSucceeds(teacherDb.collection("class_routines").where("status", "==", "PUBLISHED").get());
  await assertSucceeds(staffDb.collection("class_routines").doc("rt_pub_1").get());

  // Non-admin cannot create, update, or delete routines
  await assertFails(
    teacherDb.collection("class_routines").doc("rt_forged").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      weekday: "সোমবার",
      periodOrder: 1,
      periodName: "১ম পিরিয়ড",
      subjectName: "বাংলা",
      teacherId: "TEA-01",
      teacherName: "আব্দুল্লাহ আল মামুন",
      startTime: "09:00 AM",
      endTime: "09:45 AM",
      roomNumber: "101",
      isBreakPeriod: false,
      status: "PUBLISHED",
      updatedBy: "teacher_101",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(teacherDb.collection("class_routines").doc("rt_pub_1").delete());

  // Admin batch-publishes draft slot
  await assertSucceeds(
    adminDb.collection("class_routines").doc("rt_draft_1").update({
      status: "PUBLISHED",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(teacherDb.collection("class_routines").doc("rt_draft_1").get());
});

test("Academic calendar: admin CRUD succeeds; signed-in staff/students have read-only access", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("academic_calendar").doc("evt_victory_2026").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      title: "মহান বিজয় দিবস",
      eventDate: "16-12-2026",
      endDate: "",
      category: "HOLIDAY",
      isImportant: true,
      description: "সরকারি ছুটি ও বিদ্যালয় বন্ধ",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Signed-in staff can read and list calendar events
  await assertSucceeds(staffDb.collection("academic_calendar").doc("evt_victory_2026").get());
  await assertSucceeds(staffDb.collection("academic_calendar").get());

  // Staff cannot create, update, or delete calendar events
  await assertFails(
    staffDb.collection("academic_calendar").doc("evt_staff_hack").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      title: "Fake Holiday",
      eventDate: "18-12-2026",
      endDate: "",
      category: "HOLIDAY",
      isImportant: true,
      description: "",
      createdBy: STAFF_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    staffDb.collection("academic_calendar").doc("evt_victory_2026").update({
      title: "Modified by staff",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(staffDb.collection("academic_calendar").doc("evt_victory_2026").delete());
});

test("Routine notifications: admin creates immutable alerts, role-scoped reads enforced", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const teacherDb = testEnv.authenticatedContext("teacher_101").firestore();
  const now = new Date(Date.now() - 2000);

  // Seed user roles for staff and teacher
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "Staff User",
      schoolCode: "UD-101",
      mobileNumber: "01710000001",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc("teacher_101").set({
      userId: "teacher_101",
      fullName: "Teacher User",
      schoolCode: "UD-101",
      mobileNumber: "01710000002",
      role: "TEACHER",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Admin publishes a routine alert targeted only to TEACHER/STUDENT/GUARDIAN (not STAFF)
  await assertSucceeds(
    adminDb.collection("routine_notifications").doc("notif_rt_1").set({
      dedupeKey: "notif_rt_1",
      title: "ক্লাস রুটিন আপডেট",
      message: "শ্রেণি ১০ (শাখা ক)-এর নতুন রুটিন প্রকাশিত হয়েছে।",
      notificationType: "ROUTINE_UPDATE",
      targetRoles: ["TEACHER", "STUDENT", "GUARDIAN"],
      targetClassName: "শ্রেণি ১০",
      targetSectionName: "শাখা ক",
      relatedEventDate: "",
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );

  // Admin publishes a calendar alert including STAFF
  await assertSucceeds(
    adminDb.collection("routine_notifications").doc("notif_cal_1").set({
      dedupeKey: "notif_cal_1",
      title: "আসন্ন ইভেন্ট রিমাইন্ডার",
      message: "১৬ই ডিসেম্বর বিজয় দিবস ছুটি।",
      notificationType: "CALENDAR_EVENT",
      targetRoles: ["TEACHER", "STUDENT", "GUARDIAN", "STAFF"],
      targetClassName: "",
      targetSectionName: "",
      relatedEventDate: "16-12-2026",
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );

  // Teacher can query notifications targeting TEACHER; Staff can query notifications targeting STAFF
  await assertSucceeds(
    teacherDb.collection("routine_notifications").where("targetRoles", "array-contains", "TEACHER").get()
  );
  await assertSucceeds(
    staffDb.collection("routine_notifications").where("targetRoles", "array-contains", "STAFF").get()
  );

  // Staff CANNOT read routine notification not targeted to STAFF, nor forge/modify notifications
  await assertFails(staffDb.collection("routine_notifications").doc("notif_rt_1").get());
  await assertFails(staffDb.collection("routine_notifications").doc("notif_cal_1").delete());
});

// --- SMART ATTENDANCE MANAGEMENT RULES TESTS ---

test("Student attendance & sessions: Admin/Assigned Teacher CRUD with audit log & non-deletable enforcement", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const teacherUid = "teacher_101";
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const studentUid = "student_101";
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();
  const guardianUid = "guardian_101";
  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(teacherUid).set({
      userId: teacherUid,
      fullName: "আব্দুল্লাহ আল মামুন",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-01",
      mobileNumber: "01710000010",
      role: "TEACHER",
      accountStatus: "APPROVED",
      assignedClasses: "শ্রেণি ১০",
      assignedClassesList: ["শ্রেণি ১০"],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(studentUid).set({
      userId: studentUid,
      fullName: "সাদিয়া জাহান",
      schoolCode: "UD-101",
      studentOrStaffId: "STU-101",
      mobileNumber: "01710000020",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(guardianUid).set({
      userId: guardianUid,
      fullName: "মোঃ করিম",
      schoolCode: "UD-101",
      mobileNumber: "01711002233",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "আনিসুর রহমান",
      schoolCode: "UD-101",
      studentOrStaffId: "STF-01",
      mobileNumber: "01710000030",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  // 1. Assigned teacher creates session & student attendance for assigned class "শ্রেণি ১০"
  await assertSucceeds(
    teacherDb.collection("student_attendance_sessions").doc("att_sess_10_a").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      date: "2026-12-08",
      isFinalized: false,
      totalStudents: 1,
      presentCount: 0,
      absentCount: 1,
      lateCount: 0,
      excusedCount: 0,
      createdBy: teacherUid,
      createdByName: "আব্দুল্লাহ আল মামুন",
      modifiedBy: teacherUid,
      modifiedByName: "আব্দুল্লাহ আল মামুন",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacherDb.collection("student_attendance").doc("stu_att_101_20261208").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      date: "2026-12-08",
      monthKey: "2026-12",
      studentId: "STU-101",
      studentName: "সাদিয়া জাহান",
      rollNumber: 1,
      guardianName: "মোঃ করিম",
      guardianMobile: "01711002233",
      status: "ABSENT",
      remarks: "",
      isFinalized: true,
      createdBy: teacherUid,
      createdByName: "আব্দুল্লাহ আল মামুন",
      createdByRole: "TEACHER",
      modifiedBy: teacherUid,
      modifiedByName: "আব্দুল্লাহ আল মামুন",
      correctionReason: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Teacher CANNOT write or query unassigned class "শ্রেণি ৯" or run unfiltered list query
  await assertFails(
    teacherDb.collection("student_attendance").doc("stu_att_unassigned").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ৯",
      sectionName: "শাখা খ",
      date: "2026-12-08",
      monthKey: "2026-12",
      studentId: "STU-202",
      studentName: "রাফি",
      rollNumber: 5,
      guardianName: "অন্য অভিভাবক",
      guardianMobile: "01899999999",
      status: "PRESENT",
      remarks: "",
      isFinalized: true,
      createdBy: teacherUid,
      createdByName: "আব্দুল্লাহ আল মামুন",
      createdByRole: "TEACHER",
      modifiedBy: teacherUid,
      modifiedByName: "আব্দুল্লাহ আল মামুন",
      correctionReason: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(teacherDb.collection("student_attendance").get());
  await assertFails(
    teacherDb.collection("student_attendance").where("className", "in", ["শ্রেণি ৯"]).get()
  );
  await assertSucceeds(
    teacherDb.collection("student_attendance").where("className", "in", ["শ্রেণি ১০"]).get()
  );

  // 3. Changing status on update WITHOUT correctionReason MUST FAIL; WITH reason & immutable audit log SUCCEEDS
  await assertFails(
    teacherDb.collection("student_attendance").doc("stu_att_101_20261208").update({
      status: "PRESENT",
      correctionReason: "",
      modifiedBy: teacherUid,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    teacherDb.collection("student_attendance").doc("stu_att_101_20261208").update({
      status: "PRESENT",
      correctionReason: "বিলম্বে উপস্থিত হয়েছিল",
      modifiedBy: teacherUid,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    teacherDb.collection("attendance_audit_logs").doc("audit_stu_1").set({
      entityType: "STUDENT",
      recordId: "stu_att_101_20261208",
      targetPersonId: "STU-101",
      targetPersonName: "সাদিয়া জাহান",
      date: "2026-12-08",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      previousStatus: "ABSENT",
      newStatus: "PRESENT",
      reason: "বিলম্বে উপস্থিত হয়েছিল",
      changedByUid: teacherUid,
      changedByName: "আব্দুল্লাহ আল মামুন",
      changedByRole: "TEACHER",
      createdAt: now,
    })
  );

  // Audit log is strictly immutable
  await assertFails(
    adminDb.collection("attendance_audit_logs").doc("audit_stu_1").update({ reason: "tampered" })
  );
  await assertFails(
    adminDb.collection("attendance_audit_logs").doc("audit_stu_1").delete()
  );

  // Historical attendance records cannot be deleted even by admin
  await assertFails(
    adminDb.collection("student_attendance").doc("stu_att_101_20261208").delete()
  );

  // 4. Student and Guardian scoped isolation; Staff denied student attendance
  await assertSucceeds(
    studentDb.collection("student_attendance").where("studentId", "==", "STU-101").get()
  );
  await assertFails(
    studentDb.collection("student_attendance").where("studentId", "==", "STU-202").get()
  );
  await assertSucceeds(
    guardianDb.collection("student_attendance").where("guardianMobile", "==", "01711002233").get()
  );
  await assertFails(
    guardianDb.collection("student_attendance").where("guardianMobile", "==", "01899999999").get()
  );
  await assertFails(
    staffDb.collection("student_attendance").doc("stu_att_101_20261208").get()
  );
});

test("Teacher & Staff institutional attendance + role-scoped attendance notifications", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const teacherUid = "teacher_101";
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const guardianUid = "guardian_101";
  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(teacherUid).set({
      userId: teacherUid,
      fullName: "আব্দুল্লাহ আল মামুন",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-01",
      mobileNumber: "01710000010",
      role: "TEACHER",
      accountStatus: "APPROVED",
      assignedClassesList: ["শ্রেণি ১০"],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "আনিসুর রহমান",
      schoolCode: "UD-101",
      studentOrStaffId: "STF-01",
      mobileNumber: "01710000030",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(guardianUid).set({
      userId: guardianUid,
      fullName: "মোঃ করিম",
      schoolCode: "UD-101",
      mobileNumber: "01711002233",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Admin records Teacher attendance & Staff attendance
  await assertSucceeds(
    adminDb.collection("teacher_attendance").doc("tea_att_01").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      date: "2026-12-08",
      monthKey: "2026-12",
      teacherId: "TEA-01",
      teacherUserId: teacherUid,
      teacherName: "আব্দুল্লাহ আল মামুন",
      designation: "সিনিয়র শিক্ষক",
      status: "PRESENT",
      attendanceTime: "08:45 AM",
      checkOutTime: "",
      remarks: "",
      createdBy: ADMIN_UID,
      createdByName: "Admin",
      modifiedBy: ADMIN_UID,
      modifiedByName: "Admin",
      correctionReason: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("staff_attendance_records").doc("stf_att_01").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      date: "2026-12-08",
      monthKey: "2026-12",
      staffId: "STF-01",
      staffUserId: STAFF_UID,
      staffName: "আনিসুর রহমান",
      staffCategory: "ACCOUNTANT",
      designation: "হিসাবরক্ষক",
      department: "অর্থ বিভাগ",
      status: "LATE",
      attendanceTime: "09:15 AM",
      remarks: "",
      createdBy: ADMIN_UID,
      createdByName: "Admin",
      modifiedBy: ADMIN_UID,
      modifiedByName: "Admin",
      correctionReason: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Teacher reads own teacher_attendance; cannot read staff attendance or modify teacher_attendance
  await assertSucceeds(
    teacherDb.collection("teacher_attendance").where("teacherUserId", "==", teacherUid).get()
  );
  await assertSucceeds(
    teacherDb.collection("teacher_attendance").where("teacherId", "==", "TEA-01").get()
  );
  await assertFails(
    teacherDb.collection("teacher_attendance").doc("tea_att_01").update({
      status: "LEAVE",
      correctionReason: "self edit",
      modifiedBy: teacherUid,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(teacherDb.collection("staff_attendance_records").doc("stf_att_01").get());

  // Staff reads own staff_attendance_records; cannot read teacher_attendance or modify own institutional record
  await assertSucceeds(
    staffDb.collection("staff_attendance_records").where("staffUserId", "==", STAFF_UID).get()
  );
  await assertSucceeds(
    staffDb.collection("staff_attendance_records").where("staffId", "==", "STF-01").get()
  );
  await assertFails(staffDb.collection("teacher_attendance").doc("tea_att_01").get());
  await assertFails(
    staffDb.collection("staff_attendance_records").doc("stf_att_01").update({
      status: "PRESENT",
      correctionReason: "self override",
      modifiedBy: STAFF_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Assigned teacher sends Guardian Absence Notification (immutable)
  await assertSucceeds(
    teacherDb.collection("attendance_notifications").doc("abs_stu101_20261208").set({
      dedupeKey: "abs_stu101_20261208",
      title: "শিক্ষার্থী অনুপস্থিতি বিজ্ঞপ্তি",
      message: "সাদিয়া জাহান আজ শ্রেণিতে অনুপস্থিত।",
      notificationType: "GUARDIAN_ABSENCE",
      targetRoles: ["GUARDIAN", "SCHOOL_ADMIN"],
      targetStudentId: "STU-101",
      targetPersonId: "STU-101",
      targetUserId: "",
      guardianMobile: "01711002233",
      className: "শ্রেণি ১০",
      sectionName: "শাখা ক",
      date: "2026-12-08",
      createdBy: teacherUid,
      createdAt: now,
    })
  );

  // Guardian reads own absence notification; staff cannot read guardian absence alert; notifications immutable
  await assertSucceeds(
    guardianDb
      .collection("attendance_notifications")
      .where("targetRoles", "array-contains", "GUARDIAN")
      .where("guardianMobile", "==", "01711002233")
      .get()
  );
  await assertFails(
    staffDb.collection("attendance_notifications").doc("abs_stu101_20261208").get()
  );
  await assertFails(
    adminDb.collection("attendance_notifications").doc("abs_stu101_20261208").delete()
  );
});

test("Examination & Result Management: role isolation, mark validation, unpublished privacy gate, and post-publish correction audit", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const teacherUid = "exam_teacher_1";
  const otherTeacherUid = "exam_teacher_2";
  const studentUid = "exam_student_1";
  const guardianUid = "exam_guardian_1";
  const staffUid = "exam_staff_1";

  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const otherTeacherDb = testEnv.authenticatedContext(otherTeacherUid).firestore();
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();
  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const staffDb = testEnv.authenticatedContext(staffUid).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const root = ctx.firestore();
    await root.collection("users").doc(teacherUid).set({
      userId: teacherUid,
      fullName: "মোঃ মামুন",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-101",
      assignedClasses: "শ্রেণি ১০",
      assignedClassesList: ["শ্রেণি ১০"],
      assignedSubjectsList: ["PHY-101"],
      mobileNumber: "01710000011",
      role: "TEACHER",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await root.collection("users").doc(otherTeacherUid).set({
      userId: otherTeacherUid,
      fullName: "অন্য শিক্ষক",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-202",
      assignedClasses: "শ্রেণি ৬",
      assignedClassesList: ["শ্রেণি ৬"],
      assignedSubjectsList: ["BAN-601"],
      mobileNumber: "01710000022",
      role: "TEACHER",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await root.collection("users").doc(studentUid).set({
      userId: studentUid,
      fullName: "সাদিয়া জাহান",
      schoolCode: "UD-101",
      studentOrStaffId: "STU-101",
      mobileNumber: "01810000001",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await root.collection("users").doc(guardianUid).set({
      userId: guardianUid,
      fullName: "মোঃ করিম",
      schoolCode: "UD-101",
      mobileNumber: "01711002233",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await root.collection("users").doc(staffUid).set({
      userId: staffUid,
      fullName: "স্টাফ",
      schoolCode: "UD-101",
      studentOrStaffId: "STF-01",
      mobileNumber: "01910000001",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  // 1. Admin creates configurable Grading Policy & Exam; non-admin cannot create policies or exams
  await assertSucceeds(
    adminDb.collection("grading_policies").doc("pol_custom_5").set({
      schoolCode: "UD-101",
      policyName: "কাস্টম ৫.০০ স্কেল",
      scaleMaxGpa: 5.0,
      optionalSubjectEnabled: true,
      optionalSubjectThresholdGp: 2.0,
      requireAllCompulsoryPass: true,
      requireComponentWisePass: false,
      gradeRules: [{ letterGrade: "A+", minPercentage: 80, maxPercentage: 100, gradePoint: 5.0, isPassingGrade: true }],
      isDefault: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    teacherDb.collection("grading_policies").doc("pol_hijack").set({
      schoolCode: "UD-101",
      policyName: "Fake",
      scaleMaxGpa: 5.0,
      optionalSubjectEnabled: false,
      optionalSubjectThresholdGp: 0.0,
      requireAllCompulsoryPass: true,
      requireComponentWisePass: false,
      gradeRules: [{ letterGrade: "P", minPercentage: 50, maxPercentage: 100, gradePoint: 4.0, isPassingGrade: true }],
      isDefault: false,
      createdBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("examinations").doc("exam_2026_10_hy").set({
      schoolCode: "UD-101",
      examName: "অর্ধবার্ষিক পরীক্ষা ২০২৬",
      examType: "HALF_YEARLY",
      customTypeName: "",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      sectionName: "সকল শাখা",
      startDate: "2026-06-15",
      endDate: "2026-06-28",
      defaultTotalMarks: 100,
      defaultPassMarks: 33,
      gradingPolicyId: "pol_custom_5",
      gradingPolicyName: "কাস্টম ৫.০০ স্কেল",
      status: "MARKS_ENTRY",
      cancelReason: "",
      routinePublished: true,
      resultsPublished: false,
      createdBy: ADMIN_UID,
      modifiedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Authorized teacher writes valid DRAFT/SUBMITTED marks; invalid sum or out-of-range fails; unassigned teacher denied
  const validMarkPayload = {
    examId: "exam_2026_10_hy",
    examName: "অর্ধবার্ষিক পরীক্ষা ২০২৬",
    schoolCode: "UD-101",
    academicYear: "2026",
    className: "শ্রেণি ১০",
    sectionName: "শাখা ক",
    studentId: "STU-101",
    studentName: "সাদিয়া জাহান",
    rollNumber: 1,
    guardianName: "মোঃ করিম",
    guardianMobile: "01711002233",
    subjectCode: "PHY-101",
    subjectNameBn: "পদার্থবিজ্ঞান",
    subjectNameEn: "Physics",
    isOptional: false,
    writtenMarks: 58,
    mcqMarks: 26,
    practicalMarks: 0,
    otherMarks: 0,
    maxWritten: 70,
    maxMcq: 30,
    maxPractical: 0,
    maxOther: 0,
    totalMarks: 84,
    maxMarks: 100,
    passMarks: 33,
    percentage: 84,
    letterGrade: "A+",
    gradePoint: 5.0,
    isPassed: true,
    submissionStatus: "SUBMITTED",
    assignedTeacherId: "TEA-101",
    remarks: "",
    correctionReason: "",
    createdBy: teacherUid,
    modifiedBy: teacherUid,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(
    teacherDb.collection("student_exam_marks").doc("mrk_stu101_phy").set(validMarkPayload)
  );

  // Tampered totalMarks (written + mcq != totalMarks) fails
  await assertFails(
    teacherDb.collection("student_exam_marks").doc("mrk_tamper").set({
      ...validMarkPayload,
      totalMarks: 99,
    })
  );

  // Unassigned teacher cannot write or read শ্রেণি ১০ marks
  await assertFails(
    otherTeacherDb.collection("student_exam_marks").doc("mrk_unauth").set({
      ...validMarkPayload,
      createdBy: otherTeacherUid,
      modifiedBy: otherTeacherUid,
    })
  );
  await assertFails(
    otherTeacherDb.collection("student_exam_marks").doc("mrk_stu101_phy").get()
  );

  // Staff cannot access marks or results
  await assertFails(
    staffDb.collection("student_exam_marks").doc("mrk_stu101_phy").get()
  );

  // 3. Admin creates APPROVED (but NOT yet PUBLISHED) result -> Student & Guardian MUST BE DENIED!
  const pendingResultPayload = {
    examId: "exam_2026_10_hy",
    examName: "অর্ধবার্ষিক পরীক্ষা ২০২৬",
    examType: "HALF_YEARLY",
    schoolCode: "UD-101",
    academicYear: "2026",
    className: "শ্রেণি ১০",
    sectionName: "শাখা ক",
    studentId: "STU-101",
    studentName: "সাদিয়া জাহান",
    rollNumber: 1,
    guardianName: "মোঃ করিম",
    guardianMobile: "01711002233",
    policyId: "pol_custom_5",
    policyName: "কাস্টম ৫.০০ স্কেল",
    totalObtainedMarks: 84,
    totalMaxMarks: 100,
    overallPercentage: 84,
    gpaWithoutOptional: 5.0,
    optionalBonusGp: 0,
    gpa: 5.0,
    finalGrade: "A+",
    resultStatus: "PASSED",
    failedSubjectCount: 0,
    meritRank: 1,
    approvalStatus: "APPROVED",
    subjectSummaries: [{ subjectCode: "PHY-101", totalMarks: 84, maxMarks: 100, letterGrade: "A+", gradePoint: 5.0, isPassed: true }],
    teacherRemarks: "",
    correctionReason: "",
    createdBy: ADMIN_UID,
    modifiedBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(
    adminDb.collection("student_exam_results").doc("res_stu101").set(pendingResultPayload)
  );

  // Unpublished marks/results are strictly invisible to Student & Guardian
  await assertFails(studentDb.collection("student_exam_marks").doc("mrk_stu101_phy").get());
  await assertFails(studentDb.collection("student_exam_results").doc("res_stu101").get());
  await assertFails(guardianDb.collection("student_exam_results").doc("res_stu101").get());

  // 4. Admin publishes marks & results -> Student & Guardian CAN read published scoped records
  await assertSucceeds(
    adminDb.collection("student_exam_marks").doc("mrk_stu101_phy").update({
      submissionStatus: "PUBLISHED",
      modifiedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("student_exam_results").doc("res_stu101").update({
      approvalStatus: "PUBLISHED",
      modifiedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    studentDb.collection("student_exam_results")
      .where("studentId", "==", "STU-101")
      .where("approvalStatus", "==", "PUBLISHED")
      .get()
  );
  await assertSucceeds(
    guardianDb.collection("student_exam_results")
      .where("guardianMobile", "==", "01711002233")
      .where("approvalStatus", "==", "PUBLISHED")
      .get()
  );

  // 5. Post-publication: teacher cannot alter published marks; admin correction WITHOUT reason fails, WITH reason succeeds
  await assertFails(
    teacherDb.collection("student_exam_marks").doc("mrk_stu101_phy").update({
      writtenMarks: 60,
      totalMarks: 86,
      modifiedBy: teacherUid,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    adminDb.collection("student_exam_marks").doc("mrk_stu101_phy").update({
      writtenMarks: 60,
      totalMarks: 86,
      correctionReason: "",
      modifiedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("student_exam_marks").doc("mrk_stu101_phy").update({
      writtenMarks: 60,
      totalMarks: 86,
      correctionReason: "খাতা পুনঃনিরীক্ষায় +২ নম্বর সমন্বয়",
      modifiedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable audit log & notification check
  await assertSucceeds(
    adminDb.collection("exam_notifications").doc("ntf_res_stu101").set({
      dedupeKey: "ntf_res_stu101",
      examId: "exam_2026_10_hy",
      examName: "অর্ধবার্ষিক পরীক্ষা ২০২৬",
      notificationType: "RESULT_PUBLISHED",
      title: "ফলাফল প্রকাশিত",
      message: "সাদিয়া জাহান-এর ফলাফল প্রকাশিত হয়েছে।",
      targetRoles: ["STUDENT", "GUARDIAN", "SCHOOL_ADMIN"],
      targetStudentId: "STU-101",
      guardianMobile: "01711002233",
      className: "শ্রেণি ১০",
      academicYear: "2026",
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    studentDb.collection("exam_notifications")
      .where("targetRoles", "array-contains", "STUDENT")
      .where("targetStudentId", "==", "STU-101")
      .get()
  );
  await assertFails(
    adminDb.collection("exam_notifications").doc("ntf_res_stu101").delete()
  );
});

// --- HOMEWORK & DIGITAL LEARNING MANAGEMENT RULES TESTS ---

test("Homework & Digital Learning: teacher subject/class scope, private student submissions, grade tamper lock, and guardian isolation", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const teacherUid = "hw_teacher_phy";
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const otherTeacherUid = "hw_teacher_other";
  const otherTeacherDb = testEnv.authenticatedContext(otherTeacherUid).firestore();
  const studentUid = "hw_student_101";
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();
  const otherStudentUid = "hw_student_999";
  const otherStudentDb = testEnv.authenticatedContext(otherStudentUid).firestore();
  const guardianUid = "hw_guardian_101";
  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const now = new Date(Date.now() - 2000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(teacherUid).set({
      userId: teacherUid,
      fullName: "মোঃ রাশেদুল ইসলাম",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-PHY-10",
      mobileNumber: "01710000801",
      role: "TEACHER",
      accountStatus: "APPROVED",
      assignedClasses: "শ্রেণি ১০",
      assignedClassesList: ["শ্রেণি ১০"],
      assignedSubjects: "PHY-101",
      assignedSubjectsList: ["PHY-101"],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(otherTeacherUid).set({
      userId: otherTeacherUid,
      fullName: "অন্য শিক্ষক",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-ART-99",
      mobileNumber: "01710000802",
      role: "TEACHER",
      accountStatus: "APPROVED",
      assignedClasses: "শ্রেণি ৬",
      assignedClassesList: ["শ্রেণি ৬"],
      assignedSubjects: "ART-06",
      assignedSubjectsList: ["ART-06"],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(studentUid).set({
      userId: studentUid,
      fullName: "তাসনিয়া তাবাসসুম",
      schoolCode: "UD-101",
      studentOrStaffId: "STU-101",
      mobileNumber: "01710000803",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(otherStudentUid).set({
      userId: otherStudentUid,
      fullName: "অন্য শিক্ষার্থী",
      schoolCode: "UD-101",
      studentOrStaffId: "STU-999",
      mobileNumber: "01710000804",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(guardianUid).set({
      userId: guardianUid,
      fullName: "মোঃ করিম",
      schoolCode: "UD-101",
      mobileNumber: "01711002233",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  // 1. Authorized teacher creates DRAFT (hidden from student) and PUBLISHED homework
  const hwDraft = {
    schoolCode: "UD-101",
    academicYear: "2026",
    className: "শ্রেণি ১০",
    sectionName: "শাখা ক",
    subjectCode: "PHY-101",
    subjectNameBn: "পদার্থবিজ্ঞান",
    subjectNameEn: "Physics",
    chapterName: "অধ্যায় ৪: কাজ, ক্ষমতা ও শক্তি",
    topicName: "গতিশক্তি",
    title: "গাণিতিক সমস্যা সমাধান ১-৫",
    instructions: "খাতায় পরিষ্কার করে লিখে ছবি বা PDF আপলোড করো।",
    learningObjectives: "কাজ ও শক্তির সম্পর্ক নির্ণয়",
    evaluationCriteria: "সঠিক সূত্র ও একক ব্যবহার",
    assignedDate: "2026-12-08",
    dueDate: "2026-12-12",
    dueTime: "10:00 PM",
    maxMarks: 20,
    allowResubmission: true,
    notifyGuardians: true,
    isVisibleToStudents: false,
    status: "DRAFT",
    cancelReason: "",
    attachments: [],
    teacherId: "TEA-PHY-10",
    teacherUid: teacherUid,
    teacherName: "মোঃ রাশেদুল ইসলাম",
    createdBy: teacherUid,
    modifiedBy: teacherUid,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(
    teacherDb.collection("homework_assignments").doc("hw_draft_1").set(hwDraft)
  );
  // Student CANNOT read DRAFT assignment
  await assertFails(
    studentDb.collection("homework_assignments").doc("hw_draft_1").get()
  );

  // Unauthorized teacher CANNOT create homework for শ্রেণি ১০ PHY-101
  await assertFails(
    otherTeacherDb.collection("homework_assignments").doc("hw_unauth").set({
      ...hwDraft,
      status: "PUBLISHED",
      isVisibleToStudents: true,
      teacherId: "TEA-ART-99",
      teacherUid: otherTeacherUid,
      createdBy: otherTeacherUid,
      modifiedBy: otherTeacherUid,
    })
  );

  // Authorized teacher publishes homework
  await assertSucceeds(
    teacherDb.collection("homework_assignments").doc("hw_pub_1").set({
      ...hwDraft,
      status: "PUBLISHED",
      isVisibleToStudents: true,
    })
  );
  await assertSucceeds(
    studentDb.collection("homework_assignments").where("isVisibleToStudents", "==", true).get()
  );

  // 2. Student submits own homework; CANNOT forge marks or read another student's submission
  const subPayload = {
    homeworkId: "hw_pub_1",
    schoolCode: "UD-101",
    academicYear: "2026",
    className: "শ্রেণি ১০",
    sectionName: "শাখা ক",
    subjectCode: "PHY-101",
    subjectNameBn: "পদার্থবিজ্ঞান",
    homeworkTitle: "গাণিতিক সমস্যা সমাধান ১-৫",
    teacherId: "TEA-PHY-10",
    teacherUid: teacherUid,
    studentId: "STU-101",
    studentUid: studentUid,
    studentName: "তাসনিয়া তাবাসসুম",
    rollNumber: 1,
    guardianName: "মোঃ করিম",
    guardianMobile: "01711002233",
    answerText: "গতিশক্তি Ek = 1/2 m v^2 অনুযায়ী উত্তর ৪৫০ জুল।",
    attachments: [],
    submissionStatus: "SUBMITTED",
    attemptNumber: 1,
    submittedAtText: "2026-12-08 08:30 PM",
    allowStudentResubmit: true,
    resubmissionRequested: false,
    marksObtained: null,
    maxMarks: 20,
    teacherFeedback: "",
    evaluatedByUid: "",
    evaluatedByName: "",
    evaluatedAtText: "",
    submissionHistory: [{ attemptNumber: 1, eventType: "SUBMITTED", note: "১ম বার জমা" }],
    createdBy: studentUid,
    modifiedBy: studentUid,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(
    studentDb.collection("homework_submissions").doc("sub_hw_101").set(subPayload)
  );
  // Student cannot forge marks on creation or update
  await assertFails(
    studentDb.collection("homework_submissions").doc("sub_forged").set({
      ...subPayload,
      marksObtained: 20,
      submissionStatus: "COMPLETED",
    })
  );
  // Another student CANNOT read STU-101's private submission
  await assertFails(
    otherStudentDb.collection("homework_submissions").doc("sub_hw_101").get()
  );

  // 3. Linked guardian CAN read child's submission; Teacher evaluates submission
  await assertSucceeds(
    guardianDb.collection("homework_submissions").where("guardianMobile", "==", "01711002233").get()
  );
  await assertSucceeds(
    teacherDb.collection("homework_submissions").doc("sub_hw_101").update({
      submissionStatus: "COMPLETED",
      marksObtained: 18,
      teacherFeedback: "চমৎকার উপস্থাপনা এবং সঠিক একক ব্যবহার।",
      evaluatedByUid: teacherUid,
      evaluatedByName: "মোঃ রাশেদুল ইসলাম",
      evaluatedAtText: "2026-12-09 10:00 AM",
      modifiedBy: teacherUid,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Once COMPLETED (and resubmissionRequested == false & allowStudentResubmit == true? Wait: test locked resubmission when allowStudentResubmit == false)
  await assertSucceeds(
    teacherDb.collection("homework_submissions").doc("sub_hw_101").update({
      submissionStatus: "COMPLETED",
      allowStudentResubmit: false,
      resubmissionRequested: false,
      evaluatedByUid: teacherUid,
      modifiedBy: teacherUid,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    studentDb.collection("homework_submissions").doc("sub_hw_101").update({
      answerText: "সম্পাদনার চেষ্টা",
      submissionStatus: "SUBMITTED",
      modifiedBy: studentUid,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // 4. Digital Learning Materials: publish gate & https URL validation
  await assertFails(
    teacherDb.collection("digital_learning_materials").doc("mat_bad_url").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      subjectCode: "PHY-101",
      subjectNameBn: "পদার্থবিজ্ঞান",
      chapterName: "অধ্যায় ৪",
      topicName: "শক্তি",
      title: "অননুমোদিত লিংক",
      description: "",
      materialType: "VIDEO",
      externalResourceUrl: "http://insecure.example.com/v.mp4",
      isPublished: true,
      teacherId: "TEA-PHY-10",
      teacherUid: teacherUid,
      teacherName: "মোঃ রাশেদুল ইসলাম",
      downloadCount: 0,
      createdBy: teacherUid,
      modifiedBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    teacherDb.collection("digital_learning_materials").doc("mat_valid_1").set({
      schoolCode: "UD-101",
      academicYear: "2026",
      className: "শ্রেণি ১০",
      subjectCode: "PHY-101",
      subjectNameBn: "পদার্থবিজ্ঞান",
      chapterName: "অধ্যায় ৪",
      topicName: "শক্তি",
      title: "গতিশক্তি লেকচার নোট (PDF)",
      description: "অধ্যায় ৪ এর মূল সূত্র ও উদাহরণ",
      materialType: "PDF",
      externalResourceUrl: "https://udbhash.edu.bd/materials/phy-ch4.pdf",
      isPublished: true,
      teacherId: "TEA-PHY-10",
      teacherUid: teacherUid,
      teacherName: "মোঃ রাশেদুল ইসলাম",
      downloadCount: 0,
      createdBy: teacherUid,
      modifiedBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    studentDb.collection("digital_learning_materials").where("isPublished", "==", true).get()
  );

  // 5. Deduplicated Homework Notifications
  await assertSucceeds(
    teacherDb.collection("homework_notifications").doc("hw_ntf_1").set({
      dedupeKey: "hw_ntf_1",
      homeworkId: "hw_pub_1",
      homeworkTitle: "গাণিতিক সমস্যা সমাধান ১-৫",
      notificationType: "NEW_HOMEWORK",
      title: "নতুন বাড়ির কাজ: পদার্থবিজ্ঞান",
      message: "জমাদানের শেষ তারিখ ১২ ডিসেম্বর ২০২৬।",
      targetRoles: ["STUDENT", "GUARDIAN"],
      targetStudentId: "",
      targetTeacherUid: "",
      guardianMobile: "",
      className: "শ্রেণি ১০",
      subjectCode: "PHY-101",
      dueDate: "2026-12-12",
      createdBy: teacherUid,
      createdAt: now,
    })
  );
  await assertSucceeds(
    studentDb.collection("homework_notifications")
      .where("targetRoles", "array-contains", "STUDENT")
      .where("notificationType", "==", "NEW_HOMEWORK")
      .get()
  );
  await assertFails(
    teacherDb.collection("homework_notifications").doc("hw_ntf_1").delete()
  );
});

test("Notice Board & Communication System: RBAC notices, authorized pairs, privacy, blocking, moderation & preferences", async () => {
  const superAdminUid = "comm_super_1";
  const schoolAdminUid = "comm_school_admin_1";
  const otherSchoolAdminUid = "comm_school_admin_2";
  const teacherUid = "comm_teacher_1";
  const guardianUid = "comm_guardian_1";
  const guardianTwoUid = "comm_guardian_2";
  const staffUid = "comm_staff_1";
  const studentUid = "comm_student_1";
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("admins").doc(superAdminUid).set({ role: "SUPER_ADMIN" });
    await adminDb.collection("users").doc(superAdminUid).set({
      userId: superAdminUid,
      fullName: "সুপার অ্যাডমিন",
      schoolCode: "SYSTEM_WIDE",
      mobileNumber: "01700000000",
      role: "SUPER_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(schoolAdminUid).set({
      userId: schoolAdminUid,
      fullName: "প্রধান শিক্ষক উদ্ভাস",
      schoolCode: "UD-101",
      mobileNumber: "01710000001",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(otherSchoolAdminUid).set({
      userId: otherSchoolAdminUid,
      fullName: "অন্য বিদ্যালয়ের অ্যাডমিন",
      schoolCode: "UD-202",
      mobileNumber: "01710000002",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(teacherUid).set({
      userId: teacherUid,
      fullName: "রাশেদুল ইসলাম",
      schoolCode: "UD-101",
      studentOrStaffId: "TEA-101",
      assignedClassesList: ["শ্রেণি ১০"],
      assignedSubjectsList: ["PHY-101"],
      mobileNumber: "01710000003",
      role: "TEACHER",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(guardianUid).set({
      userId: guardianUid,
      fullName: "মোঃ করিম (অভিভাবক)",
      schoolCode: "UD-101",
      mobileNumber: "01710000004",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(guardianTwoUid).set({
      userId: guardianTwoUid,
      fullName: "বেগম সালমা (অভিভাবক)",
      schoolCode: "UD-101",
      mobileNumber: "01710000005",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(staffUid).set({
      userId: staffUid,
      fullName: "আব্দুল জলিল (হিসাবরক্ষক)",
      schoolCode: "UD-101",
      studentOrStaffId: "STF-01",
      mobileNumber: "01710000006",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(studentUid).set({
      userId: studentUid,
      fullName: "তাসনিয়া তাবাসসুম",
      schoolCode: "UD-101",
      studentOrStaffId: "STU-101",
      mobileNumber: "01710000007",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  const superAdminDb = testEnv.authenticatedContext(superAdminUid).firestore();
  const schoolAdminDb = testEnv.authenticatedContext(schoolAdminUid).firestore();
  const otherSchoolAdminDb = testEnv.authenticatedContext(otherSchoolAdminUid).firestore();
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const guardianTwoDb = testEnv.authenticatedContext(guardianTwoUid).firestore();
  const staffDb = testEnv.authenticatedContext(staffUid).firestore();
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();

  // 1. Notice Board RBAC
  await assertSucceeds(
    superAdminDb.collection("school_notices").doc("nt_sys_1").set({
      title: "সিস্টেম রক্ষণাবেক্ষণ জরুরি নোটিশ",
      description: "আগামী শুক্রবার রাত ১১টা থেকে ১২টা পর্যন্ত কেন্দ্রীয় সার্ভার আপডেট হবে।",
      category: "EMERGENCY",
      priority: "URGENT",
      schoolCode: "SYSTEM_WIDE",
      isSystemWide: true,
      targetRoles: ["SCHOOL_ADMIN", "TEACHER", "STUDENT", "GUARDIAN", "STAFF"],
      targetClassNames: [],
      targetSectionNames: [],
      publishedDate: "2026-12-08",
      expiryDate: "2026-12-20",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: superAdminUid,
      publisherName: "সুপার অ্যাডমিন",
      publisherRole: "SUPER_ADMIN",
      createdBy: superAdminUid,
      modifiedBy: superAdminUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // School admin can publish school-scoped notice, but NOT system-wide notice
  await assertSucceeds(
    schoolAdminDb.collection("school_notices").doc("nt_sch_1").set({
      title: "বার্ষিক ক্রীড়া প্রতিযোগিতা ২০২৬",
      description: "সকল শিক্ষার্থী ও অভিভাবকদের উপস্থিতি কামনা করা হচ্ছে।",
      category: "EVENT",
      priority: "IMPORTANT",
      schoolCode: "UD-101",
      isSystemWide: false,
      targetRoles: ["TEACHER", "STUDENT", "GUARDIAN", "STAFF"],
      targetClassNames: [],
      targetSectionNames: [],
      publishedDate: "2026-12-08",
      expiryDate: "2026-12-25",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: schoolAdminUid,
      publisherName: "প্রধান শিক্ষক উদ্ভাস",
      publisherRole: "SCHOOL_ADMIN",
      createdBy: schoolAdminUid,
      modifiedBy: schoolAdminUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    schoolAdminDb.collection("school_notices").doc("nt_sch_forbidden_sys").set({
      title: "ভুয়া সিস্টেম নোটিশ",
      description: "অনুমতিহীন সিস্টেম-ওয়াইড প্রকাশের চেষ্টা",
      category: "GENERAL",
      priority: "NORMAL",
      schoolCode: "SYSTEM_WIDE",
      isSystemWide: true,
      targetRoles: ["TEACHER"],
      targetClassNames: [],
      targetSectionNames: [],
      publishedDate: "2026-12-08",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: schoolAdminUid,
      publisherName: "প্রধান শিক্ষক উদ্ভাস",
      publisherRole: "SCHOOL_ADMIN",
      createdBy: schoolAdminUid,
      modifiedBy: schoolAdminUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Teacher CAN publish for assigned class ("শ্রেণি ১০") targeting STUDENT & GUARDIAN
  await assertSucceeds(
    teacherDb.collection("school_notices").doc("nt_tea_1").set({
      title: "দশম শ্রেণির ল্যাব রিপোর্ট নির্দেশনা",
      description: "পদার্থবিজ্ঞান ল্যাব খাতা আগামী রবিবার জমা দিতে হবে।",
      category: "ACADEMIC",
      priority: "IMPORTANT",
      schoolCode: "UD-101",
      isSystemWide: false,
      targetRoles: ["STUDENT", "GUARDIAN"],
      targetClassNames: ["শ্রেণি ১০"],
      targetSectionNames: ["শাখা ক"],
      publishedDate: "2026-12-08",
      expiryDate: "2026-12-15",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: teacherUid,
      publisherName: "রাশেদুল ইসলাম",
      publisherRole: "TEACHER",
      createdBy: teacherUid,
      modifiedBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Teacher CANNOT publish for unassigned class ("শ্রেণি ৯") or target STAFF
  await assertFails(
    teacherDb.collection("school_notices").doc("nt_tea_bad_cls").set({
      title: "নবম শ্রেণির নোটিশ",
      description: "অননুমোদিত শ্রেণি",
      category: "GENERAL",
      priority: "NORMAL",
      schoolCode: "UD-101",
      isSystemWide: false,
      targetRoles: ["STUDENT"],
      targetClassNames: ["শ্রেণি ৯"],
      targetSectionNames: [],
      publishedDate: "2026-12-08",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: teacherUid,
      publisherName: "রাশেদুল ইসলাম",
      publisherRole: "TEACHER",
      createdBy: teacherUid,
      modifiedBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    teacherDb.collection("school_notices").doc("nt_tea_bad_role").set({
      title: "স্টাফ নোটিশ",
      description: "অননুমোদিত টার্গেট রোল",
      category: "ADMINISTRATIVE",
      priority: "NORMAL",
      schoolCode: "UD-101",
      isSystemWide: false,
      targetRoles: ["STAFF"],
      targetClassNames: ["শ্রেণি ১০"],
      targetSectionNames: [],
      publishedDate: "2026-12-08",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: teacherUid,
      publisherName: "রাশেদুল ইসলাম",
      publisherRole: "TEACHER",
      createdBy: teacherUid,
      modifiedBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student reads UD-101 & SYSTEM_WIDE notices, but cannot read UD-202 or create notices
  await assertSucceeds(studentDb.collection("school_notices").doc("nt_sys_1").get());
  await assertSucceeds(studentDb.collection("school_notices").doc("nt_tea_1").get());
  await assertFails(
    studentDb.collection("school_notices").doc("nt_stu_bad").set({
      title: "শিক্ষার্থীর ভুয়া নোটিশ",
      description: "প্রকাশের অনুমতি নেই",
      category: "GENERAL",
      priority: "NORMAL",
      schoolCode: "UD-101",
      isSystemWide: false,
      targetRoles: ["STUDENT"],
      targetClassNames: [],
      targetSectionNames: [],
      publishedDate: "2026-12-08",
      status: "PUBLISHED",
      attachments: [],
      publisherUid: studentUid,
      publisherName: "তাসনিয়া তাবাসসুম",
      publisherRole: "STUDENT",
      createdBy: studentUid,
      modifiedBy: studentUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Other school admin cannot read UD-101 school notice
  await assertFails(otherSchoolAdminDb.collection("school_notices").doc("nt_sch_1").get());

  // 2. Privacy-safe Communication Directory (rejects PII)
  await assertFails(
    teacherDb.collection("communication_directory").doc(teacherUid).set({
      uid: teacherUid,
      schoolCode: "UD-101",
      displayName: "রাশেদুল ইসলাম",
      role: "TEACHER",
      mobileNumber: "01710000003",
      contextLabel: "পদার্থবিজ্ঞান",
      isMessagingEnabled: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    teacherDb.collection("communication_directory").doc(teacherUid).set({
      uid: teacherUid,
      schoolCode: "UD-101",
      displayName: "রাশেদুল ইসলাম",
      role: "TEACHER",
      contextLabel: "পদার্থবিজ্ঞান (শ্রেণি ১০)",
      assignedClassesList: ["শ্রেণি ১০"],
      linkedClassesList: [],
      isMessagingEnabled: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(guardianDb.collection("communication_directory").doc(teacherUid).get());

  // 3. Authorized 1-to-1 Messaging Pairs vs Blocked Unauthorized Pairs
  const tgThreadId = "thr_guardian_teacher_1";
  await assertSucceeds(
    guardianDb.collection("conversations").doc(tgThreadId).set({
      schoolCode: "UD-101",
      allowedPairType: "TEACHER_GUARDIAN",
      participantUids: [guardianUid, teacherUid],
      participantRoles: { [guardianUid]: "GUARDIAN", [teacherUid]: "TEACHER" },
      participantNames: { [guardianUid]: "মোঃ করিম", [teacherUid]: "রাশেদুল ইসলাম" },
      participantContexts: { [guardianUid]: "অভিভাবক", [teacherUid]: "শিক্ষক" },
      lastMessagePreview: "",
      lastMessageSenderUid: "",
      lastMessageTimeText: "",
      unreadCounts: { [guardianUid]: 0, [teacherUid]: 0 },
      blockedByUids: [],
      reportedByUids: [],
      reportReason: "",
      moderationStatus: "NONE",
      moderationNote: "",
      createdBy: guardianUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Blocked pairs: Student<->Teacher, Guardian<->Guardian, Guardian<->Staff, Teacher<->Staff
  await assertFails(
    studentDb.collection("conversations").doc("thr_bad_stu").set({
      schoolCode: "UD-101",
      allowedPairType: "TEACHER_GUARDIAN",
      participantUids: [studentUid, teacherUid],
      participantRoles: { [studentUid]: "STUDENT", [teacherUid]: "TEACHER" },
      participantNames: { [studentUid]: "তাসনিয়া", [teacherUid]: "রাশেদুল" },
      blockedByUids: [],
      reportedByUids: [],
      moderationStatus: "NONE",
      createdBy: studentUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    guardianDb.collection("conversations").doc("thr_bad_g2g").set({
      schoolCode: "UD-101",
      allowedPairType: "TEACHER_GUARDIAN",
      participantUids: [guardianUid, guardianTwoUid],
      participantRoles: { [guardianUid]: "GUARDIAN", [guardianTwoUid]: "GUARDIAN" },
      participantNames: { [guardianUid]: "করিম", [guardianTwoUid]: "সালমা" },
      blockedByUids: [],
      reportedByUids: [],
      moderationStatus: "NONE",
      createdBy: guardianUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    guardianDb.collection("conversations").doc("thr_bad_g2staff").set({
      schoolCode: "UD-101",
      allowedPairType: "ADMIN_STAFF",
      participantUids: [guardianUid, staffUid],
      participantRoles: { [guardianUid]: "GUARDIAN", [staffUid]: "STAFF" },
      participantNames: { [guardianUid]: "করিম", [staffUid]: "জলিল" },
      blockedByUids: [],
      reportedByUids: [],
      moderationStatus: "NONE",
      createdBy: guardianUid,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    teacherDb.collection("conversations").doc("thr_bad_t2staff").set({
      schoolCode: "UD-101",
      allowedPairType: "ADMIN_STAFF",
      participantUids: [teacherUid, staffUid],
      participantRoles: { [teacherUid]: "TEACHER", [staffUid]: "STAFF" },
      participantNames: { [teacherUid]: "রাশেদুল", [staffUid]: "জলিল" },
      blockedByUids: [],
      reportedByUids: [],
      moderationStatus: "NONE",
      createdBy: teacherUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin <-> Staff IS allowed
  await assertSucceeds(
    schoolAdminDb.collection("conversations").doc("thr_adm_staff_1").set({
      schoolCode: "UD-101",
      allowedPairType: "ADMIN_STAFF",
      participantUids: [schoolAdminUid, staffUid],
      participantRoles: { [schoolAdminUid]: "SCHOOL_ADMIN", [staffUid]: "STAFF" },
      participantNames: { [schoolAdminUid]: "প্রধান শিক্ষক", [staffUid]: "আব্দুল জলিল" },
      blockedByUids: [],
      reportedByUids: [],
      moderationStatus: "NONE",
      createdBy: schoolAdminUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Send message, read receipt, non-participant denied, block stops messages, report & moderation
  await assertSucceeds(
    guardianDb.collection("conversations").doc(tgThreadId).collection("messages").doc("msg_1").set({
      threadId: tgThreadId,
      schoolCode: "UD-101",
      participantUids: [guardianUid, teacherUid],
      senderUid: guardianUid,
      senderName: "মোঃ করিম",
      senderRole: "GUARDIAN",
      bodyText: "স্যার, আগামীকালের প্র্যাকটিক্যাল পরীক্ষার সময়সূচি কি সকাল ৯টায়?",
      attachments: [],
      readByUids: [guardianUid],
      sentTimeText: "10:15 AM",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    studentDb.collection("conversations").doc(tgThreadId).collection("messages").doc("msg_1").get()
  );
  await assertSucceeds(
    teacherDb.collection("conversations").doc(tgThreadId).collection("messages").doc("msg_1").update({
      readByUids: [guardianUid, teacherUid],
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Block conversation
  await assertSucceeds(
    teacherDb.collection("conversations").doc(tgThreadId).update({
      blockedByUids: [teacherUid],
      updatedAt: new Date(Date.now() - 350),
    })
  );
  // Guardian CANNOT unblock Teacher's block and CANNOT send new message
  await assertFails(
    guardianDb.collection("conversations").doc(tgThreadId).update({
      blockedByUids: [],
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    guardianDb.collection("conversations").doc(tgThreadId).collection("messages").doc("msg_blocked").set({
      threadId: tgThreadId,
      schoolCode: "UD-101",
      participantUids: [guardianUid, teacherUid],
      senderUid: guardianUid,
      senderName: "মোঃ করিম",
      senderRole: "GUARDIAN",
      bodyText: "ব্লক অবস্থায় বার্তা",
      attachments: [],
      readByUids: [guardianUid],
      sentTimeText: "10:20 AM",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Report & School Admin moderation
  await assertSucceeds(
    teacherDb.collection("communication_reports").doc("rep_1").set({
      threadId: tgThreadId,
      schoolCode: "UD-101",
      reporterUid: teacherUid,
      reporterName: "রাশেদুল ইসলাম",
      reportedUid: guardianUid,
      reportedName: "মোঃ করিম",
      reason: "অনাকাঙ্ক্ষিত বার্তা",
      excerpt: "বার্তা",
      status: "OPEN",
      resolutionNote: "",
      resolvedByUid: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    teacherDb.collection("conversations").doc(tgThreadId).update({
      reportedByUids: [teacherUid],
      reportReason: "অনাকাঙ্ক্ষিত বার্তা",
      moderationStatus: "REPORTED",
      updatedAt: new Date(Date.now() - 250),
    })
  );
  await assertSucceeds(
    schoolAdminDb.collection("conversations").doc(tgThreadId).update({
      moderationStatus: "LOCKED",
      moderationNote: "অ্যাডমিন কর্তৃক কথোপকথন লক করা হয়েছে।",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // 4. User Notification Preferences, Read States & FCM Tokens ownership isolation
  await assertSucceeds(
    guardianDb.collection("users").doc(guardianUid).collection("notificationPrefs").doc("default").set({
      userId: guardianUid,
      pushEnabled: true,
      soundEnabled: true,
      urgentOnlyBypass: true,
      noticeAlerts: true,
      examAlerts: true,
      routineAlerts: true,
      homeworkAlerts: true,
      attendanceAlerts: true,
      messageAlerts: true,
      updatedAt: now,
    })
  );
  await assertFails(
    teacherDb.collection("users").doc(guardianUid).collection("notificationStates").doc("nt_sys_1").set({
      userId: guardianUid,
      notificationKey: "nt_sys_1",
      isRead: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    guardianDb.collection("users").doc(guardianUid).collection("notificationStates").doc("nt_sys_1").set({
      userId: guardianUid,
      notificationKey: "nt_sys_1",
      isRead: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    guardianDb.collection("users").doc(guardianUid).collection("fcmTokens").doc("dev_android_1").set({
      userId: guardianUid,
      token: "sample_fcm_registration_token_123456",
      platform: "ANDROID",
      updatedAt: now,
    })
  );
});

test("Users bootstrap: verified admin email can self-create APPROVED SCHOOL_ADMIN doc; non-admin self-elevation fails", async () => {
  const now = new Date(Date.now() - 1000);
  const adminBootstrapDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const impostorDb = testEnv.authenticatedContext("impostor_01", {
    email: "random@example.com",
    email_verified: true,
  }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("unverified_admin", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertSucceeds(
    adminBootstrapDb.collection("users").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      fullName: "School Administrator",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01700000000",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    impostorDb.collection("users").doc("impostor_01").set({
      userId: "impostor_01",
      fullName: "Impostor User",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01711111111",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    unverifiedAdminDb.collection("users").doc("unverified_admin").set({
      userId: "unverified_admin",
      fullName: "Unverified Admin",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01711111111",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Directory & Academic Structure: admin CRUD works; approved users read-only; pending/unauth denied", async () => {
  const now = new Date(Date.now() - 1000);
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const approvedTeacherUid = "dir_teacher_01";
  const pendingUid = "dir_pending_01";

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(approvedTeacherUid).set({
      userId: approvedTeacherUid,
      fullName: "Teacher Kabir",
      schoolCode: "UDB-001",
      mobileNumber: "01722223333",
      role: "TEACHER",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(pendingUid).set({
      userId: pendingUid,
      fullName: "Pending User",
      schoolCode: "UDB-001",
      mobileNumber: "01733334444",
      role: "STUDENT",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
  });

  const teacherDb = testEnv.authenticatedContext(approvedTeacherUid).firestore();
  const pendingDb = testEnv.authenticatedContext(pendingUid).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // Admin creates student, teacher, staff, academic year, class, section, subject
  await assertSucceeds(
    adminDb.collection("students").doc("stu_001").set({
      studentId: "STU-2026-001",
      admissionNumber: "ADM-8542",
      fullName: "সাদিয়া জাহান",
      dateOfBirth: "15-05-2010",
      gender: "ছাত্রী",
      address: "ধানমন্ডি, ঢাকা",
      admissionDate: "01-01-2026",
      academicYear: "2026",
      className: "শ্রেণি ৯",
      section: "শাখা ক",
      rollNumber: 1,
      guardianName: "মোঃ রফিকুল ইসলাম",
      guardianMobile: "01711223344",
      status: "ACTIVE",
      attendanceRate: "98%",
      gpa: "4.92",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("students").doc("stu_001").update({
      className: "শ্রেণি ১০",
      section: "শাখা খ",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    adminDb.collection("teachers").doc("tch_001").set({
      teacherId: "TCH-2026-001",
      fullName: "মোঃ আব্দুল্লাহ আল মামুন",
      designation: "সিনিয়র শিক্ষক",
      qualifications: "M.Sc in Physics",
      subjectSpecialization: "পদার্থবিজ্ঞান",
      mobileNumber: "01711122233",
      joiningDate: "01-01-2020",
      employmentStatus: "ACTIVE",
      assignedClasses: "শ্রেণি ৯, ১০",
      attendanceRate: "98%",
      salaryAmount: 48000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("staff_members").doc("stf_001").set({
      staffId: "STF-2026-001",
      fullName: "ফারহানা বেগম",
      staffCategory: "OFFICE_ASSISTANT",
      designation: "অফিস সহকারী",
      department: "প্রশাসন শাখা",
      mobileNumber: "01755667788",
      joiningDate: "01-03-2021",
      employmentStatus: "ACTIVE",
      assignedDuty: "দাপ্তরিক নথি ও ফাইল ব্যবস্থাপনা",
      attendanceRate: "97%",
      salaryAmount: 24000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("academic_years").doc("yr_2026").set({
      yearName: "2026",
      startDate: "01-01-2026",
      endDate: "31-12-2026",
      isActive: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("classes").doc("cls_09").set({
      className: "শ্রেণি ৯",
      classLevel: "Secondary",
      classTeacherName: "মোঃ মামুন",
      academicYear: "2026",
      enrolledCount: 120,
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("sections").doc("sec_09_a").set({
      classId: "cls_09",
      sectionName: "শাখা ক",
      sectionTeacherName: "মোঃ মামুন",
      academicYear: "2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("subjects").doc("sub_101").set({
      subjectNameBn: "সাধারণ গণিত",
      subjectNameEn: "General Mathematics",
      subjectCode: "MTH-101",
      isCompulsory: true,
      className: "শ্রেণি ৯",
      assignedTeacherName: "নাজমুন নাহার",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Approved teacher can read directory/academic collections, cannot modify or delete
  await assertSucceeds(teacherDb.collection("students").get());
  await assertSucceeds(teacherDb.collection("classes").doc("cls_09").get());
  await assertFails(
    teacherDb.collection("students").doc("stu_001").update({
      status: "ARCHIVED",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(teacherDb.collection("classes").doc("cls_09").delete());

  // Pending & unauthenticated users are denied
  await assertFails(pendingDb.collection("students").get());
  await assertFails(pendingDb.collection("teachers").get());
  await assertFails(unauthDb.collection("academic_years").get());
});

test("Digital Library: staff/admin manage catalog and issues; students read books and own issues only", async () => {
  const now = new Date(Date.now() - 1000);
  const librarianUid = "lib_staff_01";
  const studentUid = "lib_stu_01";
  const otherStudentUid = "lib_stu_02";

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(librarianUid).set({
      userId: librarianUid,
      fullName: "Librarian Nazmul",
      schoolCode: "UDB-001",
      mobileNumber: "01710001111",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(studentUid).set({
      userId: studentUid,
      fullName: "Rakib Hasan",
      schoolCode: "UDB-001",
      studentOrStaffId: "STU-2026-01",
      mobileNumber: "01712345678",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(otherStudentUid).set({
      userId: otherStudentUid,
      fullName: "Other Student",
      schoolCode: "UDB-001",
      studentOrStaffId: "STU-2026-99",
      mobileNumber: "01799998888",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  const libDb = testEnv.authenticatedContext(librarianUid).firestore();
  const stuDb = testEnv.authenticatedContext(studentUid).firestore();
  const otherStuDb = testEnv.authenticatedContext(otherStudentUid).firestore();

  await assertSucceeds(
    libDb.collection("library_books").doc("bk-001").set({
      schoolCode: "UDB-001",
      titleBn: "উচ্চতর গণিত",
      titleEn: "Higher Mathematics",
      authorBn: "ড. চৌধুরী",
      authorEn: "Dr. Chowdhury",
      publisher: "উদ্ভাস",
      isbn: "978-984-33-1234-1",
      category: "TEXTBOOK",
      coverImageUrl: "",
      publicationYear: "2025",
      totalCopies: 10,
      availableCopies: 10,
      shelfNumber: "A1",
      location: "Floor 1",
      isArchived: false,
      updatedBy: librarianUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    libDb.collection("library_issues").doc("iss-001").set({
      schoolCode: "UDB-001",
      bookId: "bk-001",
      bookTitle: "উচ্চতর গণিত",
      memberId: "STU-2026-01",
      memberName: "Rakib Hasan",
      memberRole: "STUDENT",
      issueDate: "2026-06-01",
      dueDate: "2026-06-15",
      returnDate: "",
      status: "ISSUED",
      fineAmount: 0,
      finePaid: false,
      issuedBy: "Librarian Nazmul",
      auditLog: "Issued normally",
      updatedBy: librarianUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    libDb.collection("library_books").doc("bk-001").update({
      availableCopies: 9,
      updatedBy: librarianUid,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Student reads catalog & own issue; cannot read other student's issue or write books
  await assertSucceeds(stuDb.collection("library_books").where("schoolCode", "==", "UDB-001").get());
  await assertSucceeds(stuDb.collection("library_issues").doc("iss-001").get());
  await assertFails(otherStuDb.collection("library_issues").doc("iss-001").get());
  await assertFails(stuDb.collection("library_books").doc("bk-001").update({ availableCopies: 0, updatedAt: new Date(Date.now() - 300) }));
});

test("Fee Module: Admin configures & generates invoices; Guardian/Student scoped reads & online payment only; Receipts immutable", async () => {
  const now = new Date(Date.now() - 2000);
  const nowMs = Date.now() - 2000;
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const guardianUid = "fee_guardian_01";
  const otherGuardianUid = "fee_guardian_02";
  const studentUid = "fee_student_01";

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(guardianUid).set({
      userId: guardianUid,
      fullName: "Md. Rafiqul Ahmed",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01712345678",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(otherGuardianUid).set({
      userId: otherGuardianUid,
      fullName: "Other Guardian",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01899990000",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(studentUid).set({
      userId: studentUid,
      fullName: "Arian Ahmed",
      schoolCode: "SCH-DHK-001",
      studentOrStaffId: "STU-2026-0042",
      mobileNumber: "01712345678",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const otherGuardianDb = testEnv.authenticatedContext(otherGuardianUid).firestore();
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();

  // Admin creates fee structure, invoice, waiver, reminder
  await assertSucceeds(
    adminDb.collection("feeStructures").doc("FEE-HEAD-01").set({
      schoolCode: "SCH-DHK-001",
      academicYear: "2026",
      className: "নবম শ্রেণি",
      sectionName: "ALL",
      category: "TUITION",
      headNameBn: "মাসিক বেতন",
      headNameEn: "Monthly Tuition",
      amount: 2200,
      frequency: "MONTHLY",
      dueDayOfMonth: 10,
      lateFineDaily: 10,
      lateFineGraceDays: 5,
      isMandatory: true,
      isActive: true,
      description: "Monthly fee",
      createdAt: nowMs,
      updatedAt: nowMs,
      updatedBy: ADMIN_UID,
      serverUpdatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("feeInvoices").doc("INV-2026-06-0042").set({
      invoiceId: "INV-2026-06-0042",
      schoolCode: "SCH-DHK-001",
      academicYear: "2026",
      monthYear: "জুন ২০২৬",
      monthKey: "2026-06",
      studentId: "STU-2026-0042",
      studentName: "আরিয়ান আহমেদ",
      studentRoll: 4,
      className: "নবম শ্রেণি",
      sectionName: "শাখা ক",
      guardianName: "Md. Rafiqul Ahmed",
      guardianMobile: "01712345678",
      items: [],
      subTotal: 2200,
      totalWaiverDiscount: 0,
      totalLateFine: 0,
      previousArrears: 0,
      totalPayable: 2200,
      paidAmount: 0,
      dueAmount: 2200,
      status: "UNPAID",
      issueDate: "01-06-2026",
      dueDate: "15-06-2026",
      receiptIds: [],
      remarks: "",
      createdAt: nowMs,
      updatedAt: nowMs,
      updatedBy: ADMIN_UID,
      serverUpdatedAt: now,
    })
  );

  // Scoped reads succeed for matching guardian & student; denied for other guardian
  await assertSucceeds(guardianDb.collection("feeInvoices").where("guardianMobile", "==", "01712345678").get());
  await assertSucceeds(studentDb.collection("feeInvoices").where("studentId", "==", "STU-2026-0042").get());
  await assertFails(otherGuardianDb.collection("feeInvoices").doc("INV-2026-06-0042").get());
  await assertFails(guardianDb.collection("feeInvoices").where("schoolCode", "==", "SCH-DHK-001").get());

  // Guardian cannot alter totalPayable or create invoice directly
  await assertFails(
    guardianDb.collection("feeInvoices").doc("INV-2026-06-0042").update({
      totalPayable: 100,
      dueAmount: 100,
      updatedAt: nowMs + 100,
      updatedBy: guardianUid,
      serverUpdatedAt: new Date(Date.now() - 500),
    })
  );

  // Guardian executes legitimate online payment update + immutable receipt creation
  await assertSucceeds(
    guardianDb.collection("feeInvoices").doc("INV-2026-06-0042").update({
      paidAmount: 2200,
      dueAmount: 0,
      status: "PAID",
      lastPaymentDate: "08-06-2026, 10:30 AM",
      receiptIds: ["UDB-REC-2026-1001"],
      updatedAt: nowMs + 200,
      updatedBy: guardianUid,
      serverUpdatedAt: new Date(Date.now() - 400),
    })
  );

  await assertSucceeds(
    guardianDb.collection("feeTransactions").doc("UDB-REC-2026-1001").set({
      receiptNumber: "UDB-REC-2026-1001",
      invoiceId: "INV-2026-06-0042",
      schoolCode: "SCH-DHK-001",
      academicYear: "2026",
      studentId: "STU-2026-0042",
      studentName: "আরিয়ান আহমেদ",
      studentRoll: 4,
      className: "নবম শ্রেণি",
      sectionName: "শাখা ক",
      guardianMobile: "01712345678",
      amountPaid: 2200,
      paymentMethod: "BKASH",
      transactionId: "TX-123456",
      senderPhoneNumber: "01712345678",
      bankName: "",
      collectedBy: "bKash Digital Payment Gateway",
      paymentTimestamp: nowMs + 200,
      formattedDate: "08-06-2026, 10:30 AM",
      remainingDueAfterPayment: 0,
      remarks: "জুন ২০২৬ ফি পরিশোধ",
      isVerified: true,
      createdBy: guardianUid,
      createdAt: new Date(Date.now() - 400),
    })
  );

  // Receipts cannot be edited or deleted even by Admin
  await assertFails(
    adminDb.collection("feeTransactions").doc("UDB-REC-2026-1001").update({ amountPaid: 500 })
  );
  await assertFails(
    adminDb.collection("feeTransactions").doc("UDB-REC-2026-1001").delete()
  );

  // Fee waivers & reminders
  await assertSucceeds(
    adminDb.collection("feeWaivers").doc("WAIVER-001").set({
      waiverId: "WAIVER-001",
      schoolCode: "SCH-DHK-001",
      studentId: "STU-2026-0042",
      studentName: "আরিয়ান আহমেদ",
      className: "নবম শ্রেণি",
      sectionName: "শাখা ক",
      titleBn: "সহোদর ছাড়",
      titleEn: "Sibling Concession",
      waiverType: "PERCENTAGE",
      waiverValue: 20,
      applicableCategory: "TUITION",
      approvedBy: "Principal",
      reason: "Sibling concession",
      validUntil: "31-12-2026",
      isActive: true,
      createdAt: nowMs,
      updatedBy: ADMIN_UID,
      updatedAt: now,
    })
  );
  await assertFails(guardianDb.collection("feeWaivers").where("schoolCode", "==", "SCH-DHK-001").get());

  await assertSucceeds(
    adminDb.collection("feeReminders").doc("REM-001").set({
      schoolCode: "SCH-DHK-001",
      targetClass: "নবম শ্রেণি",
      targetSection: "ALL",
      title: "মাসিক বেতন তাগিদ",
      message: "১৫ জুনের মধ্যে পরিশোধ করুন।",
      dueDate: "15-06-2026",
      sentAt: nowMs,
      senderName: "Accounts Office",
      recipientsCount: 30,
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(guardianDb.collection("feeReminders").where("schoolCode", "==", "SCH-DHK-001").get());
  await assertFails(adminDb.collection("feeReminders").doc("REM-001").delete());
});

test("Canonical Collections & RBAC: guardians, settings, attendance, results, exams, notices, homework, fees, staff", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Setup approved student user document so isApprovedAnyRole() is satisfied
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      fullName: "Student Test User",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01700001111",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Settings: Admin can set; student can read; student cannot write
  await assertSucceeds(
    adminDb.collection("settings").doc("school_main").set({
      schoolCode: "SCH-DHK-001",
      institutionNameBn: "উজানগ্রাম মাধ্যমিক বিদ্যালয়",
      institutionNameEn: "Ujangram Secondary School",
      academicYear: "2026",
      contactEmail: "info@ujangramschool.edu.bd",
      contactPhone: "01700000000",
      address: "কুষ্টিয়া, বাংলাদেশ",
      featuresEnabled: { onlineFees: true, smartAttendance: true },
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("settings").doc("school_main").get());
  await assertFails(
    studentDb.collection("settings").doc("school_main").update({
      institutionNameBn: "Hacked School",
    })
  );

  // Guardians: Admin creates guardian profile; approved guardian reads own; unauthorized/pending fails
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc("guardian_user_1").set({
      userId: "guardian_user_1",
      fullName: "মো. রফিকুল ইসলাম",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01711223344",
      role: "GUARDIAN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(STAFF_UID).set({
      userId: STAFF_UID,
      fullName: "মোঃ কামরুল হাসান",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01722334455",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
  });

  await assertSucceeds(
    adminDb.collection("guardians").doc("G-101").set({
      guardianId: "G-101",
      userId: "guardian_user_1",
      fullName: "মো. রফিকুল ইসলাম",
      mobileNumber: "01711223344",
      relation: "পিতা",
      address: "উজানগ্রাম",
      studentIds: ["STU-101"],
      studentNames: ["রাকিব হাসান"],
      schoolCode: "SCH-DHK-001",
      createdAt: now,
      updatedAt: now,
    })
  );
  const guardianDb = testEnv.authenticatedContext("guardian_user_1").firestore();
  const strangerDb = testEnv.authenticatedContext("stranger_999").firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();

  await assertSucceeds(guardianDb.collection("guardians").doc("G-101").get());
  await assertFails(strangerDb.collection("guardians").doc("G-101").get());
  await assertFails(staffDb.collection("guardians").get());

  // Canonical Exams & Notices: Admin writes, approved student reads
  await assertSucceeds(
    adminDb.collection("exams").doc("EXAM-2026-TERM1").set({
      examName: "অর্ধবার্ষিকী পরীক্ষা ২০২৬",
      academicYear: "2026",
      startDate: "2026-06-10",
      status: "UPCOMING",
      schoolCode: "SCH-DHK-001",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("exams").doc("EXAM-2026-TERM1").get());
  await assertFails(studentDb.collection("exams").doc("EXAM-2026-TERM1").delete());

  await assertSucceeds(
    adminDb.collection("notices").doc("NOTICE-101").set({
      title: "গ্রীষ্মকালীন ছুটি সংক্রান্ত নোটিশ",
      content: "আগামী ১৫ জুন থেকে বিদ্যালয় বন্ধ থাকবে।",
      category: "ACADEMIC",
      priority: "NORMAL",
      publishedDate: "2026-06-08",
      schoolCode: "SCH-DHK-001",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("notices").doc("NOTICE-101").get());
  await assertFails(studentDb.collection("notices").doc("NOTICE-101").delete());

  // Canonical Staff: Admin creates, approved staff reads; student is denied (least privilege PII)
  await assertSucceeds(
    adminDb.collection("staff").doc("STAFF-01").set({
      staffId: "STAFF-01",
      fullName: "মোঃ কামরুল হাসান",
      staffCategory: "ACCOUNTANT",
      designation: "হিসাবরক্ষক",
      department: "হিসাব শাখা",
      mobileNumber: "01722334455",
      joiningDate: "2024-01-15",
      employmentStatus: "ACTIVE",
      assignedDuty: "বেতন ও ফি ব্যবস্থাপনা",
      attendanceRate: "95%",
      salaryAmount: 28000.0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(staffDb.collection("staff").doc("STAFF-01").get());
  await assertFails(studentDb.collection("staff").doc("STAFF-01").get());
  await assertFails(studentDb.collection("staff").doc("STAFF-01").delete());
});

test("Security Hardening: Self-signup role escalation blocked, SchoolAdmin approves public roles only, Student PII listing blocked", async () => {
  const now = new Date(Date.now() - 1000);
  const schoolAdminUid = "school_admin_01";
  const pendingStudentUid = "pending_student_01";
  const selfAttackerUid = "attacker_01";
  const approvedStudentUid = "approved_student_01";
  const superAdminTargetUid = "super_admin_target";

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(schoolAdminUid).set({
      userId: schoolAdminUid,
      fullName: "School Admin",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01700001001",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(pendingStudentUid).set({
      userId: pendingStudentUid,
      fullName: "Pending Student",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01700001002",
      role: "STUDENT",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("registrationRequests").doc(pendingStudentUid).set({
      userId: pendingStudentUid,
      fullName: "Pending Student",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01700001002",
      role: "STUDENT",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(approvedStudentUid).set({
      userId: approvedStudentUid,
      fullName: "Approved Student",
      schoolCode: "SCH-DHK-001",
      studentOrStaffId: "STU-SELF-01",
      mobileNumber: "01700001003",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(superAdminTargetUid).set({
      userId: superAdminTargetUid,
      fullName: "Super Admin Target",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01700001004",
      role: "SUPER_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("students").doc("STU-SELF-01").set({
      studentId: "STU-SELF-01",
      admissionNumber: "ADM-01",
      fullName: "Approved Student",
      dateOfBirth: "2012-01-01",
      gender: "Male",
      address: "Kushtia",
      admissionDate: "2026-01-01",
      academicYear: "2026",
      className: "নবম শ্রেণি",
      section: "শাখা ক",
      rollNumber: 1,
      guardianName: "Parent 1",
      guardianMobile: "01711111111",
      status: "ACTIVE",
      attendanceRate: "95%",
      gpa: "5.00",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("students").doc("STU-OTHER-02").set({
      studentId: "STU-OTHER-02",
      admissionNumber: "ADM-02",
      fullName: "Other Student",
      dateOfBirth: "2012-02-02",
      gender: "Female",
      address: "Dhaka",
      admissionDate: "2026-01-01",
      academicYear: "2026",
      className: "নবম শ্রেণি",
      section: "শাখা ক",
      rollNumber: 2,
      guardianName: "Parent 2",
      guardianMobile: "01722222222",
      status: "ACTIVE",
      attendanceRate: "90%",
      gpa: "4.80",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("teachers").doc("TCH-01").set({
      teacherId: "TCH-01",
      fullName: "Teacher Confidential",
      designation: "Senior Teacher",
      qualifications: "M.Sc",
      subjectSpecialization: "Math",
      mobileNumber: "01733333333",
      joiningDate: "2020-01-01",
      employmentStatus: "ACTIVE",
      assignedClasses: "নবম শ্রেণি",
      attendanceRate: "98%",
      salaryAmount: 42000,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("settings").doc("school_main").set({
      schoolCode: "SCH-DHK-001",
      institutionNameBn: "উজানগ্রাম মাধ্যমিক বিদ্যালয়",
      institutionNameEn: "Ujangram Secondary School",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
  });

  const attackerDb = testEnv.authenticatedContext(selfAttackerUid).firestore();
  const schoolAdminDb = testEnv.authenticatedContext(schoolAdminUid).firestore();
  const pendingDb = testEnv.authenticatedContext(pendingStudentUid).firestore();
  const studentDb = testEnv.authenticatedContext(approvedStudentUid).firestore();

  // 1. Self-signup cannot claim ADMIN / SCHOOL_ADMIN / SUPER_ADMIN or APPROVED status
  await assertFails(
    attackerDb.collection("users").doc(selfAttackerUid).set({
      userId: selfAttackerUid,
      fullName: "Attacker",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01799999999",
      role: "SCHOOL_ADMIN",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    attackerDb.collection("users").doc(selfAttackerUid).set({
      userId: selfAttackerUid,
      fullName: "Attacker",
      schoolCode: "SCH-DHK-001",
      mobileNumber: "01799999999",
      role: "STUDENT",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. PENDING user cannot read settings, exams, notices, students, teachers, staff_members
  await assertFails(pendingDb.collection("settings").doc("school_main").get());
  await assertFails(pendingDb.collection("exams").get());
  await assertFails(pendingDb.collection("notices").get());
  await assertFails(pendingDb.collection("students").doc("STU-SELF-01").get());
  await assertFails(pendingDb.collection("teachers").doc("TCH-01").get());

  // 3. SCHOOL_ADMIN can approve a PENDING public user + registrationRequest, but cannot promote role or touch SUPER_ADMIN
  await assertSucceeds(
    schoolAdminDb.collection("users").doc(pendingStudentUid).update({
      accountStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    schoolAdminDb.collection("registrationRequests").doc(pendingStudentUid).update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    schoolAdminDb.collection("users").doc(pendingStudentUid).update({
      role: "SCHOOL_ADMIN",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    schoolAdminDb.collection("users").doc(superAdminTargetUid).update({
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // 4. Approved STUDENT can read own student doc, cannot list all students or read other students/teachers
  await assertSucceeds(studentDb.collection("students").doc("STU-SELF-01").get());
  await assertFails(studentDb.collection("students").doc("STU-OTHER-02").get());
  await assertFails(studentDb.collection("students").get());
  await assertFails(studentDb.collection("teachers").doc("TCH-01").get());
  await assertFails(studentDb.collection("teachers").get());
  await assertFails(studentDb.collection("staff_members").get());
});

test("SUPER_ADMIN (including console padded role) & SCHOOL_ADMIN can read/manage schoolNotices, classes, academic_years, class_routines, and staff subcollections", async () => {
  const superPaddedUid = "super_padded_uid";
  const schoolAdminUid = "school_admin_uid_2";
  const pendingPaddedUid = "pending_padded_uid";
  const staffTargetUid = "staff_target_uid_2";
  const now = new Date(Date.now() - 3000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(superPaddedUid).set({
      userId: superPaddedUid,
      fullName: "Md Arshed Alam",
      schoolCode: "UG123",
      mobileNumber: "01725596981",
      role: " SUPER_ADMIN",
      accountStatus: " APPROVED ",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(schoolAdminUid).set({
      userId: schoolAdminUid,
      fullName: "School Admin User",
      schoolCode: "UG123",
      mobileNumber: "01725596982",
      role: "SCHOOL_ADMIN",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(pendingPaddedUid).set({
      userId: pendingPaddedUid,
      fullName: "Pending Padded",
      schoolCode: "UG123",
      mobileNumber: "01725596983",
      role: " SUPER_ADMIN",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(staffTargetUid).set({
      userId: staffTargetUid,
      fullName: "Staff Target",
      schoolCode: "UG123",
      mobileNumber: "01725596984",
      role: "STAFF",
      accountStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("schoolNotices").doc("sn_01").set({
      title: "Notice 1",
      content: "Content",
      category: "GENERAL",
      publishedDate: "2026-12-14",
      priority: "NORMAL",
      createdAt: now,
    });
    await db.collection("classes").doc("cls_6").set({
      className: "Class 6",
      code: "CLS-6",
      createdAt: now,
    });
    await db.collection("academic_years").doc("yr_2026").set({
      yearName: "2026",
      isActive: true,
      createdAt: now,
    });
    await db.collection("class_routines").doc("rt_draft_sa").set({
      schoolCode: "UG123",
      academicYear: "2026",
      className: "শ্রেণি ৬",
      sectionName: "শাখা ক",
      weekday: "রবিবার",
      periodOrder: 1,
      periodName: "১ম পিরিয়ড",
      subjectName: "বাংলা",
      teacherId: "TEA-01",
      teacherName: "শিক্ষক ১",
      startTime: "09:00 AM",
      endTime: "09:45 AM",
      roomNumber: "101",
      isBreakPeriod: false,
      status: "DRAFT",
      updatedBy: superPaddedUid,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(staffTargetUid).collection("assignedDuties").doc("duty_1").set({
      title: "Morning Duty",
      description: "Gate duty",
      assignedBy: "Admin",
      dueDate: "2026-12-20",
      priority: "HIGH",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
  });

  const superPaddedDb = testEnv.authenticatedContext(superPaddedUid).firestore();
  const schoolAdminDb = testEnv.authenticatedContext(schoolAdminUid).firestore();
  const pendingPaddedDb = testEnv.authenticatedContext(pendingPaddedUid).firestore();
  const attackerDb = testEnv.authenticatedContext("padded_attacker").firestore();

  // Padded SUPER_ADMIN and SCHOOL_ADMIN succeed across all reported collections
  for (const db of [superPaddedDb, schoolAdminDb]) {
    await assertSucceeds(db.collection("schoolNotices").get());
    await assertSucceeds(db.collection("officialDocuments").get());
    await assertSucceeds(db.collection("classes").get());
    await assertSucceeds(db.collection("academic_years").get());
    await assertSucceeds(db.collection("sections").get());
    await assertSucceeds(db.collection("subjects").get());
    await assertSucceeds(db.collection("class_routines").get());
    await assertSucceeds(db.collection("academic_calendar").get());
    await assertSucceeds(db.collection("routine_notifications").get());
    await assertSucceeds(db.collection("users").doc(staffTargetUid).collection("assignedDuties").get());
    await assertSucceeds(db.collection("users").doc(staffTargetUid).collection("leaveRequests").get());
  }

  // PENDING user with padded SUPER_ADMIN role is still DENIED everywhere
  await assertFails(pendingPaddedDb.collection("schoolNotices").get());
  await assertFails(pendingPaddedDb.collection("classes").get());
  await assertFails(pendingPaddedDb.collection("academic_years").get());
  await assertFails(pendingPaddedDb.collection("class_routines").get());
  await assertFails(pendingPaddedDb.collection("routine_notifications").get());
  await assertFails(pendingPaddedDb.collection("users").doc(staffTargetUid).collection("assignedDuties").get());

  // Strict write validation still rejects whitespace in incoming user writes
  await assertFails(
    attackerDb.collection("users").doc("padded_attacker").set({
      userId: "padded_attacker",
      fullName: "Attacker",
      schoolCode: "UG123",
      mobileNumber: "01799999998",
      role: " STUDENT ",
      accountStatus: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    attackerDb.collection("users").doc("padded_attacker").set({
      userId: "padded_attacker",
      fullName: "Attacker",
      schoolCode: "UG123",
      mobileNumber: "01799999998",
      role: " STUDENT",
      accountStatus: " APPROVED ",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Class Teacher & Subject Teacher Assignment Panels: Admin CRUD, 8-role read-only isolation, schema validation, and teacher preservation", async () => {
  const adminUid = "panel_admin_1";
  const headTeacherUid = "panel_head_1";
  const classTeacherUid = "panel_class_teacher_1";
  const subjectTeacherUid = "panel_subject_teacher_1";
  const staffUid = "panel_staff_1";
  const smcUid = "panel_smc_1";
  const guardianUid = "panel_guardian_1";
  const enthusiastUid = "panel_enthusiast_1";
  const pendingUid = "panel_pending_1";
  const now = new Date(Date.now() - 3000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const rolesToSeed = [
      [adminUid, "ADMIN", "APPROVED"],
      [headTeacherUid, "HEAD_TEACHER", "APPROVED"],
      [classTeacherUid, "CLASS_TEACHER", "APPROVED"],
      [subjectTeacherUid, "SUBJECT_TEACHER", "APPROVED"],
      [staffUid, "STAFF", "APPROVED"],
      [smcUid, "SMC_MEMBER", "APPROVED"],
      [guardianUid, "GUARDIAN", "APPROVED"],
      [enthusiastUid, "EDUCATION_ENTHUSIAST", "APPROVED"],
      [pendingUid, "CLASS_TEACHER", "PENDING"],
    ];
    for (const [uid, role, accountStatus] of rolesToSeed) {
      await db.collection("users").doc(uid).set({
        userId: uid,
        fullName: `User ${uid}`,
        schoolCode: "UD-101",
        mobileNumber: "01710000100",
        role,
        accountStatus,
        createdAt: now,
        updatedAt: now,
      });
    }
    await db.collection("teachers").doc("TCH-001").set({
      teacherId: "TCH-001",
      fullName: "মোঃ কামরুল ইসলাম",
      subjectSpecialization: "গণিত",
      assignedClasses: "নবম শ্রেণি",
      designation: "সিনিয়র শিক্ষক",
      qualifications: "M.Sc",
      mobileNumber: "01711223344",
      joiningDate: "2018-01-10",
      employmentStatus: "ACTIVE",
      schoolCode: "UD-101",
      photoUrl: "https://example.com/kamrul.jpg",
      createdAt: now,
      updatedAt: now,
    });
  });

  const adminDb = testEnv.authenticatedContext(adminUid).firestore();
  const nonAdminApprovedDbs = [
    testEnv.authenticatedContext(headTeacherUid).firestore(),
    testEnv.authenticatedContext(classTeacherUid).firestore(),
    testEnv.authenticatedContext(subjectTeacherUid).firestore(),
    testEnv.authenticatedContext(staffUid).firestore(),
    testEnv.authenticatedContext(smcUid).firestore(),
    testEnv.authenticatedContext(guardianUid).firestore(),
    testEnv.authenticatedContext(enthusiastUid).firestore(),
  ];
  const pendingDb = testEnv.authenticatedContext(pendingUid).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // 1. Admin creates Class Teacher assignment mirroring ClassTeacherAssignment.toCreateMap()
  const validClassPayload = {
    teacherId: "TCH-001",
    teacherName: "মোঃ কামরুল ইসলাম",
    classId: "CLASS_9",
    className: "নবম শ্রেণি",
    section: "বিজ্ঞান",
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(
    adminDb.collection("class_teacher_assignments").doc("ct_01").set(validClassPayload)
  );

  // Admin creates multiple Subject Teacher assignments (multi-class + same teacher)
  const validSubjectPayload1 = {
    teacherId: "TCH-001",
    teacherName: "মোঃ কামরুল ইসলাম",
    subjectId: "SUB_MTH",
    subjectName: "সাধারণ গণিত",
    classIds: ["CLASS_9", "CLASS_10"],
    section: "বিজ্ঞান",
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
  const validSubjectPayload2 = {
    teacherId: "TCH-001",
    teacherName: "মোঃ কামরুল ইসলাম",
    subjectId: "SUB_HMT",
    subjectName: "উচ্চতর গণিত",
    classIds: ["CLASS_9", "CLASS_10"],
    section: "",
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(
    adminDb.collection("subject_teacher_assignments").doc("st_01").set(validSubjectPayload1)
  );
  await assertSucceeds(
    adminDb.collection("subject_teacher_assignments").doc("st_02").set(validSubjectPayload2)
  );

  // 2. Reject invalid schemas (ghost field, future timestamp, empty classIds, bad status)
  await assertFails(
    adminDb.collection("class_teacher_assignments").doc("ct_bad_ghost").set({
      ...validClassPayload,
      extraTamper: true,
    })
  );
  await assertFails(
    adminDb.collection("class_teacher_assignments").doc("ct_bad_status").set({
      ...validClassPayload,
      status: "DELETED",
    })
  );
  await assertFails(
    adminDb.collection("class_teacher_assignments").doc("ct_bad_future").set({
      ...validClassPayload,
      createdAt: new Date(Date.now() + 600000),
    })
  );
  await assertFails(
    adminDb.collection("subject_teacher_assignments").doc("st_bad_empty_classes").set({
      ...validSubjectPayload1,
      classIds: [],
    })
  );

  // 3. Admin updates Class Teacher assignment cleanly, while createdAt mutation fails
  await assertFails(
    adminDb.collection("class_teacher_assignments").doc("ct_01").update({
      status: "INACTIVE",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("class_teacher_assignments").doc("ct_01").update({
      status: "INACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 4. All 7 other approved roles have read-only access (get & list succeed; create/update/delete fail)
  for (const db of nonAdminApprovedDbs) {
    await assertSucceeds(db.collection("class_teacher_assignments").doc("ct_01").get());
    await assertSucceeds(db.collection("class_teacher_assignments").get());
    await assertSucceeds(db.collection("subject_teacher_assignments").doc("st_01").get());
    await assertSucceeds(db.collection("subject_teacher_assignments").get());

    await assertFails(
      db.collection("class_teacher_assignments").doc("ct_forged").set(validClassPayload)
    );
    await assertFails(
      db.collection("class_teacher_assignments").doc("ct_01").update({
        status: "ACTIVE",
        updatedAt: new Date(Date.now() - 400),
      })
    );
    await assertFails(
      db.collection("class_teacher_assignments").doc("ct_01").delete()
    );
    await assertFails(
      db.collection("subject_teacher_assignments").doc("st_forged").set(validSubjectPayload1)
    );
    await assertFails(
      db.collection("subject_teacher_assignments").doc("st_01").delete()
    );
  }

  // 5. Pending and Unauthenticated users cannot read or write assignment panels
  for (const blockedDb of [pendingDb, unauthDb]) {
    await assertFails(blockedDb.collection("class_teacher_assignments").get());
    await assertFails(blockedDb.collection("subject_teacher_assignments").get());
    await assertFails(
      blockedDb.collection("class_teacher_assignments").doc("ct_unauth").set(validClassPayload)
    );
  }

  // 6. Admin deletes assignment -> assignment gone, underlying teachers/TCH-001 profile preserved
  await assertSucceeds(adminDb.collection("class_teacher_assignments").doc("ct_01").delete());
  await assertSucceeds(adminDb.collection("subject_teacher_assignments").doc("st_01").delete());
  const teacherSnapshot = await adminDb.collection("teachers").doc("TCH-001").get();
  if (!teacherSnapshot.exists) {
    throw new Error("Deleting an assignment must never delete the teacher profile");
  }
});

test("Direct APK app_releases: Platform Admin CRUD, signed-in read, unauth denied, and URL/SHA-256/version validation", async () => {
  const adminUid = "release_admin_1";
  const teacherUid = "release_teacher_1";
  const guardianUid = "release_guardian_1";
  const studentUid = "release_student_1";
  const headTeacherUid = "release_head_1";
  const now = new Date(Date.now() - 3000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    for (const [uid, role] of [
      [adminUid, "SUPER_ADMIN"],
      [headTeacherUid, "HEAD_TEACHER"],
      [teacherUid, "TEACHER"],
      [guardianUid, "GUARDIAN"],
      [studentUid, "STUDENT"],
    ]) {
      await db.collection("users").doc(uid).set({
        userId: uid,
        fullName: `Release User ${uid}`,
        schoolCode: "UD-101",
        mobileNumber: "01710000200",
        role,
        accountStatus: "APPROVED",
        createdAt: now,
        updatedAt: now,
      });
    }
  });

  const adminDb = testEnv.authenticatedContext(adminUid).firestore();
  const headTeacherDb = testEnv.authenticatedContext(headTeacherUid).firestore();
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const guardianDb = testEnv.authenticatedContext(guardianUid).firestore();
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const validRelease = {
    latestVersionCode: 2,
    latestVersionName: "1.1",
    minSupportedVersionCode: 1,
    apkDownloadUrl: "https://github.com/buddhirbari7-ship-it/UDBHASH/releases/download/v1.1/app-debug.apk",
    sha256Checksum: "fd8a9b56edc61f7a208c012c4c9ed5168ec66ebb7114ef22939096c319066c15",
    releaseNotesBn: "নতুন ডিরেক্ট APK আপডেট ও বাগ ফিক্স",
    releaseNotesEn: "Direct APK update & bug fixes",
    mandatoryUpdate: false,
    fileSizeBytes: 38200182,
    publishedByUid: adminUid,
    publishedByName: "Super Admin",
    createdAt: now,
    updatedAt: now,
  };

  // 1. Platform Admin can create valid release manifest
  await assertSucceeds(
    adminDb.collection("app_releases").doc("android_latest").set(validRelease)
  );

  // 2. Reject invalid schemas: HTTP URL, bad SHA-256, minSupported > latest, forged publishedByUid
  await assertFails(
    adminDb.collection("app_releases").doc("bad_http").set({
      ...validRelease,
      apkDownloadUrl: "http://example.com/app.apk",
    })
  );
  await assertFails(
    adminDb.collection("app_releases").doc("bad_sha").set({
      ...validRelease,
      sha256Checksum: "not-a-valid-sha256",
    })
  );
  await assertFails(
    adminDb.collection("app_releases").doc("bad_min_ver").set({
      ...validRelease,
      minSupportedVersionCode: 99,
    })
  );
  await assertFails(
    adminDb.collection("app_releases").doc("forged_uid").set({
      ...validRelease,
      publishedByUid: teacherUid,
    })
  );

  // 3. Platform Admin can update release while preserving createdAt; mutating createdAt fails
  await assertFails(
    adminDb.collection("app_releases").doc("android_latest").update({
      latestVersionCode: 3,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("app_releases").doc("android_latest").update({
      latestVersionCode: 3,
      latestVersionName: "1.2",
      mandatoryUpdate: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 4. Signed-in users can read & list; none of them (including HEAD_TEACHER) can write/delete
  for (const db of [headTeacherDb, teacherDb, guardianDb, studentDb]) {
    await assertSucceeds(db.collection("app_releases").doc("android_latest").get());
    await assertSucceeds(db.collection("app_releases").get());

    await assertFails(
      db.collection("app_releases").doc("hijacked").set(validRelease)
    );
    await assertFails(
      db.collection("app_releases").doc("android_latest").update({
        latestVersionCode: 999,
        updatedAt: new Date(Date.now() - 200),
      })
    );
    await assertFails(
      db.collection("app_releases").doc("android_latest").delete()
    );
  }

  // 5. Unauthenticated reads & writes are denied
  await assertFails(unauthDb.collection("app_releases").doc("android_latest").get());
  await assertFails(unauthDb.collection("app_releases").get());
  await assertFails(unauthDb.collection("app_releases").doc("unauth").set(validRelease));
});

test("App Branding & Hero Media: single-doc public read, no list, strict super-admin write/delete & schema validation", async () => {
  const adminUid = "branding_admin_1";
  const headTeacherUid = "branding_head_1";
  const teacherUid = "branding_teacher_1";
  const studentUid = "branding_student_1";
  const now = new Date(Date.now() - 3000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    for (const [uid, role] of [
      [adminUid, "SUPER_ADMIN"],
      [headTeacherUid, "HEAD_TEACHER"],
      [teacherUid, "TEACHER"],
      [studentUid, "STUDENT"],
    ]) {
      await db.collection("users").doc(uid).set({
        userId: uid,
        fullName: `Branding User ${uid}`,
        schoolCode: "UD-101",
        mobileNumber: "01710000300",
        role,
        accountStatus: "APPROVED",
        createdAt: now,
        updatedAt: now,
      });
    }
  });

  const adminDb = testEnv.authenticatedContext(adminUid).firestore();
  const headTeacherDb = testEnv.authenticatedContext(headTeacherUid).firestore();
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const validBranding = {
    appNameBn: "নতুন উদ্ভাস",
    appNameEn: "UDBHASH Pro",
    schoolNameBn: "উজানগ্রাম আদর্শ উচ্চ বিদ্যালয়",
    schoolNameEn: "Ujangram Ideal High School",
    taglineBn: "ডিজিটাল শিক্ষা ও স্কুল ব্যবস্থাপনা",
    taglineEn: "Digital Education & School Management",
    logoImageSource: "data:image/webp;base64,UklGRh4AAABXRUJQVlA4TBEAAAAvAAAAAAfQ//73v/+BiOh/AAA=",
    heroImages: [
      {
        id: "hero_1",
        titleBn: "বার্ষিক ক্রীড়া প্রতিযোগিতা",
        titleEn: "Annual Sports Day",
        subtitleBn: "২০২৬ মৌসুম",
        subtitleEn: "Season 2026",
        imageSource: "https://example.com/hero1.webp",
      },
      {
        id: "hero_2",
        titleBn: "বিজ্ঞান মেলা",
        titleEn: "Science Fair",
        subtitleBn: "ছাত্র-ছাত্রীদের উদ্ভাবন",
        subtitleEn: "Student Innovation",
        imageSource: "https://example.com/hero2.webp",
      },
    ],
    updatedByUid: adminUid,
    updatedAt: now,
  };

  // 1. Platform Admin (SUPER_ADMIN) can create & update /app_branding/main
  await assertSucceeds(
    adminDb.collection("app_branding").doc("main").set(validBranding)
  );
  await assertSucceeds(
    adminDb.collection("app_branding").doc("main").update({
      appNameEn: "UDBHASH Campus",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 2. Writing to any doc ID other than 'main' fails even for SUPER_ADMIN
  await assertFails(
    adminDb.collection("app_branding").doc("other").set(validBranding)
  );

  // 3. Reject invalid schemas: > 5 hero slides, forged updatedByUid, unexpected keys, oversized logo
  const sixSlides = Array.from({ length: 6 }, (_, idx) => ({
    id: `s_${idx}`,
    titleBn: `স্লাইড ${idx}`,
    titleEn: `Slide ${idx}`,
    subtitleBn: "",
    subtitleEn: "",
    imageSource: "https://example.com/s.webp",
  }));
  await assertFails(
    adminDb.collection("app_branding").doc("main").set({
      ...validBranding,
      heroImages: sixSlides,
    })
  );
  await assertFails(
    adminDb.collection("app_branding").doc("main").set({
      ...validBranding,
      updatedByUid: teacherUid,
    })
  );
  await assertFails(
    adminDb.collection("app_branding").doc("main").set({
      ...validBranding,
      unexpectedField: "hack",
    })
  );

  // 4. Unauthenticated & signed-in users can GET /app_branding/main (needed on Splash/Onboarding/Login),
  //    but LIST on /app_branding is blocked for everyone.
  for (const db of [unauthDb, studentDb, teacherDb, headTeacherDb, adminDb]) {
    await assertSucceeds(db.collection("app_branding").doc("main").get());
    await assertFails(db.collection("app_branding").get());
  }

  // 5. Non-platform-admin roles (HEAD_TEACHER, TEACHER, STUDENT) & unauth cannot write or delete
  for (const db of [unauthDb, studentDb, teacherDb, headTeacherDb]) {
    await assertFails(
      db.collection("app_branding").doc("main").set({
        ...validBranding,
        appNameBn: "হ্যাক",
      })
    );
    await assertFails(
      db.collection("app_branding").doc("main").update({
        appNameEn: "Hacked",
      })
    );
    await assertFails(db.collection("app_branding").doc("main").delete());
  }

  // 6. Platform Admin can delete /app_branding/main (reset to defaults)
  await assertSucceeds(adminDb.collection("app_branding").doc("main").delete());
});

test("Member Gallery Photos & SMC Members Directory: Base64 WebP photoUrl sizing, photo removal, and SMC CRUD/RBAC", async () => {
  const headTeacherUid = "smc_head_1";
  const adminUid = "smc_super_1";
  const smcUid = "smc_member_1";
  const teacherUid = "smc_teacher_1";
  const studentUid = "smc_student_1";
  const now = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    for (const [uid, role] of [
      [adminUid, "SUPER_ADMIN"],
      [headTeacherUid, "HEAD_TEACHER"],
      [smcUid, "SMC_MEMBER"],
      [teacherUid, "TEACHER"],
      [studentUid, "STUDENT"],
    ]) {
      await db.collection("users").doc(uid).set({
        userId: uid,
        fullName: `Member Test ${uid}`,
        schoolCode: "UD-101",
        mobileNumber: "01710000400",
        role,
        accountStatus: "APPROVED",
        createdAt: now,
        updatedAt: now,
      });
    }
  });

  const headDb = testEnv.authenticatedContext(headTeacherUid).firestore();
  const adminDb = testEnv.authenticatedContext(adminUid).firestore();
  const smcDb = testEnv.authenticatedContext(smcUid).firestore();
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const studentDb = testEnv.authenticatedContext(studentUid).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const validWebpDataUrl = "data:image/webp;base64," + "A".repeat(25000);
  const oversizedWebpDataUrl = "data:image/webp;base64," + "A".repeat(150100);

  // 1. Teachers & Staff accept compact WebP Base64 photoUrl (>500, <=150000) and allow clearing to ""
  const baseTeacher = {
    teacherId: "TCH-2026-888",
    fullName: "ড. রফিকুল ইসলাম",
    photoUrl: validWebpDataUrl,
    designation: "সহকারী শিক্ষক",
    qualifications: "M.Sc, B.Ed",
    subjectSpecialization: "পদার্থবিজ্ঞান",
    mobileNumber: "01711223344",
    joiningDate: "01-01-2024",
    employmentStatus: "ACTIVE",
    assignedClasses: "শ্রেণি ৯ ও ১০",
    attendanceRate: "98%",
    salaryAmount: 42000,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(headDb.collection("teachers").doc("tch_photo_1").set(baseTeacher));
  await assertSucceeds(
    headDb.collection("teachers").doc("tch_photo_1").update({
      photoUrl: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    headDb.collection("teachers").doc("tch_photo_2").set({
      ...baseTeacher,
      photoUrl: oversizedWebpDataUrl,
    })
  );

  const baseStaff = {
    staffId: "STF-2026-888",
    fullName: "মোস্তফা জামান",
    photoUrl: validWebpDataUrl,
    staffCategory: "OFFICE_ASSISTANT",
    designation: "অফিস সহকারী",
    department: "প্রশাসন শাখা",
    mobileNumber: "01755667799",
    joiningDate: "01-03-2022",
    employmentStatus: "ACTIVE",
    assignedDuty: "দাপ্তরিক নথি ব্যবস্থাপনা",
    attendanceRate: "97%",
    salaryAmount: 25000,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(headDb.collection("staff_members").doc("stf_photo_1").set(baseStaff));
  await assertSucceeds(
    headDb.collection("staff_members").doc("stf_photo_1").update({
      photoUrl: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    headDb.collection("staff_members").doc("stf_photo_2").set({
      ...baseStaff,
      photoUrl: oversizedWebpDataUrl,
    })
  );

  // 2. SMC Members: HEAD_TEACHER & SUPER_ADMIN can create, read, list, update photoUrl, and delete
  const validSmc = {
    memberCode: "SMC-2026-01",
    fullName: "আলহাজ্ব আবুল কালাম",
    photoUrl: validWebpDataUrl,
    designation: "সভাপতি",
    committeeCategory: "EXECUTIVE",
    mobileNumber: "01711009988",
    termPeriod: "২০২৫ - ২০২৭",
    occupationOrDetails: "শিক্ষানুরাগী ও সমাজসেবক",
    memberStatus: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(headDb.collection("smc_members").doc("smc_01").set(validSmc));
  await assertSucceeds(
    adminDb.collection("smc_members").doc("smc_01").update({
      photoUrl: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    headDb.collection("smc_members").doc("smc_02").set({
      ...validSmc,
      photoUrl: oversizedWebpDataUrl,
    })
  );
  // Reject mutating createdAt on update
  await assertFails(
    headDb.collection("smc_members").doc("smc_01").update({
      fullName: "Changed",
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // 3. SMC_MEMBER role can get & list, but cannot create, update, or delete
  await assertSucceeds(smcDb.collection("smc_members").doc("smc_01").get());
  await assertSucceeds(smcDb.collection("smc_members").get());
  await assertFails(smcDb.collection("smc_members").doc("smc_03").set(validSmc));
  await assertFails(
    smcDb.collection("smc_members").doc("smc_01").update({
      photoUrl: "",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(smcDb.collection("smc_members").doc("smc_01").delete());

  // 4. Non-admin / non-SMC roles and unauthenticated cannot read or write smc_members
  for (const db of [teacherDb, studentDb, unauthDb]) {
    await assertFails(db.collection("smc_members").doc("smc_01").get());
    await assertFails(db.collection("smc_members").get());
    await assertFails(db.collection("smc_members").doc("smc_04").set(validSmc));
    await assertFails(db.collection("smc_members").doc("smc_01").delete());
  }

  // 5. School admin can delete SMC member
  await assertSucceeds(headDb.collection("smc_members").doc("smc_01").delete());
});





