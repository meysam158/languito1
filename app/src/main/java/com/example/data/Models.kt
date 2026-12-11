package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class InterfaceLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val isRtl: Boolean,
) {
    PERSIAN("fa", "فارسی", "Persian", true),
    ENGLISH_US("en_us", "English (US)", "American English", false),
    ENGLISH_GB("en_gb", "English (UK)", "British English", false),
    ARABIC("ar", "العربية", "Arabic", true);

    companion object {
        fun fromCode(code: String?): InterfaceLanguage =
            entries.firstOrNull { it.code == code } ?: PERSIAN
    }
}

enum class LearningTrack(
    val code: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
) {
    ENGLISH_US(
        "en_us",
        "انگلیسی آمریکایی کاربردی",
        "American English Mastery",
        "مکالمه، گرامر و تلفظ آمریکایی",
        "Everyday fluency & US idioms",
    ),
    ENGLISH_GB(
        "en_gb",
        "انگلیسی بریتانیایی آکادمیک",
        "British English Academic",
        "واژگان، گرامر و نگارش استاندارد بریتانیا",
        "UK vocabulary, spelling & tone",
    ),
    PERSIAN_TO_EN(
        "fa_to_en",
        "مبانی فارسی به انگلیسی",
        "Persian ↔ English Bridge",
        "ترجمه دوزبانه و ساختار جمله",
        "Bilingual syntax & daily cards",
    ),
    ARABIC_BASICS(
        "ar_basics",
        "مکالمه و رسم‌الخط عربی",
        "Arabic Script & Phrases",
        "آشنایی با واژگان و چیدمان راست‌به‌چپ",
        "RTL script, greetings & roots",
    );

    companion object {
        fun fromCode(code: String?): LearningTrack =
            entries.firstOrNull { it.code == code } ?: ENGLISH_US
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val interfaceLang: String = InterfaceLanguage.PERSIAN.code,
    val targetTrack: String = LearningTrack.ENGLISH_US.code,
    val xp: Long = 120L,
    val diamonds: Long = 60L,
    val streakDays: Long = 3L,
    val dailyGoalXp: Long = 50L,
    val vipMember: Boolean = false,
    val onboardingDone: Boolean = false,
    val darkThemeMode: String = ThemeMode.SYSTEM.code,
    val persianNumerals: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val completedLessons: List<String> = emptyList(),
    val masteredCardIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LessonResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val lessonTitle: String = "",
    val scorePercent: Long = 0L,
    val xpEarned: Long = 0L,
    val diamondsEarned: Long = 0L,
    @ServerTimestamp val completedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titleFa: String = "",
    val titleEn: String = "",
    val bodyFa: String = "",
    val bodyEn: String = "",
    val category: String = "streak",
    val unread: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorBadge: String = "Learner",
    val title: String = "",
    val body: String = "",
    val languageTag: String = "Persian",
    val likesCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val curatedDemo: Boolean = false,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val xp: Long = 0L,
    val streakDays: Long = 0L,
    val league: String = "Emerald",
    val vipMember: Boolean = false,
    val visibility: String = "public",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
