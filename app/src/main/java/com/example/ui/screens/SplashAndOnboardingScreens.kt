package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.SwopnoBrandEmblem
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldRich
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.LiquidGlassBackground
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.ObsidianDeepest
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class GoldenParticleSpec(
    val startAngleRad: Float,
    val targetAngleRad: Float,
    val startRadiusFraction: Float,
    val radiusDp: Float,
    val bright: Boolean
)

/**
 * 7-Scene Cinematic Splash Experience (Target duration: ~3.5 seconds):
 * 1. Deep Emerald Ambient Background Reveal (0 - 550ms)
 * 2. Golden Particle Formation converging to circular emblem (200 - 1300ms)
 * 3. Smooth Logo Scale & Opacity Reveal (900 - 1750ms)
 * 4. Metallic Champagne Gold Light Sweep + Liquid Glass Highlights (1600 - 2350ms)
 * 5. Bengali Brand Name Reveal (1950 - 2550ms)
 * 6. Tagline Reveal (2350 - 2950ms)
 * 7. Smooth Transition into Onboarding / Auth / Home (3150 - 3550ms)
 */
@Composable
fun SwopnoSplashScreen(
    canSkip: Boolean = false,
    onFinished: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var finishedDispatched by remember { mutableStateOf(false) }
    var showSkipPill by remember { mutableStateOf(false) }

    // Dedicated Compose Animatable controllers for staggered cinematic choreography
    val bgReveal = remember { Animatable(0f) }
    val particleConverge = remember { Animatable(0f) }
    val ringReveal = remember { Animatable(0f) }
    val logoReveal = remember { Animatable(0f) }
    val shineSweep = remember { Animatable(-0.35f) }
    val brandReveal = remember { Animatable(0f) }
    val taglineReveal = remember { Animatable(0f) }
    val exitFade = remember { Animatable(1f) }

    val particles = remember {
        List(20) { index ->
            val targetAngle = (index.toFloat() / 20f) * (2f * PI.toFloat())
            val swirlOffset = 0.95f + (index % 3) * 0.25f
            GoldenParticleSpec(
                startAngleRad = targetAngle - swirlOffset,
                targetAngleRad = targetAngle,
                startRadiusFraction = 0.36f + (index % 4) * 0.055f,
                radiusDp = 2.0f + (index % 3) * 1.0f,
                bright = index % 2 == 0
            )
        }
    }

    fun finishNow() {
        if (finishedDispatched) return
        finishedDispatched = true
        onFinished()
    }

    LaunchedEffect(Unit) {
        val luxuryOut = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1f)
        val crestSpringOut = CubicBezierEasing(0.20f, 1.14f, 0.34f, 1f)

        // Scene 1: Deep Emerald & Obsidian Ambient Background Reveal
        launch {
            bgReveal.animateTo(1f, tween(durationMillis = 550, easing = FastOutSlowInEasing))
        }

        // Scene 2: Golden Particles spiral inward toward the emblem circle
        launch {
            delay(180)
            particleConverge.animateTo(1f, tween(durationMillis = 1120, easing = luxuryOut))
        }

        // Circular Champagne Gold bezel forms as particles arrive
        launch {
            delay(760)
            ringReveal.animateTo(1f, tween(durationMillis = 720, easing = FastOutSlowInEasing))
        }

        // Scene 3: Swopno Brand Emblem Scale & Opacity Reveal
        launch {
            delay(900)
            logoReveal.animateTo(1f, tween(durationMillis = 820, easing = crestSpringOut))
        }

        // Skip button gently appears for returning users after opening beat
        if (canSkip) {
            launch {
                delay(380)
                showSkipPill = true
            }
        }

        // Scene 4: Metallic Golden Light Sweep across the emblem
        launch {
            delay(1620)
            shineSweep.animateTo(1.35f, tween(durationMillis = 740, easing = FastOutSlowInEasing))
        }

        // Scene 5: "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট" Reveal with upward glide
        launch {
            delay(1960)
            brandReveal.animateTo(1f, tween(durationMillis = 600, easing = luxuryOut))
        }

        // Scene 6: Tagline Reveal
        launch {
            delay(2360)
            taglineReveal.animateTo(1f, tween(durationMillis = 600, easing = luxuryOut))
        }

        // Scene 7: Smooth Transition out at ~3.55s
        delay(3160)
        exitFade.animateTo(0f, tween(durationMillis = 390, easing = LinearEasing))
        finishNow()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeepest)
            .graphicsLayer { alpha = exitFade.value }
    ) {
        // Scene 1 & 2: Deep Emerald Ambient Backdrop + Converging Golden Particles (single Canvas pass)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bgAlpha = bgReveal.value
            if (bgAlpha > 0.001f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianDeepest,
                            EmeraldDeepest.copy(alpha = 0.96f * bgAlpha),
                            EmeraldDeep.copy(alpha = 0.86f * bgAlpha),
                            ObsidianDeepest
                        )
                    )
                )

                val center = Offset(size.width / 2f, size.height * 0.42f)
                // Ambient central emerald-gold cinema spotlight
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            EmeraldVelvet.copy(alpha = 0.42f * bgAlpha),
                            ChampagneGold.copy(alpha = 0.14f * bgAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.72f
                    ),
                    center = center,
                    radius = size.minDimension * 0.72f
                )
            }

            // Scene 2: Golden Particle Formation converging to the 74.dp emblem halo radius
            val pProgress = particleConverge.value
            if (pProgress > 0.001f) {
                val targetRingRadius = 74.dp.toPx()
                val emblemCenter = Offset(size.width / 2f, size.height * 0.42f)
                val particleFade = when {
                    pProgress < 0.18f -> (pProgress / 0.18f)
                    pProgress > 0.84f -> ((1f - pProgress) / 0.16f).coerceIn(0f, 1f)
                    else -> 1f
                }

                particles.forEach { spec ->
                    val startR = size.minDimension * spec.startRadiusFraction
                    val currentR = startR + (targetRingRadius - startR) * pProgress
                    val angle = spec.startAngleRad + (spec.targetAngleRad - spec.startAngleRad) * pProgress
                    val pos = Offset(
                        x = emblemCenter.x + cos(angle) * currentR,
                        y = emblemCenter.y + sin(angle) * currentR
                    )
                    val baseColor = if (spec.bright) ChampagneBright else ChampagneGold
                    val dotRadius = spec.radiusDp.dp.toPx()

                    drawCircle(
                        color = baseColor.copy(alpha = 0.25f * particleFade),
                        radius = dotRadius * 2.3f,
                        center = pos
                    )
                    drawCircle(
                        color = baseColor.copy(alpha = 0.92f * particleFade),
                        radius = dotRadius,
                        center = pos
                    )
                }
            }
        }

        // Foreground Brand Emblem, Name & Tagline
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            // Skip pill for returning users
            AnimatedVisibility(
                visible = canSkip && showSkipPill,
                enter = fadeIn(tween(260)),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldRich.copy(alpha = 0.55f))
                        .border(1.dp, GlassBorderLight.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .clickable {
                            scope.launch {
                                exitFade.animateTo(0f, tween(180))
                                finishNow()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                        .testTag("splash_skip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "এড়িয়ে যান",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneBright
                    )
                }
            }

            // Center Hero Choreography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 24.dp)
            ) {
                // Scene 2/3/4: Ambient Golden Glow + Unified Emblem + Shine Sweep
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(182.dp)
                ) {
                    val glowStrength = (0.35f * ringReveal.value + 0.65f * logoReveal.value).coerceIn(0f, 1f)
                    if (glowStrength > 0.01f) {
                        Box(
                            modifier = Modifier
                                .size(176.dp)
                                .graphicsLayer {
                                    val s = 0.85f + 0.2f * glowStrength
                                    scaleX = s
                                    scaleY = s
                                    alpha = glowStrength
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            ChampagneGold.copy(alpha = 0.34f),
                                            ChampagneBright.copy(alpha = 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    SwopnoBrandEmblem(
                        size = 144.dp,
                        ringProgress = ringReveal.value,
                        emblemScale = 0.72f + 0.28f * logoReveal.value,
                        emblemAlpha = logoReveal.value.coerceIn(0f, 1f),
                        shineProgress = shineSweep.value,
                        showGlassReflection = true,
                        borderWidth = 2.6.dp
                    )
                }

                Spacer(Modifier.height(26.dp))

                // Scene 5: SWOPNO + "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = brandReveal.value
                        translationY = (1f - brandReveal.value) * 20.dp.toPx()
                    }
                ) {
                    Text(
                        text = "S W O P N O",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 4.sp,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneBright,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Scene 6: Expanding Champagne Divider + Tagline
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = taglineReveal.value
                        translationY = (1f - taglineReveal.value) * 14.dp.toPx()
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .width((124f * taglineReveal.value).dp)
                            .height(1.2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        ChampagneGold,
                                        ChampagneBright,
                                        ChampagneGold,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "“আপনার প্রতিটি আয়োজন, আমাদের স্বপ্নের ছোঁয়ায়।”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondaryLight,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    StatusPillBadge(
                        text = "লাক্সারি ইভেন্ট ও অনলাইন বুকিং",
                        color = ChampagneGold
                    )
                }
            }
        }
    }
}

