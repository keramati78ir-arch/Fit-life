const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_789";
const ADMIN_EMAIL = "keramati78.ir@gmail.com";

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

test("Unauthenticated user: denied across all user and catalog collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("workout_logs").get());
  await assertFails(unauthDb.collection("catalog_exercises").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      fullName: "Alice",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: owner create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      fullName: "Alice Fit",
      age: 28,
      gender: "female",
      heightCm: 168.0,
      currentWeightKg: 65.0,
      targetWeightKg: 60.0,
      goals: ["weight_loss", "toning"],
      preferredLanguage: "en",
      themeMode: "dark",
      onboardingCompleted: true,
      xpPoints: 100,
      currentStreak: 3,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentWeightKg: 64.2,
      xpPoints: 150,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Non-admin cannot list /users
  await assertFails(bobDb.collection("users").get());
});

test("Subcollections: measurement_logs, workout_logs, nutrition_logs, weekly_plans, meal_plans, reminders, coach_messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Measurement log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("measurement_logs").doc("m_1").set({
      userId: ALICE_UID,
      recordedAtMs: Date.now() - 5000,
      weightKg: 65.0,
      waistCm: 72.0,
      notes: "Morning check-in",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("measurement_logs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("measurement_logs").get()
  );

  // Workout log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workout_logs").doc("w_1").set({
      userId: ALICE_UID,
      title: "Chest & Triceps",
      category: "bodybuilding",
      durationMinutes: 45,
      caloriesBurned: 340,
      completionPercent: 100,
      completedSets: 16,
      totalSets: 16,
      totalVolumeKg: 4200.5,
      completedAtMs: Date.now() - 5000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Nutrition log (uses `favorite`, not `isFavorite`)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("nutrition_logs").doc("n_1").set({
      userId: ALICE_UID,
      dateKey: "2026-11-26",
      mealType: "breakfast",
      mealName: "Oats & Whey",
      calories: 420,
      proteinG: 34,
      carbsG: 48,
      fatG: 10,
      waterMl: 500,
      favorite: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Weekly plan
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weekly_plans").doc("wp_1").set({
      userId: ALICE_UID,
      title: "Hypertrophy Split",
      goalSummary: "Build lean muscle 4 days/week",
      days: [{ dayIndex: 0, dayNameEn: "Saturday", focusEn: "Chest & Triceps", restDay: false }],
      generatedByAi: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Meal plan
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("meal_plans").doc("mp_1").set({
      userId: ALICE_UID,
      dietCategory: "high_protein",
      dailyCalories: 2100,
      proteinG: 160,
      carbsG: 210,
      fatG: 65,
      meals: [{ mealType: "breakfast", nameEn: "Protein Oats", calories: 420 }],
      groceryList: ["Rolled oats", "Whey protein"],
      generatedByAi: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reminders
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("r_1").set({
      userId: ALICE_UID,
      reminderType: "water",
      title: "Hydration Check",
      hour: 10,
      minute: 30,
      enabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Coach message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("coach_messages").doc("c_1").set({
      userId: ALICE_UID,
      role: "user",
      text: "What workout should I do today?",
      createdAt: now,
      updatedAt: now,
    })
  );
  // Coach messages are append-only (no update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("coach_messages").doc("c_1").update({
      text: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin CMS & Email Spoofing Protection", async () => {
  const now = new Date(Date.now() - 5000);
  // Verified bootstrapped admin email succeeds
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Unverified spoofed email MUST fail
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const regularUserDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const exercisePayload = {
    nameEn: "Incline Dumbbell Press",
    nameFa: "پرس بالا سینه دمبل",
    muscleGroup: "Chest",
    difficulty: "Intermediate",
    instructionsEn: "Set bench to 30 degrees and press dumbbells smoothly.",
    instructionsFa: "میز را ۳۰ درجه تنظیم کرده و دمبل‌ها را به آرامی بالا ببرید.",
    sets: 4,
    reps: "10-12",
    restSeconds: 90,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(spoofedAdminDb.collection("catalog_exercises").doc("ex_1").set(exercisePayload));
  await assertFails(regularUserDb.collection("catalog_exercises").doc("ex_1").set(exercisePayload));
  await assertSucceeds(verifiedAdminDb.collection("catalog_exercises").doc("ex_1").set(exercisePayload));

  // Signed-in regular user CAN read catalog exercises
  await assertSucceeds(regularUserDb.collection("catalog_exercises").get());
  // Admin CAN list users
  await assertSucceeds(verifiedAdminDb.collection("users").get());
});
