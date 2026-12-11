package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppNotification
import com.example.data.CurriculumCatalog
import com.example.data.InterfaceLanguage
import com.example.data.LearningTrack
import com.example.data.LessonResult
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.LanguitoCopy
import com.example.ui.theme.EnglishText
import com.example.ui.theme.LanguitoTheme
import com.example.ui.theme.LatinFontFamily
import com.example.ui.theme.MetricNumberText
import com.example.ui.theme.VazirmatnFontFamily
import com.example.ui.theme.buildBilingualAnnotatedString
import com.example.ui.theme.formatNumber

@Composable
fun ProfileAndProgressScreen(
    profile: UserProfile,
    lessonResultsState: UiState<List<LessonResult>>,
    unreadNotifsCount: Int,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onOpenDiamondShop: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTypographyInspector: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LanguitoTheme.extendedColors
    val results = (lessonResultsState as? UiState.Success)?.data ?: emptyList()
    val avgAccuracy = if (results.isEmpty()) 0 else results.map { it.scorePercent }.average().toInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Profile Banner Card
        item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = profile.displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                if (profile.vipMember) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = "VIP",
                                        tint = ext.vipPurple,
                                    )
                                }
                            }
                            Text(
                                text = if (copy.isRtl) {
                                    LearningTrack.fromCode(profile.targetTrack).titleFa
                                } else {
                                    LearningTrack.fromCode(profile.targetTrack).titleEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProfileStatBox(
                            label = copy.xpUnit,
                            value = formatNumber(profile.xp, usePersianNumerals),
                            accent = ext.xpGold,
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatBox(
                            label = copy.streakLabel,
                            value = "${formatNumber(profile.streakDays, usePersianNumerals)} ${copy.daysUnit}",
                            accent = ext.streakFlame,
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatBox(
                            label = copy.diamondsLabel,
                            value = formatNumber(profile.diamonds, usePersianNumerals),
                            accent = ext.diamondCyan,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Progress Report Card with Canvas Chart
        item {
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
                    Text(copy.progressReport, style = MaterialTheme.typography.titleLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (copy.isRtl) {
                                "دروس تکمیل‌شده: ${formatNumber(profile.completedLessons.size, usePersianNumerals)} از ${formatNumber(CurriculumCatalog.lessons.size, usePersianNumerals)}"
                            } else {
                                "Lessons: ${profile.completedLessons.size} / ${CurriculumCatalog.lessons.size}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = if (copy.isRtl) {
                                "کارت‌های مسلط: ${formatNumber(profile.masteredCardIds.size, usePersianNumerals)} • میانگین دقت: ${formatNumber(avgAccuracy, usePersianNumerals)}٪"
                            } else {
                                "Mastered cards: ${profile.masteredCardIds.size} • Avg: $avgAccuracy%"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    // Native Compose Canvas Weekly XP Bar Chart
                    val barColor = MaterialTheme.colorScheme.primary
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val sampleBars = listOf(0.45f, 0.70f, 0.55f, 0.85f, 0.60f, 0.90f, (profile.xp.coerceAtMost(300L) / 300f).coerceAtLeast(0.35f))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(top = 8.dp),
                    ) {
                        val barWidth = size.width / (sampleBars.size * 2f)
                        sampleBars.forEachIndexed { i, frac ->
                            val x = i * barWidth * 2f + barWidth * 0.5f
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(barWidth, size.height),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                            val barH = size.height * frac
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(x, size.height - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                        }
                    }
                }
            }
        }

        // Action Menu Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileActionRow(
                    icon = Icons.Rounded.Diamond,
                    iconTint = ext.diamondCyan,
                    title = copy.diamondShop,
                    badge = formatNumber(profile.diamonds, usePersianNumerals),
                    onClick = onOpenDiamondShop,
                    modifier = Modifier.testTag("profile_shop_button"),
                )
                ProfileActionRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    iconTint = ext.vipPurple,
                    title = copy.vipMembership,
                    badge = if (profile.vipMember) copy.vipActiveLabel else null,
                    onClick = onOpenVip,
                    modifier = Modifier.testTag("profile_vip_button"),
                )
                ProfileActionRow(
                    icon = Icons.Rounded.Notifications,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    title = copy.notifications,
                    badge = if (unreadNotifsCount > 0) formatNumber(unreadNotifsCount, usePersianNumerals) else null,
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("profile_notifications_button"),
                )
                ProfileActionRow(
                    icon = Icons.Rounded.TextFields,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = copy.typographyInspector,
                    badge = "400–800",
                    onClick = onOpenTypographyInspector,
                    modifier = Modifier.testTag("profile_typography_button"),
                )
                ProfileActionRow(
                    icon = Icons.Rounded.Settings,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = copy.settings,
                    badge = null,
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_settings_button"),
                )
            }
        }

        // Recent Lesson Results Log
        item {
            Text(
                text = if (copy.isRtl) "سوابق تمرین و آزمون" else "Recent Lesson History",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (results.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(copy.emptyResultsTitle, style = MaterialTheme.typography.titleSmall)
                        Text(copy.emptyResultsBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { res ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.lessonTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "+${formatNumber(res.xpEarned, usePersianNumerals)} ${copy.xpUnit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.xpGold,
                            )
                        }
                        MetricNumberText(
                            value = "${formatNumber(res.scorePercent, usePersianNumerals)}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.successEmerald,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MetricNumberText(value = value, style = MaterialTheme.typography.titleLarge, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = title, tint = iconTint)
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            if (badge != null) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DiamondShopModalScreen(
    profile: UserProfile,
    copy: LanguitoCopy,
    usePersianNumerals: Boolean,
    onClaimDaily: () -> Unit,
    onPurchaseStreakBoost: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val ext = LanguitoTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ModalTopBar(title = copy.diamondShop, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = ext.diamondContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(copy.diamondsLabel, style = MaterialTheme.typography.titleMedium)
                        MetricNumberText(
                            value = formatNumber(profile.diamonds, usePersianNumerals),
                            style = MaterialTheme.typography.displayMedium,
                            color = ext.diamondCyan,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = null,
                        tint = ext.diamondCyan,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }

            Button(
                onClick = onClaimDaily,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("claim_daily_diamonds_button"),
            ) {
                Text(copy.claimDailyDiamonds, style = MaterialTheme.typography.labelLarge)
            }

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = ext.streakFlame)
                        Text(
                            text = if (copy.isRtl) "محافظ و تقویت زنجیره روزانه (+۱ روز)" else "Streak Shield & +1 Streak Day",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        text = if (copy.isRtl) {
                            "با پرداخت ۲۵ الماس کسب‌شده از درس‌ها، زنجیره روزانه خود را تقویت کنید."
                        } else {
                            "Redeem 25 earned diamonds to reinforce and boost your daily streak."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onPurchaseStreakBoost,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (copy.isRtl) "فعال‌سازی با ۲۵ الماس" else "Redeem for 25 Diamonds",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VipMembershipModalScreen(
    profile: UserProfile,
    copy: LanguitoCopy,
    onUnlockVip: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val ext = LanguitoTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ModalTopBar(title = copy.vipMembership, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF3B0764), Color(0xFF6D28D9))))
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(44.dp))
                    Text(
                        text = if (copy.isRtl) "عضویت ویژه لانگیتو VIP" else "Languito VIP Scholar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Text(
                        text = if (copy.isRtl) {
                            "نشان تاج الماس در لیگ، دسترسی به جدول‌های پیشرفته US/UK و عنوان VIP در انجمن."
                        } else {
                            "Golden league badge, advanced US/UK comparison notes, and VIP community flair — unlocked purely with earned Diamonds."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }

            if (profile.vipMember) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = ext.successContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.successEmerald)
                        Text(copy.vipActiveLabel, style = MaterialTheme.typography.titleMedium, color = ext.successEmerald)
                    }
                }
            } else {
                Button(
                    onClick = onUnlockVip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("unlock_vip_button"),
                ) {
                    Text(copy.unlockVipWithDiamonds, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun NotificationsModalScreen(
    notificationsState: UiState<List<AppNotification>>,
    copy: LanguitoCopy,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val notifs = (notificationsState as? UiState.Success)?.data ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ModalTopBar(title = copy.notifications, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (notifs.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(copy.emptyNotifsTitle, style = MaterialTheme.typography.titleMedium)
                            Text(copy.emptyNotifsBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(notifs, key = { it.id }) { notif ->
                    Card(
                        onClick = { if (notif.unread) onMarkRead(notif.id) },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.unread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (copy.isRtl) notif.titleFa else notif.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = if (copy.isRtl) notif.bodyFa else notif.bodyEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsModalScreen(
    profile: UserProfile,
    copy: LanguitoCopy,
    onChangeLanguage: (InterfaceLanguage) -> Unit,
    onChangeTrack: (LearningTrack) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onTogglePersianNumerals: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onReopenOnboarding: () -> Unit,
    onOpenTypographyInspector: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val activeLang = InterfaceLanguage.fromCode(profile.interfaceLang)
    val activeTrack = LearningTrack.fromCode(profile.targetTrack)
    val activeTheme = ThemeMode.fromCode(profile.darkThemeMode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ModalTopBar(title = copy.settings, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(copy.interfaceLanguageLabel, style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InterfaceLanguage.entries.take(2).forEach { lang ->
                    FilterChip(
                        selected = activeLang == lang,
                        onClick = { onChangeLanguage(lang) },
                        label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InterfaceLanguage.entries.drop(2).forEach { lang ->
                    FilterChip(
                        selected = activeLang == lang,
                        onClick = { onChangeLanguage(lang) },
                        label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Text(copy.learningTrackLabel, style = MaterialTheme.typography.titleMedium)
            LearningTrack.entries.forEach { track ->
                FilterChip(
                    selected = activeTrack == track,
                    onClick = { onChangeTrack(track) },
                    label = { Text(if (copy.isRtl) track.titleFa else track.titleEn, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(copy.themeModeLabel, style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = activeTheme == mode,
                        onClick = { onChangeTheme(mode) },
                        label = { EnglishText(mode.code.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(copy.persianNumeralsLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Switch(checked = profile.persianNumerals, onCheckedChange = onTogglePersianNumerals)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(copy.remindersLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Switch(checked = profile.notificationsEnabled, onCheckedChange = onToggleNotifications)
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenTypographyInspector,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(copy.typographyInspector, style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onReopenOnboarding,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (copy.isRtl) "تنظیم مجدد خوش‌آمدگویی" else "Re-run Onboarding", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(copy.signOut, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ModalTopBar(
    title: String,
    onBack: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun TypographyInspectorDialog(
    copy: LanguitoCopy,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(copy.typographyInspector, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val weights = listOf(
                    Triple("800 ExtraBold", FontWeight.ExtraBold, "تیتر و اعداد مهم: ۱۲۳٬۴۵۶"),
                    Triple("700 Bold", FontWeight.Bold, "هویت اصلی لانگیتو — وزیرمتن بولد"),
                    Triple("600 SemiBold", FontWeight.SemiBold, "زیرعنوان و برچسب‌های آموزشی"),
                    Triple("500 Medium", FontWeight.Medium, "توضیحات خوانا و متون راهنما"),
                    Triple("400 Regular", FontWeight.Normal, "پاراگراف‌های بلند و زیرنویس ویدیو"),
                )
                weights.forEach { (label, w, sample) ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            EnglishText(
                                text = "Vazirmatn $label",
                                style = TextStyle(fontFamily = LatinFontFamily, fontWeight = w, fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = sample,
                                style = TextStyle(fontFamily = VazirmatnFontFamily, fontWeight = w, fontSize = 15.sp, lineHeight = 24.sp),
                            )
                        }
                    }
                }
                Text(
                    text = buildBilingualAnnotatedString(
                        persianPrefix = "ترکیب دوزبانه: فونت ",
                        englishSegment = "Vazirmatn Bold & Plus Jakarta Sans",
                        persianSuffix = " در چیدمان راست‌به‌چپ.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "عربی: أهلاً بكم في لانجيتو • فارسی: پ چ ژ گ ک ی • ۰۱۲۳۴۵۶۷۸۹",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(copy.close, style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}
