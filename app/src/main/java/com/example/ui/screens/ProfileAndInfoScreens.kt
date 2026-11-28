package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AppNotification
import com.example.data.model.UserProfile
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldRich
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters

enum class InfoPageType { CONTACT, PRIVACY, TERMS }

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    fallbackEmail: String,
    fallbackName: String,
    fallbackPhotoUrl: String?,
    isAdmin: Boolean,
    unreadNotificationsCount: Int,
    pendingPaymentsCount: Int,
    onUpdateProfile: (name: String, phone: String, address: String) -> Unit,
    onOpenPaymentHistory: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenInfoPage: (InfoPageType) -> Unit,
    onSignOut: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val displayName = userProfile?.name?.ifBlank { null } ?: fallbackName
    val displayEmail = userProfile?.email?.ifBlank { null } ?: fallbackEmail
    val displayPhoto = userProfile?.photoUrl?.ifBlank { null } ?: fallbackPhotoUrl

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "প্রোফাইল ও অ্যাকাউন্ট",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneBright
                )
            }

            // User Identity Card
            item {
                LiquidGlassCard(elevated = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, ChampagneGold, CircleShape)
                                    .background(EmeraldRich),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!displayPhoto.isNullOrBlank()) {
                                    AsyncImage(
                                        model = displayPhoto,
                                        contentDescription = "ব্যবহারকারীর ছবি",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = displayName.firstOrNull()?.toString() ?: "স",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ChampagneBright
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryLight
                                )
                                Text(
                                    text = displayEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                                Spacer(Modifier.height(4.dp))
                                StatusPillBadge(
                                    text = if (isAdmin) "অনুমোদিত অ্যাডমিন" else "নিবন্ধিত গ্রাহক",
                                    color = if (isAdmin) ChampagneBright else StatusSuccess
                                )
                            }
                            IconButton(onClick = { showEditDialog = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "তথ্য সম্পাদনা",
                                    tint = ChampagneBright
                                )
                            }
                        }

                        if (!userProfile?.phone.isNullOrBlank() || !userProfile?.address.isNullOrBlank()) {
                            HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.3f))
                            userProfile?.phone?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = "মোবাইল: $it",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimaryLight
                                )
                            }
                            userProfile?.address?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = "ঠিকানা: $it",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                            }
                        }
                    }
                }
            }

            // Admin Dashboard Access (ONLY for authorized Administrators)
            if (isAdmin) {
                item {
                    LiquidGlassCard(
                        elevated = true,
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_admin_dashboard_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = ChampagneBright,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "অ্যাডমিন ড্যাশবোর্ড",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneBright
                                    )
                                    Text(
                                        text = "বুকিং অনুমোদন, প্যাকেজ, অফার ও আয় ব্যবস্থাপনা",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ChampagneBright
                            )
                        }
                    }
                }
            }

            // App Utilities & Menu
            item {
                LiquidGlassCard(contentPadding = PaddingValues(6.dp)) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.Payments,
                            title = "পেমেন্ট ও ডিজিটাল রসিদ",
                            badge = if (pendingPaymentsCount > 0) {
                                "${BengaliFormatters.toBengaliDigits(pendingPaymentsCount)} বকেয়া"
                            } else null,
                            onClick = onOpenPaymentHistory
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.2f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.Notifications,
                            title = "বুকিং ও পেমেন্ট বিজ্ঞপ্তি",
                            badge = if (unreadNotificationsCount > 0) {
                                "${BengaliFormatters.toBengaliDigits(unreadNotificationsCount)} নতুন"
                            } else null,
                            onClick = onOpenNotifications
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.2f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.PhotoLibrary,
                            title = "ইভেন্ট গ্যালারি ও শোকেস",
                            onClick = onOpenGallery
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.2f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.CompareArrows,
                            title = "প্যাকেজ তুলনা",
                            onClick = onOpenCompare
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.2f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.SupportAgent,
                            title = "যোগাযোগ ও সহায়তা",
                            onClick = { onOpenInfoPage(InfoPageType.CONTACT) }
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.2f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.PrivacyTip,
                            title = "গোপনীয়তা নীতি",
                            onClick = { onOpenInfoPage(InfoPageType.PRIVACY) }
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.2f))
                        ProfileMenuRow(
                            icon = Icons.Rounded.Description,
                            title = "শর্তাবলি ও নীতিমালা",
                            onClick = { onOpenInfoPage(InfoPageType.TERMS) }
                        )
                    }
                }
            }

            item {
                LiquidSecondaryButton(
                    text = "নিরাপদ লগআউট করুন",
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = onSignOut,
                    testTag = "logout_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var phoneInput by remember { mutableStateOf(userProfile?.phone ?: "") }
        var addressInput by remember { mutableStateOf(userProfile?.address ?: "") }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = EmeraldDeep,
            title = { Text("প্রোফাইল সম্পাদনা", color = ChampagneBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("আপনার নাম") },
                        colors = bookingFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("মোবাইল নম্বর") },
                        colors = bookingFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        label = { Text("ঠিকানা") },
                        colors = bookingFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(nameInput, phoneInput, addressInput)
                    showEditDialog = false
                }) {
                    Text("সংরক্ষণ করুন", color = ChampagneBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("বাতিল", color = TextSecondaryLight)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ChampagneBright,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimaryLight
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (badge != null) {
                StatusPillBadge(text = badge, color = StatusDanger)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondaryLight
            )
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = ChampagneBright
                        )
                    }
                    Text(
                        text = "বিজ্ঞপ্তি কেন্দ্র",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChampagneBright
                    )
                }
            }

            if (notifications.isEmpty()) {
                item {
                    GlassEmptyState(
                        icon = Icons.Rounded.Notifications,
                        title = "কোনো নতুন বিজ্ঞপ্তি নেই",
                        subtitle = "বুকিং ও পেমেন্ট আপডেট এখানে দেখতে পাবেন।"
                    )
                }
            } else {
                items(notifications, key = { it.id }) { notif ->
                    LiquidGlassCard(
                        elevated = !notif.read,
                        onClick = { if (!notif.read) onMarkRead(notif.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (notif.read) TextPrimaryLight else ChampagneBright
                                )
                                if (!notif.read) {
                                    StatusPillBadge(text = "নতুন", color = ChampagneBright)
                                }
                            }
                            Text(
                                text = notif.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                            Text(
                                text = BengaliFormatters.formatBengaliDate(notif.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoPolicyScreen(
    type: InfoPageType,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val title = when (type) {
        InfoPageType.CONTACT -> "যোগাযোগ ও সহায়তা"
        InfoPageType.PRIVACY -> "গোপনীয়তা নীতি"
        InfoPageType.TERMS -> "শর্তাবলি ও নীতিমালা"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = ChampagneBright
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChampagneBright
                    )
                }
            }

            item {
                LiquidGlassCard(elevated = true) {
                    when (type) {
                        InfoPageType.CONTACT -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট কাস্টমার কেয়ার",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneBright
                                )
                                ContactRow(Icons.Rounded.Call, "হটলাইন: +৮৮০ ১৭০০-০০০০০০ (সকাল ৯টা - রাত ১০টা)")
                                ContactRow(Icons.Rounded.Email, "ইমেইল: support@swopnoevents.com")
                                ContactRow(Icons.Rounded.LocationOn, "প্রধান কার্যালয়: হাউস ২৪, রোড ১১, বনানী, ঢাকা-১২১৩")
                                Text(
                                    text = "যেকোনো জরুরি বুকিং পরিবর্তন, কাস্টম প্যাকেজ আলোচনা বা পেমেন্ট সহায়তার জন্য আমাদের সাথে সরাসরি যোগাযোগ করুন।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                            }
                        }

                        InfoPageType.PRIVACY -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "তথ্য সুরক্ষা ও গোপনীয়তা",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneBright
                                )
                                Text(
                                    text = "১. আমরা শুধুমাত্র আপনার Google অ্যাকাউন্টের নাম, ইমেইল এবং প্রোফাইল ছবি বুকিং সমন্বয়ের জন্য ব্যবহার করি।\n\n২. আপনার ব্যক্তিগত বুকিং ও বিজ্ঞপ্তির তথ্য শুধুমাত্র আপনার নিজের অ্যাকাউন্ট এবং অনুমোদিত ইভেন্ট প্রশাসকদের জন্য সীমাবদ্ধ থাকে।\n\n৩. আমরা কখনোই আপনার কোনো কার্ড নম্বর, মোবাইল ব্যাংকিং পিন বা গোপন পাসওয়ার্ড সংগ্রহ বা সংরক্ষণ করি না। সকল পেমেন্ট SSLCOMMERZ-এর সুরক্ষিত গেটওয়েতে সম্পন্ন হয়।",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimaryLight
                                )
                            }
                        }

                        InfoPageType.TERMS -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "বুকিং ও বাতিল নীতিমালা",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneBright
                                )
                                Text(
                                    text = "১. বুকিং জমা দেওয়ার পর অ্যাডমিন টিম তারিখ ও ভেন্যু যাচাই করে বুকিং অনুমোদন করবেন।\n\n২. বুকিং অনুমোদিত হলে SSLCOMMERZ-এর মাধ্যমে নির্ধারিত ফি পরিশোধ করে ডিজিটাল রসিদ সংগ্রহ করতে হবে।\n\n৩. পেমেন্ট সম্পন্ন হওয়ার আগে গ্রাহক যেকোনো সময় অ্যাপ থেকেই বুকিং বাতিল করতে পারবেন। পেমেন্ট সম্পন্ন হওয়ার পর বাতিলের ক্ষেত্রে কাস্টমার কেয়ারের মাধ্যমে রিফান্ড নীতি প্রযোজ্য হবে।\n\n৪. প্রদত্ত প্রোমো কোড শুধুমাত্র নির্ধারিত মেয়াদ ও ক্যাটাগরিতে কার্যকর হবে।",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimaryLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge, color = TextPrimaryLight)
    }
}
