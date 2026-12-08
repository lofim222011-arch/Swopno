package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.BookingStatus
import com.example.data.model.PaymentStatus
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusRefund
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.google.firebase.Timestamp
import java.util.Calendar
import java.util.Date

object BengaliFormatters {
    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val bengaliMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

    fun toBengaliDigits(value: Long): String = toBengaliDigits(value.toString())

    /**
     * Formats Bangladeshi Taka using South Asian lakh/crore grouping (e.g., ৳১,৫০,০০০).
     */
    fun formatTaka(amount: Long): String {
        if (amount < 0) return "-${formatTaka(-amount)}"
        val raw = amount.toString()
        val grouped = if (raw.length <= 3) {
            raw
        } else {
            val lastThree = raw.takeLast(3)
            val rest = raw.dropLast(3)
            val sb = StringBuilder()
            var count = 0
            for (i in rest.length - 1 downTo 0) {
                sb.append(rest[i])
                count++
                if (count % 2 == 0 && i != 0) {
                    sb.append(',')
                }
            }
            "${sb.reverse()},$lastThree"
        }
        return "৳${toBengaliDigits(grouped)}"
    }

    fun formatTaka(amount: Int): String = formatTaka(amount.toLong())

    fun formatBengaliDate(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "আজকের তারিখ"
        return formatBengaliDate(date)
    }

    fun formatBengaliDate(date: Date): String {
        val cal = Calendar.getInstance().apply { time = date }
        val day = toBengaliDigits(cal.get(Calendar.DAY_OF_MONTH))
        val month = bengaliMonths[cal.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = toBengaliDigits(cal.get(Calendar.YEAR))
        return "$day $month, $year"
    }

    fun formatBengaliDateMillis(millis: Long): String = formatBengaliDate(Date(millis))

    fun bookingStatusLabel(status: BookingStatus): String = when (status) {
        BookingStatus.PENDING -> "অপেক্ষমাণ"
        BookingStatus.APPROVED -> "অনুমোদিত"
        BookingStatus.PAYMENT_PENDING -> "পেমেন্ট অপেক্ষমাণ"
        BookingStatus.PAID -> "পেমেন্ট সম্পন্ন"
        BookingStatus.COMPLETED -> "অনুষ্ঠান সম্পন্ন"
        BookingStatus.CANCELLED -> "বাতিল"
    }

    fun bookingStatusColor(status: BookingStatus): Color = when (status) {
        BookingStatus.PENDING -> StatusWarning
        BookingStatus.APPROVED -> StatusInfo
        BookingStatus.PAYMENT_PENDING -> ChampagneBright
        BookingStatus.PAID -> StatusSuccess
        BookingStatus.COMPLETED -> StatusSuccess
        BookingStatus.CANCELLED -> StatusDanger
    }

    fun paymentStatusLabel(status: PaymentStatus): String = when (status) {
        PaymentStatus.UNPAID -> "অপরিশোধিত"
        PaymentStatus.PENDING -> "যাচাই চলছে"
        PaymentStatus.PAID -> "পেমেন্ট সম্পন্ন"
        PaymentStatus.FAILED -> "পেমেন্ট ব্যর্থ"
        PaymentStatus.CANCELLED -> "বাতিল"
        PaymentStatus.REFUND_REQUESTED -> "রিফান্ড অনুরোধকৃত"
        PaymentStatus.REFUNDED -> "রিফান্ড সম্পন্ন"
    }

    fun paymentStatusColor(status: PaymentStatus): Color = when (status) {
        PaymentStatus.UNPAID -> StatusWarning
        PaymentStatus.PENDING -> ChampagneGold
        PaymentStatus.PAID -> StatusSuccess
        PaymentStatus.FAILED -> StatusDanger
        PaymentStatus.CANCELLED -> StatusDanger
        PaymentStatus.REFUND_REQUESTED -> StatusRefund
        PaymentStatus.REFUNDED -> StatusRefund
    }

    fun bookingStageIndex(status: BookingStatus): Int = when (status) {
        BookingStatus.PENDING -> 0
        BookingStatus.APPROVED, BookingStatus.PAYMENT_PENDING -> 1
        BookingStatus.PAID -> 2
        BookingStatus.COMPLETED -> 3
        BookingStatus.CANCELLED -> -1
    }

    fun resolveDrawableRes(imageKey: String): Int = when (imageKey) {
        "img_hero_wedding" -> R.drawable.img_hero_wedding
        "img_cat_holud" -> R.drawable.img_cat_holud
        "img_cat_corporate" -> R.drawable.img_cat_corporate
        "img_cat_celebration" -> R.drawable.img_cat_celebration
        else -> R.drawable.img_hero_wedding
    }
}
