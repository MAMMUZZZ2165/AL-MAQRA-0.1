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
      preferredLanguage: "ml",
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
      method: "UPI",
      upiReference: "UTR123456",
      status: "verified",
      receiptNumber: "REC-FORGED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student creates valid pending payment
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set({
      userId: ALICE_UID,
      studentName: "Amina Rahman",
      enrollmentId: "enr_1",
      courseId: "tajweed_basics",
      courseTitle: "Tajweed Basics",
      planLabel: "Group Plan",
      amountInr: 1000,
      method: "UPI",
      upiReference: "UTR987654321",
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
      adminNote: "Verified UPI UTR987654321",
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
