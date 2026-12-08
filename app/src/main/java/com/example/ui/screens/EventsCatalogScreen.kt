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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.EventCategory
import com.example.data.model.EventItem
import com.example.data.model.EventPackage
import com.example.data.model.FavoriteItem
import com.example.ui.components.PackageGlassCard
import com.example.ui.components.SwopnoEventImage
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidPrimaryButton
import com.example.ui.theme.LiquidSecondaryButton
import com.example.ui.theme.LocalSwopnoDarkTheme
import com.example.ui.theme.StatusPillBadge
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import com.example.util.BengaliFormatters

private enum class CatalogSortOption(val label: String) {
    DEFAULT("ডিফল্ট ক্রম"),
    PRICE_ASC("কম থেকে বেশি মূল্য"),
    PRICE_DESC("বেশি থেকে কম মূল্য")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsCatalogScreen(
    categories: List<EventCategory>,
    packages: List<EventPackage>,
    favorites: List<FavoriteItem>,
    comparePackageIds: List<String>,
    onCategoryClick: (String) -> Unit,
    onBookCategory: (EventCategory) -> Unit,
    onToggleFavoriteCategory: (EventCategory, Boolean) -> Unit,
    onOpenCompare: () -> Unit,
    onOpenGallery: () -> Unit
) {
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet
    var searchQuery by remember { mutableStateOf("") }
    var onlyPopular by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(CatalogSortOption.DEFAULT) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val favoriteIds = favorites.map { it.itemId }.toSet()

    val filtered = remember(categories, searchQuery, onlyPopular, sortOption) {
        val base = categories.filter { cat ->
            val matchesQuery = searchQuery.isBlank() ||
                cat.name.contains(searchQuery.trim(), ignoreCase = true) ||
                cat.description.contains(searchQuery.trim(), ignoreCase = true)
            val matchesPopular = !onlyPopular || cat.popular
            matchesQuery && matchesPopular
        }
        when (sortOption) {
            CatalogSortOption.DEFAULT -> base.sortedBy { it.displayOrder }
            CatalogSortOption.PRICE_ASC -> base.sortedBy { it.startingPrice }
            CatalogSortOption.PRICE_DESC -> base.sortedByDescending { it.startingPrice }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 126.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "অনুষ্ঠান ও ক্যাটাগরি",
                            style = MaterialTheme.typography.headlineMedium,
                            color = accentColor
                        )
                        Text(
                            text = "প্রতিটি অনুষ্ঠানের জন্য সেরা প্যাকেজ ও দাম দেখুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = "ফিল্টার ও সাজান",
                                tint = accentColor
                            )
                        }
                        IconButton(onClick = onOpenGallery) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "ইভেন্ট গ্যালারি",
                                tint = accentColor
                            )
                        }
                        IconButton(onClick = onOpenCompare) {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = "প্যাকেজ তুলনা",
                                tint = accentColor
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ক্যাটাগরি খুঁজুন (যেমন: বিয়ে, হলুদ, জন্মদিন)...") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = accentColor)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) GlassSurfaceDark else Color.White,
                        unfocusedContainerColor = if (isDark) GlassSurfaceDark.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.9f),
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = GlassBorderLight.copy(alpha = 0.5f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !onlyPopular,
                        onClick = { onlyPopular = false },
                        label = { Text("সবগুলো (${BengaliFormatters.toBengaliDigits(categories.size)})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = EmeraldDeepest
                        )
                    )
                    FilterChip(
                        selected = onlyPopular,
                        onClick = { onlyPopular = true },
                        label = { Text("জনপ্রিয় আয়োজন") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = EmeraldDeepest
                        )
                    )
                    FilterChip(
                        selected = sortOption != CatalogSortOption.DEFAULT,
                        onClick = { showFilterSheet = true },
                        label = { Text(sortOption.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = EmeraldDeepest
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    GlassEmptyState(
                        icon = Icons.Rounded.Search,
                        title = "কোনো ক্যাটাগরি পাওয়া যায়নি",
                        subtitle = "অনুগ্রহ করে অন্য শব্দ দিয়ে খুঁজে দেখুন।"
                    )
                }
            } else {
                items(filtered, key = { it.id }) { cat ->
                    val pkgCount = packages.count { it.categoryId == cat.id }
                    val isFav = favoriteIds.contains(cat.id)
                    LiquidGlassCard(
                        onClick = { onCategoryClick(cat.id) },
                        elevated = cat.popular,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp)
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
                                                listOf(Color.Transparent, EmeraldDeepest.copy(alpha = 0.9f))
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
                                    StatusPillBadge(
                                        text = "${BengaliFormatters.toBengaliDigits(pkgCount.coerceAtLeast(1))}টি প্যাকেজ",
                                        color = ChampagneBright
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldDeepest.copy(alpha = 0.65f))
                                            .border(0.8.dp, ChampagneGold.copy(alpha = 0.5f), CircleShape)
                                            .clickable { onToggleFavoriteCategory(cat, isFav) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "পছন্দ",
                                            tint = if (isFav) Color(0xFFFF6B8B) else ChampagneBright,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryLight
                                    )
                                    Text(
                                        text = "শুরু হচ্ছে ${BengaliFormatters.formatTaka(cat.startingPrice)} থেকে",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneBright
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = cat.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LiquidSecondaryButton(
                                        text = "প্যাকেজ দেখুন",
                                        onClick = { onCategoryClick(cat.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LiquidPrimaryButton(
                                        text = "বুকিং করুন",
                                        onClick = { onBookCategory(cat) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (isDark) EmeraldDeep else IvorySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "ফিল্টার ও মূল্য অনুযায়ী সাজান",
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor
                )
                Text(
                    text = "মূল্য বা ক্রম নির্বাচন করুন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CatalogSortOption.entries.forEach { opt ->
                    val selected = sortOption == opt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) ChampagneGold.copy(alpha = 0.2f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (selected) ChampagneGold else GlassBorderLight.copy(alpha = 0.35f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                sortOption = opt
                                showFilterSheet = false
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ChampagneGold)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun CategoryDetailScreen(
    category: EventCategory,
    packages: List<EventPackage>,
    favorites: List<FavoriteItem>,
    comparePackageIds: List<String>,
    onBack: () -> Unit,
    onBookPackage: (EventPackage) -> Unit,
    onToggleFavoritePackage: (EventPackage, Boolean) -> Unit,
    onToggleComparePackage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet
    val favoriteIds = favorites.map { it.itemId }.toSet()
    val categoryPackages = packages.filter { it.categoryId == category.id }
    var previewPkg by remember { mutableStateOf<EventPackage?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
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
                            tint = accentColor
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = accentColor
                    )
                }
            }

            item {
                LiquidGlassCard(
                    elevated = true,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        ) {
                            SwopnoEventImage(
                                imageKey = category.imageKey,
                                imageUrl = category.imageUrl,
                                contentDescription = category.name,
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
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                StatusPillBadge(
                                    text = "শুরু ${BengaliFormatters.formatTaka(category.startingPrice)}",
                                    color = ChampagneBright
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimaryLight
                                )
                            }
                        }
                        Text(
                            text = category.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "উপলব্ধ প্যাকেজসমূহ (${BengaliFormatters.toBengaliDigits(categoryPackages.size)})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (categoryPackages.isEmpty()) {
                item {
                    GlassEmptyState(
                        icon = Icons.Rounded.Search,
                        title = "এই ক্যাটাগরিতে এখনো প্যাকেজ যুক্ত হয়নি",
                        subtitle = "অ্যাডমিন প্যানেল থেকে নতুন প্যাকেজ যুক্ত করা যাবে।"
                    )
                }
            } else {
                items(categoryPackages, key = { it.id }) { pkg ->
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageQuickPreviewSheet(
    pkg: EventPackage,
    isFavorite: Boolean,
    isCompared: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompare: () -> Unit,
    onBookClick: () -> Unit
) {
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (isDark) EmeraldDeep else IvorySurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(20.dp))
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
                                listOf(Color.Transparent, EmeraldDeepest.copy(alpha = 0.88f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    StatusPillBadge(text = pkg.categoryName, color = ChampagneBright)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = pkg.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryLight
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BengaliFormatters.formatTaka(pkg.price),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                StatusPillBadge(text = "অতিথি: ${pkg.guestCapacity}", color = ChampagneGold)
            }

            Text(
                text = pkg.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.3f))

            Text(
                text = "প্যাকেজে অন্তর্ভুক্ত সুবিধাসমূহ",
                style = MaterialTheme.typography.titleMedium,
                color = accentColor
            )

            pkg.features.forEach { feat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidSecondaryButton(
                    text = if (isFavorite) "পছন্দে আছে" else "পছন্দ",
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    onClick = onToggleFavorite,
                    modifier = Modifier.weight(1f)
                )
                LiquidSecondaryButton(
                    text = if (isCompared) "তুলনায় আছে" else "তুলনা",
                    icon = Icons.Rounded.CompareArrows,
                    onClick = onToggleCompare,
                    modifier = Modifier.weight(1f)
                )
            }

            LiquidPrimaryButton(
                text = "এই প্যাকেজটি বুক করুন",
                onClick = onBookClick,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun PackageComparisonScreen(
    allPackages: List<EventPackage>,
    selectedPackageIds: List<String>,
    onTogglePackage: (String) -> Unit,
    onBookPackage: (EventPackage) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet
    val compared = allPackages.filter { selectedPackageIds.contains(it.id) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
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
                            tint = accentColor
                        )
                    }
                    Column {
                        Text(
                            text = "প্যাকেজ তুলনা",
                            style = MaterialTheme.typography.headlineSmall,
                            color = accentColor
                        )
                        Text(
                            text = "সর্বোচ্চ ৩টি প্যাকেজ পাশাপাশি তুলনা করুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allPackages, key = { it.id }) { pkg ->
                        val selected = selectedPackageIds.contains(pkg.id)
                        FilterChip(
                            selected = selected,
                            onClick = { onTogglePackage(pkg.id) },
                            label = {
                                Text(
                                    text = pkg.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = EmeraldDeepest
                            )
                        )
                    }
                }
            }

            if (compared.isEmpty()) {
                item {
                    GlassEmptyState(
                        icon = Icons.Rounded.CompareArrows,
                        title = "তুলনার জন্য প্যাকেজ নির্বাচন করুন",
                        subtitle = "উপরের তালিকা থেকে ২ বা ৩টি প্যাকেজ বেছে নিলে মূল্য, ধারণক্ষমতা এবং সুবিধা পাশাপাশি দেখতে পারবেন।"
                    )
                }
            } else {
                items(compared, key = { it.id }) { pkg ->
                    LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPillBadge(text = pkg.categoryName, color = ChampagneGold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = pkg.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = BengaliFormatters.formatTaka(pkg.price),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                            Text(
                                text = "অতিথি ধারণক্ষমতা: ${pkg.guestCapacity}",
                                style = MaterialTheme.typography.labelLarge,
                                color = accentColor
                            )
                            pkg.features.forEach { feature ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = feature,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            LiquidPrimaryButton(
                                text = "এই প্যাকেজটি বুক করুন",
                                onClick = { onBookPackage(pkg) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventGalleryScreen(
    events: List<EventItem>,
    onBookCategory: (String) -> Unit,
    onLoadMore: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isDark = LocalSwopnoDarkTheme.current
    val accentColor = if (isDark) ChampagneBright else EmeraldVelvet

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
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
                            tint = accentColor
                        )
                    }
                    Column {
                        Text(
                            text = "স্বপ্ন ইভেন্ট গ্যালারি",
                            style = MaterialTheme.typography.headlineSmall,
                            color = accentColor
                        )
                        Text(
                            text = "আমাদের সফল ও বিলাসবহুল আয়োজনের ঝলক",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(events, key = { it.id }) { event ->
                LiquidGlassCard(
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SwopnoEventImage(
                            imageKey = event.imageKey,
                            imageUrl = event.imageUrl,
                            contentDescription = event.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(204.dp)
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPillBadge(text = event.categoryName, color = accentColor)
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${event.venue} • ${event.eventDate}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            LiquidSecondaryButton(
                                text = "অনুরূপ অনুষ্ঠান বুক করুন",
                                onClick = { onBookCategory(event.categoryId) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (events.size >= 12) {
                item {
                    LiquidSecondaryButton(
                        text = "আরও আয়োজন লোড করুন",
                        onClick = onLoadMore,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
