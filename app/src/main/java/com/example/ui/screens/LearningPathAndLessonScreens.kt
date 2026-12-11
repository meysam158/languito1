package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.LearningLesson
import com.example.data.UserProfile
import com.example.ui.LanguitoCopy
import com.example.ui.components.EducationalGrammarTable
import com.example.ui.components.LanguitoTooltipCard
import com.example.ui.theme.EnglishText
import com.example.ui.theme.LanguitoTheme
import com.example.ui.theme.MetricNumberText
import com.example.ui.theme.asLatin
import com.example.ui.theme.formatNumber
import kotlinx.coroutines.delay

@Composable
fun LearningPathScreen(
    profile: UserProfile,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onOpenLesson: (lessonId: String, initialTab: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LanguitoTheme.extendedColors
    val lessons = CurriculumCatalog.lessons
    val completedSet = profile.completedLessons.toSet()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.learningPaths,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = if (copy.isRtl) {
                                "گام‌به‌گام از احوالپرسی تا تسلط بر تایپوگرافی و انگلیسی US/UK"
                            } else {
                                "Step-by-step mastery from daily phrases to US/UK fluency & script harmony"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            MetricNumberText(
                                value = "${formatNumber(completedSet.size, usePersianNumerals)}/${formatNumber(lessons.size, usePersianNumerals)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = copy.completedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(lessons, key = { _, l -> l.id }) { index, lesson ->
            val isCompleted = lesson.id in completedSet
            val isCurrent = !isCompleted && lessons.take(index).all { it.id in completedSet }
            val startPad = when (index % 3) {
                0 -> 0.dp
                1 -> 24.dp
                else -> 12.dp
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = startPad),
            ) {
                if (index > 0) {
                    val lineColor = if (isCompleted || isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    Canvas(
                        modifier = Modifier
                            .padding(start = 28.dp)
                            .width(4.dp)
                            .height(22.dp)
                    ) {
                        drawLine(
                            color = lineColor,
                            start = Offset(size.width / 2f, 0f),
                            end = Offset(size.width / 2f, size.height),
                            strokeWidth = 5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        )
                    }
                }

                Card(
                    onClick = { onOpenLesson(lesson.id, 0) },
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = when {
                            isCurrent -> MaterialTheme.colorScheme.primary
                            isCompleted -> ext.successEmerald.copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("path_lesson_${lesson.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isCompleted -> ext.successEmerald
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = copy.completedBadge,
                                            tint = Color.White,
                                        )
                                    } else {
                                        MetricNumberText(
                                            value = formatNumber(lesson.unitIndex, usePersianNumerals),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (copy.isRtl) lesson.unitTitleFa else lesson.unitTitleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = if (copy.isRtl) lesson.titleFa else lesson.titleEn,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                        }

                        Text(
                            text = if (copy.isRtl) lesson.subtitleFa else lesson.subtitleEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = ext.xpGold,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        MetricNumberText(
                                            value = "+${formatNumber(lesson.xpReward, usePersianNumerals)} ${copy.xpUnit}",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.diamondContainer,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Diamond,
                                            contentDescription = null,
                                            tint = ext.diamondCyan,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        MetricNumberText(
                                            value = "+${formatNumber(lesson.diamondReward, usePersianNumerals)}",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${formatNumber(lesson.durationMinutes, usePersianNumerals)} ${if (copy.isRtl) "دقیقه" else "min"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonStudioScreen(
    lesson: LearningLesson,
    initialTab: Int,
    profile: UserProfile,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onToggleCardMastered: (cardId: String) -> Unit,
    onLessonCompleted: (scorePercent: Int, xpEarned: Int, diamondsEarned: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var selectedTab by remember(lesson.id, initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabTitles = if (copy.isRtl) {
        listOf("گرامر و جدول", "کارت واژگان", "تمرین تعاملی", "ویدیو و زیرنویس")
    } else {
        listOf("Grammar & Table", "Vocab Cards", "Exercises", "Video Subtitles")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("lesson_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = copy.back,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (copy.isRtl) lesson.unitTitleFa else lesson.unitTitleEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (copy.isRtl) lesson.titleFa else lesson.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            },
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> GrammarAndTablePane(lesson = lesson, copy = copy, onStartExercises = { selectedTab = 2 })
                1 -> VocabularyFlashcardsPane(
                    lesson = lesson,
                    masteredIds = profile.masteredCardIds,
                    copy = copy,
                    usePersianNumerals = usePersianNumerals,
                    onToggleMastered = onToggleCardMastered,
                )
                2 -> ExerciseQuizPane(
                    lesson = lesson,
                    copy = copy,
                    usePersianNumerals = usePersianNumerals,
                    onComplete = { scorePercent ->
                        val xp = (lesson.xpReward * (scorePercent / 100f)).toInt().coerceAtLeast(15)
                        onLessonCompleted(scorePercent, xp, lesson.diamondReward)
                    },
                    onDoneBack = onBack,
                )
                3 -> VideoSubtitleStudioPane(
                    lesson = lesson,
                    copy = copy,
                    usePersianNumerals = usePersianNumerals,
                )
            }
        }
    }
}

@Composable
private fun GrammarAndTablePane(
    lesson: LearningLesson,
    copy: LanguitoCopy,
    onStartExercises: () -> Unit,
) {
    val grammar = lesson.grammar
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (copy.isRtl) grammar.headingFa else grammar.headingEn,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                Text(
                    text = if (copy.isRtl) grammar.explanationFa else grammar.explanationEn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                LanguitoTooltipCard(
                    text = if (copy.isRtl) grammar.mixedExampleFa else grammar.mixedExampleEn,
                )
            }
        }

        EducationalGrammarTable(
            title = if (copy.isRtl) grammar.tableTitleFa else grammar.tableTitleEn,
            headers = grammar.tableHeaders,
            rows = grammar.tableRows,
        )

        Button(
            onClick = onStartExercises,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("grammar_to_exercises_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = if (copy.isRtl) "شروع تمرین تعاملی" else "Practice with Interactive Quiz",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun VocabularyFlashcardsPane(
    lesson: LearningLesson,
    masteredIds: List<String>,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onToggleMastered: (String) -> Unit,
) {
    var cardIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var flipped by remember(lesson.id, cardIndex) { mutableStateOf(false) }
    val cards = lesson.cards
    val activeCard = cards[cardIndex.coerceIn(0, cards.lastIndex)]
    val isMastered = activeCard.id in masteredIds
    val ext = LanguitoTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Style, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(copy.flashcards, style = MaterialTheme.typography.titleLarge)
            }
            MetricNumberText(
                value = "${formatNumber(cardIndex + 1, usePersianNumerals)} / ${formatNumber(cards.size, usePersianNumerals)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        Card(
            onClick = { flipped = !flipped },
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = if (flipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vocab_flashcard"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (isMastered) {
                    Surface(shape = RoundedCornerShape(50), color = ext.successContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = ext.successEmerald, modifier = Modifier.size(16.dp))
                            Text(copy.masteredBadge, style = MaterialTheme.typography.labelMedium, color = ext.successEmerald)
                        }
                    }
                }

                if (!flipped) {
                    Text(
                        text = activeCard.persian,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = activeCard.arabicCognate,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = activeCard.exampleFa,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    EnglishText(
                        text = activeCard.englishUs,
                        style = MaterialTheme.typography.displaySmall,
                        weight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                    )
                    if (activeCard.englishUk != activeCard.englishUs) {
                        EnglishText(
                            text = "UK: ${activeCard.englishUk}",
                            style = MaterialTheme.typography.titleMedium,
                            weight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    EnglishText(
                        text = activeCard.ipa,
                        style = MaterialTheme.typography.bodyMedium,
                        weight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                    )
                    EnglishText(
                        text = activeCard.exampleEn,
                        style = MaterialTheme.typography.bodyLarge,
                        weight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Flip, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(copy.flipCard, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { cardIndex = (cardIndex - 1 + cards.size) % cards.size },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text(copy.back, style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = { onToggleMastered(activeCard.id) },
                modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp)
                    .testTag("vocab_mastered_button"),
            ) {
                Text(
                    text = if (isMastered) copy.masteredBadge else copy.markMastered,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = { cardIndex = (cardIndex + 1) % cards.size },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text(copy.next, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ExerciseQuizPane(
    lesson: LearningLesson,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onComplete: (scorePercent: Int) -> Unit,
    onDoneBack: () -> Unit,
) {
    val questions = lesson.exercises
    var qIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, qIndex) { mutableIntStateOf(-1) }
    var checked by remember(lesson.id, qIndex) { mutableStateOf(false) }
    var showHint by remember(lesson.id, qIndex) { mutableStateOf(false) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }
    var showCompletionDialog by remember(lesson.id) { mutableStateOf(false) }

    val question = questions[qIndex]
    val ext = LanguitoTheme.extendedColors
    val isCorrect = checked && selectedOption == question.correctIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LinearProgressIndicator(
            progress = { (qIndex + 1).toFloat() / questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetricNumberText(
                value = "${formatNumber(qIndex + 1, usePersianNumerals)} / ${formatNumber(questions.size, usePersianNumerals)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            TextButton(onClick = { showHint = !showHint }) {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(copy.hintTooltip, style = MaterialTheme.typography.labelLarge)
            }
        }

        AnimatedVisibility(visible = showHint) {
            LanguitoTooltipCard(
                text = if (copy.isRtl) question.hintFa else question.hintEn,
            )
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (copy.isRtl) question.promptFa else question.promptEn,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(18.dp),
            )
        }

        question.options.forEachIndexed { idx, optionText ->
            val isSelected = selectedOption == idx
            val borderColor = when {
                checked && idx == question.correctIndex -> ext.successEmerald
                checked && isSelected && idx != question.correctIndex -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
            val bgColor = when {
                checked && idx == question.correctIndex -> ext.successContainer
                checked && isSelected && idx != question.correctIndex -> MaterialTheme.colorScheme.errorContainer
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.surface
            }

            Card(
                onClick = { if (!checked) selectedOption = idx },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(if (isSelected || (checked && idx == question.correctIndex)) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_option_$idx"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = optionText,
                        style = if (question.optionsAreLatin) {
                            MaterialTheme.typography.bodyLarge.asLatin(FontWeight.SemiBold)
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    if (checked && idx == question.correctIndex) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = ext.successEmerald)
                    } else if (checked && isSelected) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        AnimatedVisibility(visible = checked) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (isCorrect) ext.successContainer else MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isCorrect) copy.correctFeedback else "${copy.wrongFeedback}\n${if (copy.isRtl) question.hintFa else question.hintEn}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isCorrect) ext.successEmerald else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        Button(
            onClick = {
                if (!checked) {
                    if (selectedOption >= 0) {
                        checked = true
                        if (selectedOption == question.correctIndex) {
                            correctCount += 1
                        }
                    }
                } else if (qIndex < questions.lastIndex) {
                    qIndex += 1
                } else {
                    val score = ((correctCount.toFloat() / questions.size) * 100f).toInt()
                    onComplete(score)
                    showCompletionDialog = true
                }
            },
            enabled = selectedOption >= 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("quiz_action_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = when {
                    !checked -> copy.checkAnswer
                    qIndex < questions.lastIndex -> copy.next
                    else -> copy.finish
                },
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }

    if (showCompletionDialog) {
        val score = ((correctCount.toFloat() / questions.size) * 100f).toInt()
        AlertDialog(
            onDismissRequest = {
                showCompletionDialog = false
                onDoneBack()
            },
            title = {
                Text(copy.lessonCompleteTitle, style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (copy.isRtl) {
                            "دقت پاسخ‌گویی: ${formatNumber(score, usePersianNumerals)}٪\nپاداش: +${formatNumber(lesson.xpReward, usePersianNumerals)} امتیاز و +${formatNumber(lesson.diamondReward, usePersianNumerals)} الماس"
                        } else {
                            "Accuracy: $score%\nReward: +${lesson.xpReward} XP and +${lesson.diamondReward} Diamonds"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCompletionDialog = false
                        onDoneBack()
                    },
                ) {
                    Text(copy.close, style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
private fun VideoSubtitleStudioPane(
    lesson: LearningLesson,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
) {
    val lines = lesson.subtitles
    var activeIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var isPlaying by remember(lesson.id) { mutableStateOf(false) }
    var showArabic by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying, activeIndex, lesson.id) {
        if (isPlaying) {
            delay(3200)
            activeIndex = (activeIndex + 1) % lines.size
        }
    }

    val currentLine = lines[activeIndex.coerceIn(0, lines.lastIndex)]
    val ext = LanguitoTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = if (copy.isRtl) lesson.videoTitleFa else lesson.videoTitleEn,
            style = MaterialTheme.typography.titleLarge,
        )

        // Video stage canvas + synchronized Vazirmatn subtitles
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(ext.heroGradientStart, ext.heroGradientEnd)))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.16f)) {
                        Text(
                            text = currentLine.speaker,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Subtitles,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                    )
                }

                // Subtitle box
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = currentLine.persian,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        EnglishText(
                            text = currentLine.english,
                            style = MaterialTheme.typography.bodyLarge,
                            weight = FontWeight.Medium,
                            color = Color(0xFFFDE68A),
                        )
                        if (showArabic) {
                            Text(
                                text = currentLine.arabic,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFA7F3D0),
                            )
                        }
                    }
                }

                // Playback controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { activeIndex = (activeIndex - 1 + lines.size) % lines.size },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous subtitle", tint = Color.White)
                        }
                        Surface(
                            onClick = { isPlaying = !isPlaying },
                            shape = CircleShape,
                            color = Color(0xFFFBBF24),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("video_play_pause_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color(0xFF1E1B4B),
                                )
                            }
                        }
                        IconButton(
                            onClick = { activeIndex = (activeIndex + 1) % lines.size },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next subtitle", tint = Color.White)
                        }
                    }

                    TextButton(onClick = { showArabic = !showArabic }) {
                        Text(
                            text = if (showArabic) "عربی: روشن" else "عربی: خاموش",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Interactive transcript list
        lines.forEachIndexed { idx, line ->
            val selected = idx == activeIndex
            Card(
                onClick = { activeIndex = idx },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(line.speaker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        MetricNumberText(
                            value = "${formatNumber(line.startSec, usePersianNumerals)}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(line.persian, style = MaterialTheme.typography.bodyLarge)
                    EnglishText(line.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
