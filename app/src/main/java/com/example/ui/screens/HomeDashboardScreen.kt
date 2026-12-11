package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.LearningLesson
import com.example.data.LearningTrack
import com.example.data.UserProfile
import com.example.ui.LanguitoCopy
import com.example.ui.theme.EnglishText
import com.example.ui.theme.LanguitoTheme
import com.example.ui.theme.MetricNumberText
import com.example.ui.theme.buildBilingualAnnotatedString
import com.example.ui.theme.formatNumber

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onOpenLesson: (lessonId: String, initialTab: Int) -> Unit,
    onOpenPath: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenTypographyInspector: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LanguitoTheme.extendedColors
    val nextLesson = CurriculumCatalog.lessons.firstOrNull { it.id !in profile.completedLessons }
        ?: CurriculumCatalog.lessons.first()
    val track = LearningTrack.fromCode(profile.targetTrack)
    val dailyProgress = (profile.xp.toFloat() / profile.dailyGoalXp.coerceAtLeast(10L).toFloat())
        .coerceIn(0.1f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Greeting & Active Lesson Banner
        item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(ext.heroGradientStart, ext.heroGradientEnd)
                            )
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.22f,
                        modifier = Modifier.matchParentSize(),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = if (copy.isRtl) track.titleFa else track.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                            if (profile.vipMember) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFFBBF24),
                                ) {
                                    EnglishText(
                                        text = "VIP",
                                        style = MaterialTheme.typography.labelSmall,
                                        weight = FontWeight.ExtraBold,
                                        color = Color(0xFF1E1B4B),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (copy.isRtl) {
                                "سلام ${profile.displayName}!"
                            } else {
                                "Welcome back, ${profile.displayName}!"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )

                        Text(
                            text = if (copy.isRtl) {
                                buildBilingualAnnotatedString(
                                    persianPrefix = "درس بعدی شما: ",
                                    englishSegment = nextLesson.titleEn,
                                    persianSuffix = " — آماده تمرین هستید؟",
                                    englishColor = Color(0xFFFDE68A),
                                )
                            } else {
                                buildBilingualAnnotatedString(
                                    persianPrefix = "Up next: ${nextLesson.titleEn} (",
                                    englishSegment = nextLesson.titleFa,
                                    persianSuffix = ")",
                                    englishColor = Color(0xFFFDE68A),
                                )
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f),
                        )

                        // Daily XP goal progress
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = copy.dailyGoal,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                MetricNumberText(
                                    value = "${formatNumber(profile.xp, usePersianNumerals)} / ${formatNumber(profile.dailyGoalXp, usePersianNumerals)} ${copy.xpUnit}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFFBBF24),
                                )
                            }
                            LinearProgressIndicator(
                                progress = { dailyProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = Color(0xFFFBBF24),
                                trackColor = Color.White.copy(alpha = 0.2f),
                            )
                        }

                        Button(
                            onClick = { onOpenLesson(nextLesson.id, 0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFBBF24),
                                contentColor = Color(0xFF1E1B4B),
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_continue_lesson_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${copy.continueLearning} • ${if (copy.isRtl) nextLesson.titleFa else nextLesson.titleEn}",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Quick Educational Toolkit Grid
        item {
            Text(
                text = copy.quickActions,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickToolCard(
                        icon = Icons.Rounded.Style,
                        title = copy.flashcards,
                        subtitle = "${formatNumber(CurriculumCatalog.allVocabCards.size, usePersianNumerals)} ${if (copy.isRtl) "کارت واژگان" else "cards"}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenLesson(nextLesson.id, 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_flashcards_card"),
                    )
                    QuickToolCard(
                        icon = Icons.Rounded.TableChart,
                        title = copy.grammarTables,
                        subtitle = if (copy.isRtl) "جدول سه‌زبانه" else "Bilingual tables",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenLesson(nextLesson.id, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_grammar_card"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickToolCard(
                        icon = Icons.Rounded.Subtitles,
                        title = copy.videoSubtitles,
                        subtitle = if (copy.isRtl) "زیرنویس دوزبانه" else "Synced subtitles",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        onClick = { onOpenLesson(nextLesson.id, 3) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_video_card"),
                    )
                    QuickToolCard(
                        icon = Icons.Rounded.Assessment,
                        title = copy.progressReport,
                        subtitle = "${formatNumber(profile.completedLessons.size, usePersianNumerals)} / ${formatNumber(CurriculumCatalog.lessons.size, usePersianNumerals)} ${if (copy.isRtl) "درس" else "lessons"}",
                        containerColor = ext.vipContainer,
                        accentColor = ext.vipPurple,
                        onClick = onOpenProgress,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_progress_card"),
                    )
                }
            }
        }

        // Vazirmatn Typography Specimen Shortcut Card
        item {
            Card(
                onClick = onOpenTypographyInspector,
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_typography_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.typographyInspector,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (copy.isRtl) {
                                "مشاهده اوزان ۴۰۰ تا ۸۰۰ وزیرمتن، ارقام فارسی و فونت مکمل انگلیسی"
                            } else {
                                "Inspect Vazirmatn 400–800 weights, RTL shaping & Plus Jakarta Sans"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Learning Paths Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = copy.learningPaths,
                    style = MaterialTheme.typography.titleLarge,
                )
                Surface(
                    onClick = onOpenPath,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = copy.navPath,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        items(CurriculumCatalog.lessons, key = { it.id }) { lesson ->
            LessonOverviewCard(
                lesson = lesson,
                isCompleted = lesson.id in profile.completedLessons,
                copy = copy,
                usePersianNumerals = usePersianNumerals,
                onClick = { onOpenLesson(lesson.id, 0) },
            )
        }
    }
}

@Composable
private fun QuickToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = containerColor,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LessonOverviewCard(
    lesson: LearningLesson,
    isCompleted: Boolean,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onClick: () -> Unit,
) {
    val ext = LanguitoTheme.extendedColors
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isCompleted) ext.successEmerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) ext.successContainer else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = copy.completedBadge,
                            tint = ext.successEmerald,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (copy.isRtl) lesson.unitTitleFa else lesson.unitTitleEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (copy.isRtl) lesson.titleFa else lesson.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (copy.isRtl) lesson.subtitleFa else lesson.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                MetricNumberText(
                    value = "+${formatNumber(lesson.xpReward, usePersianNumerals)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.xpGold,
                )
                Text(
                    text = copy.xpUnit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
