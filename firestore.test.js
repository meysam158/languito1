const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, now) {
  return {
    userId: uid,
    displayName: "سارا محمدی",
    interfaceLang: "fa",
    targetTrack: "en_us",
    xp: 120,
    diamonds: 60,
    streakDays: 3,
    dailyGoalXp: 50,
    vipMember: false,
    onboardingDone: false,
    darkThemeMode: "system",
    persianNumerals: true,
    notificationsEnabled: true,
    completedLessons: [],
    masteredCardIds: [],
    createdAt: now,
    updatedAt: now,
  };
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

test("Unauthenticated user: cannot read or write profiles, posts, or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, past)));
  await assertFails(unauthDb.collection("communityPosts").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("leaderboardEntries").where("visibility", "==", "public").get());
});

test("User profile: owner create, partial update, immutable guards, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, created))
  );

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 160,
      diamonds: 70,
      onboardingDone: true,
      completedLessons: ["u1_greetings"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({
    xp: 999,
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("User subcollections: lessonResults and notifications enforce ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonResults").doc("res_1").set({
      userId: ALICE_UID,
      lessonId: "u1_greetings",
      lessonTitle: "احوالپرسی و معرفی حرفه‌ای",
      scorePercent: 100,
      xpEarned: 40,
      diamondsEarned: 10,
      completedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonResults").get()
  );

  // Immutable result cannot be modified
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonResults").doc("res_1").update({
      scorePercent: 50,
    })
  );

  // Bob cannot list Alice's lessonResults
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lessonResults").get()
  );

  // Notifications create & mark read
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").set({
      userId: ALICE_UID,
      titleFa: "خوش آمدید",
      titleEn: "Welcome",
      bodyFa: "اولین درس را شروع کنید",
      bodyEn: "Start your first lesson",
      category: "streak",
      unread: true,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").update({
      unread: false,
    })
  );
});

test("Community posts & leaderboard: filtered queries succeed, unfiltered fail, like increments safely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "سارا",
      authorBadge: "Scholar",
      title: "سوال درباره گرامر",
      body: "تفاوت حال ساده و استمراری چیست؟",
      languageTag: "Persian",
      likesCount: 0,
      visibility: "public",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("communityPosts").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("communityPosts").get());

  // Bob can increment likesCount by 1
  await assertSucceeds(
    bobDb.collection("communityPosts").doc("post_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot jump likesCount by 10 or edit title or delete Alice's post
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      likesCount: 11,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(bobDb.collection("communityPosts").doc("post_1").delete());

  // Leaderboard entry
  await assertSucceeds(
    aliceDb.collection("leaderboardEntries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "سارا",
      xp: 120,
      streakDays: 3,
      league: "Bronze",
      vipMember: false,
      visibility: "public",
      updatedAt: past,
    })
  );
  await assertSucceeds(bobDb.collection("leaderboardEntries").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("leaderboardEntries").get());
  await assertFails(
    bobDb.collection("leaderboardEntries").doc(ALICE_UID).update({
      xp: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
