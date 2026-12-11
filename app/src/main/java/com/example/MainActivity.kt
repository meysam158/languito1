package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CurriculumCatalog
import com.example.data.InterfaceLanguage
import com.example.data.LanguitoRepository
import com.example.data.LocalPreferencesStore
import com.example.data.LocalUiPrefs
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.LanguitoViewModel
import com.example.ui.auth.LanguitoAuthScreen
import com.example.ui.auth.LanguitoOnboardingFlow
import com.example.ui.auth.LanguitoSplashScreen
import com.example.ui.auth.signOutFromLanguito
import com.example.ui.components.LanguitoBannerBar
import com.example.ui.components.LanguitoTopStatsBar
import com.example.ui.languitoCopyFor
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CompeteScreen
import com.example.ui.screens.DiamondShopModalScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonStudioScreen
import com.example.ui.screens.NotificationsModalScreen
import com.example.ui.screens.ProfileAndProgressScreen
import com.example.ui.screens.SettingsModalScreen
import com.example.ui.screens.TypographyInspectorDialog
import com.example.ui.screens.VipMembershipModalScreen
import com.example.ui.theme.LanguitoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_PATH = "path"
private const val ROUTE_COMPETE = "compete"
private const val ROUTE_COMMUNITY = "community"
private const val ROUTE_PROFILE = "profile"

private sealed interface LanguitoModal {
    data class Lesson(val lessonId: String, val initialTab: Int) : LanguitoModal
    data object DiamondShop : LanguitoModal
    data object VipMembership : LanguitoModal
    data object Notifications : LanguitoModal
    data object Settings : LanguitoModal
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LanguitoRoot()
        }
    }
}

