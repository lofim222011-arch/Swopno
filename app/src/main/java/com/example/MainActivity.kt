package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.GoogleAuthManager
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EventCategory
import com.example.data.model.EventItem
import com.example.data.model.EventPackage
import com.example.data.model.PaymentStatus
import com.example.data.model.PromoBanner
import com.example.data.model.SpecialOffer
import com.example.data.model.SwopnoCatalogDefaults
import com.example.data.model.UiState
import com.example.data.preferences.SwopnoPreferences
import com.example.data.preferences.SwopnoUserSettings
import com.example.data.repository.SwopnoRepository
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BookingTabScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.DigitalReceiptScreen
import com.example.ui.screens.EventGalleryScreen
import com.example.ui.screens.EventsCatalogScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPageType
import com.example.ui.screens.InfoPolicyScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PackageComparisonScreen
import com.example.ui.screens.PaymentGatewayScreen
import com.example.ui.screens.PaymentHistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SwopnoOnboardingScreen
import com.example.ui.screens.SwopnoSplashScreen
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.FloatingLiquidBottomBar
import com.example.ui.theme.LiquidFloatingQuickButton
import com.example.ui.theme.LiquidGlassBackground
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalSwopnoDarkTheme
import com.example.ui.theme.NavTabItem
import com.example.ui.theme.SwopnoTheme
import com.example.ui.viewmodel.SwopnoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object Routes {
    const val TAB_HOME = "home"
    const val TAB_EVENTS = "events"
    const val TAB_BOOKING = "booking"
    const val TAB_FAVORITES = "favorites"
    const val TAB_PROFILE = "profile"
}

sealed interface SubScreen {
    data object None : SubScreen
    data class CategoryDetail(val categoryId: String) : SubScreen
    data class Payment(val bookingId: String) : SubScreen
    data object PaymentHistory : SubScreen
    data class Receipt(val bookingId: String) : SubScreen
    data object Compare : SubScreen
    data object Gallery : SubScreen
    data object Notifications : SubScreen
    data object Settings : SubScreen
    data object Admin : SubScreen
    data class Info(val type: InfoPageType) : SubScreen
}

private var processSplashAlreadyDisplayed = false

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var isInitialSettingsReady = false
        splashScreen.setKeepOnScreenCondition { !isInitialSettingsReady }

        setContent {
            AppContent(
                onSettingsReady = { isInitialSettingsReady = true }
            )
        }
    }
}

