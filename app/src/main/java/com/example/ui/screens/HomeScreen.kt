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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.PaymentStatus
import com.example.data.model.PopularService
import com.example.data.model.PromoBanner
import com.example.data.model.SpecialOffer
import com.example.data.model.SwopnoCatalogDefaults
import com.example.data.model.UserProfile
import com.example.ui.components.PackageGlassCard
import com.example.ui.components.SwopnoBrandEmblem
import com.example.ui.components.SwopnoEventImage
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldRich
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassSectionHeader
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.LiquidSkeletonCard
import com.example.ui.theme.LocalSwopnoDarkTheme
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    isAdmin: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    banners: List<PromoBanner>,
    categories: List<EventCategory>,
    packages: List<EventPackage>,
    events: List<EventItem>,
    offers: List<SpecialOffer>,
    favorites: List<FavoriteItem>,
    notifications: List<AppNotification>,
    userBookings: List<Booking>,
    adminBookings: List<Booking>,
    pendingPaymentsCount: Int,
    comparePackageIds: List<String>,
    isCatalogLoading: Boolean,
    catalogError: String?,
    onRetrySync: () -> Unit,
    onQuickBook: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onBookPackage: (EventPackage) -> Unit,
    onSelectService: (PopularService) -> Unit,
    onApplyOffer: (SpecialOffer) -> Unit,
    onToggleFavoritePackage: (EventPackage, Boolean) -> Unit,
    onToggleComparePackage: (String) -> Unit,
    onOpenBookingHistory: () -> Unit,
    onPayBooking: (Booking) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPaymentHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenCompare: () -> Unit,
    onSeeAllCategories: () -> Unit
) {
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet
    val unreadCount = notifications.count { !it.read }
    val favoriteIds = favorites.map { it.itemId }.toSet()
    var previewPkg by remember { mutableStateOf<EventPackage?>(null) }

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

    val activeUpcomingBooking = remember(userBookings) {
        userBookings.firstOrNull {
            it.bookingStatusEnum in listOf(
                BookingStatus.PENDING,
                BookingStatus.APPROVED,
                BookingStatus.PAYMENT_PENDING,
                BookingStatus.PAID
            )
        }
    }

    val activeBanners = remember(banners) {
        banners.ifEmpty { SwopnoCatalogDefaults.banners }
    }
    val pagerState = rememberPagerState(pageCount = { activeBanners.size })

    LaunchedEffect(activeBanners.size) {
        if (activeBanners.size > 1) {
            while (true) {
                delay(5500L)
                if (!pagerState.isScrollInProgress) {
                    val next = (pagerState.currentPage + 1) % activeBanners.size
                    pagerState.animateScrollToPage(next)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 126.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Branded Luxury Header + Cloud Sync Indicator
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
                        SwopnoBrandEmblem(
                            size = 48.dp,
                            borderWidth = 1.5.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (catalogError == null) StatusSuccess else StatusWarning)
                                )
                                Text(
                                    text = "স্বাগতম, ${userProfile?.name?.ifBlank { "সম্মানিত অতিথি" } ?: "সম্মানিত অতিথি"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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
                                .background(if (isDark) GlassSurfaceDark else Color.White.copy(alpha = 0.9f))
                                .border(1.dp, ChampagneGold.copy(alpha = 0.55f), CircleShape)
                                .clickable(onClick = onOpenNotifications)
                                .testTag("home_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "বিজ্ঞপ্তি",
                                tint = accentColor,
                                modifier = Modifier.size(21.dp)
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(StatusDanger)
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

            // 2. Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "অনুষ্ঠান, প্যাকেজ বা ভেন্যু খুঁজুন...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "খুঁজুন",
                            tint = accentColor
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "মুছুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) GlassSurfaceDark else Color.White,
                        unfocusedContainerColor = if (isDark) GlassSurfaceDark.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.9f),
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = GlassBorderLight.copy(alpha = 0.5f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = ChampagneGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }

            // Error Retry Card (when network/Firestore fails)
            if (catalogError != null) {
                item {
                    LiquidGlassCard(elevated = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ক্লাউড সিঙ্ক সমস্যা",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StatusWarning
                                )
                                Text(
                                    text = catalogError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            LiquidSecondaryButton(
                                text = "পুনরায় চেষ্টা",
                                icon = Icons.Rounded.Refresh,
                                onClick = onRetrySync
                            )
                        }
                    }
                }
            }

            // 3. Admin Statistics Banner (Visible only to verified Administrators)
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
                                        tint = accentColor
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "অ্যাডমিন বুকিং পরিসংখ্যান",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accentColor
                                    )
                                }
                                StatusPillBadge(text = "ড্যাশবোর্ড →", color = accentColor)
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

            // 4. Large Cinematic Promotional Banner Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val banner = activeBanners[page]
                        LiquidGlassCard(
                            elevated = true,
                            contentPadding = PaddingValues(0.dp),
                            onClick = {
                                if (!banner.categoryId.isNullOrBlank()) {
                                    onCategoryClick(banner.categoryId)
                                } else {
                                    onQuickBook()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(228.dp)
                            ) {
                                SwopnoEventImage(
                                    imageKey = banner.imageKey,
                                    imageUrl = banner.imageUrl,
                                    contentDescription = banner.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    EmeraldDeepest.copy(alpha = 0.16f),
                                                    EmeraldDeepest.copy(alpha = 0.55f),
                                                    EmeraldDeepest.copy(alpha = 0.94f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPillBadge(
                                            text = banner.badgeText.ifBlank { "বিশেষ আয়োজন" },
                                            color = ChampagneBright
                                        )
                                        if (!banner.promoCode.isNullOrBlank()) {
                                            StatusPillBadge(
                                                text = "কোড: ${banner.promoCode}",
                                                color = StatusSuccess
                                            )
                                        }
                                    }
                                    Text(
                                        text = banner.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = banner.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Carousel Indicators + Quick Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(activeBanners.size) { idx ->
                                val selected = pagerState.currentPage == idx
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (selected) 22.dp else 7.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            if (selected) ChampagneGold else ChampagneGold.copy(alpha = 0.3f)
                                        )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidSecondaryButton(
                                text = "গ্যালারি",
                                icon = Icons.Rounded.PhotoLibrary,
                                onClick = onOpenGallery
                            )
                            LiquidSecondaryButton(
                                text = "তুলনা",
                                icon = Icons.Rounded.CompareArrows,
                                onClick = onOpenCompare
                            )
                        }
                    }
                }
            }

            // 5. Upcoming Customer Booking Card
            if (activeUpcomingBooking != null) {
                item {
                    val statusEnum = activeUpcomingBooking.bookingStatusEnum
                    val payEnum = activeUpcomingBooking.paymentStatusEnum
                    val stageIdx = BengaliFormatters.bookingStageIndex(statusEnum)
                    LiquidGlassCard(
                        elevated = true,
                        onClick = onOpenBookingHistory,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "আপনার আসন্ন আয়োজন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accentColor
                                    )
                                }
                                StatusPillBadge(
                                    text = BengaliFormatters.bookingStatusLabel(statusEnum),
                                    color = BengaliFormatters.bookingStatusColor(statusEnum)
                                )
                            }
                            Text(
                                text = "${activeUpcomingBooking.categoryName} • ${activeUpcomingBooking.packageName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${activeUpcomingBooking.eventDate} • ${activeUpcomingBooking.location}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            // Mini 4-step progress strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                repeat(4) { step ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(
                                                if (step <= stageIdx) ChampagneGold
                                                else ChampagneGold.copy(alpha = 0.22f)
                                            )
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = BengaliFormatters.formatTaka(activeUpcomingBooking.totalAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                                if (payEnum != PaymentStatus.PAID && statusEnum != BookingStatus.CANCELLED) {
                                    LiquidPrimaryButton(
                                        text = "পেমেন্ট করুন",
                                        icon = Icons.Rounded.Payments,
                                        onClick = { onPayBooking(activeUpcomingBooking) }
                                    )
                                } else {
                                    Text(
                                        text = "বিস্তারিত দেখুন →",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pending Payment Quick Banner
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
                                    tint = accentColor
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${BengaliFormatters.toBengaliDigits(pendingPaymentsCount)}টি বুকিংয়ের পেমেন্ট বাকি",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accentColor
                                    )
                                    Text(
                                        text = "বিকাশ, নগদ, রকেট বা কার্ডে নিরাপদ পেমেন্ট করুন",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPillBadge(text = "পেমেন্ট →", color = StatusWarning)
                        }
                    }
                }
            }

            // Comparison Strip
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
                                    tint = accentColor
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "${BengaliFormatters.toBengaliDigits(comparePackageIds.size)}টি প্যাকেজ তুলনার জন্য নির্বাচিত",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "তুলনা দেখুন →",
                                style = MaterialTheme.typography.labelLarge,
                                color = accentColor
                            )
                        }
                    }
                }
            }

            // 6. Popular Services Strip
            item {
                GlassSectionHeader(title = "জনপ্রিয় সার্ভিসসমূহ")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(SwopnoCatalogDefaults.popularServices, key = { it.id }) { srv ->
                        LiquidGlassCard(
                            onClick = { onSelectService(srv) },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.width(156.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(88.dp)
                                ) {
                                    SwopnoEventImage(
                                        imageKey = srv.imageKey,
                                        contentDescription = srv.title,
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
                                }
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = srv.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = srv.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Popular Event Categories
            item {
                GlassSectionHeader(
                    title = "জনপ্রিয় অনুষ্ঠানের ধরন",
                    actionText = "সব দেখুন",
                    onAction = onSeeAllCategories
                )
            }
            if (isCatalogLoading && categories.isEmpty()) {
                item {
                    LiquidSkeletonCard()
                }
            } else {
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
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = cat.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 8. Special Offers (One-Tap Promo Apply)
            if (offers.isNotEmpty()) {
                item {
                    GlassSectionHeader(title = "বিশেষ অফার ও ছাড়")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(offers, key = { it.id }) { offer ->
                            LiquidGlassCard(
                                modifier = Modifier.width(284.dp),
                                elevated = true,
                                onClick = { onApplyOffer(offer) }
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPillBadge(
                                            text = "${BengaliFormatters.toBengaliDigits(offer.discountPercent)}% ছাড়",
                                            color = accentColor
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
                                                color = accentColor
                                            )
                                        }
                                    }
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = offer.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "মেয়াদ: ${offer.validUntil}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold
                                        )
                                        Text(
                                            text = "ব্যবহার করুন →",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 9. Upcoming Events Showcase
            if (filteredEvents.isNotEmpty()) {
                item {
                    GlassSectionHeader(
                        title = "আসন্ন ও বিশেষ আয়োজন",
                        actionText = "গ্যালারি",
                        onAction = onOpenGallery
                    )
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
                                            color = MaterialTheme.colorScheme.onSurface,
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
                                                color = accentColor
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocationOn,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = event.venue,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

            // 10. Featured Packages (with Quick Preview Bottom Sheet)
            item {
                GlassSectionHeader(
                    title = if (normalizedQuery.isEmpty()) "ফিচার্ড প্যাকেজসমূহ" else "খোঁজার ফলাফল",
                    actionText = "তুলনা করুন",
                    onAction = onOpenCompare
                )
            }

            if (isCatalogLoading && filteredPackages.isEmpty()) {
                items(2) {
                    LiquidSkeletonCard()
                }
            } else {
                items(filteredPackages, key = { it.id }) { pkg ->
                    PackageGlassCard(
                        pkg = pkg,
                        isFavorite = favoriteIds.contains(pkg.id),
                        isCompared = comparePackageIds.contains(pkg.id),
                        onToggleFavorite = { onToggleFavoritePackage(pkg, favoriteIds.contains(pkg.id)) },
                        onToggleCompare = { onToggleComparePackage(pkg.id) },
                        onBookClick = { onBookPackage(pkg) },
                        onPreviewClick = { previewPkg = pkg }
                    )
                }
            }

            // 11. Recent Activity Feed
            if (userBookings.isNotEmpty() || notifications.isNotEmpty()) {
                item {
                    GlassSectionHeader(
                        title = "সাম্প্রতিক কার্যক্রম",
                        actionText = "সব বুকিং",
                        onAction = onOpenBookingHistory
                    )
                }
                item {
                    LiquidGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            userBookings.take(2).forEach { bk ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenBookingHistory),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EventNote,
                                            contentDescription = null,
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "${bk.categoryName} • ${bk.packageName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${bk.eventDate} • ${BengaliFormatters.formatTaka(bk.totalAmount)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusPillBadge(
                                        text = BengaliFormatters.bookingStatusLabel(bk.bookingStatusEnum),
                                        color = BengaliFormatters.bookingStatusColor(bk.bookingStatusEnum)
                                    )
                                }
                            }
                            notifications.take(2).forEach { ntf ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenNotifications),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Timeline,
                                            contentDescription = null,
                                            tint = StatusInfo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = ntf.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = ntf.message,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        }
    }

    previewPkg?.let { pkg ->
        PackageQuickPreviewSheet(
            pkg = pkg,
            isFavorite = favoriteIds.contains(pkg.id),
            isCompared = comparePackageIds.contains(pkg.id),
            onDismiss = { previewPkg = null },
            onToggleFavorite = { onToggleFavoritePackage(pkg, favoriteIds.contains(pkg.id)) },
            onToggleCompare = { onToggleComparePackage(pkg.id) },
            onBookClick = {
                previewPkg = null
                onBookPackage(pkg)
            }
        )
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
            .background(EmeraldDeepest.copy(alpha = 0.72f))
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
