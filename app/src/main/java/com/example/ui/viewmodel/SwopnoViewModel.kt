package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EventCategory
import com.example.data.model.EventItem
import com.example.data.model.EventPackage
import com.example.data.model.FavoriteItem
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.PromoBanner
import com.example.data.model.SpecialOffer
import com.example.data.model.SslCommerzChannel
import com.example.data.model.SwopnoCatalogDefaults
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.preferences.SwopnoPreferences
import com.example.data.preferences.SwopnoUserSettings
import com.example.data.remote.PaymentBackendConfig
import com.example.data.remote.SslCommerzInitiateRequest
import com.example.data.remote.SslCommerzValidateRequest
import com.example.data.repository.SwopnoRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

sealed interface GatewaySessionUiState {
    data object Idle : GatewaySessionUiState
    data object Loading : GatewaySessionUiState
    data class OpenWebView(
        val paymentId: String,
        val bookingId: String,
        val tranId: String,
        val gatewayUrl: String
    ) : GatewaySessionUiState
    data class BackendConfigRequired(
        val paymentId: String,
        val bookingId: String,
        val tranId: String,
        val channelName: String,
        val amount: Long
    ) : GatewaySessionUiState
    data class VerifiedSuccess(
        val bookingId: String,
        val receiptNumber: String
    ) : GatewaySessionUiState
    data class FailedOrCancelled(val message: String) : GatewaySessionUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class SwopnoViewModel(
    private val repository: SwopnoRepository,
    private val preferences: SwopnoPreferences,
    val currentUserId: String
) : ViewModel() {

    companion object {
        private const val TAG = "SwopnoVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedComparePackageIds = MutableStateFlow<List<String>>(emptyList())
    val selectedComparePackageIds: StateFlow<List<String>> = _selectedComparePackageIds.asStateFlow()

    private val _gatewayState = MutableStateFlow<GatewaySessionUiState>(GatewaySessionUiState.Idle)
    val gatewayState: StateFlow<GatewaySessionUiState> = _gatewayState.asStateFlow()

    private val _runtimeBackendUrl = MutableStateFlow(PaymentBackendConfig.DEFAULT_BACKEND_URL)
    val runtimeBackendUrl: StateFlow<String> = _runtimeBackendUrl.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _eventsLimit = MutableStateFlow(12L)
    val eventsLimit: StateFlow<Long> = _eventsLimit.asStateFlow()

    private val _bookingsLimit = MutableStateFlow(20L)
    val bookingsLimit: StateFlow<Long> = _bookingsLimit.asStateFlow()

    private val _refreshTrigger = MutableStateFlow(0)

    val settingsState: StateFlow<SwopnoUserSettings> = preferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SwopnoUserSettings()
        )

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream observation error", rootError)
                emit(UiState.Error(rootError.message ?: "তথ্য লোড করতে সমস্যা হয়েছে।"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = initial
            )

    val userProfile: StateFlow<UserProfile?> = _refreshTrigger
        .flatMapLatest { repository.observeUserProfile(currentUserId) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val isAdmin: StateFlow<Boolean> = _refreshTrigger
        .flatMapLatest { repository.observeIsAdmin(currentUserId) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(false)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), false)

    val categoriesState: StateFlow<UiState<List<EventCategory>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin -> repository.observeCategories(includeInactiveForAdmin = admin) }
            .toUiStateFlow(UiState.Success(SwopnoCatalogDefaults.categories))

    val packagesState: StateFlow<UiState<List<EventPackage>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin -> repository.observePackages(includeInactiveForAdmin = admin) }
            .toUiStateFlow(UiState.Success(SwopnoCatalogDefaults.packages))

    val eventsState: StateFlow<UiState<List<EventItem>>> =
        combine(isAdmin, _eventsLimit, _refreshTrigger) { admin, limit, _ -> admin to limit }
            .flatMapLatest { (admin, limit) ->
                repository.observeEvents(includeInactiveForAdmin = admin, limit = limit)
            }
            .toUiStateFlow(UiState.Success(SwopnoCatalogDefaults.events))