@Composable
fun AppContent(
    onSettingsReady: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember(context) { SwopnoPreferences(context) }

    var settings by remember { mutableStateOf(SwopnoUserSettings()) }
    var settingsLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(preferences) {
        preferences.settingsFlow.collect { loaded ->
            settings = loaded
            if (!settingsLoaded) {
                settingsLoaded = true
                onSettingsReady()
            }
        }
    }

    var splashCompleted by rememberSaveable { mutableStateOf(processSplashAlreadyDisplayed) }
    var replayOnboardingRequested by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (!settingsLoaded) return

    val rootStage = when {
        !splashCompleted -> "splash"
        !settings.onboardingCompleted || replayOnboardingRequested -> "onboarding"
        currentUser == null -> "auth"
        else -> "home_${currentUser?.uid}"
    }

    SwopnoTheme(darkTheme = settings.darkThemeEnabled) {
        AnimatedContent(
            targetState = rootStage,
            transitionSpec = {
                fadeIn(tween(380)) togetherWith fadeOut(tween(260))
            },
            label = "swopno_root_flow"
        ) { stage ->
            when {
                stage == "splash" -> {
                    SwopnoSplashScreen(
                        canSkip = settings.onboardingCompleted,
                        onFinished = {
                            processSplashAlreadyDisplayed = true
                            splashCompleted = true
                        }
                    )
                }

                stage == "onboarding" -> {
                    SwopnoOnboardingScreen(
                        onComplete = {
                            replayOnboardingRequested = false
                            scope.launch { preferences.setOnboardingCompleted(true) }
                        }
                    )
                }

                stage == "auth" -> {
                    AuthScreen(
                        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                        onReplayOnboarding = { replayOnboardingRequested = true }
                    )
                }

                else -> {
                    val user = currentUser
                    if (user != null) {
                        key(user.uid) {
                            AuthenticatedSwopnoShell(
                                currentUserId = user.uid,
                                fallbackEmail = user.email ?: "",
                                fallbackName = user.displayName ?: "সম্মানিত অতিথি",
                                fallbackPhotoUrl = user.photoUrl?.toString(),
                                preferences = preferences,
                                settings = settings,
                                onReplayOnboarding = { replayOnboardingRequested = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedSwopnoShell(
    currentUserId: String,
    fallbackEmail: String,
    fallbackName: String,
    fallbackPhotoUrl: String?,
    preferences: SwopnoPreferences,
    settings: SwopnoUserSettings,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: SwopnoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = SwopnoRepository.configurePersistentFirestore(app)
                SwopnoViewModel(SwopnoRepository(db), preferences, currentUserId)
            }
        }
    )

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val compareIds by viewModel.selectedComparePackageIds.collectAsStateWithLifecycle()
    val gatewayState by viewModel.gatewayState.collectAsStateWithLifecycle()
    val runtimeBackendUrl by viewModel.runtimeBackendUrl.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val packagesState by viewModel.packagesState.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val offersState by viewModel.offersState.collectAsStateWithLifecycle()
    val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val userBookingsState by viewModel.userBookingsState.collectAsStateWithLifecycle()
    val userPaymentsState by viewModel.userPaymentsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val adminBookingsState by viewModel.adminBookingsState.collectAsStateWithLifecycle()
    val adminPaymentsState by viewModel.adminPaymentsState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()

    val categories: List<EventCategory> = (categoriesState as? UiState.Success)?.data ?: SwopnoCatalogDefaults.categories
    val packages: List<EventPackage> = (packagesState as? UiState.Success)?.data ?: SwopnoCatalogDefaults.packages
    val events: List<EventItem> = (eventsState as? UiState.Success)?.data ?: SwopnoCatalogDefaults.events
    val offers: List<SpecialOffer> = (offersState as? UiState.Success)?.data ?: SwopnoCatalogDefaults.offers
    val banners: List<PromoBanner> = (bannersState as? UiState.Success)?.data ?: SwopnoCatalogDefaults.banners
    val favorites = (favoritesState as? UiState.Success)?.data ?: emptyList()
    val userBookings = (userBookingsState as? UiState.Success)?.data ?: emptyList()
    val userPayments = (userPaymentsState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val adminBookings = (adminBookingsState as? UiState.Success)?.data ?: emptyList()
    val adminPayments = (adminPaymentsState as? UiState.Success)?.data ?: emptyList()
    val adminUsers = (adminUsersState as? UiState.Success)?.data ?: emptyList()

    val isCatalogLoading = categoriesState is UiState.Loading || packagesState is UiState.Loading
    val catalogError = (categoriesState as? UiState.Error)?.message
        ?: (packagesState as? UiState.Error)?.message
        ?: (eventsState as? UiState.Error)?.message

    val pendingPaymentsCount = remember(userBookings) {
        userBookings.count {
            it.bookingStatusEnum in listOf(
                BookingStatus.PENDING,
                BookingStatus.APPROVED,
                BookingStatus.PAYMENT_PENDING
            ) && it.paymentStatusEnum != PaymentStatus.PAID
        }
    }

    var selectedTab by remember { mutableStateOf(Routes.TAB_HOME) }
    var subScreen by remember { mutableStateOf<SubScreen>(SubScreen.None) }
    var preselectedCategoryId by remember { mutableStateOf<String?>(null) }
    var preselectedPackageId by remember { mutableStateOf<String?>(null) }
    var preselectedPromoCode by remember { mutableStateOf<String?>(null) }
    var preselectedServiceTag by remember { mutableStateOf<String?>(null) }
    var openBookingHistory by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navTabs = remember {
        listOf(
            NavTabItem(Routes.TAB_HOME, "হোম", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavTabItem(Routes.TAB_EVENTS, "অনুষ্ঠান", Icons.Rounded.Celebration, Icons.Outlined.Celebration, "nav_events"),
            NavTabItem(Routes.TAB_BOOKING, "বুকিং", Icons.Rounded.EventNote, Icons.Outlined.EventNote, "nav_booking"),
            NavTabItem(Routes.TAB_FAVORITES, "পছন্দ", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
            NavTabItem(Routes.TAB_PROFILE, "প্রোফাইল", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val showQuickFab = subScreen == SubScreen.None &&
        (selectedTab == Routes.TAB_HOME || selectedTab == Routes.TAB_EVENTS)

    LiquidGlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (showQuickFab) {
                    LiquidFloatingQuickButton(
                        text = "দ্রুত বুকিং",
                        icon = Icons.Rounded.EventNote,
                        onClick = {
                            preselectedCategoryId = null
                            preselectedPackageId = null
                            preselectedPromoCode = null
                            preselectedServiceTag = null
                            openBookingHistory = false
                            selectedTab = Routes.TAB_BOOKING
                        },
                        testTag = "floating_quick_booking_button"
                    )
                }
            },
            bottomBar = {
                if (subScreen == SubScreen.None) {
                    FloatingLiquidBottomBar(
                        tabs = navTabs,
                        selectedRoute = selectedTab,
                        onSelect = { route ->
                            if (route == Routes.TAB_BOOKING && selectedTab != Routes.TAB_BOOKING) {
                                openBookingHistory = false
                            }
                            selectedTab = route
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                val navKey = if (subScreen == SubScreen.None) "tab_$selectedTab" else "sub_$subScreen"
                AnimatedContent(
                    targetState = navKey to subScreen,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 28 }) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "swopno_screen_transition"
                ) { (_, currentSub) ->
                    when (currentSub) {
                        is SubScreen.CategoryDetail -> {
                            val cat = categories.firstOrNull { it.id == currentSub.categoryId } ?: categories.first()
                            CategoryDetailScreen(
                                category = cat,
                                packages = packages,
                                favorites = favorites,
                                comparePackageIds = compareIds,
                                onBack = { subScreen = SubScreen.None },
                                onBookPackage = { pkg ->
                                    preselectedCategoryId = pkg.categoryId
                                    preselectedPackageId = pkg.id
                                    preselectedPromoCode = null
                                    preselectedServiceTag = null
                                    openBookingHistory = false
                                    subScreen = SubScreen.None
                                    selectedTab = Routes.TAB_BOOKING
                                },
                                onToggleFavoritePackage = { pkg, isFav ->
                                    viewModel.toggleFavorite(
                                        itemId = pkg.id,
                                        itemType = "PACKAGE",
                                        title = pkg.name,
                                        subtitle = pkg.categoryName,
                                        price = pkg.price,
                                        imageKey = pkg.imageKey,
                                        currentlyFavorite = isFav
                                    )
                                },
                                onToggleComparePackage = viewModel::toggleComparePackage
                            )
                        }

                        is SubScreen.Payment -> {
                            val booking: Booking? = (userBookings + adminBookings).firstOrNull { it.id == currentSub.bookingId }
                            if (booking != null) {
                                PaymentGatewayScreen(
                                    booking = booking,
                                    gatewayState = gatewayState,
                                    runtimeBackendUrl = runtimeBackendUrl,
                                    onUpdateBackendUrl = viewModel::updateRuntimeBackendUrl,
                                    onInitiatePayment = { channel, sandbox ->
                                        viewModel.startSslCommerzPayment(booking, channel, sandbox)
                                    },
                                    onValidateCallback = { payId, bId, tranId, valId, sandbox ->
                                        viewModel.validateGatewayCallback(payId, bId, tranId, valId, sandbox)
                                    },
                                    onCancelOrFailGateway = viewModel::onGatewayCancelledOrFailed,
                                    onResetGatewayState = viewModel::resetGatewayState,
                                    onOpenReceipt = { bId -> subScreen = SubScreen.Receipt(bId) },
                                    onBack = { subScreen = SubScreen.None }
                                )
                            } else {
                                BackHandler { subScreen = SubScreen.None }
                                val isDark = LocalSwopnoDarkTheme.current
                                val accentColor = if (isDark) ChampagneBright else EmeraldVelvet
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LiquidGlassCard(elevated = true) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(color = accentColor)
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                text = "পেমেন্ট সেশন প্রস্তুত হচ্ছে...",
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SubScreen.PaymentHistory -> {
                            PaymentHistoryScreen(
                                bookings = userBookings,
                                payments = userPayments,
                                onPayBooking = { booking ->
                                    viewModel.resetGatewayState()
                                    subScreen = SubScreen.Payment(booking.id)
                                },
                                onOpenReceipt = { bId -> subScreen = SubScreen.Receipt(bId) },
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        is SubScreen.Receipt -> {
                            val booking = (userBookings + adminBookings).firstOrNull { it.id == currentSub.bookingId }
                            if (booking != null) {
                                DigitalReceiptScreen(
                                    booking = booking,
                                    onBack = { subScreen = SubScreen.None }
                                )
                            } else {
                                BackHandler { subScreen = SubScreen.None }
                            }
                        }

                        SubScreen.Compare -> {
                            PackageComparisonScreen(
                                allPackages = packages,
                                selectedPackageIds = compareIds,
                                onTogglePackage = viewModel::toggleComparePackage,
                                onBookPackage = { pkg ->
                                    preselectedCategoryId = pkg.categoryId
                                    preselectedPackageId = pkg.id
                                    preselectedPromoCode = null
                                    preselectedServiceTag = null
                                    openBookingHistory = false
                                    subScreen = SubScreen.None
                                    selectedTab = Routes.TAB_BOOKING
                                },
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        SubScreen.Gallery -> {
                            EventGalleryScreen(
                                events = events,
                                onBookCategory = { catId ->
                                    preselectedCategoryId = catId
                                    preselectedPackageId = null
                                    preselectedPromoCode = null
                                    preselectedServiceTag = null
                                    openBookingHistory = false
                                    subScreen = SubScreen.None
                                    selectedTab = Routes.TAB_BOOKING
                                },
                                onLoadMore = viewModel::loadMoreEvents,
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        SubScreen.Notifications -> {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkRead = viewModel::markNotificationRead,
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        SubScreen.Settings -> {
                            SettingsScreen(
                                settings = settings,
                                runtimeBackendUrl = runtimeBackendUrl,
                                onToggleDarkTheme = viewModel::setDarkTheme,
                                onToggleNotifications = viewModel::setNotificationsEnabled,
                                onUpdateBackendUrl = viewModel::updateRuntimeBackendUrl,
                                onRetrySync = viewModel::retrySync,
                                onReplayOnboarding = {
                                    subScreen = SubScreen.None
                                    onReplayOnboarding()
                                },
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        SubScreen.Admin -> {
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                bookings = adminBookings,
                                categories = categories,
                                packages = packages,
                                offers = offers,
                                banners = banners,
                                events = events,
                                payments = adminPayments,
                                users = adminUsers,
                                isBusy = isBusy,
                                onSeedCatalog = viewModel::adminSeedCatalog,
                                onUpdateBookingStatus = viewModel::adminUpdateBooking,
                                onVerifyPayment = viewModel::adminVerifyPayment,
                                onProcessRefund = viewModel::adminProcessRefund,
                                onSaveCategory = viewModel::adminSaveCategory,
                                onSavePackage = viewModel::adminSavePackage,
                                onSaveOffer = viewModel::adminSaveOffer,
                                onSaveBanner = viewModel::adminSaveBanner,
                                onSaveEvent = viewModel::adminSaveEvent,
                                onSendNotification = viewModel::adminSendCustomerNotification,
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        is SubScreen.Info -> {
                            InfoPolicyScreen(
                                type = currentSub.type,
                                onBack = { subScreen = SubScreen.None }
                            )
                        }

                        SubScreen.None -> {
                            when (selectedTab) {
                                Routes.TAB_HOME -> {
                                    HomeScreen(
                                        userProfile = userProfile,
                                        isAdmin = isAdmin,
                                        searchQuery = searchQuery,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        banners = banners,
                                        categories = categories,
                                        packages = packages,
                                        events = events,
                                        offers = offers,
                                        favorites = favorites,
                                        notifications = notifications,
                                        userBookings = userBookings,
                                        adminBookings = adminBookings,
                                        pendingPaymentsCount = pendingPaymentsCount,
                                        comparePackageIds = compareIds,
                                        isCatalogLoading = isCatalogLoading,
                                        catalogError = catalogError,
                                        onRetrySync = viewModel::retrySync,
                                        onQuickBook = {
                                            preselectedCategoryId = null
                                            preselectedPackageId = null
                                            preselectedPromoCode = null
                                            preselectedServiceTag = null
                                            openBookingHistory = false
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onCategoryClick = { catId -> subScreen = SubScreen.CategoryDetail(catId) },
                                        onBookPackage = { pkg ->
                                            preselectedCategoryId = pkg.categoryId
                                            preselectedPackageId = pkg.id
                                            preselectedPromoCode = null
                                            preselectedServiceTag = null
                                            openBookingHistory = false
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onSelectService = { service ->
                                            preselectedCategoryId = null
                                            preselectedPackageId = null
                                            preselectedPromoCode = null
                                            preselectedServiceTag = service.serviceTag
                                            openBookingHistory = false
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onApplyOffer = { offer ->
                                            preselectedCategoryId = offer.categoryId
                                            preselectedPackageId = null
                                            preselectedPromoCode = offer.promoCode
                                            preselectedServiceTag = null
                                            openBookingHistory = false
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onToggleFavoritePackage = { pkg, isFav ->
                                            viewModel.toggleFavorite(
                                                itemId = pkg.id,
                                                itemType = "PACKAGE",
                                                title = pkg.name,
                                                subtitle = pkg.categoryName,
                                                price = pkg.price,
                                                imageKey = pkg.imageKey,
                                                currentlyFavorite = isFav
                                            )
                                        },
                                        onToggleComparePackage = viewModel::toggleComparePackage,
                                        onOpenBookingHistory = {
                                            openBookingHistory = true
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onPayBooking = { booking ->
                                            viewModel.resetGatewayState()
                                            subScreen = SubScreen.Payment(booking.id)
                                        },
                                        onOpenNotifications = { subScreen = SubScreen.Notifications },
                                        onOpenPaymentHistory = { subScreen = SubScreen.PaymentHistory },
                                        onOpenProfile = { selectedTab = Routes.TAB_PROFILE },
                                        onOpenAdmin = { subScreen = SubScreen.Admin },
                                        onOpenGallery = { subScreen = SubScreen.Gallery },
                                        onOpenCompare = { subScreen = SubScreen.Compare },
                                        onSeeAllCategories = { selectedTab = Routes.TAB_EVENTS }
                                    )
                                }

                                Routes.TAB_EVENTS -> {
                                    EventsCatalogScreen(
                                        categories = categories,
                                        packages = packages,
                                        favorites = favorites,
                                        comparePackageIds = compareIds,
                                        onCategoryClick = { catId -> subScreen = SubScreen.CategoryDetail(catId) },
                                        onBookCategory = { cat ->
                                            preselectedCategoryId = cat.id
                                            preselectedPackageId = null
                                            preselectedPromoCode = null
                                            preselectedServiceTag = null
                                            openBookingHistory = false
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onToggleFavoriteCategory = { cat, isFav ->
                                            viewModel.toggleFavorite(
                                                itemId = cat.id,
                                                itemType = "CATEGORY",
                                                title = cat.name,
                                                subtitle = cat.description,
                                                price = cat.startingPrice,
                                                imageKey = cat.imageKey,
                                                currentlyFavorite = isFav
                                            )
                                        },
                                        onOpenCompare = { subScreen = SubScreen.Compare },
                                        onOpenGallery = { subScreen = SubScreen.Gallery }
                                    )
                                }

                                Routes.TAB_BOOKING -> {
                                    BookingTabScreen(
                                        categories = categories,
                                        packages = packages,
                                        offers = offers,
                                        bookings = userBookings,
                                        userProfile = userProfile,
                                        preselectedCategoryId = preselectedCategoryId,
                                        preselectedPackageId = preselectedPackageId,
                                        preselectedPromoCode = preselectedPromoCode,
                                        preselectedServiceTag = preselectedServiceTag,
                                        initialShowHistory = openBookingHistory,
                                        isBusy = isBusy,
                                        onSubmitBooking = viewModel::submitBooking,
                                        onCancelBooking = viewModel::cancelBooking,
                                        onRequestRefund = viewModel::requestRefund,
                                        onLoadMoreBookings = viewModel::loadMoreBookings,
                                        onPayBooking = { booking ->
                                            viewModel.resetGatewayState()
                                            subScreen = SubScreen.Payment(booking.id)
                                        },
                                        onPayBookingById = { bookingId ->
                                            viewModel.resetGatewayState()
                                            openBookingHistory = true
                                            subScreen = SubScreen.Payment(bookingId)
                                        },
                                        onOpenPaymentHistory = { subScreen = SubScreen.PaymentHistory },
                                        onViewReceipt = { booking ->
                                            subScreen = SubScreen.Receipt(booking.id)
                                        }
                                    )
                                }

                                Routes.TAB_FAVORITES -> {
                                    FavoritesScreen(
                                        favorites = favorites,
                                        isLoading = favoritesState is UiState.Loading,
                                        onRemoveFavorite = { fav ->
                                            viewModel.toggleFavorite(
                                                itemId = fav.itemId,
                                                itemType = fav.itemType,
                                                title = fav.title,
                                                subtitle = fav.subtitle,
                                                price = fav.price,
                                                imageKey = fav.imageKey,
                                                currentlyFavorite = true
                                            )
                                        },
                                        onBookFavorite = { fav ->
                                            if (fav.itemType == "CATEGORY") {
                                                preselectedCategoryId = fav.itemId
                                                preselectedPackageId = null
                                            } else {
                                                preselectedPackageId = fav.itemId
                                                preselectedCategoryId = packages.firstOrNull { it.id == fav.itemId }?.categoryId
                                            }
                                            preselectedPromoCode = null
                                            preselectedServiceTag = null
                                            openBookingHistory = false
                                            selectedTab = Routes.TAB_BOOKING
                                        },
                                        onExploreEvents = { selectedTab = Routes.TAB_EVENTS }
                                    )
                                }

                                Routes.TAB_PROFILE -> {
                                    ProfileScreen(
                                        userProfile = userProfile,
                                        fallbackEmail = fallbackEmail,
                                        fallbackName = fallbackName,
                                        fallbackPhotoUrl = fallbackPhotoUrl,
                                        isAdmin = isAdmin,
                                        unreadNotificationsCount = notifications.count { !it.read },
                                        pendingPaymentsCount = pendingPaymentsCount,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onOpenPaymentHistory = { subScreen = SubScreen.PaymentHistory },
                                        onOpenNotifications = { subScreen = SubScreen.Notifications },
                                        onOpenGallery = { subScreen = SubScreen.Gallery },
                                        onOpenCompare = { subScreen = SubScreen.Compare },
                                        onOpenSettings = { subScreen = SubScreen.Settings },
                                        onOpenAdmin = { subScreen = SubScreen.Admin },
                                        onOpenInfoPage = { type -> subScreen = SubScreen.Info(type) },
                                        onSignOut = {
                                            GoogleAuthManager.signOut(credentialManager, scope)
                                        }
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