@Composable
private fun LanguitoRoot() {
    val context = LocalContext.current
    val localPrefs = remember(context) { LocalPreferencesStore(context.applicationContext) }
    val uiPrefs by localPrefs.prefsFlow.collectAsStateWithLifecycle(initialValue = LocalUiPrefs())
    val scope = rememberCoroutineScope()

    var showSplash by remember { mutableStateOf(true) }
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )

    val darkTheme = when (uiPrefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    LanguitoTheme(darkTheme = darkTheme) {
        if (showSplash) {
            LanguitoSplashScreen(onFinished = { showSplash = false })
        } else {
            val user = currentUser
            if (user == null) {
                LanguitoAuthScreen(
                    interfaceLang = uiPrefs.interfaceLanguage,
                    onSelectInterfaceLang = { lang ->
                        scope.launch { localPrefs.setInterfaceLanguage(lang) }
                    },
                    onAuthSuccess = {},
                )
            } else {
                key(user.uid) {
                    AuthenticatedLanguitoApp(
                        currentUserId = user.uid,
                        initialDisplayName = user.displayName ?: "زبان‌آموز",
                        uiPrefs = uiPrefs,
                        localPrefs = localPrefs,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedLanguitoApp(
    currentUserId: String,
    initialDisplayName: String,
    uiPrefs: LocalUiPrefs,
    localPrefs: LocalPreferencesStore,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: LanguitoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LanguitoViewModel(
                    repository = LanguitoRepository(db),
                    localPrefs = localPrefs,
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                )
            }
        },
    )

    LaunchedEffect(currentUserId) {
        viewModel.initializeProfile(
            interfaceLang = uiPrefs.interfaceLanguage,
            themeMode = uiPrefs.themeMode,
            persianNumerals = uiPrefs.persianNumerals,
        )
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonResultsState by viewModel.lessonResultsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val communityPostsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val banner by viewModel.banner.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = languitoCopyFor(uiPrefs.interfaceLanguage).loading,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }

        is UiState.Error -> {
            val copy = languitoCopyFor(uiPrefs.interfaceLanguage)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(state.message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = {
                            viewModel.initializeProfile(
                                interfaceLang = uiPrefs.interfaceLanguage,
                                themeMode = uiPrefs.themeMode,
                                persianNumerals = uiPrefs.persianNumerals,
                            )
                        }
                    ) {
                        Text(copy.retry, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else if (!profile.onboardingDone) {
                LanguitoOnboardingFlow(
                    profile = profile,
                    onComplete = { name, lang, track, goal, reminders, persianDigits ->
                        viewModel.completeOnboarding(
                            displayName = name,
                            interfaceLang = lang,
                            targetTrack = track,
                            dailyGoalXp = goal,
                            notificationsEnabled = reminders,
                            persianNumerals = persianDigits,
                        )
                    },
                )
            } else {
                LanguitoMainShell(
                    profile = profile,
                    lessonResultsState = lessonResultsState,
                    notificationsState = notificationsState,
                    communityPostsState = communityPostsState,
                    leaderboardState = leaderboardState,
                    banner = banner,
                    viewModel = viewModel,
                    onSignOut = {
                        signOutFromLanguito(credentialManager = credentialManager, scope = scope)
                    },
                )
            }
        }
    }
}

@Composable
private fun LanguitoMainShell(
    profile: UserProfile,
    lessonResultsState: UiState<List<com.example.data.LessonResult>>,
    notificationsState: UiState<List<com.example.data.AppNotification>>,
    communityPostsState: UiState<List<com.example.data.CommunityPost>>,
    leaderboardState: UiState<List<com.example.data.LeaderboardEntry>>,
    banner: com.example.ui.BannerAlert?,
    viewModel: LanguitoViewModel,
    onSignOut: () -> Unit,
) {
    val activeLang = InterfaceLanguage.fromCode(profile.interfaceLang)
    val copy = remember(activeLang) { languitoCopyFor(activeLang) }
    val usePersianNumerals = profile.persianNumerals && copy.isRtl
    val layoutDirection = if (copy.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val profileThemeDark = when (ThemeMode.fromCode(profile.darkThemeMode)) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    var activeModal by remember { mutableStateOf<LanguitoModal?>(null) }
    var showTypographyDialog by remember { mutableStateOf(false) }

    val unreadCount = ((notificationsState as? UiState.Success)?.data ?: emptyList()).count { it.unread }

    val navItems = remember(copy) {
        listOf(
            NavTabItem(ROUTE_HOME, copy.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavTabItem(ROUTE_PATH, copy.navPath, Icons.Rounded.Map, Icons.Outlined.Map, "nav_path"),
            NavTabItem(ROUTE_COMPETE, copy.navCompete, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_compete"),
            NavTabItem(ROUTE_COMMUNITY, copy.navCommunity, Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_community"),
            NavTabItem(ROUTE_PROFILE, copy.navProfile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    LanguitoTheme(darkTheme = profileThemeDark) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                val modal = activeModal
                if (modal != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            LanguitoBannerBar(
                                banner = banner,
                                isRtl = copy.isRtl,
                                onDismiss = { viewModel.clearBanner() },
                            )
                            when (modal) {
                                is LanguitoModal.Lesson -> {
                                    val lesson = CurriculumCatalog.lessons.firstOrNull { it.id == modal.lessonId }
                                        ?: CurriculumCatalog.lessons.first()
                                    LessonStudioScreen(
                                        lesson = lesson,
                                        initialTab = modal.initialTab,
                                        profile = profile,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onToggleCardMastered = { cardId ->
                                            viewModel.toggleCardMastered(profile, cardId)
                                        },
                                        onLessonCompleted = { score, xp, diamonds ->
                                            viewModel.completeLesson(
                                                profile = profile,
                                                lessonId = lesson.id,
                                                lessonTitle = if (copy.isRtl) lesson.titleFa else lesson.titleEn,
                                                scorePercent = score,
                                                xpEarned = xp,
                                                diamondsEarned = diamonds,
                                            )
                                        },
                                        onBack = { activeModal = null },
                                    )
                                }

                                LanguitoModal.DiamondShop -> {
                                    DiamondShopModalScreen(
                                        profile = profile,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onClaimDaily = { viewModel.claimDailyDiamonds(profile) },
                                        onPurchaseStreakBoost = {
                                            viewModel.purchaseShopItem(
                                                profile = profile,
                                                cost = 25L,
                                                bonusStreak = true,
                                                successFa = "زنجیره روزانه شما ۱ روز افزایش یافت!",
                                                successEn = "Your daily streak increased by +1 day!",
                                            )
                                        },
                                        onBack = { activeModal = null },
                                    )
                                }

                                LanguitoModal.VipMembership -> {
                                    VipMembershipModalScreen(
                                        profile = profile,
                                        copy = copy,
                                        onUnlockVip = {
                                            viewModel.purchaseShopItem(
                                                profile = profile,
                                                cost = 50L,
                                                activateVip = true,
                                                successFa = "عضویت ویژه VIP با موفقیت فعال شد!",
                                                successEn = "VIP Scholar membership unlocked!",
                                            )
                                        },
                                        onBack = { activeModal = null },
                                    )
                                }

                                LanguitoModal.Notifications -> {
                                    NotificationsModalScreen(
                                        notificationsState = notificationsState,
                                        copy = copy,
                                        onMarkRead = { viewModel.markNotificationRead(it) },
                                        onBack = { activeModal = null },
                                    )
                                }

                                LanguitoModal.Settings -> {
                                    SettingsModalScreen(
                                        profile = profile,
                                        copy = copy,
                                        onChangeLanguage = { viewModel.updateLanguage(it) },
                                        onChangeTrack = { viewModel.updateTrack(it) },
                                        onChangeTheme = { viewModel.updateThemeMode(it) },
                                        onTogglePersianNumerals = { viewModel.updatePersianNumerals(it) },
                                        onToggleNotifications = { viewModel.updateNotificationsEnabled(it) },
                                        onReopenOnboarding = {
                                            activeModal = null
                                            viewModel.reopenOnboarding()
                                        },
                                        onOpenTypographyInspector = { showTypographyDialog = true },
                                        onSignOut = onSignOut,
                                        onBack = { activeModal = null },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            Column(
                                modifier = Modifier.windowInsetsPadding(WindowInsets(top = 0.dp)),
                            ) {
                                LanguitoTopStatsBar(
                                    profile = profile,
                                    unreadNotifsCount = unreadCount,
                                    usePersianNumerals = usePersianNumerals,
                                    onOpenDiamonds = { activeModal = LanguitoModal.DiamondShop },
                                    onOpenVip = { activeModal = LanguitoModal.VipMembership },
                                    onOpenNotifications = { activeModal = LanguitoModal.Notifications },
                                    onOpenSettings = { activeModal = LanguitoModal.Settings },
                                )
                                LanguitoBannerBar(
                                    banner = banner,
                                    isRtl = copy.isRtl,
                                    onDismiss = { viewModel.clearBanner() },
                                )
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                ) {
                                    navItems.forEach { item ->
                                        val selected = currentRoute == item.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(item.route) {
                                                    popUpTo(ROUTE_HOME) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                            modifier = Modifier.testTag(item.tag),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            if (useRail) {
                                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                    navItems.forEach { item ->
                                        val selected = currentRoute == item.route
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(item.route) {
                                                    popUpTo(ROUTE_HOME) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                )
                                            },
                                            modifier = Modifier.testTag(item.tag),
                                        )
                                    }
                                }
                            }

                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME,
                                modifier = Modifier.weight(1f),
                            ) {
                                composable(ROUTE_HOME) {
                                    HomeDashboardScreen(
                                        profile = profile,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onOpenLesson = { id, tab -> activeModal = LanguitoModal.Lesson(id, tab) },
                                        onOpenPath = {
                                            navController.navigate(ROUTE_PATH) {
                                                popUpTo(ROUTE_HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        onOpenProgress = {
                                            navController.navigate(ROUTE_PROFILE) {
                                                popUpTo(ROUTE_HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        onOpenTypographyInspector = { showTypographyDialog = true },
                                    )
                                }

                                composable(ROUTE_PATH) {
                                    LearningPathScreen(
                                        profile = profile,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onOpenLesson = { id, tab -> activeModal = LanguitoModal.Lesson(id, tab) },
                                    )
                                }

                                composable(ROUTE_COMPETE) {
                                    CompeteScreen(
                                        profile = profile,
                                        leaderboardState = leaderboardState,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onSprintCompleted = { score, xp, diamonds ->
                                            viewModel.completeLesson(
                                                profile = profile,
                                                lessonId = "sprint_challenge",
                                                lessonTitle = copy.competition,
                                                scorePercent = score,
                                                xpEarned = xp,
                                                diamondsEarned = diamonds,
                                            )
                                        },
                                    )
                                }

                                composable(ROUTE_COMMUNITY) {
                                    CommunityScreen(
                                        profile = profile,
                                        postsState = communityPostsState,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onPublishPost = { title, body, tag, onSuccess ->
                                            viewModel.publishCommunityPost(profile, title, body, tag, onSuccess)
                                        },
                                        onLikePost = { viewModel.likeCommunityPost(it) },
                                        onDeletePost = { viewModel.deleteCommunityPost(it) },
                                    )
                                }

                                composable(ROUTE_PROFILE) {
                                    ProfileAndProgressScreen(
                                        profile = profile,
                                        lessonResultsState = lessonResultsState,
                                        unreadNotifsCount = unreadCount,
                                        copy = copy,
                                        usePersianNumerals = usePersianNumerals,
                                        onOpenDiamondShop = { activeModal = LanguitoModal.DiamondShop },
                                        onOpenVip = { activeModal = LanguitoModal.VipMembership },
                                        onOpenNotifications = { activeModal = LanguitoModal.Notifications },
                                        onOpenSettings = { activeModal = LanguitoModal.Settings },
                                        onOpenTypographyInspector = { showTypographyDialog = true },
                                    )
                                }
                            }
                        }
                    }
                }

                if (showTypographyDialog) {
                    TypographyInspectorDialog(
                        copy = copy,
                        onDismiss = { showTypographyDialog = false },
                    )
                }
            }
        }
    }
}
