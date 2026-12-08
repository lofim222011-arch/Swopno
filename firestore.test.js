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
const ADMIN_UID = "admin_789";
const BOOTSTRAP_ADMIN_EMAIL = "dipdash965@gmail.com";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("categories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      email: "alice@example.com",
      role: "customer",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile isolation and privilege escalation guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 2000);

  // Alice cannot self-assign admin role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      email: "alice@example.com",
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid customer profile create succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "আয়েশা রহমান",
      email: "alice@example.com",
      role: "customer",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or list Alice's profile (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Alice cannot escalate her role on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice can update phone and name
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "আয়েশা সিদ্দিকা",
      phone: "01711000000",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const now = new Date(Date.now() - 2000);
  await assertFails(
    spoofDb.collection("categories").doc("cat_wedding").set({
      name: "বিয়ে ও বিবাহ",
      description: "রাজকীয় বিবাহ আয়োজন",
      startingPrice: 120000,
      imageKey: "img_hero_wedding",
      displayOrder: 1,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Bootstrapped verified admin can manage catalog and bookings", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 2000);

  // Admin creates category
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_wedding").set({
      name: "বিয়ে ও বিবাহ",
      description: "রাজকীয় বিবাহ ও রিসেপশন প্যাকেজ",
      startingPrice: 150000,
      imageKey: "img_hero_wedding",
      displayOrder: 1,
      popular: true,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin cannot create category
  await assertFails(
    aliceDb.collection("categories").doc("cat_fake").set({
      name: "ভুয়া",
      description: "অননুমোদিত",
      startingPrice: 1000,
      imageKey: "img_hero_wedding",
      displayOrder: 2,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("categories").where("active", "==", true).get()
  );
  await assertFails(aliceDb.collection("categories").get());
});

test("Booking lifecycle, status locking, and payment security rules", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const created = new Date(Date.now() - 10000);

  // Cannot create booking directly as PAID or APPROVED
  await assertFails(
    aliceDb.collection("bookings").doc("bk_bad").set({
      userId: ALICE_UID,
      userName: "আয়েশা",
      userEmail: "alice@example.com",
      categoryId: "cat_wedding",
      categoryName: "বিয়ে ও বিবাহ",
      packageId: "pkg_royal",
      packageName: "রয়্যাল ওয়েডিং",
      eventDate: "১৫ ডিসেম্বর, ২০২৬",
      eventTime: "সন্ধ্যা ৭:০০",
      location: "ঢাকা সেনাকুঞ্জ",
      guestCount: 400,
      totalAmount: 250000,
      status: "APPROVED",
      paymentStatus: "PAID",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid booking creation succeeds
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_1").set({
      userId: ALICE_UID,
      userName: "আয়েশা",
      userEmail: "alice@example.com",
      categoryId: "cat_wedding",
      categoryName: "বিয়ে ও বিবাহ",
      packageId: "pkg_royal",
      packageName: "রয়্যাল ওয়েডিং",
      eventDate: "১৫ ডিসেম্বর, ২০২৬",
      eventTime: "সন্ধ্যা ৭:০০",
      location: "ঢাকা সেনাকুঞ্জ",
      guestCount: 400,
      totalAmount: 250000,
      status: "PENDING",
      paymentStatus: "UNPAID",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read Alice's booking or list unfiltered bookings
  await assertFails(bobDb.collection("bookings").doc("bk_1").get());
  await assertFails(bobDb.collection("bookings").get());

  // Alice's scoped query succeeds
  await assertSucceeds(
    aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get()
  );

  // Alice cannot self-approve or mark PAID
  await assertFails(
    aliceDb.collection("bookings").doc("bk_1").update({
      status: "PAID",
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can initiate payment immediately on a PENDING booking (moves to PAYMENT_PENDING, never PAID)
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_1").update({
      status: "PAYMENT_PENDING",
      paymentStatus: "PENDING",
      transactionId: "SWP_TXN_001",
      paymentMethod: "বিকাশ",
      updatedAt: new Date(Date.now() - 950),
    })
  );

  // Admin approves booking
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Alice initiates SSLCOMMERZ payment record (only INITIATED allowed from client)
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set({
      bookingId: "bk_1",
      userId: ALICE_UID,
      amount: 250000,
      currency: "BDT",
      gateway: "SSLCOMMERZ",
      channel: "বিকাশ",
      transactionId: "SWP_TXN_001",
      status: "INITIATED",
      sandboxMode: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice CANNOT mark her own payment PAID
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({
      status: "PAID",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin marks payment PAID
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      status: "PAID",
      receiptNumber: "SWP-RCP-2026-001",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Favorites subcollection is isolated per user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("fav_1").set({
      itemId: "cat_wedding",
      itemType: "CATEGORY",
      title: "বিয়ে ও বিবাহ",
      subtitle: "স্বপ্নের বিবাহ আয়োজন",
      price: 150000,
      imageKey: "img_hero_wedding",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );
});

test("Promotional banners access control and booking refund workflow", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Admin creates banner; Alice can read active banners but cannot modify them
  await assertSucceeds(
    adminDb.collection("banners").doc("bnr_1").set({
      title: "রাজকীয় বিবাহ উৎসব",
      subtitle: "১৫% ছাড়",
      badgeText: "বিশেষ অফার",
      imageKey: "img_hero_wedding",
      displayOrder: 1,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("banners").where("active", "==", true).get());
  await assertFails(
    aliceDb.collection("banners").doc("bnr_fake").set({
      title: "ভুয়া ব্যানার",
      subtitle: "অননুমোদিত",
      badgeText: "ব্যানার",
      imageKey: "img_hero_wedding",
      displayOrder: 2,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice creates booking, admin marks it PAID
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_refund").set({
      userId: ALICE_UID,
      userName: "আয়েশা",
      userEmail: "alice@example.com",
      categoryId: "cat_wedding",
      categoryName: "বিয়ে ও বিবাহ",
      packageId: "pkg_royal",
      packageName: "রয়্যাল ওয়েডিং",
      eventDate: "২০ ডিসেম্বর, ২০২৬",
      eventTime: "সন্ধ্যা ৭:০০",
      location: "ঢাকা ক্লাব",
      guestCount: 200,
      totalAmount: 150000,
      status: "PENDING",
      paymentStatus: "UNPAID",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_refund").update({
      status: "PAID",
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Alice can request refund on her PAID booking
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_refund").update({
      paymentStatus: "REFUND_REQUESTED",
      refundStatus: "REFUND_REQUESTED",
      refundReason: "অনুষ্ঠানের তারিখ পরিবর্তন",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Alice CANNOT self-approve REFUNDED
  await assertFails(
    aliceDb.collection("bookings").doc("bk_refund").update({
      paymentStatus: "REFUNDED",
      refundStatus: "REFUNDED",
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Admin approves REFUNDED
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_refund").update({
      paymentStatus: "REFUNDED",
      refundStatus: "REFUNDED",
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
