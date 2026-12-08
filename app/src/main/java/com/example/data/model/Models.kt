package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class BookingStatus {
    PENDING,
    APPROVED,
    PAYMENT_PENDING,
    PAID,
    COMPLETED,
    CANCELLED;

    companion object {
        fun safeValueOf(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentStatus {
    UNPAID,
    PENDING,
    PAID,
    FAILED,
    CANCELLED,
    REFUND_REQUESTED,
    REFUNDED;

    companion object {
        fun safeValueOf(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: UNPAID
    }
}

enum class SslCommerzChannel(val displayName: String, val subtitle: String) {
    BKASH("বিকাশ", "মোবাইল ব্যাংকিং (SSLCOMMERZ)"),
    NAGAD("নগদ", "মোবাইল ব্যাংকিং (SSLCOMMERZ)"),
    ROCKET("রকেট", "ডাচ-বাংলা মোবাইল ব্যাংকিং"),
    VISA("Visa কার্ড", "ডেবিট ও ক্রেডিট কার্ড"),
    MASTERCARD("Mastercard", "ডেবিট ও ক্রেডিট কার্ড"),
    INTERNET_BANKING("ইন্টারনেট ব্যাংকিং", "অনলাইন ব্যাংক ট্রান্সফার")
}

data class PopularService(
    val id: String,
    val title: String,
    val subtitle: String,
    val serviceTag: String,
    val imageKey: String
)

@Keep
@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badgeText: String = "",
    val imageKey: String = "img_hero_wedding",
    val imageUrl: String? = null,
    val categoryId: String? = null,
    val promoCode: String? = null,
    val displayOrder: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "customer",
    val photoUrl: String? = null,
    val phone: String? = null,
    val address: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val itemType: String = "CATEGORY",
    val title: String = "",
    val subtitle: String = "",
    val price: Long = 0L,
    val imageKey: String = "img_hero_wedding",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EventCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val startingPrice: Long = 0L,
    val imageKey: String = "img_hero_wedding",
    val imageUrl: String? = null,
    val displayOrder: Int = 0,
    val popular: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EventPackage(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val name: String = "",
    val description: String = "",
    val price: Long = 0L,
    val guestCapacity: String = "",
    val features: List<String> = emptyList(),
    val imageKey: String = "img_hero_wedding",
    val imageUrl: String? = null,
    val badgeText: String? = null,
    val featured: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EventItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val eventDate: String = "",
    val venue: String = "",
    val description: String = "",
    val imageKey: String = "img_hero_wedding",
    val imageUrl: String? = null,
    val startingPrice: Long = 0L,
    val upcoming: Boolean = true,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpecialOffer(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val discountPercent: Int = 0,
    val promoCode: String = "",
    val validUntil: String = "",
    val categoryId: String? = null,
    val imageKey: String? = null,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String? = null,
    val categoryId: String = "",
    val categoryName: String = "",
    val packageId: String = "",
    val packageName: String = "",
    val eventDate: String = "",
    val eventTime: String = "",
    val location: String = "",
    val guestCount: Int = 100,
    val totalAmount: Long = 0L,
    val decorationPreference: String? = null,
    val cateringPreference: String? = null,
    val photographyOption: String? = null,
    val lightingSoundOption: String? = null,
    val notes: String? = null,
    val promoCode: String? = null,
    val discountAmount: Long = 0L,
    val status: String = BookingStatus.PENDING.name,
    val paymentStatus: String = PaymentStatus.UNPAID.name,
    val cancelReason: String? = null,
    val refundStatus: String? = null,
    val refundReason: String? = null,
    val receiptNumber: String? = null,
    val transactionId: String? = null,
    val paymentMethod: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val bookingStatusEnum: BookingStatus
        get() = BookingStatus.safeValueOf(status)

    val paymentStatusEnum: PaymentStatus
        get() = PaymentStatus.safeValueOf(paymentStatus)
}

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val amount: Long = 0L,
    val currency: String = "BDT",
    val gateway: String = "SSLCOMMERZ",
    val channel: String = "",
    val transactionId: String = "",
    val status: String = "INITIATED",
    val sandboxMode: Boolean = true,
    val validationId: String? = null,
    val gatewayMessage: String? = null,
    val receiptNumber: String? = null,
    val refundReason: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "BOOKING",
    val read: Boolean = false,
    val bookingId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminUser(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