    val offersState: StateFlow<UiState<List<SpecialOffer>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin -> repository.observeOffers(includeInactiveForAdmin = admin) }
            .toUiStateFlow(UiState.Success(SwopnoCatalogDefaults.offers))

    val bannersState: StateFlow<UiState<List<PromoBanner>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin -> repository.observePromoBanners(includeInactiveForAdmin = admin) }
            .toUiStateFlow(UiState.Success(SwopnoCatalogDefaults.banners))

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
        _refreshTrigger
            .flatMapLatest { repository.observeFavorites(currentUserId) }
            .toUiStateFlow()

    val userBookingsState: StateFlow<UiState<List<Booking>>> =
        combine(_bookingsLimit, _refreshTrigger) { limit, _ -> limit }
            .flatMapLatest { limit -> repository.observeUserBookings(currentUserId, limit = limit) }
            .toUiStateFlow()

    val userPaymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        _refreshTrigger
            .flatMapLatest { repository.observeUserPayments(currentUserId) }
            .toUiStateFlow()

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        _refreshTrigger
            .flatMapLatest { repository.observeNotifications(currentUserId) }
            .toUiStateFlow()

    // Admin-only streams (do not query when not admin to prevent PERMISSION_DENIED)
    val adminBookingsState: StateFlow<UiState<List<Booking>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin ->
                if (admin) repository.observeAllBookingsForAdmin() else flowOf(emptyList())
            }.toUiStateFlow()

    val adminPaymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin ->
                if (admin) repository.observeAllPaymentsForAdmin() else flowOf(emptyList())
            }.toUiStateFlow()

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        combine(isAdmin, _refreshTrigger) { admin, _ -> admin }
            .flatMapLatest { admin ->
                if (admin) repository.observeAllUsersForAdmin() else flowOf(emptyList())
            }.toUiStateFlow()

    init {
        viewModelScope.launch {
            settingsState.collect { saved ->
                if (saved.customBackendUrl.isNotBlank() &&
                    PaymentBackendConfig.isConfigured(saved.customBackendUrl)
                ) {
                    _runtimeBackendUrl.value = saved.customBackendUrl
                }
            }
        }
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.syncSignedInUserProfile(user)
            }
        }
        viewModelScope.launch {
            isAdmin.collect { admin ->
                if (admin) {
                    repository.adminSeedDefaultCatalog()
                }
            }
        }
    }

    fun retrySync() {
        _refreshTrigger.value += 1
        _toastEvents.tryEmit("ক্লাউড ডাটাবেস পুনরায় সিঙ্ক করা হচ্ছে...")
    }

    fun loadMoreEvents() {
        _eventsLimit.value = (_eventsLimit.value + 12L).coerceAtMost(100L)
    }

    fun loadMoreBookings() {
        _bookingsLimit.value = (_bookingsLimit.value + 20L).coerceAtMost(200L)
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkThemeEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
    }

    fun setOnboardingCompleted(done: Boolean) {
        viewModelScope.launch { preferences.setOnboardingCompleted(done) }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleComparePackage(packageId: String) {
        val current = _selectedComparePackageIds.value.toMutableList()
        if (current.contains(packageId)) {
            current.remove(packageId)
            _toastEvents.tryEmit("তুলনা তালিকা থেকে সরানো হয়েছে।")
        } else if (current.size >= 3) {
            _toastEvents.tryEmit("একসাথে সর্বোচ্চ ৩টি প্যাকেজ তুলনা করা যাবে।")
            return
        } else {
            current.add(packageId)
            _toastEvents.tryEmit("তুলনা তালিকায় যুক্ত হয়েছে (${current.size}/৩)।")
        }
        _selectedComparePackageIds.value = current
    }

    fun clearCompareSelection() {
        _selectedComparePackageIds.value = emptyList()
    }

    fun toggleFavorite(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        price: Long,
        imageKey: String,
        currentlyFavorite: Boolean
    ) {
        viewModelScope.launch {
            repository.toggleFavorite(
                itemId = itemId,
                itemType = itemType,
                title = title,
                subtitle = subtitle,
                price = price,
                imageKey = imageKey,
                currentlyFavorite = currentlyFavorite
            ).onSuccess { nowFav ->
                _toastEvents.tryEmit(
                    if (nowFav) "পছন্দের তালিকায় যুক্ত হয়েছে।" else "পছন্দের তালিকা থেকে সরানো হয়েছে।"
                )
            }.onFailure {
                _toastEvents.tryEmit("পছন্দ আপডেট করা যায়নি।")
            }
        }
    }

    fun updateProfile(name: String, phone: String, address: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateUserProfile(name, phone, address)
                .onSuccess { _toastEvents.tryEmit("প্রোফাইল সফলভাবে হালনাগাদ হয়েছে।") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "প্রোফাইল আপডেট ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun submitBooking(
        category: EventCategory,
        pkg: EventPackage,
        eventDate: String,
        eventTime: String,
        location: String,
        guestCount: Int,
        phone: String?,
        decorationPreference: String?,
        cateringPreference: String?,
        photographyOption: String?,
        lightingSoundOption: String?,
        notes: String?,
        promoCode: String?,
        discountAmount: Long,
        totalAmount: Long,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val user = Firebase.auth.currentUser
            val profile = userProfile.value
            val userName = profile?.name?.ifBlank { null } ?: user?.displayName ?: "সম্মানিত গ্রাহক"
            val userEmail = profile?.email?.ifBlank { null } ?: user?.email ?: "user@example.com"

            repository.createBooking(
                userName = userName,
                userEmail = userEmail,
                userPhone = phone ?: profile?.phone,
                category = category,
                pkg = pkg,
                eventDate = eventDate,
                eventTime = eventTime,
                location = location,
                guestCount = guestCount,
                totalAmount = totalAmount,
                decorationPreference = decorationPreference,
                cateringPreference = cateringPreference,
                photographyOption = photographyOption,
                lightingSoundOption = lightingSoundOption,
                notes = notes,
                promoCode = promoCode,
                discountAmount = discountAmount
            ).onSuccess { bookingId ->
                _toastEvents.tryEmit("বুকিং #$bookingId সফলভাবে জমা হয়েছে!")
                onCreated(bookingId)
            }.onFailure {
                _toastEvents.tryEmit(it.message ?: "বুকিং জমা দেওয়া যায়নি।")
            }
            _isBusy.value = false
        }
    }

    fun cancelBooking(bookingId: String, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.cancelBooking(bookingId, reason)
                .onSuccess { _toastEvents.tryEmit("বুকিং বাতিল করা হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("বুকিং বাতিল করা যায়নি।") }
            _isBusy.value = false
        }
    }

    fun requestRefund(booking: Booking, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.requestBookingRefund(booking, reason)
                .onSuccess { _toastEvents.tryEmit("রিফান্ড অনুরোধ পাঠানো হয়েছে।") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "রিফান্ড অনুরোধ পাঠানো যায়নি।") }
            _isBusy.value = false
        }
    }

    fun resetGatewayState() {
        _gatewayState.value = GatewaySessionUiState.Idle
    }

    fun updateRuntimeBackendUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isNotEmpty() && !trimmed.startsWith("https://", ignoreCase = true)) {
            _toastEvents.tryEmit("নিরাপত্তার জন্য শুধুমাত্র HTTPS সার্ভার URL গ্রহণযোগ্য।")
            return
        }
        _runtimeBackendUrl.value = trimmed
        viewModelScope.launch {
            preferences.setCustomBackendUrl(trimmed)
        }
        if (trimmed.isNotEmpty()) {
            _toastEvents.tryEmit("পেমেন্ট ব্যাকএন্ড URL সংরক্ষিত হয়েছে।")
        }
    }

    fun startSslCommerzPayment(
        booking: Booking,
        channel: SslCommerzChannel,
        sandboxMode: Boolean,
        customBackendUrl: String = _runtimeBackendUrl.value
    ) {
        viewModelScope.launch {
            _gatewayState.value = GatewaySessionUiState.Loading
            val tranId = "SWP_TXN_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4).uppercase()}"

            val recordResult = repository.initiateSslCommerzPaymentRecord(
                booking = booking,
                channelName = channel.displayName,
                transactionId = tranId,
                sandboxMode = sandboxMode
            )
            if (recordResult.isFailure) {
                _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(
                    recordResult.exceptionOrNull()?.message ?: "পেমেন্ট রেকর্ড তৈরি করা যায়নি।"
                )
                return@launch
            }
            val paymentId = recordResult.getOrThrow()

            val backendUrl = customBackendUrl.trim()
            if (!PaymentBackendConfig.isConfigured(backendUrl)) {
                _gatewayState.value = GatewaySessionUiState.BackendConfigRequired(
                    paymentId = paymentId,
                    bookingId = booking.id,
                    tranId = tranId,
                    channelName = channel.displayName,
                    amount = booking.totalAmount
                )
                return@launch
            }

            try {
                val idToken = Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
                    ?: throw IllegalStateException("ব্যবহারকারীর সেশন টোকেন পাওয়া যায়নি।")
                val api = PaymentBackendConfig.createApi(backendUrl)
                val response = api.initiatePayment(
                    bearerToken = "Bearer $idToken",
                    request = SslCommerzInitiateRequest(
                        bookingId = booking.id,
                        amount = booking.totalAmount,
                        currency = "BDT",
                        customerName = booking.userName,
                        customerEmail = booking.userEmail,
                        customerPhone = booking.userPhone ?: "01700000000",
                        preferredChannel = channel.name,
                        sandboxMode = sandboxMode
                    )
                )
                val body = response.body()
                val pageUrl = body?.gatewayPageUrl
                if (response.isSuccessful && body != null && !pageUrl.isNullOrBlank() &&
                    PaymentBackendConfig.isAllowedHttpsGatewayUrl(pageUrl)
                ) {
                    _gatewayState.value = GatewaySessionUiState.OpenWebView(
                        paymentId = paymentId,
                        bookingId = booking.id,
                        tranId = body.tranId ?: tranId,
                        gatewayUrl = pageUrl
                    )
                } else {
                    val err = body?.message ?: "SSLCOMMERZ গেটওয়ে শুরু করতে ব্যর্থ হয়েছে।"
                    repository.recordClientPaymentFailureOrCancel(paymentId, "FAILED", err)
                    _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(err)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "পেমেন্ট সার্ভারের সাথে সংযোগ করা যায়নি: ${e.localizedMessage ?: "নেটওয়ার্ক ত্রুটি"}"
                repository.recordClientPaymentFailureOrCancel(paymentId, "FAILED", msg)
                _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(msg)
            }
        }
    }

    fun validateGatewayCallback(
        paymentId: String,
        bookingId: String,
        tranId: String,
        valId: String,
        sandboxMode: Boolean,
        backendUrl: String = _runtimeBackendUrl.value
    ) {
        viewModelScope.launch {
            _gatewayState.value = GatewaySessionUiState.Loading
            if (!PaymentBackendConfig.isConfigured(backendUrl) || valId.isBlank()) {
                _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(
                    "সার্ভার-সাইড ভ্যালিডেশন ব্যর্থ: বৈধ val_id বা ব্যাকএন্ড সার্ভার পাওয়া যায়নি।"
                )
                return@launch
            }
            try {
                val idToken = Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
                    ?: throw IllegalStateException("টোকেন পাওয়া যায়নি।")
                val api = PaymentBackendConfig.createApi(backendUrl)
                val response = api.validatePayment(
                    bearerToken = "Bearer $idToken",
                    request = SslCommerzValidateRequest(
                        bookingId = bookingId,
                        tranId = tranId,
                        valId = valId,
                        sandboxMode = sandboxMode
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body != null && body.validated) {
                    _gatewayState.value = GatewaySessionUiState.VerifiedSuccess(
                        bookingId = bookingId,
                        receiptNumber = body.receiptNumber ?: "SWP-RCP-${bookingId.takeLast(6)}"
                    )
                } else {
                    val msg = body?.message ?: "সার্ভার-সাইড পেমেন্ট যাচাই সম্পন্ন হয়নি।"
                    repository.recordClientPaymentFailureOrCancel(paymentId, "FAILED", msg)
                    _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(msg)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "পেমেন্ট ভেরিফিকেশন ত্রুটি: ${e.localizedMessage ?: "অজানা ত্রুটি"}"
                repository.recordClientPaymentFailureOrCancel(paymentId, "FAILED", msg)
                _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(msg)
            }
        }
    }

    fun onGatewayCancelledOrFailed(paymentId: String, cancelled: Boolean) {
        viewModelScope.launch {
            val status = if (cancelled) "CANCELLED" else "FAILED"
            val msg = if (cancelled) "গ্রাহক পেমেন্ট বাতিল করেছেন।" else "পেমেন্ট গেটওয়েতে লেনদেন ব্যর্থ হয়েছে।"
            repository.recordClientPaymentFailureOrCancel(paymentId, status, msg)
            _gatewayState.value = GatewaySessionUiState.FailedOrCancelled(msg)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    // --- ADMIN ACTIONS ---

    fun adminSeedCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSeedDefaultCatalog()
                .onSuccess { _toastEvents.tryEmit("ডিফল্ট ক্যাটালগ ক্লাউড ডাটাবেসে যুক্ত হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("ক্যাটালগ সিড ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminUpdateBooking(
        booking: Booking,
        newStatus: BookingStatus,
        newPaymentStatus: PaymentStatus? = null,
        cancelReason: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminUpdateBookingStatus(booking, newStatus, newPaymentStatus, cancelReason)
                .onSuccess { _toastEvents.tryEmit("বুকিং স্ট্যাটাস আপডেট হয়েছে এবং গ্রাহককে জানানো হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("স্ট্যাটাস আপডেট ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminVerifyPayment(payment: PaymentRecord, approve: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminVerifyPayment(payment, approve)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (approve) "পেমেন্ট ভেরিফায়েড ও সম্পন্ন হিসেবে চিহ্নিত হয়েছে।" else "পেমেন্ট ব্যর্থ হিসেবে চিহ্নিত হয়েছে।"
                    )
                }
                .onFailure { _toastEvents.tryEmit("পেমেন্ট আপডেট ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminProcessRefund(
        booking: Booking,
        payment: PaymentRecord?,
        approve: Boolean,
        note: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminProcessRefund(booking, payment, approve, note)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (approve) "রিফান্ড অনুমোদন সম্পন্ন হয়েছে।" else "রিফান্ড অনুরোধ প্রত্যাখ্যান করা হয়েছে।"
                    )
                }
                .onFailure { _toastEvents.tryEmit("রিফান্ড প্রক্রিয়া ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminSaveCategory(category: EventCategory) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSaveCategory(category)
                .onSuccess { _toastEvents.tryEmit("ক্যাটাগরি সংরক্ষণ করা হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("ক্যাটাগরি সংরক্ষণ ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminSavePackage(pkg: EventPackage) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSavePackage(pkg)
                .onSuccess { _toastEvents.tryEmit("প্যাকেজ সংরক্ষণ করা হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("প্যাকেজ সংরক্ষণ ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminSaveOffer(offer: SpecialOffer) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSaveOffer(offer)
                .onSuccess { _toastEvents.tryEmit("অফার সংরক্ষণ করা হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("অফার সংরক্ষণ ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminSaveEvent(eventItem: EventItem) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSaveEvent(eventItem)
                .onSuccess { _toastEvents.tryEmit("ইভেন্ট সংরক্ষণ করা হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("ইভেন্ট সংরক্ষণ ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminSaveBanner(banner: PromoBanner) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSaveBanner(banner)
                .onSuccess { _toastEvents.tryEmit("ব্যানার সংরক্ষণ করা হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("ব্যানার সংরক্ষণ ব্যর্থ হয়েছে।") }
            _isBusy.value = false
        }
    }

    fun adminSendCustomerNotification(userId: String, title: String, message: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSendNotification(userId, title, message, "ADMIN")
                .onSuccess { _toastEvents.tryEmit("গ্রাহককে বিজ্ঞপ্তি পাঠানো হয়েছে।") }
                .onFailure { _toastEvents.tryEmit("বিজ্ঞপ্তি পাঠানো যায়নি।") }
            _isBusy.value = false
        }
    }
}
