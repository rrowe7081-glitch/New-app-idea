package com.example

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.SeshNoteRepository
import com.example.data.SessionEntry
import com.example.data.UserProfile
import com.example.ui.components.CompactProfileAvatar
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.formatDuration
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CardsHubTab
import com.example.ui.screens.DailySpotlightSlide
import com.example.ui.screens.DataPrivacyHubScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LogSessionSheet
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.OnboardingTutorialDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RareCardUnlockDialog
import com.example.ui.screens.RareCardsScreen
import com.example.ui.screens.SessionDetailSheet
import com.example.ui.screens.SmokeSessionScreen
import com.example.ui.screens.SmokeSpotsScreen
import com.example.ui.screens.SocialFeedScreen
import com.example.ui.screens.StashScreen
import com.example.ui.screens.StrainFinderScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SeshNoteTheme
import com.example.ui.viewmodel.LogFormSeed
import com.example.ui.viewmodel.SeshNoteViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class AppDestination {
    HOME,
    PROFILE,
    JOURNAL,
    FINDER,
    SPOTS,
    NEWS,
    CARDS,
    STASH,
    INSIGHTS,
    DATA_PRIVACY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            SeshNoteTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            SeshNoteShell(currentUserId = user.uid)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeshNoteShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: SeshNoteViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SeshNoteViewModel(SeshNoteRepository(db), currentUserId)
            }
        }
    )

    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val stashState by viewModel.stashState.collectAsStateWithLifecycle()
    val spotsState by viewModel.spotsState.collectAsStateWithLifecycle()
    val cardsState by viewModel.cardsState.collectAsStateWithLifecycle()
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val forYouFeedItemsState by viewModel.forYouFeedItems.collectAsStateWithLifecycle()
    val followingPostsState by viewModel.followingPosts.collectAsStateWithLifecycle()
    val followingIds by viewModel.followingIdsState.collectAsStateWithLifecycle()
    val followers by viewModel.followersState.collectAsStateWithLifecycle()
    val userPostReactions by viewModel.userPostReactions.collectAsStateWithLifecycle()
    val profilesByUserId by viewModel.profilesMapState.collectAsStateWithLifecycle()
    val currentUserProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val newsPreferences by viewModel.newsPreferencesState.collectAsStateWithLifecycle()
    val availableNewsSources by viewModel.availableNewsSources.collectAsStateWithLifecycle()

    val onShareApp = {
        val shareText = "Check out TerpKit — the ultimate botanical toolkit & session journal! Open here: https://ais-pre-oww3mvt5wg6lrag6mne3gm-194668116762.us-west1.run.app"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "TerpKit Botanical Toolkit")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Share TerpKit App")) }
    }

    val filteredSessions by viewModel.filteredSessions.collectAsStateWithLifecycle()
    val dailyConsumptionMap by viewModel.dailyConsumptionMap.collectAsStateWithLifecycle()
    val strainProfiles by viewModel.strainProfiles.collectAsStateWithLifecycle()
    val filteredCatalogStrains by viewModel.filteredCatalogStrains.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val strainOfTheDay by viewModel.strainOfTheDay.collectAsStateWithLifecycle()
    val liveTimer by viewModel.liveTimer.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val hiddenPostIds by viewModel.hiddenPostIds.collectAsStateWithLifecycle()
    val newlyUnlockedCard by viewModel.newlyUnlockedCard.collectAsStateWithLifecycle()

    val newsState by viewModel.newsState.collectAsStateWithLifecycle()
    val filteredNews by viewModel.filteredNews.collectAsStateWithLifecycle()
    val newsQuery by viewModel.newsQuery.collectAsStateWithLifecycle()
    val selectedNewsTopic by viewModel.selectedNewsTopic.collectAsStateWithLifecycle()
    val newsFollowingOnly by viewModel.newsFollowingOnly.collectAsStateWithLifecycle()
    val isRefreshingNews by viewModel.isRefreshingNews.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val finderQuery by viewModel.finderQuery.collectAsStateWithLifecycle()
    val finderType by viewModel.finderType.collectAsStateWithLifecycle()
    val finderEffects by viewModel.finderEffects.collectAsStateWithLifecycle()
    val finderTerpene by viewModel.finderTerpene.collectAsStateWithLifecycle()
    val cardTradesState by viewModel.cardTradesState.collectAsStateWithLifecycle()
    val wonderTradesState by viewModel.wonderTradesState.collectAsStateWithLifecycle()
    val packProgress by viewModel.packProgressState.collectAsStateWithLifecycle()
    val lockedCardIds by viewModel.lockedCardIds.collectAsStateWithLifecycle()
    val unopenedPacksCount by viewModel.unopenedPacksCount.collectAsStateWithLifecycle()
    val pendingTradeActionsCount by viewModel.pendingTradeActionsCount.collectAsStateWithLifecycle()
    val swapCeremonyEvent by viewModel.swapCeremonyEvent.collectAsStateWithLifecycle()
    val isCurrentUserMaker = viewModel.isCurrentUserMaker
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var viewingProfileUserId by rememberSaveable(currentUserId) { mutableStateOf(currentUserId) }
    var viewingProfileFallbackName by rememberSaveable(currentUserId) { mutableStateOf("") }
    var pendingCardsInitialTab by remember { mutableStateOf<CardsHubTab?>(null) }
    var directTradeTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    val tutorialPrefs = remember(context) {
        context.getSharedPreferences("terpkit_onboarding", Context.MODE_PRIVATE)
    }
    val tutorialKey = "tutorial_seen_$currentUserId"
    var showTutorial by remember(currentUserId) {
        mutableStateOf(!tutorialPrefs.getBoolean(tutorialKey, false))
    }
    val markTutorialSeen: () -> Unit = {
        tutorialPrefs.edit().putBoolean(tutorialKey, true).apply()
        showTutorial = false
    }
    var showDailySlide by rememberSaveable(currentUserId) { mutableStateOf(tutorialPrefs.getBoolean(tutorialKey, false)) }
    var showSeshMode by rememberSaveable { mutableStateOf(false) }
    var showSharePostSheet by remember { mutableStateOf(false) }
    var logFormSeed by remember { mutableStateOf<LogFormSeed?>(null) }
    var selectedEntry by remember { mutableStateOf<SessionEntry?>(null) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    if (!drawerState.isOpen && !showDailySlide && !showSeshMode && destination != AppDestination.HOME && logFormSeed == null && selectedEntry == null && !showSharePostSheet) {
        BackHandler {
            destination = AppDestination.HOME
        }
    }

    val liveSeshActive = liveTimer.isRunning || liveTimer.elapsedSeconds > 0L || liveTimer.hitCount > 0L
    val liveSeshPillText = remember(liveTimer.isRunning, liveTimer.elapsedSeconds, liveTimer.hitCount) {
        if (liveTimer.isRunning || liveTimer.elapsedSeconds > 0L || liveTimer.hitCount > 0L) {
            buildString {
                append(formatDuration(liveTimer.elapsedSeconds))
                if (liveTimer.hitCount > 0L) {
                    append(" · ${liveTimer.hitCount}")
                }
            }
        } else {
            null
        }
    }

    val navigateTo: (AppDestination) -> Unit = { target ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch { drawerState.close() }
        destination = target
    }

    val openCardsOnTab: (CardsHubTab) -> Unit = { tab ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        pendingCardsInitialTab = tab
        scope.launch { drawerState.close() }
        destination = AppDestination.CARDS
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !showDailySlide && !showSeshMode && logFormSeed == null && selectedEntry == null && !showSharePostSheet,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.widthIn(max = 296.dp)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Branded TerpKit Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_terpkit_logo),
                                contentDescription = stringResource(id = R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isCurrentUserMaker) {
                                    MakerCrownBadge(compact = true)
                                }
                            }
                            Text(
                                text = "Your calm botanical toolkit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    val itemColors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        unselectedContainerColor = MaterialTheme.colorScheme.surface,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface
                    )

                    DrawerSectionLabel("SOCIAL")

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_home)) },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                        selected = destination == AppDestination.HOME,
                        onClick = { navigateTo(AppDestination.HOME) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_home")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_profile)) },
                        icon = {
                            CompactProfileAvatar(
                                profile = currentUserProfile,
                                fallbackInitial = currentUserProfile.displayName.ifBlank { "T" },
                                size = 26.dp
                            )
                        },
                        selected = destination == AppDestination.PROFILE && viewingProfileUserId == currentUserId,
                        onClick = {
                            viewingProfileUserId = currentUserId
                            viewingProfileFallbackName = currentUserProfile.displayName
                            navigateTo(AppDestination.PROFILE)
                        },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_profile")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_news)) },
                        icon = { Icon(Icons.Outlined.Newspaper, contentDescription = null) },
                        selected = destination == AppDestination.NEWS,
                        onClick = { navigateTo(AppDestination.NEWS) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_news")
                    )

                    Spacer(Modifier.height(8.dp))
                    DrawerSectionLabel("TOOLKIT")

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.sesh_mode_title)) },
                        icon = { Icon(Icons.Outlined.Timer, contentDescription = null) },
                        badge = liveSeshPillText?.let { badgeText ->
                            {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        selected = false,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch { drawerState.close() }
                            showSeshMode = true
                        },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_sesh_mode")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_journal)) },
                        icon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null) },
                        selected = destination == AppDestination.JOURNAL,
                        onClick = { navigateTo(AppDestination.JOURNAL) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_journal")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_stash)) },
                        icon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                        selected = destination == AppDestination.STASH,
                        onClick = { navigateTo(AppDestination.STASH) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_stash")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_spots)) },
                        icon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                        selected = destination == AppDestination.SPOTS,
                        onClick = { navigateTo(AppDestination.SPOTS) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_spots")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_finder)) },
                        icon = { Icon(Icons.Outlined.Explore, contentDescription = null) },
                        selected = destination == AppDestination.FINDER,
                        onClick = { navigateTo(AppDestination.FINDER) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_finder")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.nav_insights)) },
                        icon = { Icon(Icons.Outlined.Insights, contentDescription = null) },
                        selected = destination == AppDestination.INSIGHTS,
                        onClick = { navigateTo(AppDestination.INSIGHTS) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_insights")
                    )

                    Spacer(Modifier.height(8.dp))
                    DrawerSectionLabel("COLLECT & TRADE")

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.cards_title)) },
                        icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                        badge = if (unopenedPacksCount > 0 || pendingTradeActionsCount > 0) {
                            {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (unopenedPacksCount > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = "${unopenedPacksCount}p",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                color = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (pendingTradeActionsCount > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = "$pendingTradeActionsCount",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else null,
                        selected = destination == AppDestination.CARDS,
                        onClick = { navigateTo(AppDestination.CARDS) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_cards")
                    )

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    Spacer(Modifier.height(8.dp))

                    NavigationDrawerItem(
                        label = { Text("Your Data & Privacy") },
                        icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                        selected = destination == AppDestination.DATA_PRIVACY,
                        onClick = { navigateTo(AppDestination.DATA_PRIVACY) },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_data_privacy")
                    )

                    NavigationDrawerItem(
                        label = { Text("App Tutorial") },
                        icon = { Icon(Icons.Rounded.School, contentDescription = null) },
                        selected = false,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch { drawerState.close() }
                            showTutorial = true
                        },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_replay_tutorial")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.curated_daily_pick)) },
                        icon = { Icon(Icons.Outlined.WbSunny, contentDescription = null) },
                        selected = false,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch { drawerState.close() }
                            showDailySlide = true
                        },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_daily_spotlight")
                    )

                    NavigationDrawerItem(
                        label = { Text(stringResource(id = R.string.sign_out)) },
                        icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showSignOutDialog = true
                        },
                        colors = itemColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("drawer_sign_out")
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { drawerState.open() }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("nav_menu_button")
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = stringResource(id = R.string.nav_menu_open),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                                if (unopenedPacksCount > 0 || pendingTradeActionsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(
                                                if (unopenedPacksCount > 0) {
                                                    MaterialTheme.colorScheme.tertiary
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    },
                    title = {
                        Text(
                            text = when (destination) {
                                AppDestination.HOME -> stringResource(id = R.string.app_name)
                                AppDestination.PROFILE -> {
                                    if (viewingProfileUserId == currentUserId) {
                                        stringResource(id = R.string.profile_title)
                                    } else {
                                        profilesByUserId[viewingProfileUserId]?.displayName?.trim()
                                            ?.takeIf { it.isNotBlank() }
                                            ?: viewingProfileFallbackName.ifBlank { stringResource(id = R.string.profile_title) }
                                    }
                                }
                                AppDestination.JOURNAL -> stringResource(id = R.string.journal_title)
                                AppDestination.FINDER -> stringResource(id = R.string.finder_title)
                                AppDestination.SPOTS -> stringResource(id = R.string.spots_title)
                                AppDestination.NEWS -> stringResource(id = R.string.news_title)
                                AppDestination.CARDS -> stringResource(id = R.string.cards_title)
                                AppDestination.STASH -> stringResource(id = R.string.stash_title)
                                AppDestination.INSIGHTS -> stringResource(id = R.string.insights_title)
                                AppDestination.DATA_PRIVACY -> "Data & Privacy"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            if (destination != AppDestination.HOME) {
                                IconButton(
                                    onClick = { destination = AppDestination.HOME },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("nav_home_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Home,
                                        contentDescription = stringResource(id = R.string.nav_home),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                onClick = { showSeshMode = true },
                                shape = RoundedCornerShape(50),
                                color = if (liveSeshActive) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (liveSeshActive) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("nav_sesh_mode_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(8.dp),
                                        shape = CircleShape,
                                        color = if (liveTimer.isRunning) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.secondary
                                        }
                                    ) {}
                                    Text(
                                        text = liveSeshPillText ?: stringResource(id = R.string.sesh_mode_pill),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = if (liveSeshPillText != null) JetBrainsMonoFontFamily else MaterialTheme.typography.labelLarge.fontFamily
                                        ),
                                        color = if (liveSeshActive) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    windowInsets = WindowInsets.statusBars
                )
            },
            floatingActionButton = {
                if (destination == AppDestination.HOME) {
                    FloatingActionButton(
                        onClick = { showSharePostSheet = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("fab_share_post")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(id = R.string.feed_share_post)
                        )
                    }
                } else if (destination == AppDestination.JOURNAL) {
                    FloatingActionButton(
                        onClick = { logFormSeed = LogFormSeed() },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("fab_log_sesh")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(id = R.string.action_log_sesh)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 20 })
                            .togetherWith(fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 20 })
                    },
                    label = "destination_transition"
                ) { currentDest ->
                    when (currentDest) {
                        AppDestination.HOME -> Column(modifier = Modifier.fillMaxSize()) {
                            HomeQuickJumpHub(
                                liveSeshPillText = liveSeshPillText,
                                unopenedPacksCount = unopenedPacksCount,
                                pendingTradeActionsCount = pendingTradeActionsCount,
                                onOpenSeshMode = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showSeshMode = true
                                },
                                onOpenLogSesh = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    logFormSeed = LogFormSeed()
                                },
                                onOpenPacks = { openCardsOnTab(CardsHubTab.PACKS) },
                                onOpenTrade = { openCardsOnTab(CardsHubTab.TRADE) },
                                onOpenStash = { navigateTo(AppDestination.STASH) },
                                onOpenFinder = { navigateTo(AppDestination.FINDER) },
                                onOpenSpots = { navigateTo(AppDestination.SPOTS) }
                            )
                            SocialFeedScreen(
                                currentUserId = currentUserId,
                                forYouFeedItemsState = forYouFeedItemsState,
                                followingPostsState = followingPostsState,
                                allPostsState = postsState,
                                followingIds = followingIds,
                                likedPostIds = likedPostIds,
                                hiddenPostIds = hiddenPostIds,
                                profilesByUserId = profilesByUserId,
                                newsPreferences = newsPreferences,
                                availableNewsSources = availableNewsSources,
                                recentSessions = (sessionsState as? UiState.Success)?.data ?: emptyList(),
                                savedSpots = (spotsState as? UiState.Success)?.data ?: emptyList(),
                                isSaving = isSaving,
                                showShareSheet = showSharePostSheet,
                                onDismissShareSheet = { showSharePostSheet = false },
                                onOpenShareSheet = { showSharePostSheet = true },
                                onOpenProfile = { targetId, fallbackName ->
                                    viewingProfileUserId = targetId
                                    viewingProfileFallbackName = fallbackName
                                    destination = AppDestination.PROFILE
                                },
                                onToggleLike = viewModel::togglePostLike,
                                onToggleFollow = viewModel::toggleFollowAuthor,
                                onToggleFollowNewsTopic = viewModel::toggleFollowNewsTopic,
                                onToggleFollowNewsSource = viewModel::toggleFollowNewsSource,
                                onSaveNewsPreferences = { topics, sources, onDone ->
                                    viewModel.saveNewsPreferences(topics, sources, onSaved = onDone)
                                },
                                onDeletePost = viewModel::deleteCommunityPost,
                                onReportPost = viewModel::reportAndHidePost,
                                onPublishPost = { name, type, eff, hits, mb, ma, caption, spot, hasLoc, lat, lng, area, mediaType, thumb, uri, onDone ->
                                    viewModel.publishCommunityPost(
                                        strainName = name,
                                        strainType = type,
                                        effects = eff,
                                        hitCount = hits,
                                        moodBefore = mb,
                                        moodAfter = ma,
                                        caption = caption,
                                        spotName = spot,
                                        hasLocation = hasLoc,
                                        latitude = lat,
                                        longitude = lng,
                                        areaLabel = area,
                                        mediaType = mediaType,
                                        thumbnailBase64 = thumb,
                                        localMediaUri = uri,
                                        onPublished = onDone
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        AppDestination.PROFILE -> {
                            val targetUid = viewingProfileUserId.ifBlank { currentUserId }
                            val isOwn = targetUid == currentUserId
                            val resolvedProfile = if (isOwn) {
                                currentUserProfile
                            } else {
                                profilesByUserId[targetUid] ?: UserProfile(
                                    id = targetUid,
                                    userId = targetUid,
                                    displayName = viewingProfileFallbackName
                                )
                            }
                            val allPosts = (postsState as? UiState.Success)?.data ?: emptyList()
                            val memberPosts = remember(allPosts, targetUid, hiddenPostIds) {
                                allPosts.filter { it.authorId == targetUid && it.id !in hiddenPostIds }
                            }
                            val ownSessionsCount = (sessionsState as? UiState.Success)?.data?.size ?: 0
                            ProfileScreen(
                                profile = resolvedProfile,
                                fallbackName = viewingProfileFallbackName,
                                isOwnProfile = isOwn,
                                isFollowing = targetUid in followingIds,
                                followingCount = followingIds.size,
                                ownSessionCount = ownSessionsCount,
                                userPosts = memberPosts,
                                likedPostIds = likedPostIds,
                                isSaving = isSaving,
                                onSaveProfile = { updated, onDone ->
                                    viewModel.saveUserProfile(updated, onSaved = onDone)
                                },
                                onToggleFollow = viewModel::toggleFollowAuthor,
                                onToggleLike = viewModel::togglePostLike,
                                isCurrentUserMaker = isCurrentUserMaker,
                                onStartDirectTrade = if (!isOwn) {
                                    { uid, name ->
                                        directTradeTarget = uid to name
                                        pendingCardsInitialTab = CardsHubTab.TRADE
                                        destination = AppDestination.CARDS
                                    }
                                } else null
                            )
                        }
                        AppDestination.JOURNAL -> JournalScreen(
                            sessionsState = sessionsState,
                            filteredSessions = filteredSessions,
                            dailyConsumptionMap = dailyConsumptionMap,
                            strainProfiles = strainProfiles,
                            searchQuery = searchQuery,
                            selectedTypeFilter = selectedTypeFilter,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectTypeFilter = viewModel::selectTypeFilter,
                            onSelectEntry = { entry -> selectedEntry = entry },
                            onOpenLogForm = { seed -> logFormSeed = seed }
                        )
                        AppDestination.FINDER -> StrainFinderScreen(
                            strains = filteredCatalogStrains,
                            query = finderQuery,
                            selectedType = finderType,
                            selectedEffects = finderEffects,
                            selectedTerpene = finderTerpene,
                            onQueryChange = viewModel::updateFinderQuery,
                            onSelectType = viewModel::selectFinderType,
                            onToggleEffect = viewModel::toggleFinderEffect,
                            onSelectTerpene = viewModel::selectFinderTerpene,
                            onLogStrain = { seed -> logFormSeed = seed },
                            onSaveToStash = { info ->
                                viewModel.saveStashStrain(
                                    editingId = null,
                                    name = info.name,
                                    strainType = info.type,
                                    thcPercent = ((info.thcMin + info.thcMax) / 2.0),
                                    cbdPercent = info.cbdPercent,
                                    terpenes = info.terpenes,
                                    aromas = info.aromas,
                                    favorite = false,
                                    inStock = true,
                                    notes = info.description
                                )
                            }
                        )
                        AppDestination.SPOTS -> SmokeSpotsScreen(
                            spotsState = spotsState,
                            isSaving = isSaving,
                            onSaveSpot = { name, lat, lng, notes, onDone ->
                                viewModel.saveSpot(name, lat, lng, notes, onSaved = onDone)
                            },
                            onDeleteSpot = viewModel::deleteSpot,
                            onLogAtSpot = { seed -> logFormSeed = seed }
                        )
                        AppDestination.NEWS -> NewsScreen(
                            newsState = newsState,
                            filteredArticles = filteredNews,
                            newsPreferences = newsPreferences,
                            availableSources = availableNewsSources,
                            query = newsQuery,
                            selectedTopic = selectedNewsTopic,
                            followingOnly = newsFollowingOnly,
                            isRefreshing = isRefreshingNews,
                            isSavingPreferences = isSaving,
                            onEnsureLoaded = viewModel::ensureNewsLoaded,
                            onRefresh = viewModel::refreshCannabisNews,
                            onQueryChange = viewModel::updateNewsQuery,
                            onSelectTopic = viewModel::selectNewsTopic,
                            onSetFollowingOnly = viewModel::setNewsFollowingOnly,
                            onToggleFollowTopic = viewModel::toggleFollowNewsTopic,
                            onToggleFollowSource = viewModel::toggleFollowNewsSource,
                            onSavePreferences = { topics, sources, onDone ->
                                viewModel.saveNewsPreferences(topics, sources, onSaved = onDone)
                            }
                        )
                        AppDestination.CARDS -> RareCardsScreen(
                            cardsState = cardsState,
                            cardTradesState = cardTradesState,
                            wonderTradesState = wonderTradesState,
                            packProgress = packProgress,
                            currentUserProfile = currentUserProfile,
                            lockedCardIds = lockedCardIds,
                            swapCeremonyEvent = swapCeremonyEvent,
                            currentUserId = currentUserId,
                            isCurrentUserMaker = isCurrentUserMaker,
                            isSaving = isSaving,
                            requestedInitialTab = pendingCardsInitialTab,
                            onConsumeInitialTab = { pendingCardsInitialTab = null },
                            pendingDirectTradeTarget = directTradeTarget,
                            onConsumeDirectTradeTarget = { directTradeTarget = null },
                            onMintMakerCard = { spec, rarity -> viewModel.mintMakerCard(spec, rarity) },
                            onGrantMakerPack = viewModel::grantMakerPack,
                            onRipOpenPack = { packType, onOpened ->
                                viewModel.ripOpenPack(packType, onRolled = onOpened)
                            },
                            onToggleWishlist = viewModel::toggleWishlistCard,
                            onCreateTrade = { cards, note, targetUid, targetName, onDone ->
                                viewModel.createCardTrade(
                                    offeredCards = cards,
                                    wantedNote = note,
                                    targetUserId = targetUid,
                                    targetUserName = targetName,
                                    onCreated = onDone
                                )
                            },
                            onProposeSwap = { tradeId, cards, note, onDone ->
                                viewModel.proposeTradeSwap(
                                    tradeId = tradeId,
                                    responderCards = cards,
                                    note = note,
                                    onProposed = onDone
                                )
                            },
                            onCounterTrade = { trade, cards, note, onDone ->
                                viewModel.counterCardTrade(
                                    trade = trade,
                                    updatedMyCards = cards,
                                    note = note,
                                    onCountered = onDone
                                )
                            },
                            onAcceptTrade = { trade, onDone ->
                                viewModel.acceptTradeProposal(trade, onAccepted = onDone)
                            },
                            onDeclineOrWithdraw = viewModel::declineOrWithdrawTrade,
                            onClaimTrade = { trade, onDone ->
                                viewModel.claimAcceptedTrade(trade, onClaimed = onDone)
                            },
                            onCancelTrade = viewModel::cancelCardTrade,
                            onSendTradeKudos = { tradeId, partnerUid, isCreator ->
                                viewModel.sendTradeKudos(tradeId, partnerUid, isCreator)
                            },
                            onDismissSwapCeremony = viewModel::dismissSwapCeremony,
                            onSubmitWonderTrade = { card, onDone ->
                                viewModel.submitWonderTrade(card, onSubmitted = onDone)
                            },
                            onClaimWonderTrade = viewModel::claimWonderTrade,
                            onCancelWonderTrade = viewModel::cancelWonderTrade
                        )
                        AppDestination.STASH -> StashScreen(
                            stashState = stashState,
                            isSaving = isSaving,
                            onToggleFavorite = viewModel::toggleStashFavorite,
                            onToggleInStock = viewModel::toggleStashInStock,
                            onQuickLog = { seed -> logFormSeed = seed },
                            onSaveStrain = { id, name, type, thc, cbd, terps, aromas, fav, stock, notes, onDone ->
                                viewModel.saveStashStrain(id, name, type, thc, cbd, terps, aromas, fav, stock, notes, onDone)
                            },
                            onDeleteStrain = viewModel::deleteStashStrain
                        )
                        AppDestination.INSIGHTS -> InsightsScreen(
                            insights = insights,
                            settingsState = settingsState,
                            onUpdateWeeklyGoal = viewModel::updateWeeklyGoal,
                            onStartTBreak = viewModel::startToleranceBreak,
                            onEndTBreak = viewModel::endToleranceBreak
                        )
                        AppDestination.DATA_PRIVACY -> {
                            val allPosts = (postsState as? UiState.Success)?.data ?: emptyList()
                            val ownPosts = remember(allPosts, currentUserId) {
                                allPosts.filter { it.authorId == currentUserId }
                            }
                            DataPrivacyHubScreen(
                                currentUserId = currentUserId,
                                profile = currentUserProfile,
                                sessions = (sessionsState as? UiState.Success)?.data ?: emptyList(),
                                stash = (stashState as? UiState.Success)?.data ?: emptyList(),
                                spots = (spotsState as? UiState.Success)?.data ?: emptyList(),
                                ownPosts = ownPosts,
                                followingCount = followingIds.size,
                                ownedCards = (cardsState as? UiState.Success)?.data ?: emptyList(),
                                packProgress = packProgress,
                                cardTrades = (cardTradesState as? UiState.Success)?.data ?: emptyList(),
                                newsPreferences = newsPreferences,
                                onReplayTutorial = { showTutorial = true }
                            )
                        }
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = showSeshMode,
        enter = slideInVertically(tween(280)) { it / 6 } + fadeIn(tween(220)),
        exit = slideOutVertically(tween(220)) { it / 6 } + fadeOut(tween(180))
    ) {
        SmokeSessionScreen(
            liveTimer = liveTimer,
            strainOfTheDay = strainOfTheDay,
            stashList = (stashState as? UiState.Success)?.data ?: emptyList(),
            spotsList = (spotsState as? UiState.Success)?.data ?: emptyList(),
            onToggleTimer = viewModel::toggleTimer,
            onResetTimer = viewModel::resetTimer,
            onIncrementHit = viewModel::incrementHit,
            onDecrementHit = viewModel::decrementHit,
            onSelectStrain = viewModel::setLiveStrain,
            onSelectSpot = viewModel::setLiveSpot,
            onAddMoment = viewModel::addMoment,
            onRemoveMoment = viewModel::removeMoment,
            onFinishAndSave = { seed ->
                showSeshMode = false
                logFormSeed = seed
            },
            onClose = { showSeshMode = false }
        )
    }

    AnimatedVisibility(
        visible = showDailySlide,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { -it / 10 }
    ) {
        DailySpotlightSlide(
            dailyMessage = viewModel.dailyPositiveMessage(),
            strainOfTheDay = strainOfTheDay,
            onClose = { showDailySlide = false },
            onLogStrain = {
                showDailySlide = false
                logFormSeed = LogFormSeed(
                    prefillName = strainOfTheDay.name,
                    prefillType = strainOfTheDay.type,
                    prefillTerpenes = strainOfTheDay.terpenes.toSet(),
                    prefillAromas = strainOfTheDay.aromas.toSet(),
                    prefillEffects = strainOfTheDay.effects.take(2).toSet(),
                    prefillDurationSeconds = liveTimer.elapsedSeconds,
                    prefillHitCount = liveTimer.hitCount,
                    prefillMoments = liveTimer.moments,
                    clearTimerOnSave = liveTimer.elapsedSeconds > 0 || liveTimer.hitCount > 0 || liveTimer.moments.isNotEmpty()
                )
            }
        )
    }

    logFormSeed?.let { seed ->
        val stashList = (stashState as? UiState.Success)?.data ?: emptyList()
        val spotsList = (spotsState as? UiState.Success)?.data ?: emptyList()
        LogSessionSheet(
            seed = seed,
            stashList = stashList,
            spotsList = spotsList,
            isSaving = isSaving,
            onDismiss = { logFormSeed = null },
            onSave = { editingId, name, type, method, thc, cbd, dosage, intention, setting, moodBefore, moodAfter, feelingRating, timeOfDay, sessionTimestampMillis, hits, moments, spotId, spotName, terps, aromas, effects, sideEffects, rating, duration, notes, clearTimer ->
                viewModel.saveSession(
                    editingId = editingId,
                    strainName = name,
                    strainType = type,
                    method = method,
                    thcPercent = thc,
                    cbdPercent = cbd,
                    dosage = dosage,
                    intention = intention,
                    setting = setting,
                    moodBefore = moodBefore,
                    moodAfter = moodAfter,
                    feelingRating = feelingRating,
                    timeOfDay = timeOfDay,
                    sessionTimestampMillis = sessionTimestampMillis,
                    hitCount = hits,
                    moments = moments,
                    spotId = spotId,
                    spotName = spotName,
                    terpenes = terps,
                    aromas = aromas,
                    effects = effects,
                    sideEffects = sideEffects,
                    rating = rating,
                    durationSeconds = duration,
                    notes = notes,
                    clearTimerAfter = clearTimer,
                    onSaved = { logFormSeed = null }
                )
            }
        )
    }

    selectedEntry?.let { entry ->
        SessionDetailSheet(
            entry = entry,
            onDismiss = { selectedEntry = null },
            onEdit = { target ->
                selectedEntry = null
                logFormSeed = LogFormSeed(editingEntry = target)
            },
            onDelete = { id ->
                viewModel.deleteSession(id) {
                    selectedEntry = null
                }
            }
        )
    }

    newlyUnlockedCard?.let { card ->
        RareCardUnlockDialog(
            card = card,
            onDismiss = viewModel::dismissUnlockedCard
        )
    }

    if (showTutorial) {
        OnboardingTutorialDialog(
            onDismiss = markTutorialSeen,
            onFinish = markTutorialSeen
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(stringResource(id = R.string.sign_out_confirm_title)) },
            text = { Text(stringResource(id = R.string.sign_out_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOutUser(CredentialManager.create(context), scope)
                    }
                ) {
                    Text(stringResource(id = R.string.sign_out))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            fontSize = 10.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
    )
}

@Composable
private fun HomeQuickJumpHub(
    liveSeshPillText: String?,
    unopenedPacksCount: Int,
    pendingTradeActionsCount: Int,
    onOpenSeshMode: () -> Unit,
    onOpenLogSesh: () -> Unit,
    onOpenPacks: () -> Unit,
    onOpenTrade: () -> Unit,
    onOpenStash: () -> Unit,
    onOpenFinder: () -> Unit,
    onOpenSpots: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            QuickJumpPill(
                label = liveSeshPillText ?: "Sesh Mode",
                icon = Icons.Outlined.Timer,
                highlighted = liveSeshPillText != null,
                onClick = onOpenSeshMode,
                tag = "quick_jump_sesh_mode"
            )
        }
        item {
            QuickJumpPill(
                label = "Log Sesh",
                icon = Icons.Rounded.Add,
                onClick = onOpenLogSesh,
                tag = "quick_jump_log_sesh"
            )
        }
        item {
            QuickJumpPill(
                label = "Packs",
                icon = Icons.Rounded.Style,
                badgeText = if (unopenedPacksCount > 0) "$unopenedPacksCount" else null,
                useTertiaryBadge = true,
                onClick = onOpenPacks,
                tag = "quick_jump_packs"
            )
        }
        item {
            QuickJumpPill(
                label = "Trade",
                icon = Icons.Rounded.SwapHoriz,
                badgeText = if (pendingTradeActionsCount > 0) "$pendingTradeActionsCount" else null,
                onClick = onOpenTrade,
                tag = "quick_jump_trade"
            )
        }
        item {
            QuickJumpPill(
                label = "Finder",
                icon = Icons.Outlined.Explore,
                onClick = onOpenFinder,
                tag = "quick_jump_finder"
            )
        }
        item {
            QuickJumpPill(
                label = "Stash",
                icon = Icons.Outlined.Inventory2,
                onClick = onOpenStash,
                tag = "quick_jump_stash"
            )
        }
        item {
            QuickJumpPill(
                label = "Spots",
                icon = Icons.Outlined.LocationOn,
                onClick = onOpenSpots,
                tag = "quick_jump_spots"
            )
        }
    }
}

@Composable
private fun QuickJumpPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String,
    highlighted: Boolean = false,
    badgeText: String? = null,
    useTertiaryBadge: Boolean = false
) {
    val accent = if (useTertiaryBadge) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (highlighted || badgeText != null) {
            accent.copy(alpha = 0.13f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted || badgeText != null) {
                accent.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            }
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted || badgeText != null) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (highlighted || badgeText != null) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (badgeText != null) {
                Surface(
                    shape = CircleShape,
                    color = accent
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}
