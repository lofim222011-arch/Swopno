package com.example.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.SslCommerzChannel
import com.example.data.remote.PaymentBackendConfig
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.LocalSwopnoDarkTheme
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.StatusRefund
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.ui.viewmodel.GatewaySessionUiState
import com.example.util.BengaliFormatters

@Composable
fun PaymentGatewayScreen(
    booking: Booking,
    gatewayState: GatewaySessionUiState,
    runtimeBackendUrl: String,
    onUpdateBackendUrl: (String) -> Unit,
    onInitiatePayment: (SslCommerzChannel, Boolean) -> Unit,
    onValidateCallback: (paymentId: String, bookingId: String, tranId: String, valId: String, sandboxMode: Boolean) -> Unit,
    onCancelOrFailGateway: (paymentId: String, cancelled: Boolean) -> Unit,
    onResetGatewayState: () -> Unit,
    onOpenReceipt: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedChannel by remember { mutableStateOf(SslCommerzChannel.BKASH) }
    var sandboxMode by remember { mutableStateOf(true) }
    var showServerConfig by remember { mutableStateOf(false) }
    var backendInput by remember(runtimeBackendUrl) { mutableStateOf(runtimeBackendUrl) }
    val backendConfigured = PaymentBackendConfig.isConfigured(runtimeBackendUrl)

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
                    IconButton(onClick = {
                        onResetGatewayState()
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = ChampagneBright
                        )
                    }
                    Column {
                        Text(
                            text = "SSLCOMMERZ অনলাইন পেমেন্ট",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ChampagneBright
                        )
                        Text(
                            text = "বুকিং #${booking.id.takeLast(8)} • সুরক্ষিত পেমেন্ট গেটওয়ে",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight
                        )
                    }
                }
            }

            // Booking Summary Card
            item {
                LiquidGlassCard(elevated = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "পেমেন্ট সারসংক্ষেপ",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneBright
                            )
                            StatusPillBadge(
                                text = if (sandboxMode) "স্যান্ডবক্স টেস্ট মোড" else "লাইভ গেটওয়ে",
                                color = if (sandboxMode) StatusWarning else StatusSuccess
                            )
                        }
                        Text(
                            text = "${booking.categoryName} — ${booking.packageName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryLight
                        )
                        Text(
                            text = "${booking.eventDate} • ${booking.location}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight
                        )
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মোট প্রদেয় অর্থ",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(booking.totalAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneBright
                            )
                        }
                    }
                }
            }

            // Sandbox / Production Toggle
            item {
                LiquidGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SSLCOMMERZ স্যান্ডবক্স মোড",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = "প্রোডাকশনের আগে নিরাপদ স্যান্ডবক্স টেস্টিং চালু রাখুন",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                        }
                        Switch(
                            checked = sandboxMode,
                            onCheckedChange = { sandboxMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = EmeraldDeepest,
                                checkedTrackColor = ChampagneGold
                            )
                        )
                    }
                }
            }

            // Channel Selector (বিকাশ, নগদ, রকেট, Visa, Mastercard, Internet Banking)
            item {
                LiquidGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "পেমেন্ট মাধ্যম নির্বাচন করুন",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneBright
                        )
                        SslCommerzChannel.entries.forEach { channel ->
                            val selected = selectedChannel == channel
                            val icon = when (channel) {
                                SslCommerzChannel.BKASH,
                                SslCommerzChannel.NAGAD,
                                SslCommerzChannel.ROCKET -> Icons.Rounded.PhoneAndroid
                                SslCommerzChannel.VISA,
                                SslCommerzChannel.MASTERCARD -> Icons.Rounded.CreditCard
                                SslCommerzChannel.INTERNET_BANKING -> Icons.Rounded.AccountBalance
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selected) ChampagneGold.copy(alpha = 0.16f) else EmeraldDeepest.copy(alpha = 0.45f)
                                    )
                                    .border(
                                        width = if (selected) 1.3.dp else 0.7.dp,
                                        color = if (selected) ChampagneGold else GlassBorderLight.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedChannel = channel }
                                    .padding(14.dp),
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
                                    Column {
                                        Text(
                                            text = channel.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimaryLight
                                        )
                                        Text(
                                            text = channel.subtitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondaryLight
                                        )
                                    }
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "নির্বাচিত",
                                        tint = ChampagneBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Security Guarantee Notice
            item {
                LiquidGlassCard {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = StatusSuccess,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "নিরাপত্তা নিশ্চয়তা",
                                style = MaterialTheme.typography.titleMedium,
                                color = StatusSuccess
                            )
                            Text(
                                text = "এই অ্যাপে কোনো কার্ড নম্বর, পিন বা পাসওয়ার্ড সংরক্ষণ করা হয় না। পেমেন্ট শুধুমাত্র SSLCOMMERZ-এর এনক্রিপ্টেড গেটওয়ে ও সার্ভার-সাইড ভ্যালিডেশনের মাধ্যমে সম্পন্ন হয়।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                        }
                    }
                }
            }

            // Optional HTTPS Payment Server Configuration Card
            item {
                LiquidGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showServerConfig = !showServerConfig },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = if (backendConfigured) StatusSuccess else ChampagneGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "SSLCOMMERZ গেটওয়ে সার্ভার সংযোগ",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimaryLight
                                    )
                                    Text(
                                        text = if (backendConfigured) "HTTPS সার্ভার যুক্ত আছে" else "ট্যাপ করে HTTPS ব্যাকএন্ড URL যুক্ত করুন",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (backendConfigured) StatusSuccess else TextSecondaryLight
                                    )
                                }
                            }
                            Text(
                                text = if (showServerConfig) "লুকান" else "সেটআপ",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneBright
                            )
                        }

                        if (showServerConfig) {
                            OutlinedTextField(
                                value = backendInput,
                                onValueChange = { backendInput = it },
                                label = { Text("HTTPS পেমেন্ট ব্যাকএন্ড URL") },
                                placeholder = { Text("https://your-payment-server.run.app") },
                                singleLine = true,
                                colors = bookingFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            LiquidSecondaryButton(
                                text = "সার্ভার URL সংরক্ষণ করুন",
                                onClick = { onUpdateBackendUrl(backendInput) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Gateway State Feedback (Reactive to real-time Firestore PAID status!)
            item {
                when {
                    booking.paymentStatusEnum == PaymentStatus.PAID -> {
                        LiquidGlassCard(elevated = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = StatusSuccess)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "পেমেন্ট সফলভাবে যাচাই ও সম্পন্ন হয়েছে!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StatusSuccess
                                    )
                                }
                                Text(
                                    text = "রসিদ নম্বর: ${booking.receiptNumber ?: "SWP-RCP-${booking.id.takeLast(6)}"}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ChampagneBright
                                )
                                LiquidPrimaryButton(
                                    text = "ডিজিটাল রসিদ দেখুন",
                                    icon = Icons.Rounded.ReceiptLong,
                                    onClick = { onOpenReceipt(booking.id) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    gatewayState is GatewaySessionUiState.BackendConfigRequired -> {
                        LiquidGlassCard(elevated = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = StatusWarning)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "পেমেন্ট অনুরোধ তৈরি হয়েছে (যাচাই অপেক্ষমাণ)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StatusWarning
                                    )
                                }
                                Text(
                                    text = "বুকিং #${gatewayState.bookingId.takeLast(8)} এর জন্য '${gatewayState.channelName}' মাধ্যমে ${BengaliFormatters.formatTaka(gatewayState.amount)} পেমেন্ট অনুরোধ সংরক্ষিত হয়েছে।\nলেনদেন আইডি: ${gatewayState.tranId}\n\nSSLCOMMERZ গেটওয়ে ওয়েব পেজ খুলতে উপরে আপনার HTTPS পেমেন্ট ব্যাকএন্ড URL যুক্ত করে পুনরায় চেষ্টা করুন, অথবা অনুমোদিত অ্যাডমিন প্যানেল থেকে পেমেন্টটি ভেরিফাই সম্পন্ন করুন।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimaryLight
                                )
                                LiquidPrimaryButton(
                                    text = "পুনরায় পেমেন্ট চেষ্টা করুন",
                                    icon = Icons.Rounded.Lock,
                                    onClick = { onInitiatePayment(selectedChannel, sandboxMode) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LiquidSecondaryButton(
                                        text = "অনুরোধ বাতিল",
                                        icon = Icons.Rounded.Cancel,
                                        onClick = {
                                            onCancelOrFailGateway(gatewayState.paymentId, true)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LiquidSecondaryButton(
                                        text = "ফিরে যান",
                                        onClick = {
                                            onResetGatewayState()
                                            onBack()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    gatewayState is GatewaySessionUiState.VerifiedSuccess -> {
                        LiquidGlassCard(elevated = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = StatusSuccess)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "পেমেন্ট সফলভাবে যাচাই ও সম্পন্ন হয়েছে!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StatusSuccess
                                    )
                                }
                                Text(
                                    text = "রসিদ নম্বর: ${gatewayState.receiptNumber}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ChampagneBright
                                )
                                LiquidPrimaryButton(
                                    text = "ডিজিটাল রসিদ দেখুন",
                                    icon = Icons.Rounded.ReceiptLong,
                                    onClick = { onOpenReceipt(gatewayState.bookingId) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    gatewayState is GatewaySessionUiState.FailedOrCancelled -> {
                        LiquidGlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = gatewayState.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = StatusDanger
                                )
                                LiquidPrimaryButton(
                                    text = "আবার পেমেন্ট চেষ্টা করুন",
                                    onClick = { onInitiatePayment(selectedChannel, sandboxMode) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    else -> {
                        LiquidPrimaryButton(
                            text = "${selectedChannel.displayName} দিয়ে ${BengaliFormatters.formatTaka(booking.totalAmount)} পেমেন্ট করুন",
                            icon = Icons.Rounded.Lock,
                            isLoading = gatewayState is GatewaySessionUiState.Loading,
                            testTag = "sslcommerz_pay_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onInitiatePayment(selectedChannel, sandboxMode) }
                        )
                    }
                }
            }
        }
    }

    if (gatewayState is GatewaySessionUiState.OpenWebView) {
        SslCommerzWebViewDialog(
            gatewayUrl = gatewayState.gatewayUrl,
            onSuccessCallback = { valId ->
                onValidateCallback(
                    gatewayState.paymentId,
                    gatewayState.bookingId,
                    gatewayState.tranId,
                    valId,
                    sandboxMode
                )
            },
            onFailOrCancel = { cancelled ->
                onCancelOrFailGateway(gatewayState.paymentId, cancelled)
            }
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SslCommerzWebViewDialog(
    gatewayUrl: String,
    onSuccessCallback: (valId: String) -> Unit,
    onFailOrCancel: (cancelled: Boolean) -> Unit
) {
    Dialog(
        onDismissRequest = { onFailOrCancel(true) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(EmeraldDeepest)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SSLCOMMERZ নিরাপদ পেমেন্ট",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneBright
                )
                IconButton(onClick = { onFailOrCancel(true) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "বন্ধ করুন",
                        tint = ChampagneBright
                    )
                }
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString() ?: return true
                                val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return true
                                if (!uri.scheme.equals("https", ignoreCase = true)) {
                                    return true
                                }
                                val path = uri.path.orEmpty().lowercase()
                                if (path.contains("payment/success") || path.contains("sslcommerz/success")) {
                                    val valId = uri.getQueryParameter("val_id").orEmpty()
                                    onSuccessCallback(valId)
                                    return true
                                }
                                if (path.contains("payment/fail") || path.contains("sslcommerz/fail")) {
                                    onFailOrFailWrapper(onFailOrCancel, cancelled = false)
                                    return true
                                }
                                if (path.contains("payment/cancel") || path.contains("sslcommerz/cancel")) {
                                    onFailOrFailWrapper(onFailOrCancel, cancelled = true)
                                    return true
                                }
                                return !PaymentBackendConfig.isAllowedHttpsGatewayUrl(url)
                            }
                        }
                        if (PaymentBackendConfig.isAllowedHttpsGatewayUrl(gatewayUrl)) {
                            loadUrl(gatewayUrl)
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun onFailOrFailWrapper(cb: (Boolean) -> Unit, cancelled: Boolean) {
    cb(cancelled)
}

@Composable
fun DigitalReceiptScreen(
    booking: Booking,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        text = "ডিজিটাল বুকিং রসিদ",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChampagneBright
                    )
                }
            }

            item {
                LiquidGlassCard(elevated = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneBright
                                )
                                Text(
                                    text = "আনুষ্ঠানিক ডিজিটাল পেমেন্ট রসিদ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                            }
                            StatusPillBadge(text = "পরিশোধিত", color = StatusSuccess)
                        }

                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.4f))

                        ReceiptRow("রসিদ নম্বর", booking.receiptNumber ?: "SWP-RCP-${booking.id.takeLast(6)}")
                        ReceiptRow("বুকিং আইডি", booking.id)
                        ReceiptRow("লেনদেন আইডি", booking.transactionId ?: "SSLCOMMERZ-VERIFIED")
                        ReceiptRow("পেমেন্ট মাধ্যম", booking.paymentMethod ?: "SSLCOMMERZ")
                        ReceiptRow("গ্রাহকের নাম", booking.userName)
                        ReceiptRow("ইমেইল", booking.userEmail)
                        ReceiptRow("অনুষ্ঠানের ধরন", booking.categoryName)
                        ReceiptRow("প্যাকেজ", booking.packageName)
                        ReceiptRow("তারিখ ও সময়", "${booking.eventDate} • ${booking.eventTime}")
                        ReceiptRow("স্থান", booking.location)
                        ReceiptRow("অতিথি সংখ্যা", "${BengaliFormatters.toBengaliDigits(booking.guestCount)} জন")

                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মোট পরিশোধিত অর্থ",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(booking.totalAmount),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusSuccess
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "“আপনার প্রতিটি আয়োজন, আমাদের স্বপ্নের ছোঁয়ায়।”",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLight)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimaryLight
        )
    }
}

@Composable
fun PaymentHistoryScreen(
    bookings: List<Booking>,
    payments: List<PaymentRecord>,
    onPayBooking: (Booking) -> Unit,
    onOpenReceipt: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val unpaidBookings = remember(bookings) {
        bookings.filter {
            it.bookingStatusEnum in listOf(
                BookingStatus.PENDING,
                BookingStatus.APPROVED,
                BookingStatus.PAYMENT_PENDING
            ) && it.paymentStatusEnum != PaymentStatus.PAID
        }
    }
    val totalPaidAmount = remember(bookings) {
        bookings.filter { it.paymentStatusEnum == PaymentStatus.PAID }.sumOf { it.totalAmount }
    }
    val paidCount = remember(bookings) {
        bookings.count { it.paymentStatusEnum == PaymentStatus.PAID }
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
                    Column {
                        Text(
                            text = "পেমেন্ট ও ডিজিটাল রসিদ",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ChampagneBright
                        )
                        Text(
                            text = "বিকাশ, নগদ, রকেট, কার্ড ও ব্যাংকিং লেনদেন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight
                        )
                    }
                }
            }

            // Summary KPI Card
            item {
                LiquidGlassCard(elevated = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PaymentSummaryChip(
                            label = "মোট পরিশোধিত",
                            value = BengaliFormatters.formatTaka(totalPaidAmount),
                            color = StatusSuccess,
                            modifier = Modifier.weight(1.4f)
                        )
                        PaymentSummaryChip(
                            label = "সফল রসিদ",
                            value = BengaliFormatters.toBengaliDigits(paidCount),
                            color = ChampagneBright,
                            modifier = Modifier.weight(0.9f)
                        )
                        PaymentSummaryChip(
                            label = "বকেয়া",
                            value = BengaliFormatters.toBengaliDigits(unpaidBookings.size),
                            color = StatusWarning,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
            }

            if (unpaidBookings.isNotEmpty()) {
                item {
                    Text(
                        text = "পেমেন্টের জন্য অপেক্ষমাণ বুকিং",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneBright
                    )
                }
                items(unpaidBookings, key = { "unpaid_${it.id}" }) { booking ->
                    LiquidGlassCard(elevated = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${booking.categoryName} • ${booking.packageName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimaryLight,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPillBadge(
                                    text = BengaliFormatters.paymentStatusLabel(booking.paymentStatusEnum),
                                    color = StatusWarning
                                )
                            }
                            Text(
                                text = "${booking.eventDate} • ${booking.location}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = BengaliFormatters.formatTaka(booking.totalAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneBright
                                )
                                LiquidPrimaryButton(
                                    text = "এখনই পেমেন্ট করুন",
                                    icon = Icons.Rounded.Payment,
                                    onClick = { onPayBooking(booking) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SSLCOMMERZ লেনদেন ইতিহাস",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneBright
                )
            }

            if (payments.isEmpty() && unpaidBookings.isEmpty()) {
                item {
                    GlassEmptyState(
                        icon = Icons.Rounded.Payment,
                        title = "এখনো কোনো পেমেন্ট নেই",
                        subtitle = "অনুষ্ঠান বুক করার পর এখান থেকে SSLCOMMERZ পেমেন্ট ও ডিজিটাল রসিদ পরিচালনা করতে পারবেন।"
                    )
                }
            } else if (payments.isEmpty()) {
                item {
                    LiquidGlassCard {
                        Text(
                            text = "এখনো কোনো পেমেন্ট লেনদেন শুরু করা হয়নি। উপরের বকেয়া বুকিং থেকে পেমেন্ট শুরু করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight
                        )
                    }
                }
            } else {
                items(payments, key = { it.id }) { pay ->
                    val statusLabel = when (pay.status) {
                        "PAID", "VALIDATED" -> "সম্পন্ন"
                        "FAILED" -> "ব্যর্থ"
                        "CANCELLED" -> "বাতিল"
                        "REFUND_REQUESTED" -> "রিফান্ড অনুরোধকৃত"
                        "REFUNDED" -> "রিফান্ড সম্পন্ন"
                        else -> "প্রক্রিয়াধীন"
                    }
                    val statusColor = when (pay.status) {
                        "PAID", "VALIDATED" -> StatusSuccess
                        "FAILED", "CANCELLED" -> StatusDanger
                        "REFUND_REQUESTED", "REFUNDED" -> StatusRefund
                        else -> StatusWarning
                    }
                    val matchingBooking = bookings.firstOrNull { it.id == pay.bookingId }
                    val isDark = LocalSwopnoDarkTheme.current
                    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet

                    LiquidGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${pay.channel} • ${BengaliFormatters.formatTaka(pay.amount)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accentColor
                                )
                                StatusPillBadge(text = statusLabel, color = statusColor)
                            }
                            Text(
                                text = "লেনদেন আইডি: ${pay.transactionId}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "বুকিং #${pay.bookingId.takeLast(8)} • ${if (pay.sandboxMode) "স্যান্ডবক্স" else "লাইভ"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            pay.gatewayMessage?.takeIf { it.isNotBlank() }?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if ((pay.status == "PAID" || pay.status == "VALIDATED") && matchingBooking != null) {
                                LiquidPrimaryButton(
                                    text = "ডিজিটাল রসিদ দেখুন",
                                    icon = Icons.Rounded.ReceiptLong,
                                    onClick = { onOpenReceipt(matchingBooking.id) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else if (matchingBooking != null &&
                                matchingBooking.paymentStatusEnum != PaymentStatus.PAID &&
                                matchingBooking.paymentStatusEnum != PaymentStatus.REFUNDED &&
                                matchingBooking.paymentStatusEnum != PaymentStatus.REFUND_REQUESTED &&
                                matchingBooking.bookingStatusEnum != BookingStatus.CANCELLED
                            ) {
                                LiquidSecondaryButton(
                                    text = "পেমেন্ট পুনরায় চেষ্টা করুন",
                                    icon = Icons.Rounded.Payment,
                                    onClick = { onPayBooking(matchingBooking) },
                                    modifier = Modifier.fillMaxWidth()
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
private fun PaymentSummaryChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(EmeraldDeepest.copy(alpha = 0.72f))
            .border(1.dp, color.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondaryLight)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}
