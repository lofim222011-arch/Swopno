package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EventCategory
import com.example.data.model.EventPackage
import com.example.data.model.PaymentStatus
import com.example.data.model.SpecialOffer
import com.example.data.model.SwopnoCatalogDefaults
import com.example.data.model.UserProfile
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.LocalSwopnoDarkTheme
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.StatusRefund
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingTabScreen(
    categories: List<EventCategory>,
    packages: List<EventPackage>,
    offers: List<SpecialOffer>,
    bookings: List<Booking>,
    userProfile: UserProfile?,
    preselectedCategoryId: String?,
    preselectedPackageId: String?,
    preselectedPromoCode: String? = null,
    preselectedServiceTag: String? = null,
    initialShowHistory: Boolean,
    isBusy: Boolean,
    onSubmitBooking: (
        category: EventCategory,
        pkg: EventPackage,
        eventDate: String,
        eventTime: String,
        location: String,
        guestCount: Int,
        phone: String?,
        decorationPreference: String?,
        cateringPreference: String?,
        photographyOption: String?,
        lightingSoundOption: String?,
        notes: String?,
        promoCode: String?,
        discountAmount: Long,
        totalAmount: Long,
        onCreated: (String) -> Unit
    ) -> Unit,
    onCancelBooking: (bookingId: String, reason: String) -> Unit,
    onRequestRefund: (Booking, String) -> Unit,
    onLoadMoreBookings: () -> Unit,
    onPayBooking: (Booking) -> Unit,
    onPayBookingById: (String) -> Unit,
    onOpenPaymentHistory: () -> Unit,
    onViewReceipt: (Booking) -> Unit
) {
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet

    var selectedTab by remember(initialShowHistory) { mutableIntStateOf(if (initialShowHistory) 1 else 0) }
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }
    var cancelReasonText by remember { mutableStateOf("") }
    var bookingToRefund by remember { mutableStateOf<Booking?>(null) }
    var refundReasonText by remember { mutableStateOf("") }
    var bookingDetail by remember { mutableStateOf<Booking?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "বুকিং ব্যবস্থাপনা",
                        style = MaterialTheme.typography.headlineMedium,
                        color = accentColor
                    )
                    LiquidSecondaryButton(
                        text = "পেমেন্ট ও রসিদ",
                        icon = Icons.Rounded.Payment,
                        onClick = onOpenPaymentHistory,
                        testTag = "booking_payment_history_button"
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDark) GlassSurfaceDark else Color.White)
                        .border(1.dp, GlassBorderLight.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "নতুন বুকিং" to 0,
                        "আমার বুকিংসমূহ (${BengaliFormatters.toBengaliDigits(bookings.size)})" to 1
                    ).forEach { (title, idx) ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) ChampagneGold else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (active) EmeraldDeepest else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                BookingFormContent(
                    categories = categories,
                    packages = packages,
                    offers = offers,
                    userProfile = userProfile,
                    preselectedCategoryId = preselectedCategoryId,
                    preselectedPackageId = preselectedPackageId,
                    preselectedPromoCode = preselectedPromoCode,
                    preselectedServiceTag = preselectedServiceTag,
                    isBusy = isBusy,
                    onSubmitBooking = { cat, pkg, dt, tm, loc, guests, phone, deco, catPref, photo, light, notes, promo, disc, total ->
                        onSubmitBooking(cat, pkg, dt, tm, loc, guests, phone, deco, catPref, photo, light, notes, promo, disc, total) { newBookingId ->
                            selectedTab = 1
                            onPayBookingById(newBookingId)
                        }
                    }
                )
            } else {
                BookingHistoryContent(
                    bookings = bookings,
                    onViewDetails = { bookingDetail = it },
                    onCancelClick = {
                        cancelReasonText = ""
                        bookingToCancel = it
                    },
                    onRefundClick = {
                        refundReasonText = ""
                        bookingToRefund = it
                    },
                    onPayClick = onPayBooking,
                    onReceiptClick = onViewReceipt,
                    onLoadMore = onLoadMoreBookings,
                    onSwitchToNew = { selectedTab = 0 }
                )
            }
        }
    }

    // Cancel Policy Dialog
    bookingToCancel?.let { target ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            containerColor = if (isDark) EmeraldDeep else IvorySurface,
            title = {
                Text(
                    text = "বুকিং বাতিল করুন",
                    color = accentColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "নীতিমালা: অনুষ্ঠান শুরুর আগে এবং পেমেন্ট সম্পন্ন না হওয়া পর্যন্ত বুকিং বাতিল করা যাবে।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = cancelReasonText,
                        onValueChange = { cancelReasonText = it },
                        label = { Text("বাতিলের কারণ লিখুন") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = bookingFieldColors()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancelBooking(target.id, cancelReasonText)
                        bookingToCancel = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = StatusDanger)
                ) {
                    Text("নিশ্চিত বাতিল")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("ফিরে যান", color = accentColor)
                }
            }
        )
    }

    // Refund Request Dialog
    bookingToRefund?.let { target ->
        AlertDialog(
            onDismissRequest = { bookingToRefund = null },
            containerColor = if (isDark) EmeraldDeep else IvorySurface,
            title = {
                Text(
                    text = "রিফান্ড অনুরোধ পাঠান",
                    color = accentColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "পরিশোধিত বুকিং #${target.id.takeLast(8)} (${BengaliFormatters.formatTaka(target.totalAmount)}) এর জন্য রিফান্ডের কারণ উল্লেখ করুন। অ্যাডমিন যাচাই করে রিফান্ড প্রক্রিয়া করবেন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = refundReasonText,
                        onValueChange = { refundReasonText = it },
                        label = { Text("রিফান্ডের কারণ লিখুন *") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = bookingFieldColors()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRequestRefund(target, refundReasonText)
                        bookingToRefund = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = StatusRefund)
                ) {
                    Text("অনুরোধ জমা দিন")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToRefund = null }) {
                    Text("বাতিল", color = accentColor)
                }
            }
        )
    }

    // Booking Detail ModalBottomSheet with 4-Stage Visual Stepper
    bookingDetail?.let { item ->
        val statusEnum = item.bookingStatusEnum
        val payEnum = item.paymentStatusEnum
        val stageIdx = BengaliFormatters.bookingStageIndex(statusEnum)

        ModalBottomSheet(
            onDismissRequest = { bookingDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (isDark) EmeraldDeep else IvorySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "বুকিং বিবরণ #${item.id.takeLast(8)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = accentColor
                    )
                    StatusPillBadge(
                        text = BengaliFormatters.bookingStatusLabel(statusEnum),
                        color = BengaliFormatters.bookingStatusColor(statusEnum)
                    )
                }

                // 4-Stage Bengali Status Stepper
                BookingStatusStepper(stageIndex = stageIdx, isCancelled = statusEnum == BookingStatus.CANCELLED)

                DetailLine("অনুষ্ঠান", item.categoryName)
                DetailLine("প্যাকেজ", item.packageName)
                DetailLine("তারিখ ও সময়", "${item.eventDate} • ${item.eventTime}")
                DetailLine("স্থান", item.location)
                DetailLine("অতিথি সংখ্যা", "${BengaliFormatters.toBengaliDigits(item.guestCount)} জন")
                item.decorationPreference?.let { DetailLine("ডেকোরেশন", it) }
                item.cateringPreference?.let { DetailLine("কেটারিং", it) }
                item.photographyOption?.let { DetailLine("ফটোগ্রাফি", it) }
                item.lightingSoundOption?.let { DetailLine("লাইটিং ও সাউন্ড", it) }
                item.notes?.let { DetailLine("অতিরিক্ত নির্দেশনা", it) }
                HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.3f))
                DetailLine("মোট মূল্য", BengaliFormatters.formatTaka(item.totalAmount))
                DetailLine("পেমেন্ট অবস্থা", BengaliFormatters.paymentStatusLabel(payEnum))
                item.refundReason?.let { DetailLine("রিফান্ড কারণ", it) }

                Spacer(Modifier.height(6.dp))

                if (payEnum == PaymentStatus.PAID) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidPrimaryButton(
                            text = "ডিজিটাল রসিদ",
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            onClick = {
                                bookingDetail = null
                                onViewReceipt(item)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidSecondaryButton(
                            text = "রিফান্ড অনুরোধ",
                            icon = Icons.Rounded.CurrencyExchange,
                            onClick = {
                                bookingDetail = null
                                refundReasonText = ""
                                bookingToRefund = item
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (statusEnum in listOf(
                        BookingStatus.PENDING,
                        BookingStatus.APPROVED,
                        BookingStatus.PAYMENT_PENDING
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidPrimaryButton(
                            text = "SSLCOMMERZ পেমেন্ট",
                            icon = Icons.Rounded.Payment,
                            onClick = {
                                bookingDetail = null
                                onPayBooking(item)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidSecondaryButton(
                            text = "বাতিল",
                            icon = Icons.Rounded.Cancel,
                            onClick = {
                                bookingDetail = null
                                cancelReasonText = ""
                                bookingToCancel = item
                            }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BookingStatusStepper(stageIndex: Int, isCancelled: Boolean) {
    val stages = listOf("অপেক্ষমাণ", "অনুমোদিত", "পেমেন্ট সম্পন্ন", "সম্পন্ন")
    if (isCancelled) {
        StatusPillBadge(text = "এই বুকিংটি বাতিল করা হয়েছে", color = StatusDanger)
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(EmeraldDeepest.copy(alpha = 0.45f))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEachIndexed { idx, label ->
            val reached = idx <= stageIndex
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (reached) ChampagneGold else Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = BengaliFormatters.toBengaliDigits(idx + 1),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (reached) EmeraldDeepest else TextSecondaryLight
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reached) ChampagneBright else TextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BookingFormContent(
    categories: List<EventCategory>,
    packages: List<EventPackage>,
    offers: List<SpecialOffer>,
    userProfile: UserProfile?,
    preselectedCategoryId: String?,
    preselectedPackageId: String?,
    preselectedPromoCode: String?,
    preselectedServiceTag: String?,
    isBusy: Boolean,
    onSubmitBooking: (
        category: EventCategory,
        pkg: EventPackage,
        eventDate: String,
        eventTime: String,
        location: String,
        guestCount: Int,
        phone: String?,
        decorationPreference: String?,
        cateringPreference: String?,
        photographyOption: String?,
        lightingSoundOption: String?,
        notes: String?,
        promoCode: String?,
        discountAmount: Long,
        totalAmount: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet

    var selectedCategory by remember(categories, preselectedCategoryId) {
        mutableStateOf(
            categories.firstOrNull { it.id == preselectedCategoryId } ?: categories.firstOrNull()
        )
    }
    val categoryPackages = remember(selectedCategory, packages) {
        val catId = selectedCategory?.id
        packages.filter { it.categoryId == catId }.ifEmpty { packages }
    }
    var selectedPackage by remember(categoryPackages, preselectedPackageId) {
        mutableStateOf(
            categoryPackages.firstOrNull { it.id == preselectedPackageId } ?: categoryPackages.firstOrNull()
        )
    }

    var selectedDecoration by remember { mutableStateOf(SwopnoCatalogDefaults.decorationOptions.first()) }
    var selectedCatering by remember { mutableStateOf(SwopnoCatalogDefaults.cateringOptions.first()) }
    var selectedPhoto by remember { mutableStateOf(SwopnoCatalogDefaults.photographyOptions.first()) }
    var selectedLight by remember { mutableStateOf(SwopnoCatalogDefaults.lightingSoundOptions.first()) }
    var promoInput by remember(preselectedPromoCode) { mutableStateOf(preselectedPromoCode ?: "") }

    LaunchedEffect(preselectedCategoryId, preselectedPackageId, preselectedPromoCode, preselectedServiceTag) {
        if (preselectedCategoryId != null) {
            categories.firstOrNull { it.id == preselectedCategoryId }?.let { selectedCategory = it }
        }
        if (preselectedPackageId != null) {
            packages.firstOrNull { it.id == preselectedPackageId }?.let { pkg ->
                categories.firstOrNull { it.id == pkg.categoryId }?.let { selectedCategory = it }
                selectedPackage = pkg
            }
        }
        if (!preselectedPromoCode.isNullOrBlank()) {
            promoInput = preselectedPromoCode
        }
        if (!preselectedServiceTag.isNullOrBlank()) {
            if (SwopnoCatalogDefaults.decorationOptions.contains(preselectedServiceTag)) selectedDecoration = preselectedServiceTag
            if (SwopnoCatalogDefaults.cateringOptions.contains(preselectedServiceTag)) selectedCatering = preselectedServiceTag
            if (SwopnoCatalogDefaults.photographyOptions.contains(preselectedServiceTag)) selectedPhoto = preselectedServiceTag
            if (SwopnoCatalogDefaults.lightingSoundOptions.contains(preselectedServiceTag)) selectedLight = preselectedServiceTag
        }
    }

    var eventDate by remember {
        mutableStateOf(
            BengaliFormatters.formatBengaliDateMillis(System.currentTimeMillis() + 7L * 24 * 3600 * 1000)
        )
    }
    val timeSlots = listOf("সকাল ১০:০০", "দুপুর ১:০০", "বিকাল ৪:৩০", "সন্ধ্যা ৭:০০", "রাত ৮:৩০")
    var selectedTime by remember { mutableStateOf(timeSlots[3]) }
    var location by remember { mutableStateOf("") }
    var guestCountText by remember { mutableStateOf("২০০") }
    var phone by remember(userProfile) { mutableStateOf(userProfile?.phone ?: "") }

    var notes by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedGuests = guestCountText.trim()
        .replace('০', '0').replace('১', '1').replace('২', '2').replace('৩', '3').replace('৪', '4')
        .replace('৫', '5').replace('৬', '6').replace('৭', '7').replace('৮', '8').replace('৯', '9')
        .toIntOrNull() ?: 150

    val basePrice = selectedPackage?.price ?: selectedCategory?.startingPrice ?: 50000L
    val extraGuestCharge = if (parsedGuests > 250) (parsedGuests - 250) * 350L else 0L
    val subtotal = basePrice + extraGuestCharge
    val matchedOffer = offers.firstOrNull {
        it.promoCode.equals(promoInput.trim(), ignoreCase = true)
    }
    val discountAmount = if (matchedOffer != null) {
        (subtotal * matchedOffer.discountPercent) / 100L
    } else 0L
    val finalTotal = (subtotal - discountAmount).coerceAtLeast(1000L)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 126.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "১. অনুষ্ঠানের ধরন নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            val selected = selectedCategory?.id == cat.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedCategory = cat
                                    selectedPackage = packages.firstOrNull { it.categoryId == cat.id } ?: packages.firstOrNull()
                                },
                                label = { Text(cat.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = EmeraldDeepest
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            LiquidGlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "২. প্যাকেজ নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor
                    )
                    categoryPackages.forEach { pkg ->
                        val selected = selectedPackage?.id == pkg.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) ChampagneGold.copy(alpha = 0.16f)
                                    else if (isDark) EmeraldDeepest.copy(alpha = 0.45f)
                                    else Color.Black.copy(alpha = 0.04f)
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.7.dp,
                                    color = if (selected) ChampagneGold else GlassBorderLight.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedPackage = pkg }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pkg.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${pkg.guestCapacity} • ${BengaliFormatters.formatTaka(pkg.price)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accentColor
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "নির্বাচিত",
                                    tint = ChampagneGold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            LiquidGlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "৩. তারিখ, সময় ও ভেন্যু তথ্য",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) EmeraldDeepest.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.04f))
                            .border(1.dp, GlassBorderLight.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .clickable {
                                val cal = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val picked = Calendar.getInstance().apply { set(y, m, d) }
                                        eventDate = BengaliFormatters.formatBengaliDate(picked.time)
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).apply {
                                    datePicker.minDate = System.currentTimeMillis()
                                }.show()
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accentColor)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("অনুষ্ঠানের তারিখ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(eventDate, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Text("পরিবর্তন", style = MaterialTheme.typography.labelLarge, color = accentColor)
                    }

                    Text("অনুষ্ঠানের সময়", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(timeSlots) { slot ->
                            FilterChip(
                                selected = selectedTime == slot,
                                onClick = { selectedTime = slot },
                                label = { Text(slot) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = EmeraldDeepest
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("অনুষ্ঠানের স্থান / ভেন্যু *") },
                        placeholder = { Text("যেমন: গুলশান ক্লাব বা বসুন্ধরা কনভেনশন হল") },
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ChampagneGold) },
                        singleLine = true,
                        colors = bookingFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_location_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = guestCountText,
                            onValueChange = { guestCountText = it },
                            label = { Text("অতিথি সংখ্যা *") },
                            leadingIcon = { Icon(Icons.Rounded.People, contentDescription = null, tint = ChampagneGold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = bookingFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("মোবাইল নম্বর") },
                            placeholder = { Text("০১৭...") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = bookingFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            LiquidGlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "৪. সাজসজ্জা, কেটারিং ও সার্ভিস পছন্দ",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor
                    )
                    OptionChipSelector(
                        label = "ডেকোরেশন পছন্দ",
                        options = SwopnoCatalogDefaults.decorationOptions,
                        selected = selectedDecoration,
                        onSelect = { selectedDecoration = it }
                    )
                    OptionChipSelector(
                        label = "কেটারিং পছন্দ",
                        options = SwopnoCatalogDefaults.cateringOptions,
                        selected = selectedCatering,
                        onSelect = { selectedCatering = it }
                    )
                    OptionChipSelector(
                        label = "ফটোগ্রাফি ও ভিডিওগ্রাফি",
                        options = SwopnoCatalogDefaults.photographyOptions,
                        selected = selectedPhoto,
                        onSelect = { selectedPhoto = it }
                    )
                    OptionChipSelector(
                        label = "লাইটিং ও সাউন্ড",
                        options = SwopnoCatalogDefaults.lightingSoundOptions,
                        selected = selectedLight,
                        onSelect = { selectedLight = it }
                    )

                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it },
                        label = { Text("প্রোমো কোড (যদি থাকে, যেমন: SWOPNO15)") },
                        singleLine = true,
                        colors = bookingFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("অতিরিক্ত নির্দেশনা") },
                        placeholder = { Text("বিশেষ কোনো রঙ, মেনু বা সময়ের চাহিদা থাকলে লিখুন...") },
                        minLines = 2,
                        colors = bookingFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            LiquidGlassCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "খরচের হিসাব",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor
                    )
                    DetailLine("প্যাকেজ মূল্য", BengaliFormatters.formatTaka(basePrice))
                    if (extraGuestCharge > 0) {
                        DetailLine("অতিরিক্ত অতিথি চার্জ", BengaliFormatters.formatTaka(extraGuestCharge))
                    }
                    if (discountAmount > 0 && matchedOffer != null) {
                        DetailLine(
                            "প্রোমো ছাড় (${matchedOffer.promoCode})",
                            "- ${BengaliFormatters.formatTaka(discountAmount)}"
                        )
                    }
                    HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.4f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "সর্বমোট প্রদেয়",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = BengaliFormatters.formatTaka(finalTotal),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDanger
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    LiquidPrimaryButton(
                        text = "বুকিং জমা দিন",
                        icon = Icons.Rounded.EventNote,
                        isLoading = isBusy,
                        testTag = "submit_booking_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val cat = selectedCategory
                            val pkg = selectedPackage
                            if (cat == null || pkg == null) {
                                validationError = "অনুগ্রহ করে ক্যাটাগরি এবং প্যাকেজ নির্বাচন করুন।"
                                return@LiquidPrimaryButton
                            }
                            if (location.trim().length < 2) {
                                validationError = "অনুগ্রহ করে অনুষ্ঠানের স্থান লিখুন।"
                                return@LiquidPrimaryButton
                            }
                            if (parsedGuests !in 1..50000) {
                                validationError = "সঠিক অতিথি সংখ্যা (১ - ৫০,০০০) লিখুন।"
                                return@LiquidPrimaryButton
                            }
                            validationError = null
                            onSubmitBooking(
                                cat,
                                pkg,
                                eventDate,
                                selectedTime,
                                location.trim(),
                                parsedGuests,
                                phone.trim().ifBlank { null },
                                selectedDecoration,
                                selectedCatering,
                                selectedPhoto,
                                selectedLight,
                                notes.trim().ifBlank { null },
                                matchedOffer?.promoCode,
                                discountAmount,
                                finalTotal
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingHistoryContent(
    bookings: List<Booking>,
    onViewDetails: (Booking) -> Unit,
    onCancelClick: (Booking) -> Unit,
    onRefundClick: (Booking) -> Unit,
    onPayClick: (Booking) -> Unit,
    onReceiptClick: (Booking) -> Unit,
    onLoadMore: () -> Unit,
    onSwitchToNew: () -> Unit
) {
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 126.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (bookings.isEmpty()) {
            item {
                GlassEmptyState(
                    icon = Icons.Rounded.EventNote,
                    title = "আপনার কোনো বুকিং নেই",
                    subtitle = "আপনার প্রথম স্বপ্নের অনুষ্ঠান বুক করতে নিচের বোতামে ট্যাপ করুন।",
                    actionLabel = "নতুন বুকিং করুন",
                    onAction = onSwitchToNew
                )
            }
        } else {
            items(bookings, key = { it.id }) { booking ->
                val status = booking.bookingStatusEnum
                val payStatus = booking.paymentStatusEnum
                val canCancel = status in listOf(
                    BookingStatus.PENDING,
                    BookingStatus.APPROVED,
                    BookingStatus.PAYMENT_PENDING
                ) && payStatus != PaymentStatus.PAID && payStatus != PaymentStatus.REFUND_REQUESTED
                val canPay = status in listOf(
                    BookingStatus.PENDING,
                    BookingStatus.APPROVED,
                    BookingStatus.PAYMENT_PENDING
                ) && payStatus != PaymentStatus.PAID && payStatus != PaymentStatus.REFUND_REQUESTED

                LiquidGlassCard(
                    onClick = { onViewDetails(booking) },
                    elevated = canPay,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${booking.id.takeLast(8)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                            StatusPillBadge(
                                text = BengaliFormatters.bookingStatusLabel(status),
                                color = BengaliFormatters.bookingStatusColor(status)
                            )
                        }

                        Text(
                            text = "${booking.categoryName} • ${booking.packageName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${booking.eventDate} • ${booking.eventTime}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = booking.location,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = BengaliFormatters.formatTaka(booking.totalAmount),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            StatusPillBadge(
                                text = BengaliFormatters.paymentStatusLabel(payStatus),
                                color = BengaliFormatters.paymentStatusColor(payStatus)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (canPay) {
                                LiquidPrimaryButton(
                                    text = "SSLCOMMERZ পেমেন্ট",
                                    icon = Icons.Rounded.Payment,
                                    onClick = { onPayClick(booking) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (payStatus == PaymentStatus.PAID) {
                                LiquidPrimaryButton(
                                    text = "ডিজিটাল রসিদ",
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    onClick = { onReceiptClick(booking) },
                                    modifier = Modifier.weight(1f)
                                )
                                LiquidSecondaryButton(
                                    text = "রিফান্ড",
                                    icon = Icons.Rounded.CurrencyExchange,
                                    onClick = { onRefundClick(booking) }
                                )
                            }
                            if (canCancel) {
                                LiquidSecondaryButton(
                                    text = "বাতিল",
                                    icon = Icons.Rounded.Cancel,
                                    onClick = { onCancelClick(booking) }
                                )
                            }
                        }
                    }
                }
            }

            if (bookings.size >= 20) {
                item {
                    LiquidSecondaryButton(
                        text = "আরও বুকিং দেখুন",
                        onClick = onLoadMore,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionChipSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { opt ->
                FilterChip(
                    selected = opt == selected,
                    onClick = { onSelect(opt) },
                    label = { Text(opt, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold,
                        selectedLabelColor = EmeraldDeepest
                    )
                )
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun bookingFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = if (LocalSwopnoDarkTheme.current) EmeraldDeepest.copy(alpha = 0.5f) else Color.White,
    unfocusedContainerColor = if (LocalSwopnoDarkTheme.current) EmeraldDeepest.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.9f),
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = GlassBorderLight.copy(alpha = 0.45f),
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedLabelColor = if (LocalSwopnoDarkTheme.current) ChampagneBright else EmeraldVelvet,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = ChampagneGold
)
