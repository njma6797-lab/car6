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

test("Unauthenticated users cannot read or write profiles, chats, or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chats").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chats").doc("chat_1").set({
      userId: ALICE_UID,
      title: "Hijack",
      chatType: "DIRECT",
      lastMessagePreview: "Hi",
      lastMessageTimeLabel: "Now",
      unreadCount: 0,
      pinned: false,
      archived: false,
      muted: false,
      locked: false,
      favorite: false,
      disappearingTimer: "OFF",
      memberCount: 2,
      online: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update UserProfile, ChatThread, and ChatMessage matching Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Create UserProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد السعيد",
      username: "ahmed_callix",
      about: "Call. Video. Protect.",
      phoneNumber: "+20 100 555 0199",
      locale: "ar",
      themeMode: "DARK",
      twoFactorEnabled: true,
      readReceipts: true,
      protectCallIp: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create ChatThread (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chats").doc("chat_1").set({
      userId: ALICE_UID,
      title: "فريق الهندسة - Callix",
      chatType: "GROUP",
      lastMessagePreview: "تم تفعيل التشفير التام",
      lastMessageTimeLabel: "10:30",
      unreadCount: 2,
      pinned: true,
      archived: false,
      muted: false,
      locked: false,
      favorite: true,
      disappearingTimer: "7D",
      memberCount: 18,
      online: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update on ChatThread
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chats").doc("chat_1").update({
      unreadCount: 0,
      lastMessagePreview: "تمت القراءة",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Create ChatMessage
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chats").doc("chat_1").collection("messages").doc("msg_1").set({
      userId: ALICE_UID,
      chatId: "chat_1",
      senderName: "أحمد السعيد",
      fromMe: true,
      msgType: "POLL",
      body: "موعد الاجتماع القادم؟",
      readStatus: "READ",
      starred: false,
      pinned: false,
      forwarded: false,
      viewOnce: false,
      viewOnceOpened: false,
      edited: false,
      deletedForEveryone: false,
      pollQuestion: "موعد الاجتماع القادم؟",
      pollOptions: ["10 صباحاً", "2 ظهراً"],
      pollVotes: [5, 3],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Rejects ghost fields, @DocumentId id injection, future timestamps, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Reject extra ghost field (id)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chats").doc("chat_bad").set({
      id: "chat_bad",
      userId: ALICE_UID,
      title: "Bad Chat",
      chatType: "DIRECT",
      lastMessagePreview: "Test",
      lastMessageTimeLabel: "Now",
      unreadCount: 0,
      pinned: false,
      archived: false,
      muted: false,
      locked: false,
      favorite: false,
      disappearingTimer: "OFF",
      memberCount: 2,
      online: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("calls").doc("call_future").set({
      userId: ALICE_UID,
      peerName: "سارة",
      callKind: "VIDEO",
      direction: "OUTGOING",
      durationSec: 120,
      participantCount: 2,
      ipProtected: true,
      dataSaver: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation: Bob cannot read or write Alice's chats, statuses, calls, or linked devices
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chats").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("statuses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("calls").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("linked_devices").get());
});

test("Owner can list and mutate statuses, calls, and linked devices", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1500);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("statuses").doc("st_1").set({
      userId: ALICE_UID,
      authorName: "أحمد السعيد",
      ownStatus: true,
      mediaType: "TEXT",
      textContent: "تجربة تطبيق Callix الجديد!",
      privacyMode: "CONTACTS",
      viewCount: 12,
      muted: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("statuses").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("linked_devices").doc("dev_web").set({
      userId: ALICE_UID,
      deviceName: "Callix Web (GitHub Pages)",
      platform: "WEB",
      browserOrOs: "Chrome 131 • Windows",
      lastActiveLabel: "نشط الآن",
      active: true,
      pairingCode: "CLX-9482",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("linked_devices").get());
});
