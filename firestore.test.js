const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("students").doc("st1").set({
      userId: ALICE_UID,
      fullName: "Ahmad",
      className: "7A",
      targetJuz: 5,
      completedJuz: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can CRUD students, records, exams, tuntas_progress, schedules", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const now = new Date(Date.now() - 1000);

  // User profile
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      appName: "LH QURAN AI",
      schoolName: "SMP IT LUKMANUL HAKIM",
      slogan: "Qur'ani, Cerdas, Berakhlak Mulia",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student
  const studentRef = db.collection("users").doc(ALICE_UID).collection("students").doc("stu_1");
  await assertSucceeds(
    studentRef.set({
      userId: ALICE_UID,
      fullName: "Fatimah Az-Zahra",
      className: "8B",
      targetJuz: 5,
      completedJuz: 2.5,
      nis: "2026001",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(studentRef.update({ completedJuz: 3.0, updatedAt: now }));
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("students").get());

  // Recitation record
  const recRef = db.collection("users").doc(ALICE_UID).collection("records").doc("rec_1");
  await assertSucceeds(
    recRef.set({
      userId: ALICE_UID,
      studentName: "Fatimah Az-Zahra",
      className: "8B",
      modeName: "TAHSIN",
      surahNumber: 1,
      surahName: "Al-Faatiha",
      juz: 1,
      startAyah: 1,
      endAyah: 7,
      durationSeconds: 32,
      statusName: "NEEDS_VERIFICATION",
      aiConnected: true,
      aiSummary: "Analisis selesai",
      scoreAccuracy: 90,
      scoreTajwid: 85,
      scoreMakhraj: 88,
      scoreMad: 90,
      scoreFluency: 92,
      totalScore: 88.7,
      categoryLabel: "Jayyid Jiddan",
      teacherVerified: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    recRef.update({
      teacherVerified: true,
      statusName: "CORRECT",
      teacherNotes: "Bacaan baik dan jelas",
      updatedAt: now,
    })
  );

  // Reject ghost field on create
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("records").doc("rec_bad").set({
      id: "rec_bad",
      userId: ALICE_UID,
      studentName: "Fatimah",
      className: "8B",
      modeName: "TAHSIN",
      surahNumber: 1,
      surahName: "Al-Faatiha",
      juz: 1,
      startAyah: 1,
      endAyah: 7,
      durationSeconds: 10,
      statusName: "CORRECT",
      aiConnected: true,
      categoryLabel: "Mumtaz",
      teacherVerified: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject future timestamp
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("students").doc("stu_future").set({
      userId: ALICE_UID,
      fullName: "Test",
      className: "7A",
      targetJuz: 5,
      completedJuz: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid score > 100
  await assertFails(recRef.update({ totalScore: 150, updatedAt: now }));

  // Exam
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("exams").doc("exam_1").set({
      userId: ALICE_UID,
      studentName: "Fatimah Az-Zahra",
      className: "8B",
      juz: 30,
      surahNumber: 112,
      surahName: "Al-Ikhlaas",
      startAyah: 1,
      endAyah: 4,
      examType: "TAHFIZ",
      targetScore: 80,
      status: "Menunggu Verifikasi",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Tuntas 5 Juz
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("tuntas_progress").doc("tp_1").set({
      userId: ALICE_UID,
      studentName: "Fatimah Az-Zahra",
      className: "8B",
      semester: "Semester Ganjil 2026/2027",
      targetJuzSemester: 1.5,
      achievedJuz: 1.0,
      setoranCount: 5,
      murajaahCount: 4,
      graduationStatus: "Dalam Proses",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Schedule
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("schedules").doc("sch_1").set({
      userId: ALICE_UID,
      title: "Munaqasyah Juz 30",
      eventType: "Munaqasyah",
      studentOrClass: "Fatimah (8B)",
      dateLabel: "15 Jan 2027",
      timeLabel: "08:00 WIB",
      status: "Terjadwal",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const past = new Date(Date.now() - 10000);
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("students").doc("alice_s1").set({
      userId: ALICE_UID,
      fullName: "Alice Student",
      className: "7A",
      targetJuz: 5,
      completedJuz: 1,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").doc("alice_s1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("students").doc("alice_s1").update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("students").doc("alice_s1").delete()
  );
});

test("Owner cannot mutate immutable createdAt", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const ref = db.collection("users").doc(ALICE_UID).collection("students").doc("s_imm");
  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      fullName: "Aisyah",
      className: "9A",
      targetJuz: 5,
      completedJuz: 2,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
