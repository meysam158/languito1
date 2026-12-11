package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LanguitoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeLessonResults(userId: String): Flow<List<LessonResult>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user lesson history observation." }
        val path = "users/$uid/lessonResults"
        emitAll(
            db.collection("users").document(uid).collection("lessonResults")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LessonResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.completedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user notifications observation." }
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val uid = requireUserId()
        val path = "communityPosts"
        emitAll(
            db.collection("communityPosts")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboardEntries"
        emitAll(
            db.collection("leaderboardEntries")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.xp }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(
        userId: String,
        defaultName: String,
        interfaceLang: InterfaceLanguage,
        themeMode: ThemeMode,
        persianNumerals: Boolean,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val userDoc = db.collection("users").document(uid)
            val snap = userDoc.get().await()
            if (!snap.exists()) {
                val safeName = defaultName.trim().ifBlank { "زبان‌آموز" }.take(60)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "interfaceLang" to interfaceLang.code,
                    "targetTrack" to LearningTrack.ENGLISH_US.code,
                    "xp" to 120L,
                    "diamonds" to 60L,
                    "streakDays" to 3L,
                    "dailyGoalXp" to 50L,
                    "vipMember" to false,
                    "onboardingDone" to false,
                    "darkThemeMode" to themeMode.code,
                    "persianNumerals" to persianNumerals,
                    "notificationsEnabled" to true,
                    "completedLessons" to emptyList<String>(),
                    "masteredCardIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userDoc.set(payload).await()
                syncLeaderboardEntry(uid, safeName, 120L, 3L, false)
                seedWelcomeNotification(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        userId: String,
        displayName: String,
        interfaceLang: InterfaceLanguage,
        targetTrack: LearningTrack,
        dailyGoalXp: Int,
        notificationsEnabled: Boolean,
        persianNumerals: Boolean,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeName = displayName.trim().ifBlank { "زبان‌آموز" }.take(60)
            val clampedGoal = dailyGoalXp.coerceIn(10, 500).toLong()
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to safeName,
                    "interfaceLang" to interfaceLang.code,
                    "targetTrack" to targetTrack.code,
                    "dailyGoalXp" to clampedGoal,
                    "notificationsEnabled" to notificationsEnabled,
                    "persianNumerals" to persianNumerals,
                    "onboardingDone" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            syncLeaderboardDisplayName(uid, safeName)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        interfaceLang: InterfaceLanguage? = null,
        targetTrack: LearningTrack? = null,
        darkThemeMode: ThemeMode? = null,
        persianNumerals: Boolean? = null,
        notificationsEnabled: Boolean? = null,
        onboardingDone: Boolean? = null,
        displayName: String? = null,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            interfaceLang?.let { updates["interfaceLang"] = it.code }
            targetTrack?.let { updates["targetTrack"] = it.code }
            darkThemeMode?.let { updates["darkThemeMode"] = it.code }
            persianNumerals?.let { updates["persianNumerals"] = it }
            notificationsEnabled?.let { updates["notificationsEnabled"] = it }
            onboardingDone?.let { updates["onboardingDone"] = it }
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(60) }

            db.collection("users").document(uid).update(updates).await()
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                syncLeaderboardDisplayName(uid, it.take(60))
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompletion(
        profile: UserProfile,
        lessonId: String,
        lessonTitle: String,
        scorePercent: Int,
        xpEarned: Int,
        diamondsEarned: Int,
    ): Result<Unit> {
        val resultPath = "users/${profile.userId}/lessonResults"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            require(lessonId.isNotBlank() && lessonId.length <= 64)
            val safeTitle = lessonTitle.trim().ifBlank { lessonId }.take(120)
            val safeScore = scorePercent.coerceIn(0, 100).toLong()
            val safeXp = xpEarned.coerceIn(0, 5000).toLong()
            val safeDiamonds = diamondsEarned.coerceIn(0, 1000).toLong()

            val newXp = (profile.xp + safeXp).coerceAtMost(1_000_000L)
            val newDiamonds = (profile.diamonds + safeDiamonds).coerceAtMost(100_000L)
            val updatedCompleted = (profile.completedLessons + lessonId).distinct().take(100)

            val resultRef = db.collection("users").document(uid)
                .collection("lessonResults").document()
            resultRef.set(
                mapOf(
                    "userId" to uid,
                    "lessonId" to lessonId,
                    "lessonTitle" to safeTitle,
                    "scorePercent" to safeScore,
                    "xpEarned" to safeXp,
                    "diamondsEarned" to safeDiamonds,
                    "completedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "diamonds" to newDiamonds,
                    "completedLessons" to updatedCompleted,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            syncLeaderboardEntry(uid, profile.displayName, newXp, profile.streakDays, profile.vipMember)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, resultPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCardMastered(profile: UserProfile, cardId: String): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            val updated = if (cardId in profile.masteredCardIds) {
                profile.masteredCardIds - cardId
            } else {
                (profile.masteredCardIds + cardId).distinct().take(200)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "masteredCardIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun spendOrClaimDiamonds(
        profile: UserProfile,
        delta: Long,
        activateVip: Boolean = false,
        bonusStreakDay: Boolean = false,
        notificationTitleFa: String? = null,
        notificationTitleEn: String? = null,
        notificationBodyFa: String? = null,
        notificationBodyEn: String? = null,
    ): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            val targetDiamonds = profile.diamonds + delta
            require(targetDiamonds >= 0L) { "Insufficient diamonds" }
            val newStreak = if (bonusStreakDay) profile.streakDays + 1L else profile.streakDays
            val newVip = if (activateVip) true else profile.vipMember

            db.collection("users").document(uid).update(
                mapOf(
                    "diamonds" to targetDiamonds.coerceAtMost(100_000L),
                    "streakDays" to newStreak.coerceAtMost(10_000L),
                    "vipMember" to newVip,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            if (activateVip || bonusStreakDay) {
                syncLeaderboardEntry(uid, profile.displayName, profile.xp, newStreak, newVip)
            }

            if (notificationTitleFa != null && notificationTitleEn != null &&
                notificationBodyFa != null && notificationBodyEn != null
            ) {
                db.collection("users").document(uid).collection("notifications").document().set(
                    mapOf(
                        "userId" to uid,
                        "titleFa" to notificationTitleFa.take(120),
                        "titleEn" to notificationTitleEn.take(120),
                        "bodyFa" to notificationBodyFa.take(300),
                        "bodyEn" to notificationBodyEn.take(300),
                        "category" to if (activateVip) "vip" else "streak",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(userId: String, notifId: String): Result<Unit> {
        val path = "users/$userId/notifications/$notifId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid)
                .collection("notifications").document(notifId)
                .update(mapOf("unread" to false))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCommunityPost(
        profile: UserProfile,
        title: String,
        body: String,
        languageTag: String,
    ): Result<Unit> {
        val path = "communityPosts"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch." }
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            require(cleanTitle.length in 2..120) { "Title must be 2 to 120 characters." }
            require(cleanBody.length in 2..800) { "Body must be 2 to 800 characters." }
            val allowedTag = if (languageTag in listOf("Persian", "English US", "English UK", "Arabic")) {
                languageTag
            } else "Persian"
            val docRef = db.collection("communityPosts").document()
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to profile.displayName.take(60),
                    "authorBadge" to if (profile.vipMember) "VIP" else "Scholar",
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "languageTag" to allowedTag,
                    "likesCount" to 0L,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeCommunityPost(postId: String): Result<Unit> {
        val path = "communityPosts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank())
            db.collection("communityPosts").document(postId)
                .update(
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val path = "communityPosts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank())
            db.collection("communityPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboardEntry(
        uid: String,
        displayName: String,
        xp: Long,
        streakDays: Long,
        vipMember: Boolean,
    ) {
        val league = when {
            xp >= 1500 -> "Diamond"
            xp >= 700 -> "Sapphire"
            xp >= 250 -> "Emerald"
            else -> "Bronze"
        }
        val ref = db.collection("leaderboardEntries").document(uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.take(60),
                    "xp" to xp.coerceIn(0L, 1_000_000L),
                    "streakDays" to streakDays.coerceIn(0L, 10_000L),
                    "league" to league,
                    "vipMember" to vipMember,
                    "visibility" to "public",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            ref.update(
                mapOf(
                    "displayName" to displayName.take(60),
                    "xp" to xp.coerceIn(0L, 1_000_000L),
                    "streakDays" to streakDays.coerceIn(0L, 10_000L),
                    "league" to league,
                    "vipMember" to vipMember,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    private suspend fun syncLeaderboardDisplayName(uid: String, displayName: String) {
        val ref = db.collection("leaderboardEntries").document(uid)
        val snap = ref.get().await()
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "displayName" to displayName.take(60),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    private suspend fun seedWelcomeNotification(uid: String) {
        db.collection("users").document(uid).collection("notifications").document().set(
            mapOf(
                "userId" to uid,
                "titleFa" to "به خانواده لانگیتو خوش آمدید!",
                "titleEn" to "Welcome to Languito!",
                "bodyFa" to "۶۰ الماس هدیه شروع دریافت کردید. اولین درس خود را آغاز کنید.",
                "bodyEn" to "You received 60 starter diamonds. Start your first bilingual lesson today!",
                "category" to "streak",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    private fun logStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
