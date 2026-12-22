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

test("Unauthenticated user cannot read or write any SPEED collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .doc("call_1")
      .set({
        userId: ALICE_UID,
        phoneNumber: "+97699112233",
        organizationId: "org_med",
        category: "MEDICAL",
        description: "Test",
        address: "Улаанбаатар",
        latitude: 47.9188,
        longitude: 106.9177,
        locationAccuracy: 12.5,
        locationUpdatedAt: new Date(Date.now() - 1000),
        status: "SENT",
        priority: "HIGH",
        isDemo: true,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Owner can create and update valid UserProfile; cannot escalate role", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Бат-Эрдэнэ",
      phoneNumber: "+97699112233",
      role: "CITIZEN",
      isDemo: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Б. Бат-Эрдэнэ",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject self role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject creating ADMIN role directly
  await assertFails(
    aliceDb.collection("users").doc("evil_user").set({
      userId: "evil_user",
      displayName: "Bad",
      phoneNumber: "+97699000000",
      role: "ADMIN",
      isDemo: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can create, update, and list EmergencyCalls; terminal states are locked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .doc("SOS-2026-001")
      .set({
        userId: ALICE_UID,
        phoneNumber: "+97699112233",
        organizationId: "org_med",
        category: "MEDICAL",
        description: "Зүрх өвдөж байна",
        address: "Улаанбаатар, Сүхбаатар дүүрэг",
        latitude: 47.9188,
        longitude: 106.9177,
        locationAccuracy: 8.5,
        locationUpdatedAt: now,
        status: "SENT",
        priority: "CRITICAL",
        isDemo: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .doc("SOS-2026-001")
      .update({
        status: "RESOLVED",
        assignedTeamId: "team_med_1",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state lock: RESOLVED call cannot be modified again
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .doc("SOS-2026-001")
      .update({
        status: "SENT",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Shadow field injection rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .doc("SOS-2026-002")
      .set({
        id: "SOS-2026-002",
        userId: ALICE_UID,
        phoneNumber: "+97699112233",
        organizationId: "org_med",
        category: "MEDICAL",
        description: "Shadow test",
        address: "УБ",
        latitude: 47.9,
        longitude: 106.9,
        locationAccuracy: 10,
        locationUpdatedAt: now,
        status: "SENT",
        priority: "HIGH",
        isDemo: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("emergencyCalls")
      .doc("SOS-2026-003")
      .set({
        userId: ALICE_UID,
        phoneNumber: "+97699112233",
        organizationId: "org_med",
        category: "MEDICAL",
        description: "Future ts test",
        address: "УБ",
        latitude: 47.9,
        longitude: 106.9,
        locationAccuracy: 10,
        locationUpdatedAt: new Date(Date.now() + 60000),
        status: "SENT",
        priority: "HIGH",
        isDemo: true,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("emergencyCalls")
      .doc("bob_call")
      .set({
        userId: BOB_UID,
        phoneNumber: "+97688112233",
        organizationId: "org_police",
        category: "POLICE",
        description: "Private call",
        address: "Дархан",
        latitude: 49.4867,
        longitude: 105.9228,
        locationAccuracy: 15,
        locationUpdatedAt: new Date(Date.now() - 5000),
        status: "SENT",
        priority: "HIGH",
        isDemo: true,
        createdAt: new Date(Date.now() - 5000),
        updatedAt: new Date(Date.now() - 5000),
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("emergencyCalls")
      .doc("bob_call")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("emergencyCalls")
      .get()
  );
});

test("Audit logs are append-only and immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("auditLogs")
      .doc("log_1")
      .set({
        userId: ALICE_UID,
        callId: "SOS-2026-001",
        action: "CALL_CREATED",
        actorName: "Бат-Эрдэнэ",
        details: "SOS дуудлага үүсгэлээ",
        isDemo: true,
        createdAt: now,
      })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("auditLogs")
      .doc("log_1")
      .update({ action: "TAMPERED" })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("auditLogs")
      .doc("log_1")
      .delete()
  );
});
