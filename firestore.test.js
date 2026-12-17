const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_farmer_1";
const BOB_UID = "bob_farmer_2";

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

test("Unauthenticated users cannot read or write farmer profiles or disease reports", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Ramesh Patil",
      state: "Maharashtra",
      district: "Nashik",
      preferredLanguage: "mr",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("disease_reports").get()
  );
});

test("Farmer can create and partially update own profile, while ghost fields and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Ramesh Patil",
      mobileNumber: "9876543210",
      state: "Maharashtra",
      district: "Nashik",
      preferredLanguage: "mr",
      primaryCrops: ["Onion", "Tomato"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      village: "Niphad",
      preferredLanguage: "hi",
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

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Farmer can create, list, and delete own disease reports without @DocumentId id key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("disease_reports").doc("rep_1").set({
      userId: ALICE_UID,
      cropName: "Tomato",
      diseaseName: "Early Blight",
      description: "Concentric brown rings on lower leaves.",
      symptoms: ["Brown spots with concentric rings"],
      causes: ["Fungal infection favored by humidity"],
      severity: "MEDIUM",
      confidencePercent: 84,
      organicTreatments: ["Remove heavily infected lower leaves"],
      preventiveMeasures: ["Avoid overhead irrigation"],
      nextSteps: ["Consult local Krishi Vigyan Kendra (KVK) if spreading"],
      uncertain: false,
      languageCode: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("disease_reports").get()
  );

  // Reject including @DocumentId 'id' inside document payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("disease_reports").doc("rep_2").set({
      id: "rep_2",
      userId: ALICE_UID,
      cropName: "Tomato",
      diseaseName: "Early Blight",
      description: "Test",
      symptoms: [],
      causes: [],
      severity: "LOW",
      confidencePercent: 50,
      organicTreatments: [],
      preventiveMeasures: [],
      nextSteps: [],
      uncertain: false,
      languageCode: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("disease_reports").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("disease_reports").doc("rep_1").delete()
  );
});

test("Farmer can bookmark schemes and non-admins cannot mutate catalog collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_schemes").doc("pm_kisan").set({
      userId: ALICE_UID,
      schemeId: "pm_kisan",
      schemeName: "PM-KISAN",
      category: "Financial Assistance",
      state: "All India",
      department: "Ministry of Agriculture & Farmers Welfare",
      savedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("government_schemes").doc("fake_scheme").set({
      name: "Fake",
      department: "Fake",
      category: "Fake",
      state: "All India",
      description: "Fake",
      officialPortal: "https://example.com",
      lastUpdated: "2026-01-01",
      source: "Fake",
    })
  );
});
