package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.EventPackage
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters

@Composable
fun SwopnoEventImage(
    imageKey: String,
    imageUrl: String? = null,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val fallbackRes = BengaliFormatters.resolveDrawableRes(imageKey)
    val context = LocalContext.current
    if (!imageUrl.isNullOrBlank()) {
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .build()
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            placeholder = painterResource(id = fallbackRes),
            error = painterResource(id = fallbackRes),
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun PackageGlassCard(
    pkg: EventPackage,
    isFavorite: Boolean,
    isCompared: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleCompare: () -> Unit,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPreviewClick: (() -> Unit)? = null
) {
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        elevated = pkg.featured,
        onClick = onPreviewClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp)
            ) {
                SwopnoEventImage(
                    imageKey = pkg.imageKey,
                    imageUrl = pkg.imageUrl,
                    contentDescription = pkg.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.12f),
                                    EmeraldDeepest.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!pkg.badgeText.isNullOrBlank()) {
                        StatusPillBadge(text = pkg.badgeText, color = ChampagneBright)
                    } else {
                        StatusPillBadge(text = pkg.categoryName, color = ChampagneGold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCompared) ChampagneGold else EmeraldDeepest.copy(alpha = 0.65f)
                                )
                                .border(
                                    0.8.dp,
                                    ChampagneGold.copy(alpha = 0.6f),
                                    CircleShape
                                )
                                .clickable(onClick = onToggleCompare),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = "প্যাকেজ তুলনা",
                                tint = if (isCompared) EmeraldDeepest else ChampagneBright,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldDeepest.copy(alpha = 0.65f))
                                .border(
                                    0.8.dp,
                                    ChampagneGold.copy(alpha = 0.5f),
                                    CircleShape
                                )
                                .clickable(onClick = onToggleFavorite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "পছন্দের তালিকায় রাখুন",
                                tint = if (isFavorite) Color(0xFFFF6B8B) else ChampagneBright,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = pkg.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = BengaliFormatters.formatTaka(pkg.price),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneBright
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.People,
                                contentDescription = null,
                                tint = TextSecondaryLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = pkg.guestCapacity,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondaryLight
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = pkg.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                pkg.features.take(3).forEach { feat ->
                    Text(
                        text = "• $feat",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(12.dp))
                LiquidPrimaryButton(
                    text = "প্যাকেজটি বুক করুন",
                    onClick = onBookClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
