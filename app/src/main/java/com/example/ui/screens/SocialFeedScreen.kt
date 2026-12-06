package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.BotanicalCatalog
import com.example.data.CommunityMediaType
import com.example.data.CommunityPost
import com.example.data.MediaCodecHelper
import com.example.data.NewsArticle
import com.example.data.NewsPreferences
import com.example.data.NewsTopic
import com.example.data.SessionEntry
import com.example.data.SmokeSpot
import com.example.data.StrainType
import com.example.data.UserProfile
import com.example.ui.components.CompactProfileAvatar
import com.example.ui.components.FeedNewsCard
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.ManageNewsFollowsSheet
import com.example.ui.components.NewsArticleReaderSheet
import com.example.ui.components.NewsFollowPromptCard
import com.example.ui.components.strainTypeColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.ForYouFeedItem
import com.example.ui.viewmodel.UiState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.round

enum class HomeFeedTab(val labelRes: Int) {
    FOR_YOU(R.string.feed_tab_for_you),
    FOLLOWING(R.string.feed_tab_following),
    NEARBY(R.string.feed_tab_nearby)
}

private data class NearbyPostItem(
    val post: CommunityPost,
    val distanceMiles: Double?
)

@SuppressLint("MissingPermission")
@Composable
fun SocialFeedScreen(
    currentUserId: String,
    forYouFeedItemsState: UiState<List<ForYouFeedItem>>,
    followingPostsState: UiState<List<CommunityPost>>,
    allPostsState: UiState<List<CommunityPost>>,
    followingIds: Set<String>,
    likedPostIds: Set<String>,
    hiddenPostIds: Set<String>,
    profilesByUserId: Map<String, UserProfile>,
    newsPreferences: NewsPreferences,
    availableNewsSources: List<String>,
    recentSessions: List<SessionEntry>,
    savedSpots: List<SmokeSpot>,
    isSaving: Boolean,
    showShareSheet: Boolean,
    onDismissShareSheet: () -> Unit,
    onOpenShareSheet: () -> Unit,
    onOpenProfile: (userId: String, fallbackName: String) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleFollow: (authorId: String, authorName: String) -> Unit,
    onToggleFollowNewsTopic: (NewsTopic) -> Unit,
    onToggleFollowNewsSource: (String) -> Unit,
    onSaveNewsPreferences: (Set<NewsTopic>, Set<String>, () -> Unit) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (String, String) -> Unit,
    onPublishPost: (
        strainName: String,
        strainType: StrainType,
        effects: List<String>,
        hitCount: Long,
        moodBefore: Int,
        moodAfter: Int,
        caption: String,
        spotName: String,
        hasLocation: Boolean,
        latitude: Double,
        longitude: Double,
        areaLabel: String,
        mediaType: CommunityMediaType,
        thumbnailBase64: String,
        localMediaUri: String,
        onDone: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = HomeFeedTab.FOR_YOU.ordinal,
        pageCount = { HomeFeedTab.entries.size }
    )
    val selectedTab = HomeFeedTab.entries[pagerState.currentPage]

    var hasLocationPermission by remember {
        mutableStateOf(hasAnyLocationPermission(context))
    }
    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLng by remember { mutableStateOf<Double?>(null) }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var selectedRadiusMiles by rememberSaveable { mutableIntStateOf(25) } // 0 = All with location
    var newsPromptDismissed by rememberSaveable(currentUserId) { mutableStateOf(false) }
    var showManageNewsSheet by remember { mutableStateOf(false) }
    var activeReaderArticle by remember { mutableStateOf<NewsArticle?>(null) }

    val fetchNearbyLocation: () -> Unit = {
        isFetchingLocation = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    userLat = loc.latitude
                    userLng = loc.longitude
                    isFetchingLocation = false
                } else {
                    client.lastLocation.addOnSuccessListener { last ->
                        if (last != null) {
                            userLat = last.latitude
                            userLng = last.longitude
                        }
                        isFetchingLocation = false
                    }.addOnFailureListener {
                        isFetchingLocation = false
                    }
                }
            }
            .addOnFailureListener {
                isFetchingLocation = false
            }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        hasLocationPermission = granted
        if (granted) {
            fetchNearbyLocation()
        }
    }

    LaunchedEffect(selectedTab, hasLocationPermission) {
        if (selectedTab == HomeFeedTab.NEARBY && hasLocationPermission && userLat == null) {
            fetchNearbyLocation()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Minimalist Top Segmented Pill Bar: For You | Following | Nearby
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HomeFeedTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        Surface(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(tab.ordinal)
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("home_feed_tab_${tab.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(id = tab.labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageTab = HomeFeedTab.entries[page]

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (pageTab == HomeFeedTab.FOR_YOU) {
                        if (!newsPreferences.hasAnyFollows && !newsPromptDismissed) {
                            item(key = "for_you_news_prompt") {
                                NewsFollowPromptCard(
                                    onChooseNews = { showManageNewsSheet = true },
                                    onDismiss = { newsPromptDismissed = true }
                                )
                            }
                        }
                        when (forYouFeedItemsState) {
                            is UiState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            is UiState.Error -> {
                                item {
                                    Text(
                                        text = forYouFeedItemsState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            is UiState.Success -> {
                                val mixedItems = forYouFeedItemsState.data
                                if (mixedItems.isEmpty()) {
                                    item {
                                        EmptyFeedCard(
                                            tab = HomeFeedTab.FOR_YOU,
                                            followingCount = followingIds.size,
                                            radiusMiles = selectedRadiusMiles,
                                            onBrowseForYou = {},
                                            onSharePost = onOpenShareSheet
                                        )
                                    }
                                } else {
                                    val followedTopicNames = newsPreferences.followedTopics.map { it.uppercase() }.toSet()
                                    val followedSourceNames = newsPreferences.followedSources.map { it.trim().lowercase() }.toSet()
                                    items(mixedItems, key = { "FY_${it.stableKey}" }) { feedItem ->
                                        when (feedItem) {
                                            is ForYouFeedItem.PostItem -> {
                                                val post = feedItem.post
                                                val authorProfile = profilesByUserId[post.authorId]
                                                val resolvedAuthorName = authorProfile?.displayName?.trim()
                                                    ?.takeIf { it.isNotBlank() }
                                                    ?: post.authorName.ifBlank { "Member" }
                                                CommunityPostCard(
                                                    post = post,
                                                    authorProfile = authorProfile,
                                                    distanceMiles = null,
                                                    isAuthor = post.authorId == currentUserId,
                                                    isFollowing = post.authorId in followingIds,
                                                    isLiked = post.id in likedPostIds,
                                                    onOpenAuthorProfile = {
                                                        if (post.authorId.isNotBlank()) {
                                                            onOpenProfile(post.authorId, resolvedAuthorName)
                                                        }
                                                    },
                                                    onToggleLike = { onToggleLike(post.id) },
                                                    onToggleFollow = { onToggleFollow(post.authorId, resolvedAuthorName) },
                                                    onDelete = { onDeletePost(post.id) },
                                                    onReport = { onReportPost(post.id, "Inappropriate or unsafe post") }
                                                )
                                            }
                                            is ForYouFeedItem.NewsItem -> {
                                                val article = feedItem.article
                                                FeedNewsCard(
                                                    article = article,
                                                    matchReason = feedItem.matchReason,
                                                    isSourceFollowed = article.sourceName.trim().lowercase() in followedSourceNames,
                                                    isTopicFollowed = article.topic.name in followedTopicNames,
                                                    onOpenArticle = { activeReaderArticle = article },
                                                    onToggleFollowSource = { onToggleFollowNewsSource(article.sourceName) },
                                                    onToggleFollowTopic = { onToggleFollowNewsTopic(article.topic) },
                                                    onManageFollows = { showManageNewsSheet = true }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val activePostsUi: UiState<List<CommunityPost>> = when (pageTab) {
                            HomeFeedTab.FOLLOWING -> followingPostsState
                            HomeFeedTab.NEARBY, HomeFeedTab.FOR_YOU -> allPostsState
                        }

                        if (pageTab == HomeFeedTab.NEARBY) {
                            item {
                                if (!hasLocationPermission) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LocationOn,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "See posts near your area",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                            Text(
                                                text = "Enable location access to rank community sessions closest to where you are.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Button(
                                                onClick = {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                                            Manifest.permission.ACCESS_FINE_LOCATION
                                                        )
                                                    )
                                                },
                                                shape = RoundedCornerShape(24.dp),
                                                modifier = Modifier.testTag("nearby_enable_location_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MyLocation,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.size(6.dp))
                                                Text("Enable Location")
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf(10 to "10 mi", 25 to "25 mi", 50 to "50 mi", 0 to "All areas").forEach { (miles, label) ->
                                            FilterChip(
                                                selected = selectedRadiusMiles == miles,
                                                onClick = { selectedRadiusMiles = miles },
                                                label = { Text(label) }
                                            )
                                        }
                                        TextButton(
                                            onClick = fetchNearbyLocation,
                                            enabled = !isFetchingLocation
                                        ) {
                                            Text(if (isFetchingLocation) "Locating…" else "Refresh")
                                        }
                                    }
                                }
                            }
                        }

                        when (activePostsUi) {
                            is UiState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            is UiState.Error -> {
                                item {
                                    Text(
                                        text = activePostsUi.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            is UiState.Success -> {
                                if (pageTab == HomeFeedTab.NEARBY && !hasLocationPermission) {
                                    // Permission prompt card already displayed above
                                } else {
                                    val feedItems: List<NearbyPostItem> = when (pageTab) {
                                        HomeFeedTab.FOLLOWING,
                                        HomeFeedTab.FOR_YOU -> activePostsUi.data.map { NearbyPostItem(it, null) }
                                        HomeFeedTab.NEARBY -> {
                                            val visibleLocationPosts = activePostsUi.data
                                                .filter { it.id !in hiddenPostIds && it.hasLocation }
                                            val lat = userLat
                                            val lng = userLng
                                            if (lat != null && lng != null) {
                                                visibleLocationPosts
                                                    .map { post ->
                                                        val miles = distanceMilesBetween(lat, lng, post.latitude, post.longitude)
                                                        NearbyPostItem(post, miles)
                                                    }
                                                    .filter { item ->
                                                        selectedRadiusMiles == 0 || (item.distanceMiles != null && item.distanceMiles <= selectedRadiusMiles)
                                                    }
                                                    .sortedBy { it.distanceMiles ?: Double.MAX_VALUE }
                                            } else {
                                                visibleLocationPosts.map { NearbyPostItem(it, null) }
                                            }
                                        }
                                    }

                                    if (feedItems.isEmpty()) {
                                        item {
                                            EmptyFeedCard(
                                                tab = pageTab,
                                                followingCount = followingIds.size,
                                                radiusMiles = selectedRadiusMiles,
                                                onBrowseForYou = {
                                                    scope.launch {
                                                        pagerState.animateScrollToPage(HomeFeedTab.FOR_YOU.ordinal)
                                                    }
                                                },
                                                onSharePost = onOpenShareSheet
                                            )
                                        }
                                    } else {
                                        items(feedItems, key = { "${pageTab.name}_${it.post.id}" }) { item ->
                                            val post = item.post
                                            val authorProfile = profilesByUserId[post.authorId]
                                            val resolvedAuthorName = authorProfile?.displayName?.trim()
                                                ?.takeIf { it.isNotBlank() }
                                                ?: post.authorName.ifBlank { "Member" }
                                            CommunityPostCard(
                                                post = post,
                                                authorProfile = authorProfile,
                                                distanceMiles = item.distanceMiles,
                                                isAuthor = post.authorId == currentUserId,
                                                isFollowing = post.authorId in followingIds,
                                                isLiked = post.id in likedPostIds,
                                                onOpenAuthorProfile = {
                                                    if (post.authorId.isNotBlank()) {
                                                        onOpenProfile(post.authorId, resolvedAuthorName)
                                                    }
                                                },
                                                onToggleLike = { onToggleLike(post.id) },
                                                onToggleFollow = { onToggleFollow(post.authorId, resolvedAuthorName) },
                                                onDelete = { onDeletePost(post.id) },
                                                onReport = { onReportPost(post.id, "Inappropriate or unsafe post") }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showShareSheet) {
        SharePostSheet(
            recentSessions = recentSessions,
            savedSpots = savedSpots,
            isSaving = isSaving,
            onDismiss = onDismissShareSheet,
            onPublish = { name, type, effects, hits, mb, ma, caption, spot, hasLoc, lat, lng, area, mediaType, thumb, uri ->
                onPublishPost(
                    name, type, effects, hits, mb, ma, caption, spot,
                    hasLoc, lat, lng, area, mediaType, thumb, uri
                ) {
                    onDismissShareSheet()
                }
            }
        )
    }

    if (showManageNewsSheet) {
        ManageNewsFollowsSheet(
            preferences = newsPreferences,
            availableSources = availableNewsSources,
            isSaving = isSaving,
            onDismiss = { showManageNewsSheet = false },
            onSave = { topics, sources ->
                onSaveNewsPreferences(topics, sources) {
                    showManageNewsSheet = false
                }
            }
        )
    }

    activeReaderArticle?.let { article ->
        val isSourceFollowed = newsPreferences.followedSources.any {
            it.equals(article.sourceName.trim(), ignoreCase = true)
        }
        val isTopicFollowed = newsPreferences.followedTopics.any {
            it.equals(article.topic.name, ignoreCase = true)
        }
        NewsArticleReaderSheet(
            article = article,
            isSourceFollowed = isSourceFollowed,
            isTopicFollowed = isTopicFollowed,
            onToggleFollowSource = { onToggleFollowNewsSource(article.sourceName) },
            onToggleFollowTopic = { onToggleFollowNewsTopic(article.topic) },
            onDismiss = { activeReaderArticle = null }
        )
    }
}

@Composable
private fun EmptyFeedCard(
    tab: HomeFeedTab,
    followingCount: Int,
    radiusMiles: Int,
    onBrowseForYou: () -> Unit,
    onSharePost: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val (title, body) = when (tab) {
                HomeFeedTab.FOR_YOU -> stringResource(id = R.string.feed_empty_title) to stringResource(id = R.string.feed_empty_body)
                HomeFeedTab.FOLLOWING -> if (followingCount == 0) {
                    "Follow creators you vibe with" to "Tap Follow on any post in For You to build your personal Following feed."
                } else {
                    "Nothing new from following yet" to "People you follow haven't shared a session yet."
                }
                HomeFeedTab.NEARBY -> if (radiusMiles > 0) {
                    "No posts within $radiusMiles miles" to "Try expanding the distance filter or share the first session post in your area."
                } else {
                    "No area-tagged posts yet" to "Attach your area or a Smoke Spot when sharing a session so nearby people can discover it."
                }
            }
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tab == HomeFeedTab.FOLLOWING) {
                    FilledTonalButton(onClick = onBrowseForYou) {
                        Text("Explore For You")
                    }
                } else {
                    FilledTonalButton(onClick = onSharePost) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(id = R.string.feed_share_post))
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    authorProfile: UserProfile?,
    distanceMiles: Double?,
    isAuthor: Boolean,
    isFollowing: Boolean,
    isLiked: Boolean,
    onOpenAuthorProfile: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleFollow: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    val type = StrainType.fromRaw(post.strainType)
    val mediaType = CommunityMediaType.fromRaw(post.mediaType)
    val dateText = remember(post.createdAt) {
        post.createdAt?.toDate()?.let {
            SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(it)
        } ?: "Just now"
    }
    var menuExpanded by remember { mutableStateOf(false) }
    var playLocalVideo by remember(post.id) { mutableStateOf(false) }

    val decodedBitmap = remember(post.id, post.thumbnailBase64) {
        MediaCodecHelper.decodeBase64ToImageBitmap(post.thumbnailBase64)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feed_post_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Author Header + Follow Pill + Overflow Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayAuthor = authorProfile?.displayName?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: post.authorName.ifBlank { "Member" }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = post.authorId.isNotBlank()) { onOpenAuthorProfile() }
                        .padding(vertical = 2.dp, horizontal = 2.dp)
                        .testTag("feed_author_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactProfileAvatar(
                        profile = authorProfile,
                        fallbackInitial = displayAuthor,
                        size = 40.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayAuthor,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (authorProfile?.isMaker == true) {
                                MakerCrownBadge(compact = true)
                            }
                            val handle = authorProfile?.handle?.trim().orEmpty()
                            if (handle.isNotBlank()) {
                                Text(
                                    text = "@${handle.removePrefix("@")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = buildString {
                                append(dateText)
                                if (distanceMiles != null) {
                                    append(" · ")
                                    append(formatDistanceMiles(distanceMiles))
                                } else if (post.areaLabel.isNotBlank()) {
                                    append(" · ")
                                    append(post.areaLabel)
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!isAuthor && post.authorId.isNotBlank()) {
                        Surface(
                            onClick = onToggleFollow,
                            shape = RoundedCornerShape(50),
                            color = if (isFollowing) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            modifier = Modifier.testTag("follow_button_${post.authorId}")
                        ) {
                            Text(
                                text = if (isFollowing) "Following" else "Follow",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isFollowing) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Post options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            if (isAuthor) {
                                DropdownMenuItem(
                                    text = { Text("Delete post", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        menuExpanded = false
                                        onDelete()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Report & hide") },
                                    onClick = {
                                        menuExpanded = false
                                        onReport()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Strain + Hits + Mood Shift
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(8.dp),
                    shape = CircleShape,
                    color = strainTypeColor(type)
                ) {}
                Text(
                    text = "${post.strainName} · ${type.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val metaParts = buildList {
                if (post.hitCount > 0L) add("${post.hitCount} hits")
                if (post.moodBefore > 0L && post.moodAfter > 0L) {
                    val d = post.moodAfter - post.moodBefore
                    val sign = if (d >= 0) "+" else ""
                    add("Mood $sign$d")
                }
                if (post.spotName.isNotBlank()) add(post.spotName)
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (post.effects.isNotEmpty()) {
                Text(
                    text = post.effects.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Photo or Video Preview / Player
            if (mediaType == CommunityMediaType.IMAGE && decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap,
                    contentDescription = "Session photo for ${post.strainName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            } else if (mediaType == CommunityMediaType.VIDEO) {
                if (playLocalVideo && isAuthor && post.localMediaUri.isNotBlank()) {
                    InlineVideoPlayer(
                        uri = Uri.parse(post.localMediaUri),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (decodedBitmap != null) {
                            Image(
                                bitmap = decodedBitmap,
                                contentDescription = "Video preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.55f),
                            onClick = { if (isAuthor && post.localMediaUri.isNotBlank()) playLocalVideo = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = "Video",
                                    tint = Color.White
                                )
                                Text(
                                    text = if (isAuthor && post.localMediaUri.isNotBlank()) "Play Clip" else "Video Highlight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("feed_like_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like post",
                        tint = if (isLiked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = post.likeCount.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InlineVideoPlayer(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true
            }
        },
        modifier = modifier
    )
}

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SharePostSheet(
    recentSessions: List<SessionEntry>,
    savedSpots: List<SmokeSpot>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onPublish: (
        strainName: String,
        strainType: StrainType,
        effects: List<String>,
        hitCount: Long,
        moodBefore: Int,
        moodAfter: Int,
        caption: String,
        spotName: String,
        hasLocation: Boolean,
        latitude: Double,
        longitude: Double,
        areaLabel: String,
        mediaType: CommunityMediaType,
        thumbnailBase64: String,
        localMediaUri: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var strainName by remember { mutableStateOf("") }
    var strainType by remember { mutableStateOf(StrainType.HYBRID) }
    var selectedEffects by remember { mutableStateOf(setOf<String>()) }
    var hitCount by remember { mutableLongStateOf(0L) }
    var moodBefore by remember { mutableIntStateOf(0) }
    var moodAfter by remember { mutableIntStateOf(0) }
    var spotName by remember { mutableStateOf("") }
    var hasLocation by remember { mutableStateOf(false) }
    var postLat by remember { mutableDoubleStateOf(0.0) }
    var postLng by remember { mutableDoubleStateOf(0.0) }
    var areaLabel by remember { mutableStateOf("") }
    var isDetectingArea by remember { mutableStateOf(false) }

    var caption by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf(CommunityMediaType.NONE) }
    var thumbnailBase64 by remember { mutableStateOf("") }
    var localMediaUri by remember { mutableStateOf("") }
    var isProcessingMedia by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val attachCurrentArea: () -> Unit = {
        isDetectingArea = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    // Fuzz to ~1km neighborhood precision for privacy on public posts
                    val approxLat = round(loc.latitude * 100.0) / 100.0
                    val approxLng = round(loc.longitude * 100.0) / 100.0
                    postLat = approxLat
                    postLng = approxLng
                    hasLocation = true
                    scope.launch {
                        val resolved = resolveAreaLabel(context, approxLat, approxLng)
                        if (resolved.isNotBlank()) areaLabel = resolved else if (areaLabel.isBlank()) areaLabel = "Nearby Area"
                        isDetectingArea = false
                    }
                } else {
                    isDetectingArea = false
                }
            }
            .addOnFailureListener {
                isDetectingArea = false
            }
    }

    val areaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (granted) {
            attachCurrentArea()
        }
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingMedia = true
            scope.launch {
                val mime = context.contentResolver.getType(uri).orEmpty()
                if (mime.startsWith("video/")) {
                    mediaType = CommunityMediaType.VIDEO
                    localMediaUri = uri.toString()
                    thumbnailBase64 = MediaCodecHelper.extractVideoPosterBase64(context, uri)
                } else {
                    mediaType = CommunityMediaType.IMAGE
                    localMediaUri = ""
                    thumbnailBase64 = MediaCodecHelper.encodeImageToCompactBase64(context, uri)
                }
                isProcessingMedia = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.feed_share_post),
                style = MaterialTheme.typography.headlineMedium
            )

            if (recentSessions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Fill from recent session",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSessions.take(5).forEach { entry ->
                            AssistChip(
                                onClick = {
                                    strainName = entry.strainName
                                    strainType = StrainType.fromRaw(entry.strainType)
                                    selectedEffects = entry.effects.take(6).toSet()
                                    hitCount = entry.hitCount
                                    moodBefore = entry.moodBefore.toInt()
                                    moodAfter = entry.moodAfter.toInt()
                                    spotName = entry.spotName
                                    val matchingSpot = savedSpots.firstOrNull { it.id == entry.spotId || it.name == entry.spotName }
                                    if (matchingSpot != null) {
                                        hasLocation = true
                                        postLat = round(matchingSpot.latitude * 100.0) / 100.0
                                        postLng = round(matchingSpot.longitude * 100.0) / 100.0
                                        areaLabel = matchingSpot.name
                                    }
                                    if (caption.isBlank()) caption = entry.notes.take(240)
                                    nameError = null
                                },
                                label = { Text(entry.strainName) }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = strainName,
                onValueChange = { if (it.length <= 80) { strainName = it; nameError = null } },
                label = { Text(stringResource(id = R.string.label_strain_name)) },
                isError = nameError != null,
                supportingText = nameError?.let { msg -> { Text(msg) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_strain_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StrainType.entries.forEach { t ->
                    FilterChip(
                        selected = strainType == t,
                        onClick = { strainType = t },
                        label = { Text(t.label) }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotanicalCatalog.defaultEffects.take(6).forEach { eff ->
                    FilterChip(
                        selected = eff in selectedEffects,
                        onClick = {
                            selectedEffects = if (eff in selectedEffects) selectedEffects - eff else selectedEffects + eff
                        },
                        label = { Text(eff) }
                    )
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 500) caption = it },
                label = { Text("Caption") },
                placeholder = { Text("Share the vibe, flavor, or highlight…") },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_caption_input")
            )

            // Area / Smoke Spot Location Attachment (for Nearby feed)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Area / Smoke Spot (Optional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = hasLocation && spotName.isBlank(),
                        onClick = {
                            if (hasAnyLocationPermission(context)) {
                                attachCurrentArea()
                            } else {
                                areaPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                when {
                                    isDetectingArea -> "Locating…"
                                    hasLocation && areaLabel.isNotBlank() && spotName.isBlank() -> areaLabel
                                    else -> "Use my area"
                                }
                            )
                        }
                    )

                    savedSpots.take(5).forEach { spot ->
                        FilterChip(
                            selected = hasLocation && spotName == spot.name,
                            onClick = {
                                if (hasLocation && spotName == spot.name) {
                                    hasLocation = false
                                    spotName = ""
                                    areaLabel = ""
                                    postLat = 0.0
                                    postLng = 0.0
                                } else {
                                    hasLocation = true
                                    spotName = spot.name
                                    areaLabel = spot.name
                                    postLat = round(spot.latitude * 100.0) / 100.0
                                    postLng = round(spot.longitude * 100.0) / 100.0
                                }
                            },
                            leadingIcon = {
                                Icon(imageVector = Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(spot.name) }
                        )
                    }

                    if (hasLocation) {
                        TextButton(
                            onClick = {
                                hasLocation = false
                                spotName = ""
                                areaLabel = ""
                                postLat = 0.0
                                postLng = 0.0
                            }
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        pickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    enabled = !isProcessingMedia,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = when {
                            isProcessingMedia -> "Preparing…"
                            mediaType == CommunityMediaType.IMAGE -> "Photo attached"
                            mediaType == CommunityMediaType.VIDEO -> "Video attached"
                            else -> stringResource(id = R.string.feed_pick_media)
                        }
                    )
                }

                if (mediaType != CommunityMediaType.NONE) {
                    IconButton(
                        onClick = {
                            mediaType = CommunityMediaType.NONE
                            thumbnailBase64 = ""
                            localMediaUri = ""
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear media")
                    }
                }
            }

            val missingMsg = stringResource(id = R.string.error_strain_required)
            Button(
                onClick = {
                    val trimmed = strainName.trim()
                    if (trimmed.isEmpty()) {
                        nameError = missingMsg
                        return@Button
                    }
                    onPublish(
                        trimmed,
                        strainType,
                        selectedEffects.toList(),
                        hitCount,
                        moodBefore,
                        moodAfter,
                        caption,
                        spotName,
                        hasLocation,
                        postLat,
                        postLng,
                        areaLabel,
                        mediaType,
                        thumbnailBase64,
                        localMediaUri
                    )
                },
                enabled = !isSaving && !isProcessingMedia,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(bottom = 12.dp)
                    .testTag("feed_publish_button"),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Post to Home")
            }
        }
    }
}

private fun hasAnyLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
}

private fun distanceMilesBetween(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val results = FloatArray(1)
    Location.distanceBetween(lat1, lng1, lat2, lng2, results)
    return results[0] / 1609.344
}

private fun formatDistanceMiles(miles: Double): String {
    return if (miles < 1.0) {
        "< 1 mi away"
    } else {
        String.format(Locale.US, "%.1f mi away", miles)
    }
}

@Suppress("DEPRECATION")
private suspend fun resolveAreaLabel(context: Context, lat: Double, lng: Double): String =
    withContext(Dispatchers.IO) {
        runCatching {
            val geocoder = Geocoder(context.applicationContext, Locale.getDefault())
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Keep compatibility without blocking callback threads
                geocoder.getFromLocation(lat, lng, 1)
            } else {
                geocoder.getFromLocation(lat, lng, 1)
            }
            val addr = addresses?.firstOrNull()
            listOfNotNull(addr?.subLocality, addr?.locality, addr?.adminArea)
                .firstOrNull { it.isNotBlank() }
                .orEmpty()
        }.getOrDefault("")
    }