private data class OnboardingSlide(
    val badge: String,
    val title: String,
    val description: String,
    val imageRes: Int,
    val highlight: String
)

@Composable
fun SwopnoOnboardingScreen(
    onComplete: () -> Unit
) {
    val slides = remember {
        listOf(
            OnboardingSlide(
                badge = "লাক্সারি আয়োজন",
                title = "স্বপ্নের প্রতিটি মুহূর্ত হোক রাজকীয়",
                description = "বিয়ে, রিসেপশন, জন্মদিন কিংবা কর্পোরেট গালা — অভিজ্ঞ ইভেন্ট ডিরেক্টরদের তত্ত্বাবধানে প্রতিটি আয়োজন নিখুঁতভাবে সাজান।",
                imageRes = R.drawable.img_hero_wedding,
                highlight = "১০+ প্রিমিয়াম ইভেন্ট ক্যাটাগরি ও কাস্টম থিম"
            ),
            OnboardingSlide(
                badge = "ঐতিহ্য ও আভিজাত্য",
                title = "গায়ে হলুদ থেকে সাংস্কৃতিক সন্ধ্যা",
                description = "তাজা ফুলের কারুকাজ, ঐতিহ্যবাহী আল্পনা, সাহেবি কেটারিং ও সিনেমাটিক ফটোগ্রাফি — সব এক ছাদের নিচে।",
                imageRes = R.drawable.img_cat_holud,
                highlight = "প্যাকেজ তুলনা ও পছন্দ তালিকা সংরক্ষণ সুবিধা"
            ),
            OnboardingSlide(
                badge = "অনলাইন বুকিং ও পেমেন্ট",
                title = "রিয়েল-টাইম ট্র্যাকিং ও SSLCOMMERZ",
                description = "Google অ্যাকাউন্টে লগইন করে বুকিং দিন, স্ট্যাটাস ট্র্যাক করুন এবং বিকাশ, নগদ, রকেট বা কার্ডে নিরাপদে পেমেন্ট করুন।",
                imageRes = R.drawable.img_cat_corporate,
                highlight = "ডিজিটাল রসিদ ও ক্লাউড বিজ্ঞপ্তি সুবিধা"
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    LiquidGlassBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar with Skip button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SwopnoBrandEmblem(
                            size = 38.dp,
                            borderWidth = 1.2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "স্বপ্ন ইভেন্ট",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneBright
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onComplete)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "এড়িয়ে যান",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondaryLight
                        )
                    }
                }

                // Swipeable Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                ) { page ->
                    val slide = slides[page]
                    LiquidGlassCard(
                        elevated = true,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.1f)
                            ) {
                                Image(
                                    painter = painterResource(id = slide.imageRes),
                                    contentDescription = slide.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    ObsidianDeepest.copy(alpha = 0.15f),
                                                    EmeraldDeepest.copy(alpha = 0.94f)
                                                )
                                            )
                                        )
                                )
                                StatusPillBadge(
                                    text = slide.badge,
                                    color = ChampagneBright,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(16.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = slide.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneBright
                                )
                                Text(
                                    text = slide.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimaryLight.copy(alpha = 0.92f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ChampagneGold.copy(alpha = 0.14f))
                                        .border(0.8.dp, ChampagneGold.copy(alpha = 0.36f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = ChampagneBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = slide.highlight,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneBright
                                    )
                                }
                            }
                        }
                    }
                }

                // Indicators & CTA
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(slides.size) { idx ->
                            val selected = pagerState.currentPage == idx
                            val width by animateDpAsState(
                                targetValue = if (selected) 28.dp else 8.dp,
                                animationSpec = spring(),
                                label = "indicator_width"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) ChampagneGold else TextSecondaryLight.copy(alpha = 0.35f)
                                    )
                            )
                        }
                    }

                    val isLast = pagerState.currentPage == slides.lastIndex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!isLast) {
                            LiquidSecondaryButton(
                                text = "শুরু করুন",
                                onClick = onComplete,
                                modifier = Modifier.weight(0.9f)
                            )
                            LiquidPrimaryButton(
                                text = "পরবর্তী",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                },
                                modifier = Modifier.weight(1.1f),
                                testTag = "onboarding_next_button"
                            )
                        } else {
                            LiquidPrimaryButton(
                                text = "স্বপ্ন ইভেন্টে প্রবেশ করুন",
                                icon = Icons.Rounded.CheckCircle,
                                onClick = onComplete,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_get_started_button"
                            )
                        }
                    }
                }
            }
        }
    }
}
