package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EventCategory
import com.example.data.model.EventItem
import com.example.data.model.EventPackage
import com.example.data.model.FavoriteItem
import com.example.data.model.SpecialOffer
import com.example.data.model.UserProfile
import com.example.ui.components.PackageGlassCard
import com.example.ui.components.SwopnoEventImage
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldRich
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSectionHeader
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    isAdmin: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    categories: List<EventCategory>,
    packages: List<EventPackage>,
    events: List<EventItem>,
    offers: List<SpecialOffer>,
    favorites: List<FavoriteItem>,
    notifications: List<AppNotification>,
    adminBookings: List<Booking>,
    pendingPaymentsCount: Int,
    comparePackageIds: List<String>,
    onQuickBook: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onBookPackage: (EventPackage) -> Unit,
    onToggleFavoritePackage: (EventPackage, Boolean) -> Unit,
    onToggleComparePackage: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPaymentHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenCompare: () -> Unit,
    onSeeAllCategories: () -> Unit
) {
    val unreadCount = notifications.count { !it.read }
    val favoriteIds = favorites.map { it.itemId }.toSet()

    val normalizedQuery = searchQuery.trim()
    val filteredPackages = if (normalizedQuery.isEmpty()) {
        packages.filter { it.featured }.ifEmpty { packages.take(4) }
    } else {
        packages.filter {
            it.name.contains(normalizedQuery, ignoreCase = true) ||
                it.categoryName.contains(normalizedQuery, ignoreCase = true) ||
                it.description.contains(normalizedQuery, ignoreCase = true)
        }
    }
    val filteredEvents = if (normalizedQuery.isEmpty()) {
        events.filter { it.upcoming }.ifEmpty { events }
    } else {
        events.filter {
            it.title.contains(normalizedQuery, ignoreCase = true) ||
                it.categoryName.contains(normalizedQuery, ignoreCase = true) ||
                it.venue.contains(normalizedQuery, ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Brand & User Avatar Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_swopno_foreground),
                            contentDescription = "স্বপ্ন লোগো",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(1.2.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "স্বাগতম, ${userProfile?.name?.ifBlank { "সম্মানিত অতিথি" } ?: "সম্মানিত অতিথি"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GlassSurfaceDark)
                                .border(1.dp, GlassBorderLight, CircleShape)
                                .clickable(onClick = onOpenNotifications)
                                .testTag("home_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "বিজ্ঞপ্তি",
                                tint = ChampagneBright,
                                modifier = Modifier.size(21.dp)
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444))
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(1.3.dp, ChampagneGold, CircleShape)
                                .clickable(onClick = onOpenProfile)
                                .testTag("home_profile_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!userProfile?.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = userProfile?.photoUrl,
                                    contentDescription = "প্রোফাইল ছবি",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(EmeraldRich),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (userProfile?.name?.firstOrNull() ?: 'স').toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "অনুষ্ঠান, প্যাকেজ বা ভেন্যু খুঁজুন...",
                            color = TextSecondaryLight.copy(alpha = 0.75f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "খুঁজুন",
                            tint = ChampagneBright
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "মুছুন",
                                    tint = TextSecondaryLight
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GlassSurfaceDark,
                        unfocusedContainerColor = GlassSurfaceDark.copy(alpha = 0.78f),
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = GlassBorderLight.copy(alpha = 0.5f),
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        cursorColor = ChampagneBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }

            // Admin Statistics Banner (Visible only to verified Administrators)
            if (isAdmin) {
                item {
                    val totalBookings = adminBookings.size
                    val pendingCount = adminBookings.count { it.bookingStatusEnum == BookingStatus.PENDING }
                    val paidRevenue = adminBookings
                        .filter { it.paymentStatus == "PAID" }
                        .sumOf { it.totalAmount }

                    LiquidGlassCard(
                        elevated = true,
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_admin_stats_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = ChampagneBright
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "অ্যাডমিন বুকিং পরিসংখ্যান",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneBright
                                    )
                                }
                                StatusPillBadge(text = "ড্যাশবোর্ড →", color = ChampagneBright)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniAdminStat(
                                    label = "মোট বুকিং",
                                    value = BengaliFormatters.toBengaliDigits(totalBookings),
                                    color = TextPrimaryLight,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniAdminStat(
                                    label = "অপেক্ষমাণ",
                                    value = BengaliFormatters.toBengaliDigits(pendingCount),
                                    color = StatusWarning,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniAdminStat(
                                    label = "মোট আয়",
                                    value = BengaliFormatters.formatTaka(paidRevenue),
                                    color = StatusSuccess,
                                    modifier = Modifier.weight(1.3f)
                                )
                            }
                        }
                    }
                }
            }

            // Hero Luxury Banner + Quick Booking CTA
            item {
                LiquidGlassCard(
                    elevated = true,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_wedding),
                            contentDescription = "স্বপ্ন ইভেন্ট লাক্সারি আয়োজন",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            EmeraldDeepest.copy(alpha = 0.25f),
                                            EmeraldDeepest.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            StatusPillBadge(
                                text = "প্রিমিয়াম ইভেন্ট পার্টনার",
                                color = ChampagneBright
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "আপনার প্রতিটি আয়োজন,\nআমাদের স্বপ্নের ছোঁয়ায়।",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidPrimaryButton(
                                    text = "দ্রুত বুকিং করুন",
                                    icon = Icons.Rounded.EventNote,
                                    onClick = onQuickBook,
                                    testTag = "quick_booking_button"
                                )
                                LiquidSecondaryButton(
                                    text = "গ্যালারি",
                                    icon = Icons.Rounded.PhotoLibrary,
                                    onClick = onOpenGallery
                                )
                            }
                        }
                    }
                }
            }

            // Pending Payment Quick Banner (when user has unpaid bookings)
            if (pendingPaymentsCount > 0) {
                item {
                    LiquidGlassCard(
                        elevated = true,
                        onClick = onOpenPaymentHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_pending_payment_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = ChampagneBright
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${BengaliFormatters.toBengaliDigits(pendingPaymentsCount)}টি বুকিংয়ের পেমেন্ট বাকি",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneBright
                                    )
                                    Text(
                                        text = "বিকাশ, নগদ, রকেট বা কার্ডে নিরাপদ পেমেন্ট করুন",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight
                                    )
                                }
                            }
                            StatusPillBadge(text = "পেমেন্ট →", color = StatusWarning)
                        }
                    }
                }
            }

            // Quick Utility Strip (Comparison badge if selected)
            item {
                AnimatedVisibility(visible = comparePackageIds.isNotEmpty()) {
                    LiquidGlassCard(
                        onClick = onOpenCompare,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CompareArrows,
                                    contentDescription = null,
                                    tint = ChampagneBright
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "${BengaliFormatters.toBengaliDigits(comparePackageIds.size)}টি প্যাকেজ তুলনার জন্য নির্বাচিত",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimaryLight
                                )
                            }
                            Text(
                                text = "তুলনা দেখুন →",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneBright
                            )
                        }
                    }
                }
            }

            // Special Offers
            if (offers.isNotEmpty()) {
                item {
                    GlassSectionHeader(title = "বিশেষ অফার ও ছাড়")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(offers, key = { it.id }) { offer ->
                            LiquidGlassCard(
                                modifier = Modifier.width(280.dp),
                                elevated = true
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPillBadge(
                                            text = "${BengaliFormatters.toBengaliDigits(offer.discountPercent)}% ছাড়",
                                            color = ChampagneBright
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalOffer,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = offer.promoCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = ChampagneBright
                                            )
                                        }
                                    }
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = offer.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "মেয়াদ: ${offer.validUntil}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Popular Event Categories
            item {
                GlassSectionHeader(
                    title = "জনপ্রিয় অনুষ্ঠানের ধরন",
                    actionText = "সব দেখুন",
                    onAction = onSeeAllCategories
                )
            }
            item {
                val popularCats = categories.filter { it.popular }.ifEmpty { categories.take(6) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(popularCats, key = { it.id }) { cat ->
                        LiquidGlassCard(
                            onClick = { onCategoryClick(cat.id) },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.width(176.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                ) {
                                    SwopnoEventImage(
                                        imageKey = cat.imageKey,
                                        imageUrl = cat.imageUrl,
                                        contentDescription = cat.name,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, EmeraldDeepest.copy(alpha = 0.85f))
                                                )
                                            )
                                    )
                                    Text(
                                        text = "শুরু ${BengaliFormatters.formatTaka(cat.startingPrice)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneBright,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    )
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimaryLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = cat.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Events
            if (filteredEvents.isNotEmpty()) {
                item {
                    GlassSectionHeader(title = "আসন্ন ও বিশেষ আয়োজন")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredEvents, key = { it.id }) { event ->
                            LiquidGlassCard(
                                onClick = { onCategoryClick(event.categoryId) },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.width(268.dp)
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(124.dp)
                                    ) {
                                        SwopnoEventImage(
                                            imageKey = event.imageKey,
                                            imageUrl = event.imageUrl,
                                            contentDescription = event.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, EmeraldDeepest.copy(alpha = 0.88f))
                                                    )
                                                )
                                        )
                                        StatusPillBadge(
                                            text = event.categoryName,
                                            color = ChampagneBright,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimaryLight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarMonth,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = event.eventDate,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ChampagneBright
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocationOn,
                                                contentDescription = null,
                                                tint = TextSecondaryLight,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = event.venue,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextSecondaryLight,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Featured Packages
            item {
                GlassSectionHeader(
                    title = if (normalizedQuery.isEmpty()) "ফিচার্ড প্যাকেজসমূহ" else "খোঁজার ফলাফল",
                    actionText = "তুলনা করুন",
                    onAction = onOpenCompare
                )
            }

            items(filteredPackages, key = { it.id }) { pkg ->
                PackageGlassCard(
                    pkg = pkg,
                    isFavorite = favoriteIds.contains(pkg.id),
                    isCompared = comparePackageIds.contains(pkg.id),
                    onToggleFavorite = { onToggleFavoritePackage(pkg, favoriteIds.contains(pkg.id)) },
                    onToggleCompare = { onToggleComparePackage(pkg.id) },
                    onBookClick = { onBookPackage(pkg) }
                )
            }
        }
    }
}

@Composable
private fun MiniAdminStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(EmeraldDeepest.copy(alpha = 0.55f))
            .padding(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
