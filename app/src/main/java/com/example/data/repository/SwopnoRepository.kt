package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AdminUser
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EventCategory
import com.example.data.model.EventItem
import com.example.data.model.EventPackage
import com.example.data.model.FavoriteItem
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.PromoBanner
import com.example.data.model.SpecialOffer
import com.example.data.model.SwopnoCatalogDefaults
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SwopnoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(configurePersistentFirestore(context))

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "dipdash965@gmail.com"
        private const val FIRESTORE_CACHE_BYTES = 100L * 1024L * 1024L

        fun configurePersistentFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
            val firestore = FirebaseFirestore.getInstance(databaseId)
            runCatching {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(FIRESTORE_CACHE_BYTES)
                            .build()
                    )
                    .build()
                firestore.firestoreSettings = settings
            }
            return firestore
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("ব্যবহারকারী সাইন-ইন করা নেই।")

    private fun isBootstrappedAdminUser(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.isEmailVerified && user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = false)
    }

    private fun <T> Flow<T>.logFirestoreErrors(operation: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- USER PROFILE & ADMIN RBAC ---

    suspend fun syncSignedInUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val role = if (isBootstrappedAdminUser(user)) "admin" else "customer"
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to (user.displayName?.take(120)?.ifBlank { "অতিথি ব্যবহারকারী" } ?: "অতিথি ব্যবহারকারী"),
                    "email" to (user.email?.take(200) ?: "user@example.com"),
                    "role" to role,
                    "photoUrl" to user.photoUrl?.toString()?.take(600),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to (user.displayName?.take(120)?.ifBlank { existing.getString("name") ?: "ব্যবহারকারী" } ?: "ব্যবহারকারী"),
                    "email" to (user.email?.take(200) ?: existing.getString("email") ?: "user@example.com"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                user.photoUrl?.toString()?.take(600)?.let { updates["photoUrl"] = it }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    suspend fun updateUserProfile(name: String, phone: String, address: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("লগইন প্রয়োজন।"))
        val path = "users/$uid"
        return try {
            val cleanName = name.trim().take(120)
            require(cleanName.isNotEmpty()) { "নাম খালি রাখা যাবে না।" }
            val payload = mutableMapOf<String, Any>(
                "name" to cleanName,
                "phone" to phone.trim().take(30),
                "address" to address.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeIsAdmin(userId: String): Flow<Boolean> = flow {
        val currentUser = auth.currentUser
        if (isBootstrappedAdminUser(currentUser)) {
            emit(true)
            return@flow
        }
        val path = "admin_users/$userId"
        emitAll(
            db.collection("admin_users").document(userId)
                .snapshots()
                .map { snap ->
                    val adminDoc = snap.toObject(AdminUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    snap.exists() && (adminDoc?.active == true)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(false)
                }
        )
    }

    // --- CATALOG STREAMS ---

    fun observeCategories(includeInactiveForAdmin: Boolean = false): Flow<List<EventCategory>> {
        val query = if (includeInactiveForAdmin) {
            db.collection("categories")
        } else {
            db.collection("categories").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                val list = snap.toObjects(EventCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
                if (list.isEmpty()) SwopnoCatalogDefaults.categories else list
            }
            .logFirestoreErrors(OperationType.LIST, "categories")
    }

    fun observePackages(includeInactiveForAdmin: Boolean = false): Flow<List<EventPackage>> {
        val query = if (includeInactiveForAdmin) {
            db.collection("packages")
        } else {
            db.collection("packages").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                val list = snap.toObjects(EventPackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.price }
                if (list.isEmpty()) SwopnoCatalogDefaults.packages else list
            }
            .logFirestoreErrors(OperationType.LIST, "packages")
    }

    fun observeEvents(includeInactiveForAdmin: Boolean = false, limit: Long = 20L): Flow<List<EventItem>> {
        val base = if (includeInactiveForAdmin) {
            db.collection("events")
        } else {
            db.collection("events").whereEqualTo("active", true)
        }
        return base.limit(limit).snapshots()
            .map { snap ->
                val list = snap.toObjects(EventItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) SwopnoCatalogDefaults.events else list
            }
            .logFirestoreErrors(OperationType.LIST, "events")
    }

    fun observeOffers(includeInactiveForAdmin: Boolean = false): Flow<List<SpecialOffer>> {
        val query = if (includeInactiveForAdmin) {
            db.collection("offers")
        } else {
            db.collection("offers").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                val list = snap.toObjects(SpecialOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) SwopnoCatalogDefaults.offers else list
            }
            .logFirestoreErrors(OperationType.LIST, "offers")
    }

    fun observePromoBanners(includeInactiveForAdmin: Boolean = false): Flow<List<PromoBanner>> {
        val query = if (includeInactiveForAdmin) {
            db.collection("banners")
        } else {
            db.collection("banners").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                val list = snap.toObjects(PromoBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
                if (list.isEmpty()) SwopnoCatalogDefaults.banners else list
            }
            .logFirestoreErrors(OperationType.LIST, "banners")
    }

    // --- FAVORITES ---

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun toggleFavorite(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        price: Long,
        imageKey: String,
        currentlyFavorite: Boolean
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("লগইন প্রয়োজন।"))
        val docId = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val path = "users/$uid/favorites/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("favorites").document(docId)
            if (currentlyFavorite) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "itemId" to docId,
                    "itemType" to itemType,
                    "title" to title.trim().take(200).ifBlank { "অনুষ্ঠান" },
                    "subtitle" to subtitle.trim().take(300),
                    "price" to price.coerceAtLeast(0L),
                    "imageKey" to imageKey.take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- BOOKINGS ---

    fun observeUserBookings(userId: String, limit: Long = 30L): Flow<List<Booking>> = flow {
        val path = "bookings"
        emitAll(
            db.collection("bookings")
                .whereEqualTo("userId", userId)
                .limit(limit)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeAllBookingsForAdmin(): Flow<List<Booking>> = flow {
        val path = "bookings"
        emitAll(
            db.collection("bookings")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path)
        )
    }

    suspend fun createBooking(
        userName: String,
        userEmail: String,
        userPhone: String?,
        category: EventCategory,
        pkg: EventPackage,
        eventDate: String,
        eventTime: String,
        location: String,
        guestCount: Int,
        totalAmount: Long,
        decorationPreference: String?,
        cateringPreference: String?,
        photographyOption: String?,
        lightingSoundOption: String?,
        notes: String?,
        promoCode: String?,
        discountAmount: Long
    ): Result<String> {
        val bookingId = "SWP_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4).uppercase()}"
        val path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(location.trim().length >= 2) { "অনুষ্ঠানের স্থান সঠিকভাবে লিখুন।" }
            require(guestCount in 1..50000) { "অতিথি সংখ্যা ১ থেকে ৫০,০০০ এর মধ্যে হতে হবে।" }

            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().take(120).ifBlank { "সম্মানিত গ্রাহক" },
                "userEmail" to userEmail.trim().take(200).ifBlank { "user@example.com" },
                "userPhone" to userPhone?.trim()?.take(30)?.ifBlank { null },
                "categoryId" to category.id.take(128),
                "categoryName" to category.name.take(120),
                "packageId" to pkg.id.take(128),
                "packageName" to pkg.name.take(160),
                "eventDate" to eventDate.trim().take(60),
                "eventTime" to eventTime.trim().take(60),
                "location" to location.trim().take(300),
                "guestCount" to guestCount,
                "totalAmount" to totalAmount.coerceAtLeast(0L),
                "decorationPreference" to decorationPreference?.trim()?.take(200)?.ifBlank { null },
                "cateringPreference" to cateringPreference?.trim()?.take(200)?.ifBlank { null },
                "photographyOption" to photographyOption?.trim()?.take(200)?.ifBlank { null },
                "lightingSoundOption" to lightingSoundOption?.trim()?.take(200)?.ifBlank { null },
                "notes" to notes?.trim()?.take(1000)?.ifBlank { null },
                "promoCode" to promoCode?.trim()?.take(40)?.ifBlank { null },
                "discountAmount" to discountAmount.coerceAtLeast(0L),
                "status" to BookingStatus.PENDING.name,
                "paymentStatus" to PaymentStatus.UNPAID.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.collection("bookings").document(bookingId).set(payload).await()

            // Create booking confirmation notification for the user
            createSelfNotification(
                uid = uid,
                title = "নতুন বুকিং গৃহীত হয়েছে",
                message = "${category.name} (${pkg.name}) এর জন্য আপনার বুকিং #$bookingId জমা হয়েছে।",
                type = "BOOKING",
                bookingId = bookingId
            )
            Result.success(bookingId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(bookingId: String, reason: String): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim().take(500).ifBlank { "গ্রাহকের অনুরোধে বাতিল" }
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.name,
                    "cancelReason" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createSelfNotification(
                uid = uid,
                title = "বুকিং বাতিল করা হয়েছে",
                message = "বুকিং #$bookingId নীতিমালা অনুযায়ী বাতিল করা হয়েছে।",
                type = "BOOKING",
                bookingId = bookingId
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun requestBookingRefund(booking: Booking, reason: String): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            check(booking.userId == uid) { "শুধুমাত্র নিজের বুকিংয়ে রিফান্ড অনুরোধ করা যাবে।" }
            check(booking.paymentStatusEnum == PaymentStatus.PAID) {
                "শুধুমাত্র পেমেন্ট সম্পন্ন বুকিংয়ের জন্য রিফান্ড অনুরোধ করা যায়।"
            }
            val cleanReason = reason.trim().take(500).ifBlank { "গ্রাহকের রিফান্ড অনুরোধ" }
            db.collection("bookings").document(booking.id).update(
                mapOf(
                    "paymentStatus" to PaymentStatus.REFUND_REQUESTED.name,
                    "refundStatus" to "REFUND_REQUESTED",
                    "refundReason" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createSelfNotification(
                uid = uid,
                title = "রিফান্ড অনুরোধ জমা হয়েছে",
                message = "বুকিং #${booking.id} এর রিফান্ড অনুরোধ পর্যালোচনার জন্য অ্যাডমিনের কাছে পাঠানো হয়েছে।",
                type = "PAYMENT",
                bookingId = booking.id
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PAYMENTS (SSLCOMMERZ) ---

    fun observeUserPayments(userId: String): Flow<List<PaymentRecord>> = flow {
        val path = "payments"
        emitAll(
            db.collection("payments")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeAllPaymentsForAdmin(): Flow<List<PaymentRecord>> = flow {
        val path = "payments"
        emitAll(
            db.collection("payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path)
        )
    }

    suspend fun initiateSslCommerzPaymentRecord(
        booking: Booking,
        channelName: String,
        transactionId: String,
        sandboxMode: Boolean = true
    ): Result<String> {
        val paymentId = "PAY_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4).uppercase()}"
        val path = "payments/$paymentId"
        return try {
            val uid = requireUserId()
            check(booking.userId == uid) { "শুধুমাত্র নিজের বুকিংয়ের পেমেন্ট করা যাবে।" }
            val paymentPayload = mapOf(
                "bookingId" to booking.id,
                "userId" to uid,
                "amount" to booking.totalAmount.coerceAtLeast(1L),
                "currency" to "BDT",
                "gateway" to "SSLCOMMERZ",
                "channel" to channelName.take(80),
                "transactionId" to transactionId.take(120),
                "status" to "INITIATED",
                "sandboxMode" to sandboxMode,
                "gatewayMessage" to "SSLCOMMERZ গেটওয়ে প্রক্রিয়া শুরু হয়েছে",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("payments").document(paymentId).set(paymentPayload).await()

            db.collection("bookings").document(booking.id).update(
                mapOf(
                    "status" to BookingStatus.PAYMENT_PENDING.name,
                    "paymentStatus" to PaymentStatus.PENDING.name,
                    "transactionId" to transactionId.take(120),
                    "paymentMethod" to channelName.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(paymentId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordClientPaymentFailureOrCancel(
        paymentId: String,
        newStatus: String,
        message: String
    ): Result<Unit> {
        val path = "payments/$paymentId"
        return try {
            requireUserId()
            require(newStatus == "FAILED" || newStatus == "CANCELLED")
            db.collection("payments").document(paymentId).update(
                mapOf(
                    "status" to newStatus,
                    "gatewayMessage" to message.take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val path = "notifications"
        emitAll(
            db.collection("notifications")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId).update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun createSelfNotification(
        uid: String,
        title: String,
        message: String,
        type: String,
        bookingId: String? = null
    ) {
        val notifId = "NTF_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val payload = mapOf(
            "userId" to uid,
            "title" to title.take(160),
            "message" to message.take(600),
            "type" to type,
            "read" to false,
            "bookingId" to bookingId?.take(128),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        runCatching {
            db.collection("notifications").document(notifId).set(payload).await()
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun adminSeedDefaultCatalog(): Result<Unit> {
        return try {
            requireUserId()
            val existingCats = db.collection("categories").limit(1).get().await()
            if (existingCats.isEmpty) {
                for (cat in SwopnoCatalogDefaults.categories) {
                    val data = mapOf(
                        "name" to cat.name,
                        "description" to cat.description,
                        "startingPrice" to cat.startingPrice,
                        "imageKey" to cat.imageKey,
                        "displayOrder" to cat.displayOrder,
                        "popular" to cat.popular,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("categories").document(cat.id).set(data).await()
                }
            }
            val existingPkgs = db.collection("packages").limit(1).get().await()
            if (existingPkgs.isEmpty) {
                for (pkg in SwopnoCatalogDefaults.packages) {
                    val data = mapOf(
                        "categoryId" to pkg.categoryId,
                        "categoryName" to pkg.categoryName,
                        "name" to pkg.name,
                        "description" to pkg.description,
                        "price" to pkg.price,
                        "guestCapacity" to pkg.guestCapacity,
                        "features" to pkg.features,
                        "imageKey" to pkg.imageKey,
                        "badgeText" to pkg.badgeText,
                        "featured" to pkg.featured,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    db.collection("packages").document(pkg.id).set(data).await()
                }
            }
            val existingEvents = db.collection("events").limit(1).get().await()
            if (existingEvents.isEmpty) {
                for (evt in SwopnoCatalogDefaults.events) {
                    val data = mapOf(
                        "title" to evt.title,
                        "categoryId" to evt.categoryId,
                        "categoryName" to evt.categoryName,
                        "eventDate" to evt.eventDate,
                        "venue" to evt.venue,
                        "description" to evt.description,
                        "imageKey" to evt.imageKey,
                        "startingPrice" to evt.startingPrice,
                        "upcoming" to evt.upcoming,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("events").document(evt.id).set(data).await()
                }
            }
            val existingOffers = db.collection("offers").limit(1).get().await()
            if (existingOffers.isEmpty) {
                for (offer in SwopnoCatalogDefaults.offers) {
                    val data = mapOf(
                        "title" to offer.title,
                        "description" to offer.description,
                        "discountPercent" to offer.discountPercent,
                        "promoCode" to offer.promoCode,
                        "validUntil" to offer.validUntil,
                        "categoryId" to offer.categoryId,
                        "imageKey" to offer.imageKey,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    db.collection("offers").document(offer.id).set(data).await()
                }
            }
            val existingBanners = db.collection("banners").limit(1).get().await()
            if (existingBanners.isEmpty) {
                for (banner in SwopnoCatalogDefaults.banners) {
                    val data = mapOf(
                        "title" to banner.title,
                        "subtitle" to banner.subtitle,
                        "badgeText" to banner.badgeText,
                        "imageKey" to banner.imageKey,
                        "categoryId" to banner.categoryId,
                        "promoCode" to banner.promoCode,
                        "displayOrder" to banner.displayOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    db.collection("banners").document(banner.id).set(data).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog_seed")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateBookingStatus(
        booking: Booking,
        newStatus: BookingStatus,
        newPaymentStatus: PaymentStatus? = null,
        cancelReason: String? = null
    ): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newPaymentStatus != null) {
                updates["paymentStatus"] = newPaymentStatus.name
            }
            if (newPaymentStatus == PaymentStatus.PAID && booking.receiptNumber.isNullOrBlank()) {
                updates["receiptNumber"] = "SWP-RCP-${booking.id.takeLast(8)}"
            }
            if (!cancelReason.isNullOrBlank()) {
                updates["cancelReason"] = cancelReason.take(500)
            }
            db.collection("bookings").document(booking.id).update(updates).await()

            val statusBn = when (newStatus) {
                BookingStatus.APPROVED -> "অনুমোদিত হয়েছে"
                BookingStatus.PAYMENT_PENDING -> "পেমেন্ট অপেক্ষমাণ রয়েছে"
                BookingStatus.PAID -> "পেমেন্ট সম্পন্ন হয়েছে"
                BookingStatus.COMPLETED -> "অনুষ্ঠান সম্পন্ন হয়েছে"
                BookingStatus.CANCELLED -> "বাতিল করা হয়েছে"
                BookingStatus.PENDING -> "অপেক্ষমাণ অবস্থায় রয়েছে"
            }
            adminSendNotification(
                targetUserId = booking.userId,
                title = "বুকিং স্ট্যাটাস আপডেট",
                message = "আপনার ${booking.categoryName} বুকিং (#${booking.id}) এখন $statusBn।",
                type = "BOOKING",
                bookingId = booking.id
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminVerifyPayment(payment: PaymentRecord, approve: Boolean): Result<Unit> {
        val path = "payments/${payment.id}"
        return try {
            requireUserId()
            val receiptNo = "SWP-RCP-${System.currentTimeMillis().toString().takeLast(6)}"
            val newPayStatus = if (approve) "PAID" else "FAILED"
            val payUpdates = mutableMapOf<String, Any>(
                "status" to newPayStatus,
                "gatewayMessage" to if (approve) "অ্যাডমিন কর্তৃক ভেরিফায়েড ও সম্পন্ন" else "পেমেন্ট যাচাইয়ে ব্যর্থ",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (approve) payUpdates["receiptNumber"] = receiptNo
            db.collection("payments").document(payment.id).update(payUpdates).await()

            val bookingUpdates = mutableMapOf<String, Any>(
                "status" to if (approve) BookingStatus.PAID.name else BookingStatus.PAYMENT_PENDING.name,
                "paymentStatus" to if (approve) PaymentStatus.PAID.name else PaymentStatus.FAILED.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (approve) bookingUpdates["receiptNumber"] = receiptNo
            db.collection("bookings").document(payment.bookingId).update(bookingUpdates).await()

            adminSendNotification(
                targetUserId = payment.userId,
                title = if (approve) "পেমেন্ট নিশ্চিত হয়েছে" else "পেমেন্ট যাচাই ব্যর্থ",
                message = if (approve) {
                    "বুকিং #${payment.bookingId} এর পেমেন্ট সম্পন্ন হয়েছে। রসিদ নম্বর: $receiptNo"
                } else {
                    "বুকিং #${payment.bookingId} এর পেমেন্ট যাচাই করা যায়নি। অনুগ্রহ করে পুনরায় চেষ্টা করুন।"
                },
                type = "PAYMENT",
                bookingId = payment.bookingId
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminProcessRefund(
        booking: Booking,
        payment: PaymentRecord?,
        approve: Boolean,
        adminNote: String? = null
    ): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            requireUserId()
            val bookingUpdates = mutableMapOf<String, Any>(
                "paymentStatus" to if (approve) PaymentStatus.REFUNDED.name else PaymentStatus.PAID.name,
                "refundStatus" to if (approve) "REFUNDED" else "REFUND_REJECTED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (approve) {
                bookingUpdates["status"] = BookingStatus.CANCELLED.name
                bookingUpdates["cancelReason"] = (adminNote?.takeIf { it.isNotBlank() } ?: "রিফান্ড অনুমোদিত ও বাতিল")
            }
            db.collection("bookings").document(booking.id).update(bookingUpdates).await()

            if (payment != null) {
                db.collection("payments").document(payment.id).update(
                    mapOf(
                        "status" to if (approve) "REFUNDED" else "PAID",
                        "gatewayMessage" to if (approve) {
                            "অ্যাডমিন কর্তৃক রিফান্ড সম্পন্ন হয়েছে"
                        } else {
                            "রিফান্ড অনুরোধ নীতিমালা অনুযায়ী অনুমোদিত হয়নি"
                        },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            adminSendNotification(
                targetUserId = booking.userId,
                title = if (approve) "রিফান্ড সম্পন্ন হয়েছে" else "রিফান্ড অনুরোধ প্রত্যাখ্যাত",
                message = if (approve) {
                    "বুকিং #${booking.id} এর রিফান্ড অনুমোদন করা হয়েছে। আপনার অ্যাকাউন্টে শীঘ্রই অর্থ ফেরত পাঠানো হবে।"
                } else {
                    "বুকিং #${booking.id} এর রিফান্ড অনুরোধ নীতিমালা অনুযায়ী গ্রহণ করা যায়নি।"
                },
                type = "PAYMENT",
                bookingId = booking.id
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveBanner(banner: PromoBanner): Result<Unit> {
        val id = banner.id.ifBlank { "bnr_${System.currentTimeMillis()}" }
        val path = "banners/$id"
        return try {
            requireUserId()
            val docRef = db.collection("banners").document(id)
            val exists = docRef.get().await().exists()
            if (exists) {
                val updates = mapOf(
                    "title" to banner.title.trim().take(160),
                    "subtitle" to banner.subtitle.trim().take(400),
                    "badgeText" to banner.badgeText.trim().take(60),
                    "imageKey" to banner.imageKey.take(500),
                    "imageUrl" to banner.imageUrl?.take(800)?.ifBlank { null },
                    "categoryId" to banner.categoryId?.take(128)?.ifBlank { null },
                    "promoCode" to banner.promoCode?.trim()?.uppercase()?.take(40)?.ifBlank { null },
                    "displayOrder" to banner.displayOrder,
                    "active" to banner.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "title" to banner.title.trim().take(160),
                    "subtitle" to banner.subtitle.trim().take(400),
                    "badgeText" to banner.badgeText.trim().take(60),
                    "imageKey" to banner.imageKey.take(500),
                    "imageUrl" to banner.imageUrl?.take(800)?.ifBlank { null },
                    "categoryId" to banner.categoryId?.take(128)?.ifBlank { null },
                    "promoCode" to banner.promoCode?.trim()?.uppercase()?.take(40)?.ifBlank { null },
                    "displayOrder" to banner.displayOrder,
                    "active" to banner.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveCategory(category: EventCategory): Result<Unit> {
        val id = category.id.ifBlank { "cat_${System.currentTimeMillis()}" }
        val path = "categories/$id"
        return try {
            requireUserId()
            val docRef = db.collection("categories").document(id)
            val exists = docRef.get().await().exists()
            if (exists) {
                val updates = mapOf(
                    "name" to category.name.trim().take(120),
                    "description" to category.description.trim().take(1000),
                    "startingPrice" to category.startingPrice.coerceAtLeast(0L),
                    "imageKey" to category.imageKey.take(500),
                    "imageUrl" to category.imageUrl?.take(800)?.ifBlank { null },
                    "displayOrder" to category.displayOrder,
                    "popular" to category.popular,
                    "active" to category.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "name" to category.name.trim().take(120),
                    "description" to category.description.trim().take(1000),
                    "startingPrice" to category.startingPrice.coerceAtLeast(0L),
                    "imageKey" to category.imageKey.take(500),
                    "imageUrl" to category.imageUrl?.take(800)?.ifBlank { null },
                    "displayOrder" to category.displayOrder,
                    "popular" to category.popular,
                    "active" to category.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSavePackage(pkg: EventPackage): Result<Unit> {
        val id = pkg.id.ifBlank { "pkg_${System.currentTimeMillis()}" }
        val path = "packages/$id"
        return try {
            requireUserId()
            val docRef = db.collection("packages").document(id)
            val exists = docRef.get().await().exists()
            val cleanFeatures = pkg.features.map { it.trim().take(200) }.filter { it.isNotEmpty() }.take(20)
            if (exists) {
                val updates = mapOf(
                    "categoryId" to pkg.categoryId.take(128),
                    "categoryName" to pkg.categoryName.take(120),
                    "name" to pkg.name.trim().take(160),
                    "description" to pkg.description.trim().take(1200),
                    "price" to pkg.price.coerceAtLeast(0L),
                    "guestCapacity" to pkg.guestCapacity.trim().take(100),
                    "features" to cleanFeatures,
                    "imageKey" to pkg.imageKey.take(500),
                    "imageUrl" to pkg.imageUrl?.take(800)?.ifBlank { null },
                    "badgeText" to pkg.badgeText?.take(60)?.ifBlank { null },
                    "featured" to pkg.featured,
                    "active" to pkg.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "categoryId" to pkg.categoryId.take(128),
                    "categoryName" to pkg.categoryName.take(120),
                    "name" to pkg.name.trim().take(160),
                    "description" to pkg.description.trim().take(1200),
                    "price" to pkg.price.coerceAtLeast(0L),
                    "guestCapacity" to pkg.guestCapacity.trim().take(100),
                    "features" to cleanFeatures,
                    "imageKey" to pkg.imageKey.take(500),
                    "imageUrl" to pkg.imageUrl?.take(800)?.ifBlank { null },
                    "badgeText" to pkg.badgeText?.take(60)?.ifBlank { null },
                    "featured" to pkg.featured,
                    "active" to pkg.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveOffer(offer: SpecialOffer): Result<Unit> {
        val id = offer.id.ifBlank { "off_${System.currentTimeMillis()}" }
        val path = "offers/$id"
        return try {
            requireUserId()
            val docRef = db.collection("offers").document(id)
            val exists = docRef.get().await().exists()
            if (exists) {
                val updates = mapOf(
                    "title" to offer.title.trim().take(160),
                    "description" to offer.description.trim().take(600),
                    "discountPercent" to offer.discountPercent.coerceIn(0, 90),
                    "promoCode" to offer.promoCode.trim().uppercase().take(40),
                    "validUntil" to offer.validUntil.trim().take(60),
                    "categoryId" to offer.categoryId?.take(128)?.ifBlank { null },
                    "imageKey" to offer.imageKey?.take(500)?.ifBlank { null },
                    "active" to offer.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "title" to offer.title.trim().take(160),
                    "description" to offer.description.trim().take(600),
                    "discountPercent" to offer.discountPercent.coerceIn(0, 90),
                    "promoCode" to offer.promoCode.trim().uppercase().take(40),
                    "validUntil" to offer.validUntil.trim().take(60),
                    "categoryId" to offer.categoryId?.take(128)?.ifBlank { null },
                    "imageKey" to offer.imageKey?.take(500)?.ifBlank { null },
                    "active" to offer.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveEvent(eventItem: EventItem): Result<Unit> {
        val id = eventItem.id.ifBlank { "evt_${System.currentTimeMillis()}" }
        val path = "events/$id"
        return try {
            requireUserId()
            val docRef = db.collection("events").document(id)
            val exists = docRef.get().await().exists()
            if (exists) {
                val updates = mapOf(
                    "title" to eventItem.title.trim().take(180),
                    "categoryId" to eventItem.categoryId.take(128),
                    "categoryName" to eventItem.categoryName.take(120),
                    "eventDate" to eventItem.eventDate.trim().take(60),
                    "venue" to eventItem.venue.trim().take(200),
                    "description" to eventItem.description.trim().take(1000),
                    "imageKey" to eventItem.imageKey.take(500),
                    "imageUrl" to eventItem.imageUrl?.take(800)?.ifBlank { null },
                    "startingPrice" to eventItem.startingPrice.coerceAtLeast(0L),
                    "upcoming" to eventItem.upcoming,
                    "active" to eventItem.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "title" to eventItem.title.trim().take(180),
                    "categoryId" to eventItem.categoryId.take(128),
                    "categoryName" to eventItem.categoryName.take(120),
                    "eventDate" to eventItem.eventDate.trim().take(60),
                    "venue" to eventItem.venue.trim().take(200),
                    "description" to eventItem.description.trim().take(1000),
                    "imageKey" to eventItem.imageKey.take(500),
                    "imageUrl" to eventItem.imageUrl?.take(800)?.ifBlank { null },
                    "startingPrice" to eventItem.startingPrice.coerceAtLeast(0L),
                    "upcoming" to eventItem.upcoming,
                    "active" to eventItem.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, "users")
        )
    }

    suspend fun adminSendNotification(
        targetUserId: String,
        title: String,
        message: String,
        type: String = "ADMIN",
        bookingId: String? = null
    ): Result<Unit> {
        val notifId = "NTF_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
        val path = "notifications/$notifId"
        return try {
            requireUserId()
            val payload = mapOf(
                "userId" to targetUserId.trim().take(128),
                "title" to title.trim().take(160),
                "message" to message.trim().take(600),
                "type" to type,
                "read" to false,
                "bookingId" to bookingId?.take(128)?.ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("notifications").document(notifId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
