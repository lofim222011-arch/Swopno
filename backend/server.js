import express from "express";
import cors from "cors";
import helmet from "helmet";
import crypto from "node:crypto";
import { initializeApp, applicationDefault } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

const PORT = Number(process.env.PORT || 8080);
const FIRESTORE_DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-swopnoev-cf4621ef-fd79-4137-8c00-4cb1d7966325";
const BOOTSTRAP_ADMIN_EMAIL = "dipdash965@gmail.com";

const SSLCOMMERZ_STORE_ID = process.env.SSLCOMMERZ_STORE_ID || "";
const SSLCOMMERZ_STORE_PASSWD = process.env.SSLCOMMERZ_STORE_PASSWD || "";
const PUBLIC_BASE_URL = (process.env.PUBLIC_BASE_URL || "").replace(/\/+$/, "");

const firebaseApp = initializeApp({
  credential: applicationDefault(),
});

const auth = getAuth(firebaseApp);
const db = getFirestore(firebaseApp, FIRESTORE_DATABASE_ID);

const app = express();
app.use(helmet());
app.use(cors({ origin: true }));
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

function getSslBaseUrl(sandboxMode) {
  return sandboxMode
    ? "https://sandbox.sslcommerz.com"
    : "https://securepay.sslcommerz.com";
}

function getEffectiveBaseUrl(req) {
  if (PUBLIC_BASE_URL.startsWith("https://")) {
    return PUBLIC_BASE_URL;
  }
  const proto = req.headers["x-forwarded-proto"] || "https";
  const host = req.get("host");
  return `${proto}://${host}`;
}

async function authenticateFirebaseUser(req, res, next) {
  try {
    const authHeader = req.headers.authorization || "";
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ status: "ERROR", message: "অননুমোদিত অনুরোধ।" });
    }
    const idToken = authHeader.slice(7).trim();
    const decoded = await auth.verifyIdToken(idToken);
    req.firebaseUser = decoded;
    return next();
  } catch (err) {
    return res.status(401).json({ status: "ERROR", message: "সেশন যাচাই করা যায়নি।" });
  }
}

async function isAuthorizedAdmin(decodedToken) {
  if (
    decodedToken.email_verified === true &&
    decodedToken.email === BOOTSTRAP_ADMIN_EMAIL
  ) {
    return true;
  }
  const adminSnap = await db.collection("admin_users").doc(decodedToken.uid).get();
  return adminSnap.exists && adminSnap.data()?.active === true;
}

async function validateWithSslCommerz({ valId, sandboxMode }) {
  const base = getSslBaseUrl(sandboxMode);
  const url = new URL(`${base}/validator/api/validationserverAPI.php`);
  url.searchParams.set("val_id", valId);
  url.searchParams.set("store_id", SSLCOMMERZ_STORE_ID);
  url.searchParams.set("store_passwd", SSLCOMMERZ_STORE_PASSWD);
  url.searchParams.set("format", "json");

  const response = await fetch(url.toString(), { method: "GET" });
  if (!response.ok) {
    throw new Error(`SSLCOMMERZ validator HTTP ${response.status}`);
  }
  return response.json();
}

