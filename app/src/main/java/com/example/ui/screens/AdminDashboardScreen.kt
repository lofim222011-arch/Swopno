package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EventCategory
import com.example.data.model.EventItem
import com.example.data.model.EventPackage
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.SpecialOffer
import com.example.data.model.UserProfile
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    bookings: List<Booking>,
    categories: List<EventCategory>,
    packages: List<EventPackage>,
    offers: List<SpecialOffer>,
    events: List<EventItem>,
    payments: List<PaymentRecord>,
    users: List<UserProfile>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onUpdateBookingStatus: (Booking, BookingStatus, PaymentStatus?) -> Unit,
    onVerifyPayment: (PaymentRecord, Boolean) -> Unit,
    onSaveCategory: (EventCategory) -> Unit,
    onSavePackage: (EventPackage) -> Unit,
    onSaveOffer: (SpecialOffer) -> Unit,
    onSaveEvent: (EventItem) -> Unit,
    onSendNotification: (userId: String, title: String, message: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    if (!isAdmin) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassEmptyState(
                    icon = Icons.Rounded.Lock,
                    title = "প্রবেশাধিকার সংরক্ষিত",
                    subtitle = "শুধুমাত্র অনুমোদিত অ্যাডমিনিস্ট্রেটররা এই ড্যাশবোর্ডে প্রবেশ করতে পারবেন।",
                    actionLabel = "ফিরে যান",
                    onAction = onBack
                )
            }
        }
        return
    }

    var adminTab by remember { mutableIntStateOf(0) }
    var editingPackage by remember { mutableStateOf<EventPackage?>(null) }
    var showNewPackageDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<EventCategory?>(null) }
    var showNewOfferDialog by remember { mutableStateOf(false) }
    var showNewEventDialog by remember { mutableStateOf(false) }
    var notifTargetUser by remember { mutableStateOf<UserProfile?>(null) }

    val totalRevenue = bookings.filter { it.paymentStatusEnum == PaymentStatus.PAID }.sumOf { it.totalAmount }
    val pendingBookings = bookings.count { it.bookingStatusEnum == BookingStatus.PENDING }
    val completedCount = bookings.count { it.bookingStatusEnum == BookingStatus.COMPLETED }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "ফিরে যান",
                                tint = ChampagneBright
                            )
                        }
                        Column {
                            Text(
                                text = "অ্যাডমিন কন্ট্রোল সেন্টার",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ChampagneBright
                            )
                            Text(
                                text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                        }
                    }
                    LiquidSecondaryButton(
                        text = "ডাটাবেস সিড",
                        icon = Icons.Rounded.CloudUpload,
                        onClick = onSeedCatalog
                    )
                }
            }

            // Revenue & Operations KPIs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = "মোট আয়",
                        value = BengaliFormatters.formatTaka(totalRevenue),
                        accent = StatusSuccess,
                        modifier = Modifier.weight(1.3f)
                    )
                    AdminKpiCard(
                        title = "অপেক্ষমাণ",
                        value = BengaliFormatters.toBengaliDigits(pendingBookings),
                        accent = StatusWarning,
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "সম্পন্ন",
                        value = BengaliFormatters.toBengaliDigits(completedCount),
                        accent = StatusInfo,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Admin Tabs
            item {
                val tabNames = listOf("বুকিং", "প্যাকেজ ও ক্যাটাগরি", "অফার ও ইভেন্ট", "পেমেন্ট ও গ্রাহক")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabNames.indices.toList()) { idx ->
                        FilterChip(
                            selected = adminTab == idx,
                            onClick = { adminTab = idx },
                            label = { Text(tabNames[idx]) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = EmeraldDeepest
                            )
                        )
                    }
                }
            }

            when (adminTab) {
                0 -> {
                    if (bookings.isEmpty()) {
                        item {
                            GlassEmptyState(
                                icon = Icons.Rounded.CheckCircle,
                                title = "এখনো কোনো বুকিং নেই",
                                subtitle = "গ্রাহক বুকিং করলে এখান থেকে অনুমোদন ও স্ট্যাটাস পরিচালনা করতে পারবেন।"
                            )
                        }
                    } else {
                        items(bookings, key = { it.id }) { booking ->
                            val status = booking.bookingStatusEnum
                            LiquidGlassCard(elevated = status == BookingStatus.PENDING) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${booking.userName} • #${booking.id.takeLast(6)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimaryLight
                                        )
                                        StatusPillBadge(
                                            text = BengaliFormatters.bookingStatusLabel(status),
                                            color = BengaliFormatters.bookingStatusColor(status)
                                        )
                                    }
                                    Text(
                                        text = "${booking.categoryName} (${booking.packageName})",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = ChampagneBright
                                    )
                                    Text(
                                        text = "${booking.eventDate} • ${booking.location} • ${BengaliFormatters.formatTaka(booking.totalAmount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            LiquidSecondaryButton(
                                                text = "অনুমোদন",
                                                enabled = !isBusy && status == BookingStatus.PENDING,
                                                onClick = {
                                                    onUpdateBookingStatus(booking, BookingStatus.APPROVED, null)
                                                }
                                            )
                                        }
                                        item {
                                            LiquidSecondaryButton(
                                                text = "পেমেন্ট চাই",
                                                enabled = !isBusy && status == BookingStatus.APPROVED,
                                                onClick = {
                                                    onUpdateBookingStatus(booking, BookingStatus.PAYMENT_PENDING, PaymentStatus.PENDING)
                                                }
                                            )
                                        }
                                        item {
                                            LiquidPrimaryButton(
                                                text = "পেমেন্ট সম্পন্ন",
                                                enabled = !isBusy && booking.paymentStatusEnum != PaymentStatus.PAID && status != BookingStatus.CANCELLED,
                                                onClick = {
                                                    onUpdateBookingStatus(booking, BookingStatus.PAID, PaymentStatus.PAID)
                                                }
                                            )
                                        }
                                        item {
                                            LiquidSecondaryButton(
                                                text = "অনুষ্ঠান সম্পন্ন",
                                                enabled = !isBusy && status == BookingStatus.PAID,
                                                onClick = {
                                                    onUpdateBookingStatus(booking, BookingStatus.COMPLETED, PaymentStatus.PAID)
                                                }
                                            )
                                        }
                                        item {
                                            LiquidSecondaryButton(
                                                text = "বাতিল",
                                                enabled = !isBusy && status != BookingStatus.CANCELLED && status != BookingStatus.COMPLETED,
                                                onClick = {
                                                    onUpdateBookingStatus(booking, BookingStatus.CANCELLED, PaymentStatus.CANCELLED)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        LiquidPrimaryButton(
                            text = "নতুন প্যাকেজ যুক্ত করুন",
                            icon = Icons.Rounded.Add,
                            onClick = { showNewPackageDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text("প্যাকেজ তালিকা", style = MaterialTheme.typography.titleMedium, color = ChampagneBright)
                    }
                    items(packages, key = { it.id }) { pkg ->
                        LiquidGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pkg.name, style = MaterialTheme.typography.titleMedium, color = TextPrimaryLight)
                                    Text(
                                        text = "${pkg.categoryName} • ${BengaliFormatters.formatTaka(pkg.price)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChampagneBright
                                    )
                                }
                                IconButton(onClick = { editingPackage = pkg }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "প্যাকেজ সম্পাদনা", tint = ChampagneBright)
                                }
                            }
                        }
                    }
                    item {
                        Text("ক্যাটাগরি তালিকা", style = MaterialTheme.typography.titleMedium, color = ChampagneBright)
                    }
                    items(categories, key = { it.id }) { cat ->
                        LiquidGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.name, style = MaterialTheme.typography.titleMedium, color = TextPrimaryLight)
                                    Text(
                                        text = "শুরু: ${BengaliFormatters.formatTaka(cat.startingPrice)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChampagneBright
                                    )
                                }
                                IconButton(onClick = { editingCategory = cat }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "ক্যাটাগরি সম্পাদনা", tint = ChampagneBright)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidPrimaryButton(
                                text = "নতুন অফার",
                                icon = Icons.Rounded.Add,
                                onClick = { showNewOfferDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                            LiquidSecondaryButton(
                                text = "নতুন ইভেন্ট",
                                icon = Icons.Rounded.Add,
                                onClick = { showNewEventDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    items(offers, key = { it.id }) { offer ->
                        LiquidGlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(offer.title, style = MaterialTheme.typography.titleMedium, color = TextPrimaryLight, modifier = Modifier.weight(1f))
                                    StatusPillBadge(text = "${offer.promoCode} (${BengaliFormatters.toBengaliDigits(offer.discountPercent)}%)", color = ChampagneBright)
                                }
                                Text(offer.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLight)
                            }
                        }
                    }
                    items(events, key = { it.id }) { event ->
                        LiquidGlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(event.title, style = MaterialTheme.typography.titleMedium, color = TextPrimaryLight)
                                Text("${event.categoryName} • ${event.eventDate} • ${event.venue}", style = MaterialTheme.typography.bodyMedium, color = ChampagneGold)
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        Text("পেমেন্ট রেকর্ডসমূহ", style = MaterialTheme.typography.titleMedium, color = ChampagneBright)
                    }
                    if (payments.isEmpty()) {
                        item {
                            LiquidGlassCard {
                                Text("এখনো কোনো পেমেন্ট লেনদেন রেকর্ড হয়নি।", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLight)
                            }
                        }
                    } else {
                        items(payments, key = { it.id }) { pay ->
                            LiquidGlassCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${pay.channel} • ${pay.transactionId}", style = MaterialTheme.typography.titleMedium, color = TextPrimaryLight)
                                        StatusPillBadge(text = pay.status, color = if (pay.status == "PAID") StatusSuccess else StatusWarning)
                                    }
                                    Text(
                                        text = "বুকিং #${pay.bookingId.takeLast(8)} • ${BengaliFormatters.formatTaka(pay.amount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChampagneBright
                                    )
                                    if (pay.status == "INITIATED") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            LiquidPrimaryButton(
                                                text = "ভেরিফাই ও সম্পন্ন",
                                                onClick = { onVerifyPayment(pay, true) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            LiquidSecondaryButton(
                                                text = "ব্যর্থ",
                                                onClick = { onVerifyPayment(pay, false) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("গ্রাহক তালিকা ও বিজ্ঞপ্তি", style = MaterialTheme.typography.titleMedium, color = ChampagneBright)
                    }
                    items(users, key = { it.userId }) { user ->
                        LiquidGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, style = MaterialTheme.typography.titleMedium, color = TextPrimaryLight)
                                    Text(user.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLight)
                                }
                                IconButton(onClick = { notifTargetUser = user }) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = "বিজ্ঞপ্তি পাঠান",
                                        tint = ChampagneBright
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit or Create Package Dialog (with Photo Picker!)
    val packageDialogTarget = editingPackage ?: if (showNewPackageDialog) {
        EventPackage(
            categoryId = categories.firstOrNull()?.id ?: "cat_wedding",
            categoryName = categories.firstOrNull()?.name ?: "বিয়ে ও বিবাহ",
            imageKey = "img_hero_wedding",
            guestCapacity = "২০০ - ৩০০ জন"
        )
    } else null

    packageDialogTarget?.let { pkg ->
        PackageEditorDialog(
            initial = pkg,
            categories = categories,
            onDismiss = {
                editingPackage = null
                showNewPackageDialog = false
            },
            onSave = { updated ->
                onSavePackage(updated)
                editingPackage = null
                showNewPackageDialog = false
            }
        )
    }

    // Edit Category Dialog
    editingCategory?.let { cat ->
        var name by remember { mutableStateOf(cat.name) }
        var priceText by remember { mutableStateOf(cat.startingPrice.toString()) }
        var desc by remember { mutableStateOf(cat.description) }
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            containerColor = EmeraldDeep,
            title = { Text("ক্যাটাগরি সম্পাদনা", color = ChampagneBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("নাম") }, colors = bookingFieldColors())
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("শুরুর মূল্য (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = bookingFieldColors())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("বিবরণ") }, colors = bookingFieldColors())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveCategory(cat.copy(name = name, startingPrice = priceText.toLongOrNull() ?: cat.startingPrice, description = desc))
                    editingCategory = null
                }) { Text("সংরক্ষণ", color = ChampagneBright) }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) { Text("বাতিল", color = TextSecondaryLight) }
            }
        )
    }

    // New Offer Dialog
    if (showNewOfferDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var percentText by remember { mutableStateOf("10") }
        var code by remember { mutableStateOf("SWOPNO10") }
        var validUntil by remember { mutableStateOf("৩১ জানুয়ারি, ২০২৭") }
        AlertDialog(
            onDismissRequest = { showNewOfferDialog = false },
            containerColor = EmeraldDeep,
            title = { Text("নতুন বিশেষ অফার", color = ChampagneBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("অফারের শিরোনাম") }, colors = bookingFieldColors())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("বিবরণ") }, colors = bookingFieldColors())
                    OutlinedTextField(value = percentText, onValueChange = { percentText = it }, label = { Text("ছাড় (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = bookingFieldColors())
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("প্রোমো কোড") }, colors = bookingFieldColors())
                    OutlinedTextField(value = validUntil, onValueChange = { validUntil = it }, label = { Text("মেয়াদ") }, colors = bookingFieldColors())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && code.isNotBlank()) {
                        onSaveOffer(
                            SpecialOffer(
                                title = title,
                                description = desc.ifBlank { title },
                                discountPercent = percentText.toIntOrNull() ?: 10,
                                promoCode = code,
                                validUntil = validUntil
                            )
                        )
                        showNewOfferDialog = false
                    }
                }) { Text("সংরক্ষণ", color = ChampagneBright) }
            },
            dismissButton = {
                TextButton(onClick = { showNewOfferDialog = false }) { Text("বাতিল", color = TextSecondaryLight) }
            }
        )
    }

    // New Event Dialog
    if (showNewEventDialog) {
        var title by remember { mutableStateOf("") }
        var venue by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("২৫ ডিসেম্বর, ২০২৬") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewEventDialog = false },
            containerColor = EmeraldDeep,
            title = { Text("নতুন ইভেন্ট যুক্ত করুন", color = ChampagneBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("ইভেন্টের নাম") }, colors = bookingFieldColors())
                    OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("ভেন্যু") }, colors = bookingFieldColors())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("তারিখ") }, colors = bookingFieldColors())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("বিবরণ") }, colors = bookingFieldColors())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cat = categories.firstOrNull()
                    if (title.isNotBlank() && venue.isNotBlank() && cat != null) {
                        onSaveEvent(
                            EventItem(
                                title = title,
                                categoryId = cat.id,
                                categoryName = cat.name,
                                eventDate = date,
                                venue = venue,
                                description = desc.ifBlank { title },
                                imageKey = cat.imageKey,
                                startingPrice = cat.startingPrice,
                                upcoming = true
                            )
                        )
                        showNewEventDialog = false
                    }
                }) { Text("সংরক্ষণ", color = ChampagneBright) }
            },
            dismissButton = {
                TextButton(onClick = { showNewEventDialog = false }) { Text("বাতিল", color = TextSecondaryLight) }
            }
        )
    }

    // Send Customer Notification Dialog
    notifTargetUser?.let { target ->
        var title by remember { mutableStateOf("স্বপ্ন ইভেন্ট আপডেট") }
        var message by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { notifTargetUser = null },
            containerColor = EmeraldDeep,
            title = { Text("${target.name}-কে বিজ্ঞপ্তি পাঠান", color = ChampagneBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("শিরোনাম") }, colors = bookingFieldColors())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("বার্তা লিখুন") }, minLines = 2, colors = bookingFieldColors())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (message.isNotBlank()) {
                        onSendNotification(target.userId, title, message)
                        notifTargetUser = null
                    }
                }) { Text("পাঠান", color = ChampagneBright) }
            },
            dismissButton = {
                TextButton(onClick = { notifTargetUser = null }) { Text("বাতিল", color = TextSecondaryLight) }
            }
        )
    }
}

