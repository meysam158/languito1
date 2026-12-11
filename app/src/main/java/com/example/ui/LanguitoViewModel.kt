package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.CommunityPost
import com.example.data.InterfaceLanguage
import com.example.data.LanguitoRepository
import com.example.data.LeaderboardEntry
import com.example.data.LearningTrack
import com.example.data.LessonResult
import com.example.data.LocalPreferencesStore
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BannerAlert(
    val messageFa: String,
    val messageEn: String,
    val isError: Boolean,
)

class LanguitoViewModel(
    private val repository: LanguitoRepository,
    private val localPrefs: LocalPreferencesStore,
    private val currentUserId: String,
    private val initialDisplayName: String,
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing user profile", root)
                emit(UiState.Error(root.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val lessonResultsState: StateFlow<UiState<List<LessonResult>>> =
        repository.observeLessonResults(currentUserId)
            .map<List<LessonResult>, UiState<List<LessonResult>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing lesson results", root)
                emit(UiState.Error(root.message ?: "Failed to load progress"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId)
            .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing notifications", root)
                emit(UiState.Error(root.message ?: "Failed to load notifications"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        repository.observeCommunityPosts()
            .map<List<CommunityPost>, UiState<List<CommunityPost>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing community posts", root)
                emit(UiState.Error(root.message ?: "Failed to load discussions"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard()
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing leaderboard", root)
                emit(UiState.Error(root.message ?: "Failed to load leaderboard"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val _banner = MutableStateFlow<BannerAlert?>(null)
    val banner: StateFlow<BannerAlert?> = _banner.asStateFlow()

    fun clearBanner() {
        _banner.value = null
    }

    fun initializeProfile(
        interfaceLang: InterfaceLanguage,
        themeMode: ThemeMode,
        persianNumerals: Boolean,
    ) {
        viewModelScope.launch {
            val res = repository.ensureProfileExists(
                userId = currentUserId,
                defaultName = initialDisplayName,
                interfaceLang = interfaceLang,
                themeMode = themeMode,
                persianNumerals = persianNumerals,
            )
            res.onFailure {
                _banner.value = BannerAlert(
                    "خطا در راه‌اندازی پروفایل ابری: ${it.localizedMessage}",
                    "Could not initialize cloud profile: ${it.localizedMessage}",
                    isError = true,
                )
            }
        }
    }

    fun completeOnboarding(
        displayName: String,
        interfaceLang: InterfaceLanguage,
        targetTrack: LearningTrack,
        dailyGoalXp: Int,
        notificationsEnabled: Boolean,
        persianNumerals: Boolean,
    ) {
        viewModelScope.launch {
            localPrefs.setInterfaceLanguage(interfaceLang)
            localPrefs.setPersianNumerals(persianNumerals)
            val res = repository.completeOnboarding(
                userId = currentUserId,
                displayName = displayName,
                interfaceLang = interfaceLang,
                targetTrack = targetTrack,
                dailyGoalXp = dailyGoalXp,
                notificationsEnabled = notificationsEnabled,
                persianNumerals = persianNumerals,
            )
            res.onFailure {
                _banner.value = BannerAlert(
                    "خطا در ذخیره تنظیمات شروع: ${it.localizedMessage}",
                    "Failed to save onboarding settings: ${it.localizedMessage}",
                    isError = true,
                )
            }
        }
    }

    fun updateLanguage(lang: InterfaceLanguage) {
        viewModelScope.launch {
            localPrefs.setInterfaceLanguage(lang)
            repository.updatePreferences(userId = currentUserId, interfaceLang = lang)
                .onFailure { showSaveError(it) }
        }
    }

    fun updateTrack(track: LearningTrack) {
        viewModelScope.launch {
            repository.updatePreferences(userId = currentUserId, targetTrack = track)
                .onFailure { showSaveError(it) }
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            localPrefs.setThemeMode(mode)
            repository.updatePreferences(userId = currentUserId, darkThemeMode = mode)
                .onFailure { showSaveError(it) }
        }
    }

    fun updatePersianNumerals(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setPersianNumerals(enabled)
            repository.updatePreferences(userId = currentUserId, persianNumerals = enabled)
                .onFailure { showSaveError(it) }
        }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(userId = currentUserId, notificationsEnabled = enabled)
                .onFailure { showSaveError(it) }
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            repository.updatePreferences(userId = currentUserId, onboardingDone = false)
                .onFailure { showSaveError(it) }
        }
    }

    fun completeLesson(
        profile: UserProfile,
        lessonId: String,
        lessonTitle: String,
        scorePercent: Int,
        xpEarned: Int,
        diamondsEarned: Int,
    ) {
        viewModelScope.launch {
            repository.recordLessonCompletion(
                profile = profile,
                lessonId = lessonId,
                lessonTitle = lessonTitle,
                scorePercent = scorePercent,
                xpEarned = xpEarned,
                diamondsEarned = diamondsEarned,
            ).onFailure { showSaveError(it) }
        }
    }

    fun toggleCardMastered(profile: UserProfile, cardId: String) {
        viewModelScope.launch {
            repository.toggleCardMastered(profile, cardId).onFailure { showSaveError(it) }
        }
    }

    fun claimDailyDiamonds(profile: UserProfile) {
        viewModelScope.launch {
            repository.spendOrClaimDiamonds(
                profile = profile,
                delta = 15L,
                bonusStreakDay = false,
                notificationTitleFa = "هدیه الماس روزانه دریافت شد",
                notificationTitleEn = "Daily Diamond Chest Claimed",
                notificationBodyFa = "۱۵ الماس به حساب آموزشی شما افزوده شد.",
                notificationBodyEn = "15 diamonds were added to your Languito balance.",
            ).onSuccess {
                _banner.value = BannerAlert(
                    "۱۵ الماس به موجودی شما اضافه شد!",
                    "+15 Diamonds added to your balance!",
                    isError = false,
                )
            }.onFailure { showSaveError(it) }
        }
    }

    fun purchaseShopItem(
        profile: UserProfile,
        cost: Long,
        activateVip: Boolean = false,
        bonusStreak: Boolean = false,
        successFa: String,
        successEn: String,
    ) {
        if (profile.diamonds < cost) {
            _banner.value = BannerAlert(
                "موجودی الماس کافی نیست. با تکمیل درس‌ها الماس بیشتری کسب کنید.",
                "Not enough diamonds. Complete lessons to earn more!",
                isError = true,
            )
            return
        }
        viewModelScope.launch {
            repository.spendOrClaimDiamonds(
                profile = profile,
                delta = -cost,
                activateVip = activateVip,
                bonusStreakDay = bonusStreak,
                notificationTitleFa = if (activateVip) "عضویت VIP فعال شد" else "خرید فروشگاه انجام شد",
                notificationTitleEn = if (activateVip) "VIP Scholar Activated" else "Shop Reward Unlocked",
                notificationBodyFa = successFa,
                notificationBodyEn = successEn,
            ).onSuccess {
                _banner.value = BannerAlert(successFa, successEn, isError = false)
            }.onFailure { showSaveError(it) }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, notifId)
                .onFailure { showSaveError(it) }
        }
    }

    fun publishCommunityPost(
        profile: UserProfile,
        title: String,
        body: String,
        languageTag: String,
        onPublished: () -> Unit,
    ) {
        if (title.trim().length < 2 || body.trim().length < 2) {
            _banner.value = BannerAlert(
                "عنوان و متن گفتگو باید حداقل ۲ کاراکتر داشته باشند.",
                "Title and message must each be at least 2 characters.",
                isError = true,
            )
            return
        }
        viewModelScope.launch {
            repository.createCommunityPost(profile, title, body, languageTag)
                .onSuccess {
                    _banner.value = BannerAlert(
                        "گفتگوی شما در انجمن منتشر شد.",
                        "Your discussion is now live in the community.",
                        isError = false,
                    )
                    onPublished()
                }
                .onFailure { showSaveError(it) }
        }
    }

    fun likeCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.likeCommunityPost(postId).onFailure { showSaveError(it) }
        }
    }

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPost(postId).onFailure { showSaveError(it) }
        }
    }

    private fun showSaveError(error: Throwable) {
        _banner.value = BannerAlert(
            "خطا در همگام‌سازی: ${error.localizedMessage ?: "نامشخص"}",
            "Sync error: ${error.localizedMessage ?: "Unknown"}",
            isError = true,
        )
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "LanguitoVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
