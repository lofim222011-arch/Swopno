package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneMuted
import com.example.ui.theme.EmeraldDeepest

/**
 * Unified Swopno Event Management luxury crest emblem used consistently across
 * Splash Screen, Onboarding, Login, Home Header, Profile, and App Icon identity.
 * Uses pure Compose Canvas & Brush gradients for smooth 60fps performance on budget devices.
 */
@Composable
fun SwopnoBrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    ringProgress: Float = 1f,
    emblemScale: Float = 1f,
    emblemAlpha: Float = 1f,
    shineProgress: Float = -1f,
    showGlassReflection: Boolean = true,
    borderWidth: Dp = 2.dp
) {
    val metallicGoldBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                ChampagneMuted,
                ChampagneGold,
                Color(0xFFFFF4C8),
                ChampagneBright,
                ChampagneGold,
                ChampagneMuted
            )
        )
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Inner circular deep emerald crest + official emblem artwork
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(borderWidth * 1.4f)
                .graphicsLayer {
                    scaleX = emblemScale
                    scaleY = emblemScale
                }
                .alpha(emblemAlpha)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0A4D39),
                            Color(0xFF07402F),
                            EmeraldDeepest
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_swopno_foreground),
                contentDescription = "স্বপ্ন ইভেন্ট ম্যানেজমেন্ট লোগো",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Slight zoom cleanly hides outer asset edge and boosts crest clarity at small sizes
                        scaleX = 1.16f
                        scaleY = 1.16f
                    }
                    .clip(CircleShape)
            )

            // Subtle liquid glass dome reflection + diagonal metallic light sweep
            if (showGlassReflection || shineProgress in -0.35f..1.35f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showGlassReflection) {
                        drawArc(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    ChampagneBright.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            ),
                            startAngle = 205f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(this.size.width * 0.08f, this.size.height * 0.06f),
                            size = Size(this.size.width * 0.84f, this.size.height * 0.56f),
                            style = Stroke(width = this.size.minDimension * 0.04f, cap = StrokeCap.Round)
                        )
                    }

                    if (shineProgress in -0.35f..1.35f) {
                        val w = this.size.width
                        val h = this.size.height
                        val bandWidth = w * 0.44f
                        val centerX = (w + bandWidth * 2f) * shineProgress - bandWidth
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ChampagneGold.copy(alpha = 0.26f),
                                    Color(0xFFFFFAE0).copy(alpha = 0.58f),
                                    ChampagneGold.copy(alpha = 0.24f),
                                    Color.Transparent
                                ),
                                start = Offset(centerX - bandWidth, 0f),
                                end = Offset(centerX + bandWidth, h)
                            )
                        )
                    }
                }
            }
        }

        // Metallic Champagne Gold outer ring (animates sweep during splash, solid otherwise)
        if (ringProgress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = borderWidth.toPx()
                val inset = strokePx / 2f
                drawArc(
                    brush = metallicGoldBrush,
                    startAngle = -90f,
                    sweepAngle = 360f * ringProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - strokePx, this.size.height - strokePx),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
    }
}