async function markBookingAndPaymentPaid({
  bookingId,
  tranId,
  valId,
  channel,
  amount,
  sandboxMode,
  bankTranId,
}) {
  const receiptNumber = `SWP-RCP-${bookingId.slice(-6).toUpperCase()}-${Date.now()
    .toString()
    .slice(-4)}`;
  const bookingRef = db.collection("bookings").doc(bookingId);
  const bookingSnap = await bookingRef.get();
  if (!bookingSnap.exists) {
    throw new Error("Booking not found");
  }
  const bookingData = bookingSnap.data();

  const paymentQuery = await db
    .collection("payments")
    .where("transactionId", "==", tranId)
    .limit(1)
    .get();

  const batch = db.batch();
  batch.update(bookingRef, {
    status: "PAID",
    paymentStatus: "PAID",
    receiptNumber,
    transactionId: tranId,
    paymentMethod: channel || "SSLCOMMERZ",
    updatedAt: FieldValue.serverTimestamp(),
  });

  if (!paymentQuery.empty) {
    batch.update(paymentQuery.docs[0].ref, {
      status: "PAID",
      validationId: valId,
      receiptNumber,
      gatewayMessage: bankTranId
        ? `যাচাইকৃত (Bank TXN: ${bankTranId})`
        : "SSLCOMMERZ সার্ভার ভ্যালিডেশন সম্পন্ন",
      updatedAt: FieldValue.serverTimestamp(),
    });
  } else {
    const payRef = db.collection("payments").doc(`pay_${Date.now()}`);
    batch.set(payRef, {
      bookingId,
      userId: bookingData.userId,
      amount: Number(amount),
      currency: "BDT",
      gateway: "SSLCOMMERZ",
      channel: channel || "SSLCOMMERZ",
      transactionId: tranId,
      status: "PAID",
      sandboxMode: Boolean(sandboxMode),
      validationId: valId,
      receiptNumber,
      gatewayMessage: "SSLCOMMERZ সার্ভার ভ্যালিডেশন সম্পন্ন",
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
  }

  const notifRef = db.collection("notifications").doc();
  batch.set(notifRef, {
    userId: bookingData.userId,
    title: "পেমেন্ট সফলভাবে সম্পন্ন হয়েছে",
    message: `বুকিং #${bookingId} এর ৳${amount} পেমেন্ট যাচাই হয়েছে। রসিদ নম্বর: ${receiptNumber}`,
    type: "PAYMENT",
    read: false,
    bookingId,
    createdAt: FieldValue.serverTimestamp(),
    updatedAt: FieldValue.serverTimestamp(),
  });

  await batch.commit();
  return receiptNumber;
}

app.get("/health", (_req, res) => {
  res.json({
    ok: true,
    configured: Boolean(SSLCOMMERZ_STORE_ID && SSLCOMMERZ_STORE_PASSWD),
    databaseId: FIRESTORE_DATABASE_ID,
  });
});

app.post(
  "/api/payments/sslcommerz/initiate",
  authenticateFirebaseUser,
  async (req, res) => {
    try {
      if (!SSLCOMMERZ_STORE_ID || !SSLCOMMERZ_STORE_PASSWD) {
        return res.status(503).json({
          status: "FAILED",
          message: "সার্ভারে SSLCOMMERZ স্টোর ক্রেডেনশিয়াল কনফিগার করা হয়নি।",
        });
      }

      const {
        bookingId,
        customerName,
        customerEmail,
        customerPhone,
        preferredChannel,
        sandboxMode = true,
      } = req.body || {};

      if (!bookingId || typeof bookingId !== "string") {
        return res
          .status(400)
          .json({ status: "FAILED", message: "বুকিং আইডি আবশ্যক।" });
      }

      const bookingSnap = await db.collection("bookings").doc(bookingId).get();
      if (!bookingSnap.exists) {
        return res
          .status(404)
          .json({ status: "FAILED", message: "বুকিং খুঁজে পাওয়া যায়নি।" });
      }

      const booking = bookingSnap.data();
      const admin = await isAuthorizedAdmin(req.firebaseUser);
      if (booking.userId !== req.firebaseUser.uid && !admin) {
        return res
          .status(403)
          .json({ status: "FAILED", message: "এই বুকিংয়ে আপনার অনুমতি নেই।" });
      }
      if (booking.paymentStatus === "PAID") {
        return res.status(409).json({
          status: "FAILED",
          message: "এই বুকিংয়ের পেমেন্ট ইতোমধ্যে সম্পন্ন হয়েছে।",
        });
      }

      const authoritativeAmount = Number(booking.totalAmount);
      if (!Number.isFinite(authoritativeAmount) || authoritativeAmount < 10) {
        return res
          .status(400)
          .json({ status: "FAILED", message: "অবৈধ পেমেন্ট পরিমাণ।" });
      }

      const tranId = `SWP_${bookingId.slice(-6).toUpperCase()}_${crypto
        .randomBytes(3)
        .toString("hex")
        .toUpperCase()}`;

      const baseUrl = getEffectiveBaseUrl(req);
      const sslBase = getSslBaseUrl(Boolean(sandboxMode));

      const params = new URLSearchParams({
        store_id: SSLCOMMERZ_STORE_ID,
        store_passwd: SSLCOMMERZ_STORE_PASSWD,
        total_amount: String(authoritativeAmount),
        currency: "BDT",
        tran_id: tranId,
        success_url: `${baseUrl}/api/payments/sslcommerz/success`,
        fail_url: `${baseUrl}/api/payments/sslcommerz/fail`,
        cancel_url: `${baseUrl}/api/payments/sslcommerz/cancel`,
        ipn_url: `${baseUrl}/api/payments/sslcommerz/ipn`,
        shipping_method: "NO",
        product_name: `${booking.categoryName || "Event"} - ${booking.packageName || "Package"}`,
        product_category: "Event Management",
        product_profile: "non-physical-goods",
        cus_name: customerName || booking.userName || "Customer",
        cus_email: customerEmail || booking.userEmail || "customer@example.com",
        cus_add1: booking.location || "Dhaka",
        cus_city: "Dhaka",
        cus_country: "Bangladesh",
        cus_phone: customerPhone || booking.userPhone || "01700000000",
        value_a: bookingId,
        value_b: preferredChannel || "BKASH",
        value_c: sandboxMode ? "SANDBOX" : "LIVE",
      });

      const sslResponse = await fetch(`${sslBase}/gwprocess/v4/api.php`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: params.toString(),
      });
      const sslData = await sslResponse.json();

      if (sslData?.status === "SUCCESS" && sslData?.GatewayPageURL) {
        return res.json({
          status: "SUCCESS",
          gatewayPageUrl: sslData.GatewayPageURL,
          sessionKey: sslData.sessionkey || null,
          tranId,
          message: "SSLCOMMERZ গেটওয়ে সেশন প্রস্তুত হয়েছে।",
        });
      }

      return res.status(502).json({
        status: "FAILED",
        message: sslData?.failedreason || "SSLCOMMERZ সেশন তৈরি ব্যর্থ হয়েছে।",
      });
    } catch (err) {
      return res.status(500).json({
        status: "FAILED",
        message: err.message || "অভ্যন্তরীণ সার্ভার ত্রুটি।",
      });
    }
  }
);

app.post(
  "/api/payments/sslcommerz/validate",
  authenticateFirebaseUser,
  async (req, res) => {
    try {
      if (!SSLCOMMERZ_STORE_ID || !SSLCOMMERZ_STORE_PASSWD) {
        return res.status(503).json({
          status: "FAILED",
          validated: false,
          message: "সার্ভারে SSLCOMMERZ ক্রেডেনশিয়াল কনফিগার করা হয়নি।",
        });
      }

      const { bookingId, tranId, valId, sandboxMode = true } = req.body || {};
      if (!bookingId || !tranId || !valId) {
        return res.status(400).json({
          status: "FAILED",
          validated: false,
          message: "bookingId, tranId এবং valId আবশ্যক।",
        });
      }

      const bookingSnap = await db.collection("bookings").doc(bookingId).get();
      if (!bookingSnap.exists) {
        return res.status(404).json({
          status: "FAILED",
          validated: false,
          message: "বুকিং পাওয়া যায়নি।",
        });
      }

      const booking = bookingSnap.data();
      const admin = await isAuthorizedAdmin(req.firebaseUser);
      if (booking.userId !== req.firebaseUser.uid && !admin) {
        return res.status(403).json({
          status: "FAILED",
          validated: false,
          message: "অনুমতি নেই।",
        });
      }

      const validation = await validateWithSslCommerz({
        valId,
        sandboxMode: Boolean(sandboxMode),
      });

      const validStatuses = new Set(["VALID", "VALIDATED"]);
      const paidAmount = Number(validation?.amount || 0);
      const expectedAmount = Number(booking.totalAmount || 0);

      if (
        !validStatuses.has(validation?.status) ||
        validation?.tran_id !== tranId ||
        Math.abs(paidAmount - expectedAmount) > 1
      ) {
        return res.status(400).json({
          status: "FAILED",
          validated: false,
          message: "SSLCOMMERZ লেনদেন ভ্যালিডেশন মেলেনি।",
        });
      }

      const channel = validation?.card_issuer || validation?.card_type || "SSLCOMMERZ";
      const receiptNumber = await markBookingAndPaymentPaid({
        bookingId,
        tranId,
        valId,
        channel,
        amount: expectedAmount,
        sandboxMode: Boolean(sandboxMode),
        bankTranId: validation?.bank_tran_id,
      });

      return res.json({
        status: "VALIDATED",
        validated: true,
        receiptNumber,
        paymentMethod: channel,
        amount: expectedAmount,
        message: "পেমেন্ট সফলভাবে যাচাই ও সম্পন্ন হয়েছে।",
      });
    } catch (err) {
      return res.status(500).json({
        status: "FAILED",
        validated: false,
        message: err.message || "ভ্যালিডেশন ব্যর্থ হয়েছে।",
      });
    }
  }
);

app.post("/api/payments/sslcommerz/ipn", async (req, res) => {
  try {
    const { val_id: valId, tran_id: tranId, value_a: bookingId, value_c: mode } =
      req.body || {};
    if (!valId || !tranId || !bookingId) {
      return res.status(400).send("MISSING_FIELDS");
    }

    const sandboxMode = mode !== "LIVE";
    const validation = await validateWithSslCommerz({ valId, sandboxMode });
    if (validation?.status === "VALID" || validation?.status === "VALIDATED") {
      const bookingSnap = await db.collection("bookings").doc(bookingId).get();
      if (bookingSnap.exists) {
        const expectedAmount = Number(bookingSnap.data().totalAmount || 0);
        if (Math.abs(Number(validation.amount || 0) - expectedAmount) <= 1) {
          await markBookingAndPaymentPaid({
            bookingId,
            tranId,
            valId,
            channel: validation.card_issuer || validation.card_type || "SSLCOMMERZ",
            amount: expectedAmount,
            sandboxMode,
            bankTranId: validation.bank_tran_id,
          });
        }
      }
    }
    return res.status(200).send("IPN_PROCESSED");
  } catch (err) {
    return res.status(500).send("IPN_ERROR");
  }
});

// Redirect SSLCOMMERZ POST callbacks to HTTPS GET URLs so Android WebView intercepts val_id cleanly
app.post("/api/payments/sslcommerz/success", (req, res) => {
  const valId = encodeURIComponent(req.body?.val_id || "");
  const tranId = encodeURIComponent(req.body?.tran_id || "");
  return res.redirect(
    303,
    `/api/payments/sslcommerz/success?val_id=${valId}&tran_id=${tranId}`
  );
});

app.get("/api/payments/sslcommerz/success", (_req, res) => {
  res
    .status(200)
    .type("html")
    .send("<html><body><h3>পেমেন্ট যাচাই হচ্ছে... অনুগ্রহ করে অপেক্ষা করুন।</h3></body></html>");
});

app.post("/api/payments/sslcommerz/fail", (_req, res) => {
  return res.redirect(303, "/api/payments/sslcommerz/fail");
});

app.get("/api/payments/sslcommerz/fail", (_req, res) => {
  res
    .status(200)
    .type("html")
    .send("<html><body><h3>পেমেন্ট ব্যর্থ হয়েছে। অ্যাপে ফিরে যান।</h3></body></html>");
});

app.post("/api/payments/sslcommerz/cancel", (_req, res) => {
  return res.redirect(303, "/api/payments/sslcommerz/cancel");
});

app.get("/api/payments/sslcommerz/cancel", (_req, res) => {
  res
    .status(200)
    .type("html")
    .send("<html><body><h3>পেমেন্ট বাতিল করা হয়েছে।</h3></body></html>");
});

app.post(
  "/api/payments/sslcommerz/refund",
  authenticateFirebaseUser,
  async (req, res) => {
    try {
      const admin = await isAuthorizedAdmin(req.firebaseUser);
      if (!admin) {
        return res
          .status(403)
          .json({ status: "FAILED", message: "শুধুমাত্র অ্যাডমিন রিফান্ড অনুমোদন করতে পারবেন।" });
      }
      const { bookingId, bankTranId, refundAmount, refundRemarks, sandboxMode = true } =
        req.body || {};
      if (!bookingId || !bankTranId || !refundAmount) {
        return res.status(400).json({
          status: "FAILED",
          message: "bookingId, bankTranId এবং refundAmount প্রয়োজন।",
        });
      }

      const base = getSslBaseUrl(Boolean(sandboxMode));
      const url = new URL(`${base}/validator/api/merchantTransIDvalidationAPI.php`);
      url.searchParams.set("bank_tran_id", bankTranId);
      url.searchParams.set("refund_amount", String(refundAmount));
      url.searchParams.set("refund_remarks", refundRemarks || "Customer refund approved");
      url.searchParams.set("store_id", SSLCOMMERZ_STORE_ID);
      url.searchParams.set("store_passwd", SSLCOMMERZ_STORE_PASSWD);
      url.searchParams.set("format", "json");

      const sslRes = await fetch(url.toString());
      const sslJson = await sslRes.json();
      if (sslJson?.status === "success" || sslJson?.APIConnect === "DONE") {
        await db.collection("bookings").doc(bookingId).update({
          paymentStatus: "REFUNDED",
          refundStatus: "REFUNDED",
          status: "CANCELLED",
          updatedAt: FieldValue.serverTimestamp(),
        });
        return res.json({ status: "REFUNDED", gatewayResponse: sslJson });
      }
      return res.status(502).json({ status: "FAILED", gatewayResponse: sslJson });
    } catch (err) {
      return res.status(500).json({ status: "FAILED", message: err.message });
    }
  }
);

app.listen(PORT, () => {
  console.log(`Swopno SSLCOMMERZ backend listening on port ${PORT}`);
});