@Composable
private fun PackageEditorDialog(
    initial: EventPackage,
    categories: List<EventCategory>,
    onDismiss: () -> Unit,
    onSave: (EventPackage) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var priceText by remember { mutableStateOf(if (initial.price > 0) initial.price.toString() else "50000") }
    var capacity by remember { mutableStateOf(initial.guestCapacity) }
    var desc by remember { mutableStateOf(initial.description) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl ?: "") }
    var selectedCategory by remember {
        mutableStateOf(categories.firstOrNull { it.id == initial.categoryId } ?: categories.firstOrNull())
    }

    // Zero-permission Android Photo Picker per Play Policy!
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUrl = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EmeraldDeep,
        title = {
            Text(
                text = if (initial.id.isBlank()) "নতুন প্যাকেজ" else "প্যাকেজ সম্পাদনা",
                color = ChampagneBright
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategory?.id == cat.id,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = EmeraldDeepest
                            )
                        )
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("প্যাকেজের নাম") }, colors = bookingFieldColors())
                OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("মূল্য (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = bookingFieldColors())
                OutlinedTextField(value = capacity, onValueChange = { capacity = it }, label = { Text("অতিথি ধারণক্ষমতা") }, colors = bookingFieldColors())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("বিবরণ") }, colors = bookingFieldColors())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("ছবির লিংক (ঐচ্ছিক)") }, colors = bookingFieldColors())
                LiquidSecondaryButton(
                    text = "গ্যালারি থেকে ছবি নির্বাচন করুন",
                    icon = Icons.Rounded.Image,
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cat = selectedCategory
                if (name.isNotBlank() && cat != null) {
                    onSave(
                        initial.copy(
                            categoryId = cat.id,
                            categoryName = cat.name,
                            name = name,
                            price = priceText.toLongOrNull() ?: initial.price,
                            guestCapacity = capacity.ifBlank { "২০০ জন" },
                            description = desc.ifBlank { name },
                            imageKey = cat.imageKey,
                            imageUrl = imageUrl.trim().ifBlank { null },
                            features = initial.features.ifEmpty { listOf("সম্পূর্ণ মঞ্চ ও লাইটিং", "পেশাদার সমন্বয়ক দল") }
                        )
                    )
                }
            }) { Text("সংরক্ষণ", color = ChampagneBright) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = TextSecondaryLight) }
        }
    )
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextSecondaryLight, maxLines = 1)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
