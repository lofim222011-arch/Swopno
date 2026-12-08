# Swopno SSLCOMMERZ Payment Backend (Cloud Run Deployment)

এই ডিরেক্টরিটি **স্বপ্ন ইভেন্ট ম্যানেজমেন্ট** Android অ্যাপের জন্য সার্ভার-সাইড SSLCOMMERZ পেমেন্ট গেটওয়ে ইন্টিগ্রেশন ব্যাকএন্ড।

## এন্ডপয়েন্টসমূহ
- `POST /api/payments/sslcommerz/initiate` — Firebase ID Token যাচাই করে Firestore থেকে অনুমোদিত `totalAmount` নিয়ে SSLCOMMERZ সেশন তৈরি করে।
- `POST /api/payments/sslcommerz/validate` — SSLCOMMERZ Validation API দিয়ে লেনদেন যাচাই করে Firestore বুকিং, পেমেন্ট ও বিজ্ঞপ্তি আপডেট করে।
- `POST /api/payments/sslcommerz/ipn` — SSLCOMMERZ সার্ভার-টু-সার্ভার IPN কলব্যাক প্রসেস করে।
- `POST /api/payments/sslcommerz/refund` — শুধুমাত্র অ্যাডমিনদের জন্য SSLCOMMERZ রিফান্ড এপিআই কল করে।

## Cloud Run-এ ডিপ্লয় করার ধাপ
1. Google Cloud CLI লগইন ও প্রজেক্ট নির্বাচন করুন:
   ```bash
   gcloud config set project gen-lang-client-0286850551
   ```
2. গোপন SSLCOMMERZ তথ্য Secret Manager বা Cloud Run এনভায়রনমেন্ট ভ্যারিয়েবলে সেট করে ডিপ্লয় করুন:
   ```bash
   cd backend
   gcloud run deploy swopno-sslcommerz-backend \
     --source . \
     --region asia-south1 \
     --allow-unauthenticated \
     --set-env-vars="FIRESTORE_DATABASE_ID=ai-studio-android-swopnoev-cf4621ef-fd79-4137-8c00-4cb1d7966325,SSLCOMMERZ_STORE_ID=YOUR_STORE_ID,SSLCOMMERZ_STORE_PASSWD=YOUR_STORE_PASSWD"
   ```
3. ডিপ্লয় হওয়ার পর প্রাপ্ত HTTPS URL-টি AI Studio-র **Secrets** প্যানেলে `SSLCOMMERZ_BACKEND_URL` হিসেবে যোগ করুন অথবা অ্যাপের **সেটিংস ও থিম → SSLCOMMERZ HTTPS সার্ভার URL** থেকে সরাসরি সংরক্ষণ করুন।
