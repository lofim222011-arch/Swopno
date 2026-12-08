package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FavoriteItem
import com.example.ui.components.SwopnoEventImage
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSkeletonCard
import com.example.ui.theme.LocalSwopnoDarkTheme
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusPillBadge
import com.example.util.BengaliFormatters

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    isLoading: Boolean = false,
    onRemoveFavorite: (FavoriteItem) -> Unit,
    onBookFavorite: (FavoriteItem) -> Unit,
    onExploreEvents: () -> Unit
) {
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet
    var filterType by remember { mutableStateOf("ALL") }
    val filtered = if (filterType == "ALL") favorites else favorites.filter { it.itemType == filterType }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "পছন্দের অনুষ্ঠান",
                        style = MaterialTheme.typography.headlineMedium,
                        color = accentColor
                    )
                    Text(
                        text = "আপনার সংরক্ষিত ক্যাটাগরি ও প্রিয় প্যাকেজসমূহ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "সব", "CATEGORY" to "ক্যাটাগরি", "PACKAGE" to "প্যাকেজ").forEach { (key, label) ->
                        FilterChip(
                            selected = filterType == key,
                            onClick = { filterType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = EmeraldDeepest
                            )
                        )
                    }
                }
            }

            if (isLoading && favorites.isEmpty()) {
                items(2) {
                    LiquidSkeletonCard()
                }
            } else if (filtered.isEmpty()) {
                item {
                    GlassEmptyState(
                        icon = Icons.Rounded.Favorite,
                        title = "কোনো পছন্দের অনুষ্ঠান নেই",
                        subtitle = "অনুষ্ঠান বা প্যাকেজের হার্ট আইকনে ট্যাপ করে এখানে সংরক্ষণ করুন।",
                        actionLabel = "অনুষ্ঠান দেখুন",
                        onAction = onExploreEvents
                    )
                }
            } else {
                items(filtered, key = { it.itemId }) { item ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SwopnoEventImage(
                                imageKey = item.imageKey,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .size(86.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusPillBadge(
                                    text = if (item.itemType == "CATEGORY") "ক্যাটাগরি" else "প্যাকেজ",
                                    color = accentColor
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = BengaliFormatters.formatTaka(item.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(onClick = { onRemoveFavorite(item) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "সরিয়ে ফেলুন",
                                        tint = StatusDanger
                                    )
                                }
                                LiquidPrimaryButton(
                                    text = "বুক করুন",
                                    onClick = { onBookFavorite(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
