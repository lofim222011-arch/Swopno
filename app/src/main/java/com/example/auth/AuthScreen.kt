package com.example.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.LiquidGlassBackground
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingAutoSignIn by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        GoogleAuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingAutoSignIn = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAutoSignIn = false
            },
            scope = scope
        )
    }

    LiquidGlassBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Crest Card
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ChampagneGold.copy(alpha = 0.25f),
                                    EmeraldDeepest
                                )
                            )
                        )
                        .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape)
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_swopno_foreground),
                        contentDescription = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট লোগো",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneBright,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "“আপনার প্রতিটি আয়োজন, আমাদের স্বপ্নের ছোঁয়ায়।”",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondaryLight,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                // Preview Showcase Card
                LiquidGlassCard(
                    elevated = true,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_wedding),
                                contentDescription = "লাক্সারি ইভেন্ট ডেকোরেশন",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                EmeraldDeepest.copy(alpha = 0.9f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "বিলাসবহুল ও নির্ঝঞ্ঝাট ইভেন্ট বুকিং",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneBright
                                )
                                Text(
                                    text = "বিয়ে, গায়ে হলুদ, জন্মদিন ও কর্পোরেট আয়োজনের সম্পূর্ণ সমাধান",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimaryLight.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AuthBenefitRow(
                                icon = Icons.Rounded.EventAvailable,
                                title = "তাৎক্ষণিক বুকিং ও লাইভ স্ট্যাটাস ট্র্যাকিং",
                                subtitle = "অপেক্ষমাণ থেকে অনুষ্ঠান সম্পন্ন পর্যন্ত রিয়েল-টাইম আপডেট"
                            )
                            AuthBenefitRow(
                                icon = Icons.Rounded.Security,
                                title = "সুরক্ষিত SSLCOMMERZ অনলাইন পেমেন্ট",
                                subtitle = "বিকাশ, নগদ, রকেট, Visa ও Mastercard সাপোর্ট"
                            )
                            AuthBenefitRow(
                                icon = Icons.Rounded.VerifiedUser,
                                title = "ডিজিটাল রসিদ ও বিশ্বস্ত সেবা",
                                subtitle = "স্বচ্ছ মূল্য তালিকা এবং তাৎক্ষণিক ডিজিটাল ইনভয়েস"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                if (errorMessage != null) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDanger
                        )
                    }
                }

                LiquidPrimaryButton(
                    text = if (isCheckingAutoSignIn) {
                        "সেশন যাচাই করা হচ্ছে..."
                    } else {
                        "Google অ্যাকাউন্ট দিয়ে সাইন-ইন করুন"
                    },
                    icon = Icons.Rounded.Login,
                    isLoading = isLoading || isCheckingAutoSignIn,
                    enabled = !isLoading && !isCheckingAutoSignIn,
                    testTag = "google_sign_in_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        GoogleAuthManager.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                                errorMessage = "সাইন-ইন বাতিল করা হয়েছে। এগিয়ে যেতে আবার চেষ্টা করুন।"
                            }
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "আপনার Google অ্যাকাউন্ট দিয়ে নিরাপদ ও দ্রুত প্রবেশ",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondaryLight
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthBenefitRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ChampagneGold.copy(alpha = 0.16f))
                .border(0.8.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ChampagneBright,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimaryLight
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryLight
            )
        }
    }
}
