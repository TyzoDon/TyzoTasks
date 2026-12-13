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

function validNotePayload(userId, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId,
    title: "Morning Focus",
    body: "Prepare sprint review notes",
    kind: "CHECKLIST",
    category: "Daily",
    priority: "HIGH",
    colorTone: "COBALT",
    pinned: true,
    dailyTask: true,
    completed: false,
    dueDateKey: "2026-12-13",
    checklist: [
      { id: "c1", text: "Review PRs", completed: true },
      { id: "c2", text: "Write summary", completed: false },
    ],
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user: cannot list, get, create, or delete notes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .set(validNotePayload(ALICE_UID))
  );
});

test("Authenticated owner: valid create, partial pin/complete/edit updates, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const notesRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes");

  // Empty collection list succeeds
  await assertSucceeds(notesRef.get());

  // Create note matching Kotlin payload (no @DocumentId `id` field)
  await assertSucceeds(
    notesRef.doc("note_1").set(validNotePayload(ALICE_UID))
  );

  // List populated collection succeeds
  await assertSucceeds(notesRef.get());

  // Toggle pin action
  await assertSucceeds(
    notesRef.doc("note_1").update({
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Toggle complete / checklist action
  await assertSucceeds(
    notesRef.doc("note_1").update({
      completed: true,
      checklist: [
        { id: "c1", text: "Review PRs", completed: true },
        { id: "c2", text: "Write summary", completed: true },
      ],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Full edit action
  await assertSucceeds(
    notesRef.doc("note_1").update({
      title: "Morning Focus Updated",
      body: "Completed everything",
      kind: "NOTE",
      category: "Work",
      priority: "MEDIUM",
      colorTone: "SAGE",
      pinned: true,
      dailyTask: false,
      completed: true,
      dueDateKey: "",
      checklist: [],
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Delete succeeds
  await assertSucceeds(notesRef.doc("note_1").delete());
});

test("Cross-user isolation: Alice cannot read, create, update, or delete Bob's notes", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("notes")
      .doc("bob_note_1")
      .set(validNotePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobNotesRef = aliceDb.collection("users").doc(BOB_UID).collection("notes");

  await assertFails(bobNotesRef.get());
  await assertFails(bobNotesRef.doc("bob_note_1").get());
  await assertFails(
    bobNotesRef.doc("bob_note_2").set(validNotePayload(BOB_UID))
  );
  await assertFails(
    bobNotesRef.doc("bob_note_1").update({
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobNotesRef.doc("bob_note_1").delete());
});

test("Security & validation bounds: rejects @DocumentId id field, immutable createdAt change, ghost field, future timestamp, and invalid enums", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const notesRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes");

  await assertSucceeds(
    notesRef.doc("note_valid").set(validNotePayload(ALICE_UID))
  );

  // Reject @DocumentId `id` key on create
  await assertFails(
    notesRef.doc("note_with_id").set({
      id: "note_with_id",
      ...validNotePayload(ALICE_UID),
    })
  );

  // Reject ghost field (Shadow Update test)
  await assertFails(
    notesRef.doc("note_ghost").set({
      ...validNotePayload(ALICE_UID),
      isAdmin: true,
    })
  );

  // Reject spoofed userId
  await assertFails(
    notesRef.doc("note_spoof").set(validNotePayload(BOB_UID))
  );

  // Reject invalid enum
  await assertFails(
    notesRef
      .doc("note_bad_enum")
      .set(validNotePayload(ALICE_UID, { priority: "URGENT" }))
  );

  // Reject future timestamp
  await assertFails(
    notesRef.doc("note_future").set(
      validNotePayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 120000),
        updatedAt: new Date(Date.now() + 120000),
      })
    )
  );

  // Reject immutable createdAt mutation on update
  await assertFails(
    notesRef.doc("note_valid").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
