package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CommunityPost
import com.example.data.CurriculumCatalog
import com.example.data.LeaderboardEntry
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.LanguitoCopy
import com.example.ui.theme.EnglishText
import com.example.ui.theme.LanguitoTheme
import com.example.ui.theme.MetricNumberText
import com.example.ui.theme.asLatin
import com.example.ui.theme.formatNumber
import kotlinx.coroutines.delay

@Composable
fun CompeteScreen(
    profile: UserProfile,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onSprintCompleted: (scorePercent: Int, xpEarned: Int, diamondsEarned: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Leaderboard, 1 = Sprint Competition

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = mode == 0,
                onClick = { mode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("compete_leaderboard_tab"),
            ) {
                Text(copy.leaderboard, style = MaterialTheme.typography.labelLarge)
            }
            SegmentedButton(
                selected = mode == 1,
                onClick = { mode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("compete_sprint_tab"),
            ) {
                Text(copy.competition, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (mode == 0) {
            LeaderboardPane(
                profile = profile,
                leaderboardState = leaderboardState,
                copy = copy,
                usePersianNumerals = usePersianNumerals,
            )
        } else {
            SprintCompetitionPane(
                copy = copy,
                usePersianNumerals = usePersianNumerals,
                onSprintCompleted = onSprintCompleted,
            )
        }
    }
}

@Composable
private fun LeaderboardPane(
    profile: UserProfile,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
) {
    val ext = LanguitoTheme.extendedColors
    val remoteEntries = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val mergedEntries = remember(remoteEntries, profile) {
        val byId = LinkedHashMap<String, LeaderboardEntry>()
        remoteEntries.forEach { byId[it.userId] = it }
        if (!byId.containsKey(profile.userId)) {
            byId[profile.userId] = LeaderboardEntry(
                id = profile.userId,
                userId = profile.userId,
                displayName = profile.displayName,
                xp = profile.xp,
                streakDays = profile.streakDays,
                league = when {
                    profile.xp >= 1500 -> "Diamond"
                    profile.xp >= 700 -> "Sapphire"
                    profile.xp >= 250 -> "Emerald"
                    else -> "Bronze"
                },
                vipMember = profile.vipMember,
            )
        }
        CurriculumCatalog.starterLeaderboardPeers.forEach { peer ->
            if (!byId.containsKey(peer.userId)) byId[peer.userId] = peer
        }
        byId.values.sortedByDescending { it.xp }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = ext.xpGold,
                        modifier = Modifier.size(34.dp),
                    )
                    Column {
                        Text(
                            text = if (copy.isRtl) "لیگ هفتگی الماس لانگیتو" else "Languito Weekly League",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = if (copy.isRtl) {
                                "با تکمیل درس‌ها و مسابقه سرعت رتبه خود را بالا ببرید"
                            } else {
                                "Complete lessons and sprint challenges to climb to Diamond League"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        if (leaderboardState is UiState.Error) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = leaderboardState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        itemsIndexed(mergedEntries, key = { _, e -> e.userId }) { idx, entry ->
            val isMe = entry.userId == profile.userId
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    if (isMe) 2.dp else 1.dp,
                    if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when (idx) {
                            0 -> Color(0xFFFBBF24)
                            1 -> Color(0xFFCBD5E1)
                            2 -> Color(0xFFFDBA74)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            MetricNumberText(
                                value = formatNumber(idx + 1, usePersianNumerals),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF111827),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isMe && copy.isRtl) "${entry.displayName} (شما)" else if (isMe) "${entry.displayName} (You)" else entry.displayName,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            if (entry.vipMember) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = "VIP",
                                    tint = ext.vipPurple,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EnglishText(
                                text = entry.league,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = ext.streakFlame,
                                modifier = Modifier.size(14.dp),
                            )
                            MetricNumberText(
                                value = formatNumber(entry.streakDays, usePersianNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    MetricNumberText(
                        value = "${formatNumber(entry.xp, usePersianNumerals)} ${copy.xpUnit}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.xpGold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SprintCompetitionPane(
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onSprintCompleted: (scorePercent: Int, xpEarned: Int, diamondsEarned: Int) -> Unit,
) {
    val sprintQuestions = remember { CurriculumCatalog.lessons.flatMap { it.exercises }.take(6) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(45) }
    var qIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        if (running) {
            while (secondsLeft > 0 && running) {
                delay(1000)
                secondsLeft -= 1
            }
            if (secondsLeft == 0 && running) {
                running = false
                finished = true
                val score = ((correctCount.toFloat() / sprintQuestions.size) * 100f).toInt()
                onSprintCompleted(score, 25 + correctCount * 10, 10)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!running && !finished) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = copy.competition,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = if (copy.isRtl) {
                            "در ۴۵ ثانیه به ۶ پرسش دوزبانه پاسخ دهید تا امتیاز ویژه لیگ و ۱۰ الماس کسب کنید."
                        } else {
                            "Answer 6 bilingual questions in 45 seconds to earn bonus league XP and 10 Diamonds!"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = {
                            secondsLeft = 45
                            qIndex = 0
                            correctCount = 0
                            finished = false
                            running = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_sprint_button"),
                    ) {
                        Text(copy.startSprint, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else if (running) {
            val q = sprintQuestions[qIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    MetricNumberText(
                        value = "${formatNumber(secondsLeft, usePersianNumerals)}s",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                MetricNumberText(
                    value = "${formatNumber(qIndex + 1, usePersianNumerals)} / ${formatNumber(sprintQuestions.size, usePersianNumerals)}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            LinearProgressIndicator(
                progress = { secondsLeft / 45f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
            )
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (copy.isRtl) q.promptFa else q.promptEn,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(18.dp),
                )
            }
            q.options.forEachIndexed { idx, opt ->
                OutlinedButton(
                    onClick = {
                        if (idx == q.correctIndex) correctCount += 1
                        if (qIndex < sprintQuestions.lastIndex) {
                            qIndex += 1
                        } else {
                            running = false
                            finished = true
                            val score = ((correctCount.toFloat() / sprintQuestions.size) * 100f).toInt()
                            onSprintCompleted(score, 25 + correctCount * 10, 10)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = opt,
                        style = if (q.optionsAreLatin) {
                            MaterialTheme.typography.bodyLarge.asLatin(FontWeight.SemiBold)
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                        },
                    )
                }
            }
        } else {
            val score = ((correctCount.toFloat() / sprintQuestions.size) * 100f).toInt()
            val earnedXp = 25 + correctCount * 10
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (copy.isRtl) "پایان مسابقه سرعت!" else "Sprint Complete!",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    MetricNumberText(
                        value = "${formatNumber(score, usePersianNumerals)}%",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (copy.isRtl) {
                            "+${formatNumber(earnedXp, usePersianNumerals)} امتیاز و +۱۰ الماس به حساب شما اضافه شد."
                        } else {
                            "+$earnedXp XP and +10 Diamonds synced to your leaderboard rank!"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(
                        onClick = {
                            finished = false
                            secondsLeft = 45
                            qIndex = 0
                            correctCount = 0
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(copy.retry, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    profile: UserProfile,
    postsState: UiState<List<CommunityPost>>,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onPublishPost: (title: String, body: String, tag: String, onSuccess: () -> Unit) -> Unit,
    onLikePost: (postId: String) -> Unit,
    onDeletePost: (postId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showComposer by remember { mutableStateOf(false) }

    val remotePosts = (postsState as? UiState.Success)?.data ?: emptyList()
    val allPosts = remember(remotePosts) { remotePosts + CurriculumCatalog.starterCommunityPosts }
    val filteredPosts = remember(allPosts, selectedFilter) {
        if (selectedFilter == "All") allPosts else allPosts.filter { it.languageTag == selectedFilter }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val tags = listOf("All", "Persian", "English US", "English UK", "Arabic")
                items(tags) { tag ->
                    FilterChip(
                        selected = selectedFilter == tag,
                        onClick = { selectedFilter = tag },
                        label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (postsState is UiState.Error) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = postsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }

                items(filteredPosts, key = { it.id }) { post ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = post.authorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        EnglishText(
                                            text = post.authorBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                ) {
                                    EnglishText(
                                        text = post.languageTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }

                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = post.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    onClick = { if (!post.curatedDemo) onLikePost(post.id) },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "Like",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        MetricNumberText(
                                            value = formatNumber(post.likesCount, usePersianNumerals),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }

                                if (!post.curatedDemo && post.authorId == profile.userId) {
                                    IconButton(
                                        onClick = { onDeletePost(post.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete post",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("community_new_post_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = copy.newDiscussion)
        }
    }

    if (showComposer) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf("Persian") }
        var localError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(onDismissRequest = { showComposer = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(copy.newDiscussion, style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120); localError = null },
                    label = { Text(copy.postTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(800); localError = null },
                    label = { Text(copy.postBodyLabel) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Persian", "English US", "English UK", "Arabic")) { t ->
                        FilterChip(
                            selected = tag == t,
                            onClick = { tag = t },
                            label = { EnglishText(t, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                if (localError != null) {
                    Text(
                        text = localError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(
                    onClick = {
                        if (title.trim().length < 2 || body.trim().length < 2) {
                            localError = if (copy.isRtl) "عنوان و متن باید حداقل ۲ کاراکتر باشند." else "Please enter at least 2 characters for title and message."
                        } else {
                            onPublishPost(title, body, tag) {
                                showComposer = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("publish_discussion_button"),
                ) {
                    Text(copy.publishPost, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
