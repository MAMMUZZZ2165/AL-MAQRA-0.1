const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_owner_1";
const ADMIN_EMAIL = "muhammadkerala2165@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("courses").where("active", "==", true).get());
  await assertFails(unauthDb.collection("groups").where("publicGroup", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("payments").where("userId", "==", ALICE_UID).get());
});

test("Student profile create/update succeeds and blocks role escalation or ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      email: "alice@example.com",
      phone: "+919876543210",
      photoUrl: "",
      role: "student",
      preferredLanguage: "en",
      showProgressToGroup: true,
      remindersEnabled: true,
      dailyGoalMinutes: 20,
      todayReadingMinutes: 0,
      totalReadingMinutes: 0,
      streakDays: 1,
      attendedSessionsCount: 0,
      completedTestsCount: 0,
      referralCode: "MAQRA-ALICE",
      referralCreditsInr: 0,
      lastReadSurah: 1,
      lastReadAyah: 1,
      lastReadSurahName: "Al-Fatihah",
      teacherNotesSummary: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Amina K.",
      preferredLanguage: "ar",
      updatedAt: pastDate(1000),
    })
  );

  // Student cannot self-elevate to admin
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(500),
    })
  );

  // Student cannot inject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(500),
    })
  );

  // Cross-user PII read denied
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const ts = pastDate(2000);
  await assertFails(
    spoofDb.collection("courses").doc("tajweed_basics").set({
      title: "Tajweed Basics",
      category: "Tajweed",
      mode: "online",
      level: "Beginner",
      groupFeeInr: 1000,
      individualFeeInr: 1500,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Verified admin creates courses, groups, live classes; students respect visibility bounds", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(5000);

  // Admin creates course
  await assertSucceeds(
    adminDb.collection("courses").doc("tajweed_basics").set({
      title: "Tajweed Basics",
      arabicTitle: "تجويد القرآن",
      category: "Tajweed & Recitation",
      mode: "online",
      level: "Beginner",
      languages: "English, Malayalam, Arabic",
      schedule: "Mon, Wed, Fri • 8:30 PM",
      teacherName: "Al Shaikh Salman",
      overview: "Beginner friendly Tajweed.",
      outcomes: ["Master Makharij", "Apply Nun Sakinah rules"],
      assessmentNote: "Teacher assessment required.",
      groupFeeInr: 1000,
      individualFeeInr: 1500,
      freeTrialAvailable: true,
      active: true,
      sortOrder: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student reads active courses with aligned query; unfiltered fails
  await assertSucceeds(aliceDb.collection("courses").where("active", "==", true).get());
  await assertFails(aliceDb.collection("courses").get());

  // Admin creates a public group and a private group for Alice only
  await assertSucceeds(
    adminDb.collection("groups").doc("public_circle").set({
      name: "Open Tajweed Circle",
      teacherName: "Al Shaikh Salman",
      courseFocus: "Tajweed Basics",
      language: "English",
      level: "Beginner",
      publicGroup: true,
      memberUids: [],
      memberCount: 0,
      maxMembers: 50,
      progressPercent: 10,
      announcements: ["Welcome!"],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("groups").doc("private_hifz").set({
      name: "Private Hifz Intensive",
      teacherName: "Ustadh Kareem",
      courseFocus: "Qur'an Hifz",
      language: "Arabic",
      level: "Advanced",
      publicGroup: false,
      memberUids: [ALICE_UID],
      memberCount: 1,
      maxMembers: 10,
      progressPercent: 45,
      announcements: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice can read private_hifz; Bob CANNOT
  await assertSucceeds(aliceDb.collection("groups").doc("private_hifz").get());
  await assertFails(bobDb.collection("groups").doc("private_hifz").get());

  // Bob can query public groups and join public_circle
  await assertSucceeds(bobDb.collection("groups").where("publicGroup", "==", true).get());
  await assertSucceeds(
    bobDb.collection("groups").doc("public_circle").update({
      memberUids: [BOB_UID],
      memberCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Bob CANNOT join private_hifz
  await assertFails(
    bobDb.collection("groups").doc("private_hifz").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberCount: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Live class Google Meet link restricted to authorizedStudentUids
  await assertSucceeds(
    adminDb.collection("liveClasses").doc("class_1").set({
      title: "Makharij Live Session",
      teacherName: "Al Shaikh Salman",
      courseTitle: "Tajweed Basics",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Today, 8:30 PM",
      durationMinutes: 45,
      status: "ongoing",
      authorizedStudentUids: [ALICE_UID],
      attendeeUids: [],
      meetLink: "https://meet.google.com/abc-defg-hij",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice can read & log attendance; Bob is denied
  await assertSucceeds(aliceDb.collection("liveClasses").where("authorizedStudentUids", "array-contains", ALICE_UID).get());
  await assertFails(bobDb.collection("liveClasses").doc("class_1").get());
  await assertSucceeds(
    aliceDb.collection("liveClasses").doc("class_1").update({
      attendeeUids: [ALICE_UID],
      updatedAt: pastDate(500),
    })
  );
  // Alice cannot alter meetLink
  await assertFails(
    aliceDb.collection("liveClasses").doc("class_1").update({
      meetLink: "https://evil.example.com",
      updatedAt: pastDate(500),
    })
  );
});

test("Enrollment & Payment verification strictly enforced (student cannot self-verify)", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const ts = pastDate(3000);

  // Student creates pending enrollment
  await assertSucceeds(
    aliceDb.collection("enrollments").doc("enr_1").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      studentPhone: "+919876543210",
      courseId: "tajweed_basics",
      courseTitle: "Tajweed Basics",
      feePlan: "group",
      amountInr: 1000,
      status: "pending_verification",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot create already-verified payment
  await assertFails(
    aliceDb.collection("payments").doc("pay_forged").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      enrollmentId: "enr_1",
      courseId: "tajweed_basics",
      courseTitle: "Tajweed Basics",
      planLabel: "Group Plan",
      amountInr: 1000,
      method: "RAZORPAY",
      razorpayPaymentId: "pay_Forged123",
      status: "verified",
      receiptNumber: "REC-FORGED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student creates valid pending Razorpay payment
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      enrollmentId: "enr_1",
      courseId: "tajweed_basics",
      courseTitle: "Tajweed Basics",
      planLabel: "Group Plan",
      amountInr: 1000,
      method: "RAZORPAY",
      razorpayPaymentId: "pay_Rzp987654321",
      status: "pending",
      receiptNumber: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT update payment status to verified
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({
      status: "verified",
      receiptNumber: "MAQ-2026-001",
      updatedAt: pastDate(500),
    })
  );

  // Admin verifies payment and assigns receipt
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      status: "verified",
      receiptNumber: "MAQ-2026-001",
      adminNote: "Verified Razorpay pay_Rzp987654321",
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("juzProgress").doc("1").set({
      juzNumber: 1,
      status: "in_progress",
      completionPercent: 50,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid Juz progress & bookmark subcollections
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("juzProgress").doc("1").set({
      juzNumber: 1,
      status: "in_progress",
      completionPercent: 50,
      memorizedSurahsCount: 1,
      teacherNotes: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("juzProgress").get());
});

test("Staff Roles hierarchy: Primary Admin -> Co-Admin/HOD/Teacher ON/OFF toggles & HOD CRUD", async () => {
  const primaryAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const coAdminEmail = "coadmin@almaqra.org";
  const hodEmail = "hod@almaqra.org";
  const teacherEmail = "teacher@almaqra.org";
  const coAdminDb = testEnv.authenticatedContext("coadmin_uid", { email: coAdminEmail, email_verified: true }).firestore();
  const hodDb = testEnv.authenticatedContext("hod_uid", { email: hodEmail, email_verified: true }).firestore();
  const ts = pastDate(3000);

  // Primary Admin assigns Co-Admin & HOD with active = true
  await assertSucceeds(
    primaryAdminDb.collection("staffRoles").doc(coAdminEmail).set({
      email: coAdminEmail,
      name: "Co Admin",
      role: "co_admin",
      specialization: "Administration",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    primaryAdminDb.collection("staffRoles").doc(hodEmail).set({
      email: hodEmail,
      name: "Head of Tajweed",
      role: "hod",
      specialization: "Tajweed Department",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Active Co-Admin can add a Teacher but CANNOT create another Co-Admin
  await assertSucceeds(
    coAdminDb.collection("staffRoles").doc(teacherEmail).set({
      email: teacherEmail,
      name: "Ustadh Bilal",
      role: "teacher",
      specialization: "Hifz",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    coAdminDb.collection("staffRoles").doc("other_coadmin@almaqra.org").set({
      email: "other_coadmin@almaqra.org",
      name: "Unauthorized CoAdmin",
      role: "co_admin",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // HOD CANNOT create Courses, Groups, or Teachers (strictly Admin-only)
  await assertFails(
    hodDb.collection("courses").doc("taj_hod_denied").set({
      courseCode: "TAJ-202",
      title: "Advanced Tajweed",
      category: "Qur'an Program",
      mode: "online",
      level: "Intermediate",
      teacherName: "Ustadh Bilal",
      teacherEmail: teacherEmail,
      groupFeeInr: 1200,
      individualFeeInr: 1800,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    hodDb.collection("groups").doc("grp_hod_denied").set({
      groupCode: "GRP-202",
      name: "Evening Tajweed Halaqah",
      teacherName: "Ustadh Bilal",
      teacherEmail: teacherEmail,
      courseFocus: "Advanced Tajweed",
      language: "English & Arabic",
      level: "Intermediate",
      publicGroup: true,
      memberUids: [],
      memberEmails: ["alice@example.com"],
      memberCount: 1,
      maxMembers: 30,
      progressPercent: 0,
      announcements: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    hodDb.collection("staffRoles").doc("new_teacher@almaqra.org").set({
      email: "new_teacher@almaqra.org",
      name: "Ustadhah Maryam",
      role: "teacher",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Active Co-Admin (Admin-level) CAN create/delete Courses, Groups, and Teachers
  await assertSucceeds(
    coAdminDb.collection("courses").doc("taj_202").set({
      courseCode: "TAJ-202",
      title: "Advanced Tajweed",
      category: "Qur'an Program",
      mode: "online",
      level: "Intermediate",
      teacherName: "Ustadh Bilal",
      teacherEmail: teacherEmail,
      groupFeeInr: 1200,
      individualFeeInr: 1800,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    coAdminDb.collection("groups").doc("grp_202").set({
      groupCode: "GRP-202",
      name: "Evening Tajweed Halaqah",
      teacherName: "Ustadh Bilal",
      teacherEmail: teacherEmail,
      courseFocus: "Advanced Tajweed",
      language: "English & Arabic",
      level: "Intermediate",
      publicGroup: true,
      memberUids: [],
      memberEmails: ["alice@example.com"],
      memberCount: 1,
      maxMembers: 30,
      progressPercent: 0,
      announcements: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Active HOD CAN schedule Live Classes; toggling HOD OFF revokes Live Class access
  await assertSucceeds(
    hodDb.collection("liveClasses").doc("hod_live_1").set({
      title: "HOD Tajweed Supervision",
      teacherName: "Head of Tajweed",
      courseTitle: "Advanced Tajweed",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Today • 9:00 PM",
      durationMinutes: 45,
      status: "upcoming",
      isPublic: false,
      authorizedStudentUids: [],
      attendeeUids: [],
      meetLink: "https://meet.google.com/abc-defg-hij",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Primary Admin toggles HOD OFF -> HOD immediately loses Live Class delete access
  await assertSucceeds(
    primaryAdminDb.collection("staffRoles").doc(hodEmail).update({
      active: false,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    hodDb.collection("liveClasses").doc("hod_live_1").delete()
  );

  // Toggle HOD back ON -> HOD can delete Live Class again; Co-Admin deletes course & group
  await assertSucceeds(
    primaryAdminDb.collection("staffRoles").doc(hodEmail).update({
      active: true,
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(hodDb.collection("liveClasses").doc("hod_live_1").delete());
  await assertSucceeds(coAdminDb.collection("courses").doc("taj_202").delete());
  await assertSucceeds(coAdminDb.collection("groups").doc("grp_202").delete());
});

test("WhatsApp-like group text/voice messages, private group self-exit, and Teacher permissions", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const teacherEmail = "ustadh@almaqra.org";
  const teacherDb = testEnv.authenticatedContext("teacher_uid", { email: teacherEmail, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(4000);

  // Admin registers an active Teacher and seeds Alice's profile + a private group containing Alice
  await assertSucceeds(
    adminDb.collection("staffRoles").doc(teacherEmail).set({
      email: teacherEmail,
      name: "Ustadh Kareem",
      role: "teacher",
      specialization: "Tajweed",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      email: "alice@example.com",
      role: "student",
      preferredLanguage: "en",
      country: "India",
      gender: "Female",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("groups").doc("tajweed_halaqah").set({
      name: "Tajweed Circle",
      teacherName: "Ustadh Kareem",
      teacherEmail: teacherEmail,
      courseFocus: "Tajweed Basic",
      language: "English & Arabic",
      level: "Beginner",
      publicGroup: false,
      memberUids: [ALICE_UID],
      memberEmails: ["alice@example.com"],
      memberCount: 1,
      maxMembers: 20,
      progressPercent: 30,
      announcements: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice (member) sends a text message and a voice note
  await assertSucceeds(
    aliceDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_text_1").set({
      groupId: "tajweed_halaqah",
      senderUid: ALICE_UID,
      senderName: "Amina Rahman",
      senderRole: "student",
      type: "text",
      text: "Assalamu Alaikum! Ready for today's Surah Al-Mulk recitation.",
      createdAt: pastDate(1500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_voice_1").set({
      groupId: "tajweed_halaqah",
      senderUid: ALICE_UID,
      senderName: "Amina Rahman",
      senderRole: "student",
      type: "voice",
      text: "",
      audioBase64: "AAAAIGZ0eXBNNEFB",
      durationSeconds: 7,
      createdAt: pastDate(1200),
    })
  );

  // Alice cannot spoof another senderUid
  await assertFails(
    aliceDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_spoof").set({
      groupId: "tajweed_halaqah",
      senderUid: BOB_UID,
      senderName: "Bob",
      senderRole: "student",
      type: "text",
      text: "Spoofed message",
      createdAt: pastDate(1000),
    })
  );

  // Non-member Bob cannot read or post messages in private group
  await assertFails(
    bobDb.collection("groups").doc("tajweed_halaqah").collection("messages").get()
  );
  await assertFails(
    bobDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_bob").set({
      groupId: "tajweed_halaqah",
      senderUid: BOB_UID,
      senderName: "Bob",
      senderRole: "student",
      type: "text",
      text: "Unauthorized",
      createdAt: pastDate(900),
    })
  );

  // Active Teacher can read messages, post voice feedback, update student teacherNotesSummary, and schedule a Live Class
  await assertSucceeds(
    teacherDb.collection("groups").doc("tajweed_halaqah").collection("messages").get()
  );
  await assertSucceeds(
    teacherDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_teacher").set({
      groupId: "tajweed_halaqah",
      senderUid: "teacher_uid",
      senderName: "Ustadh Kareem",
      senderRole: "teacher",
      type: "text",
      text: "MashaAllah, excellent Madd elongation!",
      createdAt: pastDate(800),
    })
  );
  await assertSucceeds(
    teacherDb.collection("users").doc(ALICE_UID).update({
      teacherNotesSummary: "Strong Makharij; review Ikhfa rules.",
      completedTestsCount: 1,
      updatedAt: pastDate(700),
    })
  );
  await assertSucceeds(
    teacherDb.collection("liveClasses").doc("teacher_live_1").set({
      title: "Evening Tajweed Live",
      teacherName: "Ustadh Kareem",
      courseTitle: "Tajweed Basic",
      scheduledAtMillis: Date.now() + 7200000,
      scheduledLabel: "Today, 9:00 PM",
      durationMinutes: 45,
      status: "upcoming",
      authorizedStudentUids: [ALICE_UID],
      attendeeUids: [],
      meetLink: "https://meet.jit.si/AlMaqra-Tajweed-1234",
      createdAt: pastDate(600),
      updatedAt: pastDate(600),
    })
  );

  // Teacher can add Bob to the group (Add / Add All workflow)
  await assertSucceeds(
    teacherDb.collection("groups").doc("tajweed_halaqah").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberEmails: ["alice@example.com", "bob@example.com"],
      memberCount: 2,
      updatedAt: pastDate(500),
    })
  );

  // Alice can self-exit even from a private group; Bob cannot remove Alice
  await assertFails(
    bobDb.collection("groups").doc("tajweed_halaqah").update({
      memberUids: [BOB_UID],
      memberCount: 1,
      updatedAt: pastDate(400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("groups").doc("tajweed_halaqah").update({
      memberUids: [BOB_UID],
      memberCount: 1,
      updatedAt: pastDate(300),
    })
  );

  // Alice can delete her own message, but cannot delete the Teacher's message
  await assertSucceeds(
    aliceDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_text_1").delete()
  );
  await assertFails(
    aliceDb.collection("groups").doc("tajweed_halaqah").collection("messages").doc("msg_teacher").delete()
  );
});

test("Dual-role staff management (2 roles at once), Qur'an ON/OFF config, and Live Class Auto-Attendance Logs", async () => {
  const primaryAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const dualEmail = "hod_teacher@almaqra.org";
  const dualDb = testEnv.authenticatedContext("dual_uid", { email: dualEmail, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(3000);

  // 1. Primary Admin assigns 2 roles simultaneously (HOD + Teacher) to one email
  await assertSucceeds(
    primaryAdminDb.collection("staffRoles").doc(dualEmail).set({
      email: dualEmail,
      name: "Ustadh Tariq",
      role: "hod",
      secondaryRole: "teacher",
      specialization: "Hifz & Tajweed",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Dual-role (HOD + Teacher) CANNOT create courses (Admin-only), CAN schedule Live Classes
  await assertFails(
    dualDb.collection("courses").doc("hifz_course").set({
      title: "Qur'an Hifz",
      category: "Qur'an Program",
      mode: "online",
      level: "Intermediate",
      groupFeeInr: 1000,
      individualFeeInr: 1500,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    dualDb.collection("liveClasses").doc("dual_live_1").set({
      title: "Hifz Review Session",
      teacherName: "Ustadh Tariq",
      courseTitle: "Qur'an Hifz",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Today • 8:00 PM",
      durationMinutes: 45,
      status: "upcoming",
      isPublic: false,
      authorizedStudentUids: [],
      attendeeUids: [],
      meetLink: "https://meet.google.com/abc-defg-hij",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Turning dual-role active = false immediately revokes both roles
  await assertSucceeds(
    primaryAdminDb.collection("staffRoles").doc(dualEmail).update({
      active: false,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(dualDb.collection("liveClasses").doc("dual_live_1").delete());

  // 2. Admin configures Razorpay, Special Day Note & toggles Holy Qur'an ON/OFF in academyConfig; student cannot modify
  await assertSucceeds(
    primaryAdminDb.collection("academyConfig").doc("general").set({
      academyName: "AL MAQRA",
      whatsappNumber: "9497577616",
      razorpayMerchantName: "AL MAQRA Qur'an Academy",
      razorpayPaymentLink: "https://rzp.io/l/almaqra-fees",
      specialDayNote: "Jumu'ah Mubarak! Recite Surah Al-Kahf today.",
      assessmentNotice: "Every student will attend a teacher assessment/interview before course allocation.",
      publicConfig: true,
      quranEnabled: false,
      updatedAt: pastDate(800),
    })
  );
  await assertSucceeds(aliceDb.collection("academyConfig").doc("general").get());
  await assertFails(
    aliceDb.collection("academyConfig").doc("general").update({
      quranEnabled: true,
      updatedAt: pastDate(400),
    })
  );

  // 3. Live Class Auto-Attendance (Join Time, Left Time, Duration) & Live Class Messages
  await assertSucceeds(
    primaryAdminDb.collection("liveClasses").doc("meet_1").set({
      title: "Tajweed Basics Live",
      teacherName: "Al Shaikh Salman",
      courseTitle: "Tajweed Basics",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Today • 8:00 PM",
      durationMinutes: 45,
      status: "ongoing",
      authorizedStudentUids: [ALICE_UID],
      attendeeUids: [],
      meetLink: "https://meet.google.com/lookup/almaqra-tajweed?authuser=maqra.official26@gmail.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const joinTime = Date.now() - 120000;
  // Authorized student Alice logs Join Time & updates Left Time + Duration
  await assertSucceeds(
    aliceDb.collection("liveClasses").doc("meet_1").collection("attendanceLogs").doc("log_alice").set({
      liveClassId: "meet_1",
      userId: ALICE_UID,
      userName: "Amina Rahman",
      userEmail: "alice@example.com",
      role: "student",
      joinedAtMillis: joinTime,
      joinedAtLabel: "08:00 PM",
      leftAtMillis: 0,
      leftAtLabel: "",
      durationMinutes: 0,
      status: "in_room",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("liveClasses").doc("meet_1").collection("attendanceLogs").doc("log_alice").update({
      leftAtMillis: Date.now(),
      leftAtLabel: "08:02 PM",
      durationMinutes: 2,
      status: "completed",
      updatedAt: pastDate(200),
    })
  );

  // Unauthorized student Bob cannot read or forge Alice's attendance log
  await assertFails(
    bobDb.collection("liveClasses").doc("meet_1").collection("attendanceLogs").get()
  );
  await assertFails(
    aliceDb.collection("liveClasses").doc("meet_1").collection("attendanceLogs").doc("log_forged").set({
      liveClassId: "meet_1",
      userId: BOB_UID,
      userName: "Bob",
      joinedAtMillis: joinTime,
      status: "in_room",
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Authorized student Alice can post live class text & mic audio message; Bob denied
  await assertSucceeds(
    aliceDb.collection("liveClasses").doc("meet_1").collection("messages").doc("cmsg_1").set({
      liveClassId: "meet_1",
      senderUid: ALICE_UID,
      senderName: "Amina Rahman",
      senderRole: "student",
      type: "text",
      text: "Assalamu Alaikum Ustadh!",
      createdAt: pastDate(400),
    })
  );
  await assertFails(
    bobDb.collection("liveClasses").doc("meet_1").collection("messages").doc("cmsg_bob").set({
      liveClassId: "meet_1",
      senderUid: BOB_UID,
      senderName: "Bob",
      senderRole: "student",
      type: "text",
      text: "Uninvited",
      createdAt: pastDate(300),
    })
  );
});

test("Login logs, Public vs Private Meetings, Group Profile, Enrollment Edit/Delete, Notification Clear, and Razorpay Key ID", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const teacherEmail = "teacher_prof@almaqra.org";
  const teacherDb = testEnv.authenticatedContext("teacher_prof_uid", { email: teacherEmail, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(4000);

  // Register active Teacher
  await assertSucceeds(
    adminDb.collection("staffRoles").doc(teacherEmail).set({
      email: teacherEmail,
      name: "Ustadh Zaid",
      role: "teacher",
      specialization: "Tajweed",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 1. Login Info for Admin: Alice can create her own loginLog, cannot read logs or forge Bob's userId; Admin reads & deletes
  await assertSucceeds(
    aliceDb.collection("loginLogs").doc("login_alice_1").set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      email: "alice@example.com",
      role: "student",
      deviceModel: "Samsung Galaxy S24",
      androidVersion: "14",
      loggedInAtMillis: Date.now() - 1000,
      createdAt: pastDate(1000),
    })
  );
  await assertFails(aliceDb.collection("loginLogs").get());
  await assertFails(
    aliceDb.collection("loginLogs").doc("login_forged").set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      role: "student",
      loggedInAtMillis: Date.now() - 1000,
      createdAt: pastDate(900),
    })
  );
  await assertSucceeds(adminDb.collection("loginLogs").get());
  await assertSucceeds(adminDb.collection("loginLogs").doc("login_alice_1").delete());

  // 2. Public vs Private Meetings: Bob can read/join/chat in Public Meeting, denied on Private Meeting
  await assertSucceeds(
    adminDb.collection("liveClasses").doc("public_class_1").set({
      title: "Open Friday Tafsir",
      teacherName: "Ustadh Zaid",
      courseTitle: "Open Lecture",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Friday • 7:00 PM",
      durationMinutes: 60,
      status: "ongoing",
      isPublic: true,
      authorizedStudentUids: [],
      attendeeUids: [],
      meetLink: "https://meet.google.com/new?authuser=maqra.official26@gmail.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("liveClasses").doc("private_class_1").set({
      title: "Private Hifz Review",
      teacherName: "Ustadh Zaid",
      courseTitle: "Qur'an Hifz",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Sat • 8:00 PM",
      durationMinutes: 45,
      status: "ongoing",
      isPublic: false,
      authorizedStudentUids: [ALICE_UID],
      attendeeUids: [],
      meetLink: "https://meet.google.com/new?authuser=maqra.official26@gmail.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob can query & read public_class_1, join attendance, write attendance log, and post message
  await assertSucceeds(bobDb.collection("liveClasses").where("isPublic", "==", true).get());
  await assertSucceeds(bobDb.collection("liveClasses").doc("public_class_1").get());
  await assertSucceeds(
    bobDb.collection("liveClasses").doc("public_class_1").update({
      attendeeUids: [BOB_UID],
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    bobDb.collection("liveClasses").doc("public_class_1").collection("attendanceLogs").doc("log_bob").set({
      liveClassId: "public_class_1",
      userId: BOB_UID,
      userName: "Bob",
      role: "student",
      joinedAtMillis: Date.now() - 5000,
      joinedAtLabel: "07:00 PM",
      status: "in_room",
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    bobDb.collection("liveClasses").doc("public_class_1").collection("messages").doc("pub_msg_1").set({
      liveClassId: "public_class_1",
      senderUid: BOB_UID,
      senderName: "Bob",
      senderRole: "student",
      type: "text",
      text: "JazakAllah Khair!",
      createdAt: pastDate(400),
    })
  );
  // Bob is strictly blocked from private_class_1
  await assertFails(bobDb.collection("liveClasses").doc("private_class_1").get());
  await assertFails(bobDb.collection("liveClasses").doc("private_class_1").collection("messages").get());

  // 3. Group Profile edit (description & avatarBase64): Teacher allowed, student denied
  await assertSucceeds(
    adminDb.collection("groups").doc("grp_profile_1").set({
      name: "Tajweed Circle",
      description: "Initial description",
      avatarBase64: "",
      teacherName: "Ustadh Zaid",
      teacherEmail: teacherEmail,
      courseFocus: "Tajweed Basics",
      language: "English & Arabic",
      level: "Beginner",
      publicGroup: true,
      memberUids: [ALICE_UID],
      memberCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    teacherDb.collection("groups").doc("grp_profile_1").update({
      description: "Weekly Tajweed & Makharij correction group",
      avatarBase64: "iVBORw0KGgoAAAANSUhEUg==",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("groups").doc("grp_profile_1").update({
      description: "Hacked description",
      updatedAt: pastDate(400),
    })
  );

  // 4. Enrollment owner Edit & Delete: Alice can edit details & delete her own enrollment, cannot self-allocate; Bob cannot
  await assertSucceeds(
    aliceDb.collection("enrollments").doc("enr_edit_1").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      studentPhone: "+919876543210",
      courseId: "tajweed_basics",
      courseTitle: "Tajweed Basics",
      feePlan: "group",
      amountInr: 1000,
      preferredTiming: "Evening",
      currentLevel: "Beginner",
      notes: "Initial",
      status: "pending_verification",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("enrollments").doc("enr_edit_1").update({
      studentPhone: "+919999888877",
      feePlan: "individual",
      amountInr: 1500,
      preferredTiming: "Morning 7 AM",
      currentLevel: "Intermediate",
      notes: "Updated timing",
      updatedAt: pastDate(500),
    })
  );
  // Alice cannot self-approve to allocated
  await assertFails(
    aliceDb.collection("enrollments").doc("enr_edit_1").update({
      status: "allocated",
      updatedAt: pastDate(400),
    })
  );
  // Bob cannot edit or delete Alice's enrollment
  await assertFails(
    bobDb.collection("enrollments").doc("enr_edit_1").update({
      notes: "Bob tamper",
      updatedAt: pastDate(400),
    })
  );
  await assertFails(bobDb.collection("enrollments").doc("enr_edit_1").delete());
  // Alice CAN delete her own enrollment
  await assertSucceeds(aliceDb.collection("enrollments").doc("enr_edit_1").delete());

  // 5. Notification owner Delete (Clear All & 1-min auto-delete): Alice can delete own, Bob cannot
  await assertSucceeds(
    aliceDb.collection("notifications").doc("notif_alice_1").set({
      userId: ALICE_UID,
      title: "Enrollment Submitted",
      body: "Pending verification",
      category: "enrollment",
      read: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("notifications").doc("notif_alice_1").delete());
  await assertSucceeds(aliceDb.collection("notifications").doc("notif_alice_1").delete());

  // 6. Academy Config Razorpay publishable Key ID: Admin allowed, student denied
  await assertSucceeds(
    adminDb.collection("academyConfig").doc("general").set({
      academyName: "AL MAQRA",
      whatsappNumber: "9497577616",
      razorpayMerchantName: "AL MAQRA Academy",
      razorpayKeyId: "rzp_test_1234567890",
      razorpayPaymentLink: "https://rzp.io/l/almaqra-fees",
      publicConfig: true,
      quranEnabled: true,
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    aliceDb.collection("academyConfig").doc("general").update({
      razorpayKeyId: "rzp_live_hacked",
      updatedAt: pastDate(200),
    })
  );
});

test("Mandatory onboarding fields, Group ID/Gender segregation, dynamic course fees, and Self-Learning/Kids' Qaida toggles", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const teacherEmail = "seg_teacher@almaqra.org";
  const teacherDb = testEnv.authenticatedContext("seg_teacher_uid", { email: teacherEmail, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const ts = pastDate(4000);

  await assertSucceeds(
    adminDb.collection("staffRoles").doc(teacherEmail).set({
      email: teacherEmail,
      name: "Ustadhah Fatimah",
      role: "teacher",
      specialization: "Tajweed & Qaida",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 1. Student creates profile and completes mandatory onboarding (Gender + WhatsApp)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      email: "alice@example.com",
      role: "student",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gender: "Female",
      whatsappNumber: "+919876543210",
      phone: "+919876543210",
      onboardingCompleted: true,
      updatedAt: pastDate(2000),
    })
  );
  // Student CANNOT self-assign Group IDs
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      assignedGroupIds: ["GRP-FEM-01"],
      updatedAt: pastDate(1500),
    })
  );
  // Teacher/Admin CAN assign Group IDs to student
  await assertSucceeds(
    teacherDb.collection("users").doc(ALICE_UID).update({
      assignedGroupIds: ["GRP-FEM-01"],
      updatedAt: pastDate(1200),
    })
  );

  // 2. Course with dynamic fee checkboxes (showGroupFee=true, showIndividualFee=false)
  await assertSucceeds(
    adminDb.collection("courses").doc("course_group_only").set({
      courseCode: "GRP-ONLY",
      title: "Group Tajweed Batch",
      category: "Qur'an Program",
      mode: "online",
      level: "Beginner",
      groupFeeInr: 1000,
      individualFeeInr: 1500,
      showGroupFee: true,
      showIndividualFee: false,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 3. Group and Private Live Class with groupCode + gender segregation
  await assertSucceeds(
    adminDb.collection("groups").doc("grp_fem_01").set({
      groupCode: "GRP-FEM-01",
      name: "Sisters Tajweed Circle",
      teacherName: "Ustadhah Fatimah",
      teacherEmail: teacherEmail,
      courseFocus: "Tajweed",
      language: "English",
      level: "Beginner",
      gender: "Female",
      publicGroup: false,
      memberUids: [ALICE_UID],
      memberCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Invalid gender value is rejected
  await assertFails(
    adminDb.collection("groups").doc("grp_bad_gender").set({
      groupCode: "BAD-01",
      name: "Invalid Gender Group",
      teacherName: "Ustadhah Fatimah",
      courseFocus: "Tajweed",
      language: "English",
      level: "Beginner",
      gender: "Unknown",
      publicGroup: false,
      memberUids: [],
      memberCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    teacherDb.collection("liveClasses").doc("live_fem_01").set({
      title: "Sisters Private Tajweed",
      teacherName: "Ustadhah Fatimah",
      courseTitle: "Tajweed",
      groupId: "grp_fem_01",
      groupCode: "GRP-FEM-01",
      gender: "Female",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Tomorrow • 8:00 PM",
      durationMinutes: 45,
      status: "upcoming",
      isPublic: false,
      authorizedStudentUids: [ALICE_UID],
      attendeeUids: [],
      meetLink: "https://meet.google.com/abc-defg-hij",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 4. AcademyConfig Self-Learning, Kids' Qaida & Official WhatsApp Channel URL toggles
  await assertSucceeds(
    adminDb.collection("academyConfig").doc("general").set({
      academyName: "AL MAQRA",
      whatsappNumber: "9497577616",
      whatsappChannelUrl: "https://whatsapp.com/channel/0029VbCfp7UHgZWk09TcOT2l",
      publicConfig: true,
      quranEnabled: true,
      selfLearningEnabled: false,
      kidsQaidaEnabled: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("academyConfig").doc("general").update({
      selfLearningEnabled: true,
      updatedAt: pastDate(200),
    })
  );
});

test("Full 30-field user profile create/update, staff/admins role sync, and expression-limit safety", async () => {
  const uid = "juF0D3NihVR4kUWLOiPiOLg6yy33";
  const email = "ruwadacademiccounciltvm@gmail.com";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const userDb = testEnv.authenticatedContext(uid, { email, email_verified: true }).firestore();
  const mixedCaseUserDb = testEnv.authenticatedContext(uid, { email: "RuwadAcademicCouncilTvm@gmail.com", email_verified: true }).firestore();
  const ts = pastDate(8000);

  // 1. Exact 23-field create payload from AlMaqraRepository.ensureUserProfileExists()
  await assertSucceeds(
    userDb.collection("users").doc(uid).set({
      userId: uid,
      displayName: "Ruwad Academic Council",
      email,
      phone: "",
      photoUrl: "https://lh3.googleusercontent.com/a/example",
      role: "student",
      preferredLanguage: "en",
      showProgressToGroup: true,
      remindersEnabled: true,
      dailyGoalMinutes: 20,
      todayReadingMinutes: 0,
      totalReadingMinutes: 0,
      streakDays: 1,
      attendedSessionsCount: 0,
      completedTestsCount: 0,
      referralCode: "MAQRA-JUF0D3",
      referralCreditsInr: 0,
      lastReadSurah: 1,
      lastReadAyah: 1,
      lastReadSurahName: "Al-Fatihah",
      teacherNotesSummary: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Populate onboarding + login metadata (bringing doc to ~30 fields)
  await assertSucceeds(
    userDb.collection("users").doc(uid).update({
      gender: "Male",
      whatsappNumber: "+919876543210",
      phone: "+919876543210",
      onboardingCompleted: true,
      country: "India",
      dateOfBirth: "1995-05-01",
      lastLoginAtMillis: Date.now(),
      lastLoginDevice: "Google Pixel",
      loginCount: 1,
      updatedAt: pastDate(6000),
    })
  );

  // 3. Unauthorized self-elevation & restricted field writes must fail cleanly (no 1000-expression overflow)
  await assertFails(
    userDb.collection("users").doc(uid).update({
      role: "admin",
      updatedAt: pastDate(5000),
    })
  );
  await assertFails(
    userDb.collection("users").doc(uid).update({
      assignedGroupIds: ["GRP-01"],
      updatedAt: pastDate(4800),
    })
  );
  await assertFails(
    userDb.collection("users").doc(uid).update({
      referralCreditsInr: 5000,
      updatedAt: pastDate(4600),
    })
  );

  // 4. Primary admin assigns active staffRole -> user (even with mixed-case auth email) can sync role on 30-field doc
  await assertSucceeds(
    adminDb.collection("staffRoles").doc(email).set({
      email,
      name: "Ruwad Academic Council",
      role: "hod",
      secondaryRole: "teacher",
      active: true,
      specialization: "Academic Supervision",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    mixedCaseUserDb.collection("users").doc(uid).update({
      role: "hod",
      updatedAt: pastDate(4000),
    })
  );

  // 5. Primary admin grants /admins/{uid} record -> user can sync role to 'admin'
  await assertSucceeds(
    adminDb.collection("admins").doc(uid).set({
      email,
      grantedAt: pastDate(3500),
    })
  );
  await assertSucceeds(
    userDb.collection("users").doc(uid).update({
      role: "admin",
      updatedAt: pastDate(3000),
    })
  );

  // 6. User can always downgrade self back to student
  await assertSucceeds(
    userDb.collection("users").doc(uid).update({
      role: "student",
      updatedAt: pastDate(2000),
    })
  );

  // 7. Primary Admin & Co-Admin can update restricted fields on the full 30-field profile
  const coAdminEmail = "coadmin_test@example.com";
  const coAdminDb = testEnv.authenticatedContext("co_admin_uid_11", { email: coAdminEmail, email_verified: true }).firestore();
  await assertSucceeds(
    adminDb.collection("staffRoles").doc(coAdminEmail).set({
      email: coAdminEmail,
      name: "Co Admin Tester",
      role: "co_admin",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(uid).update({
      referralCreditsInr: 250,
      assignedGroupIds: ["GRP-01"],
      updatedAt: pastDate(1500),
    })
  );
  await assertSucceeds(
    coAdminDb.collection("users").doc(uid).update({
      referralCreditsInr: 500,
      updatedAt: pastDate(1000),
    })
  );
});

test("Group creation null-get fix, Admin-only Teachers/Courses/Groups, and In-App Admin Feedbacks", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const hodEmail = "hod_only@almaqra.org";
  const hodDb = testEnv.authenticatedContext("hod_only_uid", { email: hodEmail, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(4000);

  await assertSucceeds(
    adminDb.collection("staffRoles").doc(hodEmail).set({
      email: hodEmail,
      name: "HOD Supervisor",
      role: "hod",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 1. Admin checking non-existent group doc BEFORE creating must succeed (null-resource get fix)
  await assertSucceeds(adminDb.collection("groups").doc("grp_brand_new_01").get());
  await assertSucceeds(adminDb.collection("courses").doc("crs_brand_new_01").get());
  await assertSucceeds(adminDb.collection("teachers").doc("tch_brand_new_01").get());

  // 2. Admin creates group with minimal valid fields (no permission crash)
  await assertSucceeds(
    adminDb.collection("groups").doc("grp_brand_new_01").set({
      groupCode: "GRP-NEW-01",
      name: "Hifz",
      description: "",
      avatarBase64: "",
      teacherName: "AL MAQRA Faculty",
      teacherEmail: "",
      courseFocus: "General Qur'an Halaqah",
      language: "English & Arabic",
      level: "All Levels",
      gender: "All",
      schedule: "Weekly Sessions",
      publicGroup: true,
      memberUids: [ALICE_UID],
      memberEmails: ["alice@example.com"],
      memberCount: 1,
      maxMembers: 50,
      progressPercent: 0,
      announcements: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 3. Admin-only Teachers creation; HOD is denied
  await assertSucceeds(
    adminDb.collection("teachers").doc("tch_brand_new_01").set({
      name: "Ustadh Salman",
      email: "salman@almaqra.org",
      specialization: "Tajweed",
      languages: "Arabic, English, Malayalam",
      bio: "Certified Ijazah teacher.",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    hodDb.collection("teachers").doc("tch_hod_denied").set({
      name: "HOD Teacher",
      specialization: "Tajweed",
      languages: "English",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 4. In-App Feedbacks: Student creates own feedback (status='new'), cannot spoof status or other userId, cannot read others; Admin reviews & deletes
  await assertSucceeds(
    aliceDb.collection("feedbacks").doc("fb_alice_1").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      studentEmail: "alice@example.com",
      rating: 5,
      category: "Teachers",
      message: "Alhamdulillah, very clear Tajweed guidance and supportive teachers!",
      status: "new",
      adminNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Student cannot submit already-reviewed feedback or spoof Bob's userId
  await assertFails(
    aliceDb.collection("feedbacks").doc("fb_bad_status").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      studentEmail: "alice@example.com",
      rating: 5,
      category: "General",
      message: "Trying to mark reviewed myself",
      status: "reviewed",
      adminNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("feedbacks").doc("fb_spoof").set({
      userId: BOB_UID,
      studentName: "Bob",
      studentEmail: "bob@example.com",
      rating: 1,
      category: "App Experience",
      message: "Spoofed feedback",
      status: "new",
      adminNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Bob cannot read Alice's feedback or list all feedbacks
  await assertFails(bobDb.collection("feedbacks").doc("fb_alice_1").get());
  await assertFails(bobDb.collection("feedbacks").get());
  // Alice can read her own feedback
  await assertSucceeds(aliceDb.collection("feedbacks").doc("fb_alice_1").get());
  // Admin can list all feedbacks, mark reviewed, and delete
  await assertSucceeds(adminDb.collection("feedbacks").get());
  await assertSucceeds(
    adminDb.collection("feedbacks").doc("fb_alice_1").update({
      status: "reviewed",
      adminNote: "JazakAllah Khair for the kind feedback!",
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(adminDb.collection("feedbacks").doc("fb_alice_1").delete());
});

test("Single referral link per email account, Special Day & Daily Quotes toggles, and Public meetings with Male/Female tags", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(3000);

  // 1. Strictly 1 referral link per email account: doc ID must equal request.auth.uid
  await assertSucceeds(
    aliceDb.collection("invitations").doc(ALICE_UID).set({
      referrerUid: ALICE_UID,
      referrerName: "Amina Rahman",
      inviteeLabel: "https://almaqra.academy/invite?ref=MAQRA-ALICE",
      referralCode: "MAQRA-ALICE",
      discountInr: 250,
      status: "shared",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Creating a second referral doc under a different doc ID is rejected
  await assertFails(
    aliceDb.collection("invitations").doc("second_referral_link").set({
      referrerUid: ALICE_UID,
      referrerName: "Amina Rahman",
      inviteeLabel: "https://almaqra.academy/invite?ref=MAQRA-ALICE-2",
      referralCode: "MAQRA-ALICE",
      discountInr: 250,
      status: "shared",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Bob cannot create under Alice's UID
  await assertFails(
    bobDb.collection("invitations").doc(ALICE_UID).set({
      referrerUid: BOB_UID,
      referrerName: "Bob",
      inviteeLabel: "https://almaqra.academy/invite?ref=MAQRA-BOB",
      referralCode: "MAQRA-BOB",
      discountInr: 250,
      status: "shared",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Admin can toggle specialDayEnabled & dailyQuotesEnabled; student cannot
  await assertSucceeds(
    adminDb.collection("academyConfig").doc("general").set({
      academyName: "AL MAQRA",
      whatsappNumber: "9497577616",
      publicConfig: true,
      quranEnabled: true,
      specialDayEnabled: false,
      dailyQuotesEnabled: false,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("academyConfig").doc("general").update({
      specialDayEnabled: true,
      dailyQuotesEnabled: true,
      updatedAt: pastDate(500),
    })
  );

  // 3. Public meeting with Female gender tag succeeds and is visible to authenticated users
  await assertSucceeds(
    adminDb.collection("liveClasses").doc("pub_sisters_1").set({
      title: "Public Sisters Tajweed Open Class",
      teacherName: "Ustadhah Fatimah",
      courseTitle: "Tajweed Basics",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "Friday • 5:00 PM",
      durationMinutes: 45,
      status: "upcoming",
      isPublic: true,
      gender: "Female",
      authorizedStudentUids: [],
      attendeeUids: [],
      meetLink: "https://meet.google.com/abc-defg-hij",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("liveClasses").doc("pub_sisters_1").get());

  // 4. Regular student can list ALL public meetings via where("isPublic", "==", true)
  await assertSucceeds(
    aliceDb.collection("liveClasses").where("isPublic", "==", true).get()
  );

  // 5. Admin can update Special Day Banner & Custom Daily Quotes; student cannot
  await assertSucceeds(
    adminDb.collection("academyConfig").doc("general").set({
      academyName: "AL MAQRA",
      whatsappNumber: "9497577616",
      publicConfig: true,
      quranEnabled: true,
      specialDayEnabled: true,
      dailyQuotesEnabled: true,
      specialDayBadge: "RAMADAN SPECIAL",
      specialDayTitle: "Blessed Night of Qur'an",
      specialDayArabic: "رَمَضَانُ مُبَارَك",
      specialDayNote: "Join tonight's public Tajweed reflection session.",
      customDailyQuotes: [
        "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا||And recite the Qur'an with measured recitation.||Surah Al-Muzzammil 73:4"
      ],
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("academyConfig").doc("general").update({
      specialDayTitle: "Hacked Banner",
      customDailyQuotes: ["a||b||c"],
      updatedAt: pastDate(100),
    })
  );
});

test("Daily Progress (verses/pages) & Full Qur'an Khatm target fields validation and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      email: "alice@example.com",
      role: "student",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid Daily Goal (pages) + Khatm target (30 days) + recitation progress update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalUnit: "pages",
      dailyGoalTarget: 20,
      todayRecitedVerses: 40,
      todayRecitedPages: 4,
      dailyProgressDateKey: "2026-12-06",
      khatmTargetDays: 30,
      khatmStartDateMillis: Date.now() - 86400000,
      khatmRecitedVerses: 250,
      khatmRecitedPages: 24,
      khatmCompletedCount: 1,
      streakDays: 5,
      updatedAt: pastDate(1000),
    })
  );

  // Invalid dailyGoalUnit rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalUnit: "hours",
      updatedAt: pastDate(800),
    })
  );

  // Out-of-bounds khatmTargetDays (<7) and todayRecitedPages (>604) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      khatmTargetDays: 2,
      updatedAt: pastDate(700),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      todayRecitedPages: 999,
      updatedAt: pastDate(600),
    })
  );

  // Cross-user write rejected
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      todayRecitedVerses: 500,
      updatedAt: pastDate(500),
    })
  );
});

