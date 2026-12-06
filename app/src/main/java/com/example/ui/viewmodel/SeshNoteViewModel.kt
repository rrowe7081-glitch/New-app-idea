package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BotanicalCardCatalog
import com.example.data.BotanicalCardSpec
import com.example.data.BotanicalCatalog
import com.example.data.CannabisNewsRepository
import com.example.data.CardPackType
import com.example.data.CardRarity
import com.example.data.CardTrade
import com.example.data.CollectibleCard
import com.example.data.isAppMakerEmail
import com.example.data.CommunityMediaType
import com.example.data.CommunityPost
import com.example.data.ConsumptionMethod
import com.example.data.CuratedDailyStrain
import com.example.data.NewsArticle
import com.example.data.NewsPreferences
import com.example.data.NewsTopic
import com.example.data.PackProgress
import com.example.data.RealStrainCatalog
import com.example.data.RealStrainInfo
import com.example.data.SeshNoteRepository
import com.example.data.SessionEntry
import com.example.data.SessionMoment
import com.example.data.SmokeSpot
import com.example.data.StashStrain
import com.example.data.StrainType
import com.example.data.TradeFairness
import com.example.data.UserProfile
import com.example.data.WellnessSettings
import com.example.data.WonderTradeCapsule
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.components.dayKeyFromMillis
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface ForYouFeedItem {
    val stableKey: String

    data class PostItem(val post: CommunityPost) : ForYouFeedItem {
        override val stableKey: String get() = "post_${post.id}"
    }

    data class NewsItem(
        val article: NewsArticle,
        val matchReason: String
    ) : ForYouFeedItem {
        override val stableKey: String get() = "news_${article.id}"
    }
}

data class LiveTimerState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val hitCount: Long = 0L,
    val activeStrainName: String = "",
    val activeStrainType: StrainType = StrainType.HYBRID,
    val activeMethod: ConsumptionMethod = ConsumptionMethod.VAPE,
    val activeThc: String = "",
    val activeSpotId: String = "",
    val activeSpotName: String = "",
    val moments: List<SessionMoment> = emptyList()
)

data class DayCadencePoint(
    val dayLabel: String,
    val count: Int,
    val isToday: Boolean
)

data class NamedCount(
    val label: String,
    val count: Int
)

data class StrainProfileSummary(
    val strainName: String,
    val strainType: StrainType,
    val sessionCount: Int,
    val averageRating: Double,
    val averageMoodDelta: Double?,
    val topEffects: List<String>,
    val topTerpenes: List<String>,
    val favoriteMethod: String,
    val latestNotes: String,
    val entries: List<SessionEntry>
)

data class SessionInsights(
    val totalSessions: Int = 0,
    val weeklySessionsCount: Int = 0,
    val averageRating: Double = 0.0,
    val averageMoodLift: Double? = null,
    val totalHits: Long = 0L,
    val dailyCadence: List<DayCadencePoint> = emptyList(),
    val typeCounts: Map<StrainType, Int> = emptyMap(),
    val topEffects: List<NamedCount> = emptyList(),
    val topTerpenes: List<NamedCount> = emptyList(),
    val topAromas: List<NamedCount> = emptyList(),
    val methodBreakdown: List<NamedCount> = emptyList(),
    val topRatedStrains: List<StrainProfileSummary> = emptyList()
)

data class DailyConsumptionSummary(
    val dayKey: String,
    val sessionCount: Int,
    val totalHits: Long,
    val averageFeeling: Double?,
    val entries: List<SessionEntry>
)

data class LogFormSeed(
    val editingEntry: SessionEntry? = null,
    val prefillName: String = "",
    val prefillType: StrainType = StrainType.HYBRID,
    val prefillMethod: ConsumptionMethod? = null,
    val prefillThc: String = "",
    val prefillCbd: String = "",
    val prefillIntention: String = "",
    val prefillTerpenes: Set<String> = emptySet(),
    val prefillAromas: Set<String> = emptySet(),
    val prefillEffects: Set<String> = emptySet(),
    val prefillDurationSeconds: Long = 0L,
    val prefillHitCount: Long = 0L,
    val prefillMoments: List<SessionMoment> = emptyList(),
    val prefillSpotId: String = "",
    val prefillSpotName: String = "",
    val prefillSessionTimestampMillis: Long = 0L,
    val prefillTimeOfDay: String = "",
    val clearTimerOnSave: Boolean = false
)

data class SwapCeremonyEvent(
    val outgoing: List<CollectibleCard>,
    val incoming: List<CollectibleCard>,
    val partnerId: String,
    val partnerName: String,
    val partnerIsMaker: Boolean,
    val tradeId: String? = null,
    val isProposer: Boolean = false,
    val isWonderTrade: Boolean = false
)

class SeshNoteViewModel(
    private val repository: SeshNoteRepository,
    val currentUserId: String,
    private val newsRepository: CannabisNewsRepository = CannabisNewsRepository()
) : ViewModel() {

    val sessionsState: StateFlow<UiState<List<SessionEntry>>> = repository.observeSessions(currentUserId)
        .map<List<SessionEntry>, UiState<List<SessionEntry>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load sessions"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val stashState: StateFlow<UiState<List<StashStrain>>> = repository.observeStash(currentUserId)
        .map<List<StashStrain>, UiState<List<StashStrain>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load stash"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val spotsState: StateFlow<UiState<List<SmokeSpot>>> = repository.observeSpots(currentUserId)
        .map<List<SmokeSpot>, UiState<List<SmokeSpot>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load smoke spots"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val isCurrentUserMaker: Boolean = runCatching {
        val user = Firebase.auth.currentUser
        user != null && user.isEmailVerified && isAppMakerEmail(user.email)
    }.getOrDefault(false)

    val cardsState: StateFlow<UiState<List<CollectibleCard>>> = repository.observeCards(currentUserId)
        .map<List<CollectibleCard>, UiState<List<CollectibleCard>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load rare cards"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val cardTradesState: StateFlow<UiState<List<CardTrade>>> = repository.observeCardTrades()
        .map<List<CardTrade>, UiState<List<CardTrade>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load card trades"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val wonderTradesState: StateFlow<UiState<List<WonderTradeCapsule>>> = repository.observeWonderTrades()
        .map<List<WonderTradeCapsule>, UiState<List<WonderTradeCapsule>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load Wonder Trades"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val packProgressState: StateFlow<PackProgress> = repository.observePackProgress(currentUserId)
        .catch { emit(PackProgress(userId = currentUserId)) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            PackProgress(userId = currentUserId)
        )

    val lockedCardIds: StateFlow<Set<String>> = combine(
        cardTradesState,
        wonderTradesState
    ) { tradesUi, wonderUi ->
        val ids = mutableSetOf<String>()
        val trades = (tradesUi as? UiState.Success)?.data.orEmpty()
        trades.filter { it.status in setOf("OPEN", "PROPOSED", "COUNTERED", "ACCEPTED") }.forEach { trade ->
            if (trade.proposerId == currentUserId) {
                trade.resolvedOfferedCards().forEach { c -> if (c.id.isNotBlank()) ids.add(c.id) }
            }
            if (trade.responderId == currentUserId) {
                trade.resolvedResponderCards().forEach { c -> if (c.id.isNotBlank()) ids.add(c.id) }
            }
        }
        val wonders = (wonderUi as? UiState.Success)?.data.orEmpty()
        wonders.filter { it.senderId == currentUserId && it.status in setOf("WAITING", "MATCHED") }.forEach { cap ->
            if (cap.senderCard.cardId.isNotBlank()) ids.add(cap.senderCard.cardId)
        }
        ids
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())

    val unopenedPacksCount: StateFlow<Int> = packProgressState
        .map { it.unopenedPacks.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    val pendingTradeActionsCount: StateFlow<Int> = combine(
        cardTradesState,
        wonderTradesState
    ) { tradesUi, wonderUi ->
        val trades = (tradesUi as? UiState.Success)?.data.orEmpty()
        val tradeTurns = trades.count { trade ->
            when (trade.status) {
                "OPEN" -> trade.targetUserId == currentUserId
                "PROPOSED", "COUNTERED" -> (trade.proposerId == currentUserId || trade.responderId == currentUserId) &&
                    trade.effectiveLastActorId() != currentUserId
                "ACCEPTED" -> (trade.proposerId == currentUserId || trade.responderId == currentUserId) &&
                    trade.effectiveAcceptedById() != currentUserId
                else -> false
            }
        }
        val wonderClaims = (wonderUi as? UiState.Success)?.data.orEmpty().count { cap ->
            cap.senderId == currentUserId && cap.status == "MATCHED"
        }
        tradeTurns + wonderClaims
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    val postsState: StateFlow<UiState<List<CommunityPost>>> = repository.observeCommunityPosts()
        .map<List<CommunityPost>, UiState<List<CommunityPost>>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load community feed"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val settingsState: StateFlow<UiState<WellnessSettings>> = repository.observeWellnessSettings(currentUserId)
        .map<WellnessSettings, UiState<WellnessSettings>> { UiState.Success(it) }
        .catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load wellness settings"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val newsPreferencesState: StateFlow<NewsPreferences> = repository.observeNewsPreferences(currentUserId)
        .catch { emit(NewsPreferences(userId = currentUserId)) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            NewsPreferences(userId = currentUserId)
        )

    val followingIdsState: StateFlow<Set<String>> = repository.observeFollowing(currentUserId)
        .catch { emit(emptySet()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())

    val followersState: StateFlow<List<FollowerEntry>> = repository.observeFollowers(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _userPostReactions = MutableStateFlow<Map<String, String>>(emptyMap())
    val userPostReactions: StateFlow<Map<String, String>> = _userPostReactions.asStateFlow()

    val profilesMapState: StateFlow<Map<String, UserProfile>> = repository.observeAllProfiles()
        .catch { emit(emptyMap()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val currentUserProfile: StateFlow<UserProfile> = profilesMapState
        .map { profiles ->
            profiles[currentUserId] ?: defaultProfileForCurrentUser()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            defaultProfileForCurrentUser()
        )

    private fun defaultProfileForCurrentUser(): UserProfile {
        val authName = runCatching { Firebase.auth.currentUser?.displayName }.getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "TerpKit Member"
        return UserProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = authName,
            isMaker = isCurrentUserMaker
        )
    }

    private val _liveTimer = MutableStateFlow(LiveTimerState())
    val liveTimer: StateFlow<LiveTimerState> = _liveTimer.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow<StrainType?>(null)
    val selectedTypeFilter: StateFlow<StrainType?> = _selectedTypeFilter.asStateFlow()

    private val _finderQuery = MutableStateFlow("")
    val finderQuery: StateFlow<String> = _finderQuery.asStateFlow()

    private val _finderType = MutableStateFlow<StrainType?>(null)
    val finderType: StateFlow<StrainType?> = _finderType.asStateFlow()

    private val _finderEffects = MutableStateFlow<Set<String>>(emptySet())
    val finderEffects: StateFlow<Set<String>> = _finderEffects.asStateFlow()

    private val _finderTerpene = MutableStateFlow<String?>(null)
    val finderTerpene: StateFlow<String?> = _finderTerpene.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _hiddenPostIds = MutableStateFlow<Set<String>>(emptySet())
    val hiddenPostIds: StateFlow<Set<String>> = _hiddenPostIds.asStateFlow()

    private val _newlyUnlockedCard = MutableStateFlow<CollectibleCard?>(null)
    val newlyUnlockedCard: StateFlow<CollectibleCard?> = _newlyUnlockedCard.asStateFlow()

    private val _swapCeremonyEvent = MutableStateFlow<SwapCeremonyEvent?>(null)
    val swapCeremonyEvent: StateFlow<SwapCeremonyEvent?> = _swapCeremonyEvent.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _newsState = MutableStateFlow<UiState<List<NewsArticle>>>(UiState.Loading)
    val newsState: StateFlow<UiState<List<NewsArticle>>> = _newsState.asStateFlow()

    private val _isRefreshingNews = MutableStateFlow(false)
    val isRefreshingNews: StateFlow<Boolean> = _isRefreshingNews.asStateFlow()

    private val _newsQuery = MutableStateFlow("")
    val newsQuery: StateFlow<String> = _newsQuery.asStateFlow()

    private val _selectedNewsTopic = MutableStateFlow<NewsTopic?>(null)
    val selectedNewsTopic: StateFlow<NewsTopic?> = _selectedNewsTopic.asStateFlow()

    private val _newsFollowingOnly = MutableStateFlow(false)
    val newsFollowingOnly: StateFlow<Boolean> = _newsFollowingOnly.asStateFlow()

    private var hasLoadedNews = false

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            postsState.collect { state ->
                if (state is UiState.Success && state.data.isNotEmpty()) {
                    val postIds = state.data.map { it.id }
                    _likedPostIds.value = repository.fetchLikedPostIds(currentUserId, postIds)
                    _userPostReactions.value = repository.fetchUserPostReactions(currentUserId, postIds)
                }
            }
        }
        viewModelScope.launch {
            newsPreferencesState.collect { prefs ->
                if (prefs.hasAnyFollows && !hasLoadedNews) {
                    refreshCannabisNews()
                }
            }
        }
        if (isCurrentUserMaker) {
            var syncedMakerBadge = false
            viewModelScope.launch {
                profilesMapState.collect { profiles ->
                    if (!syncedMakerBadge) {
                        val existing = profiles[currentUserId]
                        if (existing != null && !existing.isMaker) {
                            syncedMakerBadge = true
                            repository.saveUserProfile(existing.copy(isMaker = true))
                        } else if (existing?.isMaker == true) {
                            syncedMakerBadge = true
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            runCatching {
                val current = repository.observePackProgress(currentUserId).first()
                val today = dayKeyFromMillis(System.currentTimeMillis())
                if (current.lastCheckInDay != today && today !in current.checkInDays) {
                    val updatedDays = (current.checkInDays + today).distinct()
                    if (updatedDays.size >= CardPackType.DAYS_PER_PACK) {
                        val reward = CardPackType.weeklyRewardFor(current.weeksCompleted)
                        val updatedPacks = (current.unopenedPacks + reward.raw)
                            .take(CardPackType.MAX_UNOPENED_PACKS)
                        val nextProgress = current.copy(
                            userId = currentUserId,
                            checkInDays = emptyList(),
                            lastCheckInDay = today,
                            weeksCompleted = current.weeksCompleted + 1L,
                            unopenedPacks = updatedPacks
                        )
                        repository.savePackProgress(nextProgress).onSuccess {
                            _events.tryEmit("Weekly Pack Unlocked: ${reward.shortTitle} Pack!")
                        }
                    } else {
                        val nextProgress = current.copy(
                            userId = currentUserId,
                            checkInDays = updatedDays,
                            lastCheckInDay = today
                        )
                        repository.savePackProgress(nextProgress)
                    }
                }
            }
        }
    }

    val filteredSessions: StateFlow<List<SessionEntry>> = combine(
        sessionsState,
        _searchQuery,
        _selectedTypeFilter
    ) { state, query, typeFilter ->
        val list = (state as? UiState.Success)?.data ?: emptyList()
        val trimmed = query.trim().lowercase()
        list.filter { entry ->
            val matchesType = typeFilter == null || StrainType.fromRaw(entry.strainType) == typeFilter
            val matchesQuery = trimmed.isEmpty() ||
                entry.strainName.lowercase().contains(trimmed) ||
                entry.notes.lowercase().contains(trimmed) ||
                entry.method.lowercase().contains(trimmed) ||
                entry.spotName.lowercase().contains(trimmed) ||
                entry.effects.any { it.lowercase().contains(trimmed) } ||
                entry.terpenes.any { it.lowercase().contains(trimmed) } ||
                entry.moments.any { it.note.lowercase().contains(trimmed) }
            matchesType && matchesQuery
        }.sortedByDescending { it.effectiveTimestampMillis() }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val dailyConsumptionMap: StateFlow<Map<String, DailyConsumptionSummary>> = sessionsState.map { state ->
        val list = (state as? UiState.Success)?.data ?: emptyList()
        list.groupBy { dayKeyFromMillis(it.effectiveTimestampMillis()) }
            .mapValues { (dayKey, dayEntries) ->
                val sorted = dayEntries.sortedByDescending { it.effectiveTimestampMillis() }
                val feelings = sorted.mapNotNull { it.effectiveFeelingRating()?.toDouble() }
                DailyConsumptionSummary(
                    dayKey = dayKey,
                    sessionCount = sorted.size,
                    totalHits = sorted.sumOf { it.hitCount },
                    averageFeeling = if (feelings.isNotEmpty()) feelings.average() else null,
                    entries = sorted
                )
            }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val availableNewsSources: StateFlow<List<String>> = combine(
        _newsState,
        newsPreferencesState
    ) { state, prefs ->
        val loadedSources = (state as? UiState.Success)?.data?.map { it.sourceName }.orEmpty()
        (newsRepository.knownSourceNames + loadedSources + prefs.followedSources)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            newsRepository.knownSourceNames
        )

    val followedNewsArticles: StateFlow<List<Pair<NewsArticle, String>>> = combine(
        _newsState,
        newsPreferencesState
    ) { state, prefs ->
        if (!prefs.hasAnyFollows) return@combine emptyList()
        val articles = (state as? UiState.Success)?.data ?: return@combine emptyList()
        val topicSet = prefs.followedTopics.map { it.uppercase() }.toSet()
        val sourceSet = prefs.followedSources.map { it.trim().lowercase() }.toSet()
        articles.mapNotNull { article ->
            val sourceMatch = article.sourceName.trim().lowercase() in sourceSet
            val topicMatch = article.topic.name in topicSet
            when {
                sourceMatch && topicMatch -> article to "${article.sourceName} · ${article.topic.label}"
                sourceMatch -> article to article.sourceName
                topicMatch -> article to article.topic.label
                else -> null
            }
        }.sortedByDescending { it.first.publishedAtMillis }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val filteredNews: StateFlow<List<NewsArticle>> = combine(
        _newsState,
        _newsQuery,
        _selectedNewsTopic,
        _newsFollowingOnly,
        newsPreferencesState
    ) { state, query, topic, followingOnly, prefs ->
        val articles = (state as? UiState.Success)?.data ?: emptyList()
        val trimmed = query.trim().lowercase()
        val topicSet = prefs.followedTopics.map { it.uppercase() }.toSet()
        val sourceSet = prefs.followedSources.map { it.trim().lowercase() }.toSet()
        articles.filter { article ->
            val matchesFollow = !followingOnly || (
                article.topic.name in topicSet ||
                    article.sourceName.trim().lowercase() in sourceSet
                )
            val matchesTopic = topic == null || article.topic == topic
            val matchesQuery = trimmed.isEmpty() ||
                article.title.lowercase().contains(trimmed) ||
                article.summary.lowercase().contains(trimmed) ||
                article.sourceName.lowercase().contains(trimmed) ||
                article.topic.label.lowercase().contains(trimmed)
            matchesFollow && matchesTopic && matchesQuery
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val filteredCatalogStrains: StateFlow<List<RealStrainInfo>> = combine(
        _finderQuery,
        _finderType,
        _finderEffects,
        _finderTerpene
    ) { query, type, effects, terpene ->
        val trimmed = query.trim().lowercase()
        RealStrainCatalog.strains.filter { strain ->
            val matchesType = type == null || strain.type == type
            val matchesEffects = effects.isEmpty() || effects.all { wanted ->
                strain.effects.any { it.equals(wanted, ignoreCase = true) }
            }
            val matchesTerpene = terpene == null || strain.terpenes.any { it.equals(terpene, ignoreCase = true) }
            val matchesQuery = trimmed.isEmpty() ||
                strain.name.lowercase().contains(trimmed) ||
                strain.genetics.lowercase().contains(trimmed) ||
                strain.description.lowercase().contains(trimmed) ||
                strain.aromas.any { it.lowercase().contains(trimmed) } ||
                strain.terpenes.any { it.lowercase().contains(trimmed) } ||
                strain.effects.any { it.lowercase().contains(trimmed) }
            matchesType && matchesEffects && matchesTerpene && matchesQuery
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RealStrainCatalog.strains)

    val strainProfiles: StateFlow<List<StrainProfileSummary>> = filteredSessions.map { list ->
        buildStrainProfiles(list)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val forYouPosts: StateFlow<UiState<List<CommunityPost>>> = combine(
        postsState,
        sessionsState,
        followingIdsState,
        _hiddenPostIds
    ) { postsUi, sessionsUi, followedIds, hiddenIds ->
        when (postsUi) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> postsUi
            is UiState.Success -> {
                val sessions = (sessionsUi as? UiState.Success)?.data ?: emptyList()
                val preferredTypes = sessions.groupingBy { it.strainType }.eachCount()
                val preferredEffects = sessions.flatMap { it.effects }.groupingBy { it }.eachCount()
                val nowMs = System.currentTimeMillis()
                val ranked = postsUi.data
                    .filter { it.id !in hiddenIds }
                    .sortedByDescending { post ->
                        val typeBoost = (preferredTypes[post.strainType] ?: 0) * 1.5
                        val effectBoost = post.effects.sumOf { (preferredEffects[it] ?: 0) * 0.8 }
                        val followBoost = if (post.authorId in followedIds) 2.5 else 0.0
                        val engagementBoost = post.likeCount * 0.6
                        val ageHours = ((nowMs - (post.createdAt?.toDate()?.time ?: nowMs)).coerceAtLeast(0L)) / 3_600_000.0
                        val recencyScore = 24.0 / (1.0 + ageHours / 6.0)
                        recencyScore + typeBoost + effectBoost + followBoost + engagementBoost
                    }
                UiState.Success(ranked)
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val forYouFeedItems: StateFlow<UiState<List<ForYouFeedItem>>> = combine(
        forYouPosts,
        followedNewsArticles
    ) { postsUi, followedNews ->
        when (postsUi) {
            is UiState.Loading -> {
                if (followedNews.isNotEmpty()) {
                    UiState.Success(
                        followedNews.take(MAX_FOR_YOU_NEWS_ITEMS).map { (article, reason) ->
                            ForYouFeedItem.NewsItem(article, reason)
                        }
                    )
                } else {
                    UiState.Loading
                }
            }
            is UiState.Error -> postsUi
            is UiState.Success -> {
                val posts = postsUi.data
                val news = followedNews.take(MAX_FOR_YOU_NEWS_ITEMS)
                if (news.isEmpty()) {
                    UiState.Success(posts.map { ForYouFeedItem.PostItem(it) })
                } else if (posts.isEmpty()) {
                    UiState.Success(news.map { (article, reason) -> ForYouFeedItem.NewsItem(article, reason) })
                } else {
                    val mixed = ArrayList<ForYouFeedItem>(posts.size + news.size)
                    var newsIdx = 0
                    posts.forEachIndexed { idx, post ->
                        mixed.add(ForYouFeedItem.PostItem(post))
                        if ((idx + 1) % 2 == 0 && newsIdx < news.size) {
                            val (article, reason) = news[newsIdx++]
                            mixed.add(ForYouFeedItem.NewsItem(article, reason))
                        }
                    }
                    // If there was only 1 post or leftover headlines, append a modest tail
                    val remainingCap = if (posts.size < 2) news.size else (newsIdx + 3).coerceAtMost(news.size)
                    while (newsIdx < remainingCap) {
                        val (article, reason) = news[newsIdx++]
                        mixed.add(ForYouFeedItem.NewsItem(article, reason))
                    }
                    UiState.Success(mixed)
                }
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val followingPosts: StateFlow<UiState<List<CommunityPost>>> = combine(
        postsState,
        followingIdsState,
        _hiddenPostIds
    ) { postsUi, followedIds, hiddenIds ->
        when (postsUi) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> postsUi
            is UiState.Success -> UiState.Success(
                postsUi.data.filter { it.id !in hiddenIds && it.authorId in followedIds }
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val insights: StateFlow<SessionInsights> = sessionsState.map { state ->
        computeInsights((state as? UiState.Success)?.data ?: emptyList())
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SessionInsights())

    val strainOfTheDay: StateFlow<CuratedDailyStrain> = stashState.map { state ->
        pickStrainOfTheDay((state as? UiState.Success)?.data ?: emptyList())
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            pickStrainOfTheDay(emptyList())
        )

    fun dailyPositiveMessage(): String {
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val messages = BotanicalCatalog.positiveMessages
        return messages[dayIndex % messages.size]
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTypeFilter(type: StrainType?) {
        _selectedTypeFilter.value = type
    }

    fun updateFinderQuery(query: String) {
        _finderQuery.value = query
    }

    fun selectFinderType(type: StrainType?) {
        _finderType.value = type
    }

    fun toggleFinderEffect(effect: String) {
        val current = _finderEffects.value
        _finderEffects.value = if (effect in current) current - effect else current + effect
    }

    fun selectFinderTerpene(terpene: String?) {
        _finderTerpene.value = terpene
    }

    fun updateNewsQuery(query: String) {
        _newsQuery.value = query
    }

    fun selectNewsTopic(topic: NewsTopic?) {
        _selectedNewsTopic.value = topic
    }

    fun setNewsFollowingOnly(enabled: Boolean) {
        _newsFollowingOnly.value = enabled
    }

    fun toggleFollowNewsTopic(topic: NewsTopic) {
        val prefs = newsPreferencesState.value
        val currentTopics = prefs.followedTopics.mapNotNull { raw ->
            NewsTopic.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
        }.toMutableSet()
        val adding = topic !in currentTopics
        if (adding) currentTopics.add(topic) else currentTopics.remove(topic)
        viewModelScope.launch {
            repository.saveNewsPreferences(
                followedTopics = currentTopics,
                followedSources = prefs.followedSources.toSet()
            ).onSuccess {
                if (adding && !hasLoadedNews) refreshCannabisNews()
                _events.tryEmit(if (adding) "Following ${topic.label} news" else "Unfollowed ${topic.label} news")
            }.onFailure {
                _events.tryEmit("Could not update news follows")
            }
        }
    }

    fun toggleFollowNewsSource(sourceName: String) {
        val trimmed = sourceName.trim()
        if (trimmed.isEmpty()) return
        val prefs = newsPreferencesState.value
        val existingMatch = prefs.followedSources.firstOrNull { it.equals(trimmed, ignoreCase = true) }
        val updatedSources = if (existingMatch != null) {
            prefs.followedSources.filterNot { it.equals(trimmed, ignoreCase = true) }.toSet()
        } else {
            (prefs.followedSources + trimmed).toSet()
        }
        val currentTopics = prefs.followedTopics.mapNotNull { raw ->
            NewsTopic.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
        }.toSet()
        val adding = existingMatch == null
        viewModelScope.launch {
            repository.saveNewsPreferences(
                followedTopics = currentTopics,
                followedSources = updatedSources
            ).onSuccess {
                if (adding && !hasLoadedNews) refreshCannabisNews()
                _events.tryEmit(if (adding) "Following $trimmed" else "Unfollowed $trimmed")
            }.onFailure {
                _events.tryEmit("Could not update news follows")
            }
        }
    }

    fun saveNewsPreferences(
        followedTopics: Set<NewsTopic>,
        followedSources: Set<String>,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveNewsPreferences(followedTopics, followedSources)
            _isSaving.value = false
            result.onSuccess {
                if ((followedTopics.isNotEmpty() || followedSources.isNotEmpty()) && !hasLoadedNews) {
                    refreshCannabisNews()
                }
                _events.tryEmit("News preferences saved")
                onSaved()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save news preferences")
            }
        }
    }

    fun ensureNewsLoaded() {
        if (!hasLoadedNews) {
            refreshCannabisNews()
        }
    }

    fun refreshCannabisNews() {
        if (_isRefreshingNews.value) return
        viewModelScope.launch {
            _isRefreshingNews.value = true
            if (_newsState.value !is UiState.Success) {
                _newsState.value = UiState.Loading
            }
            try {
                val result = newsRepository.fetchLatestNews()
                result.onSuccess { articles ->
                    hasLoadedNews = true
                    _newsState.value = UiState.Success(articles)
                }.onFailure { err ->
                    if (_newsState.value !is UiState.Success) {
                        _newsState.value = UiState.Error(
                            err.localizedMessage ?: "Could not load live cannabis headlines."
                        )
                    } else {
                        _events.tryEmit("Could not refresh news right now")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isRefreshingNews.value = false
            }
        }
    }

    fun toggleTimer() {
        val current = _liveTimer.value
        if (current.isRunning) {
            timerJob?.cancel()
            timerJob = null
            _liveTimer.value = current.copy(isRunning = false)
        } else {
            _liveTimer.value = current.copy(isRunning = true)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (isActive) {
                    delay(1000L)
                    _liveTimer.value = _liveTimer.value.copy(
                        elapsedSeconds = (_liveTimer.value.elapsedSeconds + 1L).coerceAtMost(86400L)
                    )
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        _liveTimer.value = LiveTimerState()
    }

    fun incrementHit() {
        val current = _liveTimer.value
        _liveTimer.value = current.copy(hitCount = (current.hitCount + 1L).coerceAtMost(500L))
    }

    fun decrementHit() {
        val current = _liveTimer.value
        _liveTimer.value = current.copy(hitCount = (current.hitCount - 1L).coerceAtLeast(0L))
    }

    fun setLiveStrain(
        name: String,
        type: StrainType,
        method: ConsumptionMethod = _liveTimer.value.activeMethod,
        thc: String = _liveTimer.value.activeThc
    ) {
        _liveTimer.value = _liveTimer.value.copy(
            activeStrainName = name.trim(),
            activeStrainType = type,
            activeMethod = method,
            activeThc = thc.trim()
        )
    }

    fun setLiveSpot(spotId: String, spotName: String) {
        _liveTimer.value = _liveTimer.value.copy(
            activeSpotId = spotId,
            activeSpotName = spotName
        )
    }

    fun addMoment(note: String) {
        val trimmed = note.trim().take(160)
        if (trimmed.isEmpty()) return
        val current = _liveTimer.value
        if (current.moments.size >= 20) return
        val moment = SessionMoment(timestampSeconds = current.elapsedSeconds, note = trimmed)
        _liveTimer.value = current.copy(moments = current.moments + moment)
    }

    fun removeMoment(index: Int) {
        val current = _liveTimer.value
        if (index !in current.moments.indices) return
        _liveTimer.value = current.copy(moments = current.moments.filterIndexed { idx, _ -> idx != index })
    }

    fun dismissUnlockedCard() {
        _newlyUnlockedCard.value = null
    }

    fun dismissSwapCeremony() {
        _swapCeremonyEvent.value = null
    }

    fun saveSession(
        editingId: String?,
        strainName: String,
        strainType: StrainType,
        method: ConsumptionMethod,
        thcPercent: Double,
        cbdPercent: Double,
        dosage: String,
        intention: String,
        setting: String,
        moodBefore: Int,
        moodAfter: Int,
        feelingRating: Int,
        timeOfDay: String,
        sessionTimestampMillis: Long,
        hitCount: Long,
        moments: List<SessionMoment>,
        spotId: String,
        spotName: String,
        terpenes: List<String>,
        aromas: List<String>,
        effects: List<String>,
        sideEffects: List<String>,
        rating: Int,
        durationSeconds: Long,
        notes: String,
        clearTimerAfter: Boolean,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val isNew = editingId.isNullOrBlank()
            val entry = SessionEntry(
                id = editingId.orEmpty(),
                userId = currentUserId,
                strainName = strainName.trim(),
                strainType = strainType.label,
                method = method.label,
                thcPercent = thcPercent,
                cbdPercent = cbdPercent,
                dosage = dosage.trim(),
                intention = intention.trim(),
                setting = setting.trim(),
                moodBefore = moodBefore.toLong(),
                moodAfter = moodAfter.toLong(),
                feelingRating = feelingRating.toLong().coerceIn(0L, 10L),
                timeOfDay = timeOfDay.trim().take(24),
                sessionTimestampMillis = sessionTimestampMillis.coerceAtLeast(0L),
                hitCount = hitCount,
                moments = moments,
                spotId = spotId,
                spotName = spotName,
                terpenes = terpenes,
                aromas = aromas,
                effects = effects,
                sideEffects = sideEffects,
                rating = rating.toLong(),
                durationSeconds = durationSeconds,
                notes = notes.trim()
            )
            val result = if (isNew) {
                repository.addSession(entry)
            } else {
                repository.updateSession(entry)
            }
            _isSaving.value = false
            result.onSuccess {
                if (clearTimerAfter) resetTimer()
                if (isNew && Random.nextDouble() < RARE_CARD_DROP_CHANCE) {
                    val artSpec = BotanicalCardCatalog.findByNameOrId(null, entry.strainName)
                        ?: BotanicalCardCatalog.pickRandomSpec()
                    val rolledRarity = CardRarity.rollWeighted()
                    val card = artSpec.toCollectibleCard(
                        rarity = rolledRarity,
                        ownerId = currentUserId,
                        idOverride = ""
                    ).copy(
                        id = "",
                        cardSeed = (artSpec.baseSeed + rolledRarity.order * 1777L + Random.nextInt(0, 999)) % 999_999L
                    )
                    repository.unlockCard(card).onSuccess {
                        _newlyUnlockedCard.value = card
                    }
                }
                _events.tryEmit(if (isNew) "Session logged" else "Session updated")
                onSaved()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save session")
            }
        }
    }

    fun deleteSession(sessionId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteSession(sessionId)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Entry removed")
                onDeleted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to delete entry")
            }
        }
    }

    fun saveStashStrain(
        editingId: String?,
        name: String,
        strainType: StrainType,
        thcPercent: Double,
        cbdPercent: Double,
        terpenes: List<String>,
        aromas: List<String>,
        favorite: Boolean,
        inStock: Boolean,
        notes: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val strain = StashStrain(
                id = editingId.orEmpty(),
                userId = currentUserId,
                name = name.trim(),
                strainType = strainType.label,
                thcPercent = thcPercent,
                cbdPercent = cbdPercent,
                terpenes = terpenes,
                aromas = aromas,
                favorite = favorite,
                inStock = inStock,
                notes = notes.trim()
            )
            val result = if (editingId.isNullOrBlank()) {
                repository.addStashStrain(strain)
            } else {
                repository.updateStashStrain(strain)
            }
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit(if (editingId.isNullOrBlank()) "Added to Stash" else "Stash updated")
                onSaved()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save strain")
            }
        }
    }

    fun toggleStashFavorite(strain: StashStrain) {
        viewModelScope.launch {
            repository.toggleStashFlags(strain.id, favorite = !strain.favorite)
                .onFailure { _events.tryEmit("Failed to update favorite") }
        }
    }

    fun toggleStashInStock(strain: StashStrain) {
        viewModelScope.launch {
            repository.toggleStashFlags(strain.id, inStock = !strain.inStock)
                .onFailure { _events.tryEmit("Failed to update stock status") }
        }
    }

    fun deleteStashStrain(strainId: String) {
        viewModelScope.launch {
            repository.deleteStashStrain(strainId)
                .onSuccess { _events.tryEmit("Removed from Stash") }
                .onFailure { _events.tryEmit("Failed to remove strain") }
        }
    }

    fun saveSpot(
        name: String,
        latitude: Double,
        longitude: Double,
        notes: String,
        favorite: Boolean = true,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.addSpot(
                SmokeSpot(
                    userId = currentUserId,
                    name = name.trim(),
                    latitude = latitude,
                    longitude = longitude,
                    notes = notes.trim(),
                    favorite = favorite
                )
            )
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Smoke spot pinned")
                onSaved()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to save spot")
            }
        }
    }

    fun deleteSpot(spotId: String) {
        viewModelScope.launch {
            repository.deleteSpot(spotId)
                .onSuccess { _events.tryEmit("Spot removed") }
                .onFailure { _events.tryEmit("Failed to remove spot") }
        }
    }

    fun publishCommunityPost(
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
        onPublished: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val customAuthorName = currentUserProfile.value.displayName.trim()
            val result = repository.createCommunityPost(
                CommunityPost(
                    authorId = currentUserId,
                    authorName = customAuthorName,
                    strainName = strainName,
                    strainType = strainType.label,
                    effects = effects,
                    hitCount = hitCount,
                    moodBefore = moodBefore.toLong(),
                    moodAfter = moodAfter.toLong(),
                    caption = caption,
                    spotName = spotName,
                    hasLocation = hasLocation,
                    latitude = latitude,
                    longitude = longitude,
                    areaLabel = areaLabel,
                    mediaType = mediaType.raw,
                    thumbnailBase64 = thumbnailBase64,
                    localMediaUri = localMediaUri
                )
            )
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Shared to Home feed")
                onPublished()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not publish post")
            }
        }
    }

    fun toggleFollowAuthor(targetUserId: String, targetName: String) {
        if (targetUserId.isBlank() || targetUserId == currentUserId) return
        val currentlyFollowing = targetUserId in followingIdsState.value
        viewModelScope.launch {
            repository.toggleFollowAuthor(targetUserId, targetName, currentlyFollowing)
                .onSuccess {
                    _events.tryEmit(if (currentlyFollowing) "Unfollowed $targetName" else "Following $targetName")
                }
                .onFailure {
                    _events.tryEmit("Could not update follow status")
                }
        }
    }

    fun togglePostLike(postId: String) {
        val currentLikes = _likedPostIds.value
        val currentlyLiked = postId in currentLikes
        _likedPostIds.value = if (currentlyLiked) currentLikes - postId else currentLikes + postId
        viewModelScope.launch {
            repository.toggleCommunityLike(postId, currentlyLiked).onFailure {
                _likedPostIds.value = currentLikes
                _events.tryEmit("Failed to update like")
            }
        }
    }

    fun togglePostReaction(postId: String, reaction: PostReactionType) {
        viewModelScope.launch {
            repository.togglePostReaction(postId, reaction)
                .onSuccess { newKey ->
                    val current = _userPostReactions.value
                    _userPostReactions.value = if (newKey == null) current - postId else current + (postId to newKey)
                }
                .onFailure {
                    _events.tryEmit("Could not update reaction")
                }
        }
    }

    fun addComment(postId: String, authorName: String, text: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addPostComment(postId, authorName, text)
                .onSuccess {
                    _events.tryEmit("Comment added")
                    onDone()
                }
                .onFailure {
                    _events.tryEmit("Could not add comment")
                }
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            repository.deletePostComment(postId, commentId)
                .onSuccess { _events.tryEmit("Comment deleted") }
                .onFailure { _events.tryEmit("Could not delete comment") }
        }
    }

    fun fetchPostLikes(postId: String): Flow<List<PostLikeUser>> =
        repository.observePostLikes(postId)

    fun observeComments(postId: String): Flow<List<PostComment>> =
        repository.observePostComments(postId)

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPost(postId)
                .onSuccess { _events.tryEmit("Post deleted") }
                .onFailure { _events.tryEmit("Could not delete post") }
        }
    }

    fun reportAndHidePost(postId: String, reason: String) {
        _hiddenPostIds.value = _hiddenPostIds.value + postId
        viewModelScope.launch {
            repository.reportCommunityPost(postId, reason)
                .onSuccess { _events.tryEmit("Post reported & hidden") }
                .onFailure { _events.tryEmit("Could not report post") }
        }
    }

    fun saveUserProfile(
        profile: UserProfile,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val existing = currentUserProfile.value
            val merged = profile.copy(
                userId = currentUserId,
                wishlistKeys = profile.wishlistKeys.ifEmpty { existing.wishlistKeys },
                completedTrades = maxOf(profile.completedTrades, existing.completedTrades),
                tradeStreak = maxOf(profile.tradeStreak, existing.tradeStreak),
                lastTradeDay = profile.lastTradeDay.ifBlank { existing.lastTradeDay },
                tradeKudos = maxOf(profile.tradeKudos, existing.tradeKudos)
            )
            val result = repository.saveUserProfile(merged)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Profile updated")
                onSaved()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save profile")
            }
        }
    }

    fun mintMakerCard(spec: BotanicalCardSpec, rarity: CardRarity, onMinted: () -> Unit = {}) {
        if (!isCurrentUserMaker) return
        viewModelScope.launch {
            _isSaving.value = true
            val card = spec.toCollectibleCard(rarity = rarity, ownerId = currentUserId).copy(id = "")
            val result = repository.unlockCard(card)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Minted ${rarity.label} ${spec.strainName}")
                onMinted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not mint card")
            }
        }
    }

    fun grantMakerPack(type: CardPackType) {
        if (!isCurrentUserMaker) return
        val current = packProgressState.value
        if (current.unopenedPacks.size >= CardPackType.MAX_UNOPENED_PACKS) {
            _events.tryEmit("Pack vault full (max ${CardPackType.MAX_UNOPENED_PACKS} sealed packs)")
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val updated = current.copy(
                userId = currentUserId,
                unopenedPacks = current.unopenedPacks + type.raw
            )
            val result = repository.savePackProgress(updated)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Dispensed ${type.shortTitle} Pack")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not dispense pack")
            }
        }
    }

    fun ripOpenPack(
        packType: CardPackType,
        onRolled: (List<CollectibleCard>) -> Unit
    ) {
        val current = packProgressState.value
        val idx = current.unopenedPacks.indexOfFirst { it.equals(packType.raw, ignoreCase = true) }
        if (idx < 0) {
            _events.tryEmit("No sealed ${packType.shortTitle} pack available")
            return
        }
        val remaining = current.unopenedPacks.toMutableList().apply { removeAt(idx) }
        val rolled = packType.rollCards(ownerId = currentUserId)
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.openCardPack(remaining, rolled, current)
            _isSaving.value = false
            result.onSuccess {
                onRolled(rolled)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not open pack")
            }
        }
    }

    fun toggleWishlistCard(catalogId: String, rarity: CardRarity) {
        val profile = currentUserProfile.value
        val key = TradeFairness.wishlistKey(catalogId, rarity)
        val existing = profile.wishlistKeys
        val adding = key !in existing
        if (adding && existing.size >= TradeFairness.MAX_WISHLIST_SIZE) {
            _events.tryEmit("Wishlist is full (max ${TradeFairness.MAX_WISHLIST_SIZE} cards)")
            return
        }
        val updated = if (adding) existing + key else existing.filterNot { it == key }
        viewModelScope.launch {
            repository.updateWishlistKeys(profile, updated).onSuccess {
                _events.tryEmit(if (adding) "Added to trade wishlist" else "Removed from wishlist")
            }.onFailure {
                _events.tryEmit("Could not update wishlist")
            }
        }
    }

    private fun recordTradeStatsAsync() {
        val now = System.currentTimeMillis()
        val today = dayKeyFromMillis(now)
        val yesterday = dayKeyFromMillis(now - TimeUnit.DAYS.toMillis(1L))
        val profile = currentUserProfile.value
        viewModelScope.launch {
            repository.recordCompletedTradeStats(profile, today, yesterday)
        }
    }

    fun createCardTrade(
        offeredCards: List<CollectibleCard>,
        wantedNote: String,
        targetUserId: String = "",
        targetUserName: String = "",
        onCreated: () -> Unit = {}
    ) {
        if (offeredCards.isEmpty()) return
        viewModelScope.launch {
            _isSaving.value = true
            val myName = currentUserProfile.value.displayName
            val result = repository.createCardTrade(
                offeredCards = offeredCards,
                proposerName = myName,
                wantedNote = wantedNote,
                targetUserId = targetUserId,
                targetUserName = targetUserName
            )
            _isSaving.value = false
            result.onSuccess {
                val label = if (offeredCards.size == 1) {
                    offeredCards.first().strainName
                } else {
                    "${offeredCards.size}-card bundle"
                }
                val message = if (targetUserId.isNotBlank()) {
                    "Direct trade invite sent to ${targetUserName.ifBlank { "member" }}"
                } else {
                    "Trade listed for $label"
                }
                _events.tryEmit(message)
                onCreated()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not create trade listing")
            }
        }
    }

    fun proposeTradeSwap(
        tradeId: String,
        responderCards: List<CollectibleCard>,
        note: String = "",
        onProposed: () -> Unit = {}
    ) {
        if (responderCards.isEmpty()) return
        viewModelScope.launch {
            _isSaving.value = true
            val myName = currentUserProfile.value.displayName
            val result = repository.proposeTradeSwap(tradeId, responderCards, myName, note)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Swap offer sent")
                onProposed()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not send swap offer")
            }
        }
    }

    fun counterCardTrade(
        trade: CardTrade,
        updatedMyCards: List<CollectibleCard>,
        note: String = "",
        onCountered: () -> Unit = {}
    ) {
        if (updatedMyCards.isEmpty()) return
        viewModelScope.launch {
            _isSaving.value = true
            val myName = currentUserProfile.value.displayName
            val result = repository.counterCardTrade(trade, updatedMyCards, myName, note)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Counter-offer sent")
                onCountered()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not send counter-offer")
            }
        }
    }

    fun acceptTradeProposal(trade: CardTrade, onAccepted: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.acceptTradeProposal(trade)
            _isSaving.value = false
            result.onSuccess {
                val isProposer = trade.proposerId == currentUserId
                val incoming = if (isProposer) trade.resolvedResponderCards() else trade.resolvedOfferedCards()
                val outgoing = if (isProposer) trade.resolvedOfferedCards() else trade.resolvedResponderCards()
                _swapCeremonyEvent.value = SwapCeremonyEvent(
                    outgoing = outgoing,
                    incoming = incoming,
                    partnerId = if (isProposer) trade.responderId else trade.proposerId,
                    partnerName = if (isProposer) trade.responderName else trade.proposerName,
                    partnerIsMaker = if (isProposer) trade.responderIsMaker else trade.proposerIsMaker,
                    tradeId = trade.id,
                    isProposer = isProposer,
                    isWonderTrade = false
                )
                recordTradeStatsAsync()
                onAccepted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not accept trade")
            }
        }
    }

    fun declineOrWithdrawTrade(tradeId: String, isWithdraw: Boolean = false) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.declineOrWithdrawTrade(tradeId)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit(if (isWithdraw) "Offer withdrawn" else "Offer declined — listing reopened")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update trade")
            }
        }
    }

    fun claimAcceptedTrade(trade: CardTrade, onClaimed: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.claimAcceptedTrade(trade)
            _isSaving.value = false
            result.onSuccess {
                val isProposer = trade.proposerId == currentUserId
                val incoming = if (isProposer) trade.resolvedResponderCards() else trade.resolvedOfferedCards()
                val outgoing = if (isProposer) trade.resolvedOfferedCards() else trade.resolvedResponderCards()
                _swapCeremonyEvent.value = SwapCeremonyEvent(
                    outgoing = outgoing,
                    incoming = incoming,
                    partnerId = if (isProposer) trade.responderId else trade.proposerId,
                    partnerName = if (isProposer) trade.responderName else trade.proposerName,
                    partnerIsMaker = if (isProposer) trade.responderIsMaker else trade.proposerIsMaker,
                    tradeId = trade.id,
                    isProposer = isProposer,
                    isWonderTrade = false
                )
                recordTradeStatsAsync()
                onClaimed()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not claim cards")
            }
        }
    }

    fun sendTradeKudos(tradeId: String?, partnerId: String, isProposer: Boolean) {
        if (partnerId.isBlank() || partnerId == currentUserId) return
        viewModelScope.launch {
            repository.sendTradeKudos(tradeId, partnerId, isProposer).onSuccess {
                _events.tryEmit("Good vibes sent!")
            }.onFailure {
                _events.tryEmit("Could not send kudos right now")
            }
        }
    }

    fun cancelCardTrade(tradeId: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.cancelCardTrade(tradeId)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Trade listing cancelled")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not cancel listing")
            }
        }
    }

    fun submitWonderTrade(card: CollectibleCard, onSubmitted: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val myName = currentUserProfile.value.displayName
            val waitingPool = (wonderTradesState.value as? UiState.Success)?.data
                .orEmpty()
                .filter { it.status == "WAITING" && it.senderId != currentUserId }
            val candidate = if (waitingPool.isNotEmpty()) {
                waitingPool[Random.nextInt(waitingPool.size)]
            } else {
                null
            }
            val result = repository.submitWonderTrade(card, myName, candidate)
            _isSaving.value = false
            result.onSuccess { matchedCard ->
                if (matchedCard != null && candidate != null) {
                    _swapCeremonyEvent.value = SwapCeremonyEvent(
                        outgoing = listOf(card),
                        incoming = listOf(matchedCard),
                        partnerId = candidate.senderId,
                        partnerName = candidate.senderName,
                        partnerIsMaker = candidate.senderIsMaker,
                        tradeId = null,
                        isProposer = false,
                        isWonderTrade = true
                    )
                    recordTradeStatsAsync()
                } else {
                    _events.tryEmit("Mystery capsule dropped into the Wonder Pool!")
                }
                onSubmitted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not submit Wonder Trade")
            }
        }
    }

    fun claimWonderTrade(capsule: WonderTradeCapsule) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.claimWonderTrade(capsule)
            _isSaving.value = false
            result.onSuccess { incoming ->
                _swapCeremonyEvent.value = SwapCeremonyEvent(
                    outgoing = listOf(capsule.senderCard.toCollectibleCard(ownerId = currentUserId)),
                    incoming = listOf(incoming),
                    partnerId = capsule.matcherId,
                    partnerName = capsule.matcherName,
                    partnerIsMaker = capsule.matcherIsMaker,
                    tradeId = null,
                    isProposer = true,
                    isWonderTrade = true
                )
                recordTradeStatsAsync()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not unbox Wonder Trade")
            }
        }
    }

    fun cancelWonderTrade(capsuleId: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.cancelWonderTrade(capsuleId)
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Wonder Trade capsule recalled")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not cancel capsule")
            }
        }
    }

    fun updateWeeklyGoal(goal: Long) {
        val current = (settingsState.value as? UiState.Success)?.data ?: WellnessSettings(userId = currentUserId)
        viewModelScope.launch {
            repository.saveWellnessSettings(
                weeklySessionGoal = goal,
                tBreakActive = current.tBreakActive,
                tBreakGoalDays = current.tBreakGoalDays,
                existingTBreakStartedAt = current.tBreakStartedAt
            ).onSuccess {
                _events.tryEmit("Weekly target updated")
            }.onFailure {
                _events.tryEmit("Failed to update weekly target")
            }
        }
    }

    fun startToleranceBreak(goalDays: Long) {
        val current = (settingsState.value as? UiState.Success)?.data ?: WellnessSettings(userId = currentUserId)
        viewModelScope.launch {
            repository.saveWellnessSettings(
                weeklySessionGoal = current.weeklySessionGoal,
                tBreakActive = true,
                tBreakGoalDays = goalDays,
                existingTBreakStartedAt = null
            ).onSuccess {
                _events.tryEmit("Tolerance break started")
            }.onFailure {
                _events.tryEmit("Failed to start tolerance break")
            }
        }
    }

    fun endToleranceBreak() {
        val current = (settingsState.value as? UiState.Success)?.data ?: WellnessSettings(userId = currentUserId)
        viewModelScope.launch {
            repository.saveWellnessSettings(
                weeklySessionGoal = current.weeklySessionGoal,
                tBreakActive = false,
                tBreakGoalDays = current.tBreakGoalDays,
                existingTBreakStartedAt = null
            ).onSuccess {
                _events.tryEmit("Tolerance break ended")
            }.onFailure {
                _events.tryEmit("Failed to end tolerance break")
            }
        }
    }

    private fun pickStrainOfTheDay(stash: List<StashStrain>): CuratedDailyStrain {
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val catalog = RealStrainCatalog.strains
        val favorites = stash.filter { it.favorite && it.inStock }
        val pool = favorites.ifEmpty { stash.filter { it.inStock } }
        if (pool.isNotEmpty() && daySeed % 2 == 1) {
            val pick = pool[daySeed % pool.size]
            val match = RealStrainCatalog.findByName(pick.name)
            return CuratedDailyStrain(
                name = pick.name,
                type = StrainType.fromRaw(pick.strainType),
                genetics = match?.genetics ?: "From your personal stash",
                thcLabel = if (pick.thcPercent > 0.0) "${pick.thcPercent}% THC" else match?.thcRangeLabel ?: "Stash Pick",
                cbdLabel = if (pick.cbdPercent > 0.0) "${pick.cbdPercent}% CBD" else match?.cbdLabel ?: "0.2% CBD",
                terpenes = pick.terpenes.ifEmpty { match?.terpenes ?: emptyList() },
                aromas = pick.aromas.ifEmpty { match?.aromas ?: emptyList() },
                effects = match?.effects ?: listOf("Calm", "Mindful"),
                note = pick.notes.ifBlank { match?.description ?: "Highlighted from your personal stash." },
                isFromStash = true
            )
        }
        val strain = catalog[daySeed % catalog.size]
        return CuratedDailyStrain(
            name = strain.name,
            type = strain.type,
            genetics = strain.genetics,
            thcLabel = strain.thcRangeLabel,
            cbdLabel = strain.cbdLabel,
            terpenes = strain.terpenes,
            aromas = strain.aromas,
            effects = strain.effects,
            note = strain.description,
            isFromStash = false
        )
    }

    private fun buildStrainProfiles(sessions: List<SessionEntry>): List<StrainProfileSummary> {
        if (sessions.isEmpty()) return emptyList()
        return sessions.groupBy { it.strainName.trim().lowercase() }
            .values
            .map { group ->
                val latest = group.first()
                val avgRating = group.map { it.rating }.average()
                val moodDeltas = group.filter { it.moodBefore > 0L && it.moodAfter > 0L }
                    .map { (it.moodAfter - it.moodBefore).toDouble() }
                val avgMoodDelta = if (moodDeltas.isNotEmpty()) moodDeltas.average() else null
                val topEffects = group.flatMap { it.effects }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(4)
                    .map { it.key }
                val topTerpenes = group.flatMap { it.terpenes }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(3)
                    .map { it.key }
                val favMethod = group.groupingBy { it.method }
                    .eachCount()
                    .maxByOrNull { it.value }?.key ?: latest.method
                val latestNotes = group.firstOrNull { it.notes.isNotBlank() }?.notes ?: ""

                StrainProfileSummary(
                    strainName = latest.strainName,
                    strainType = StrainType.fromRaw(latest.strainType),
                    sessionCount = group.size,
                    averageRating = avgRating,
                    averageMoodDelta = avgMoodDelta,
                    topEffects = topEffects,
                    topTerpenes = topTerpenes,
                    favoriteMethod = favMethod,
                    latestNotes = latestNotes,
                    entries = group
                )
            }
            .sortedWith(compareByDescending<StrainProfileSummary> { it.averageRating }.thenByDescending { it.sessionCount })
    }

    private fun computeInsights(sessions: List<SessionEntry>): SessionInsights {
        if (sessions.isEmpty()) {
            return SessionInsights(dailyCadence = buildEmpty7DayCadence())
        }

        val nowCal = Calendar.getInstance()
        val dayFormatLabels = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val dayBuckets = LinkedHashMap<String, MutableList<Int>>()
        val orderedKeys = mutableListOf<Pair<String, String>>()

        for (offset in 6 downTo 0) {
            val cal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            val label = dayFormatLabels[cal.get(Calendar.DAY_OF_WEEK) - 1]
            orderedKeys.add(key to label)
            dayBuckets[key] = mutableListOf(0)
        }

        val sevenDaysAgoMillis = (nowCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -6)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var weeklyCount = 0
        var ratingSum = 0L
        var hitsSum = 0L
        val moodShifts = mutableListOf<Double>()
        val typeMap = mutableMapOf<StrainType, Int>()
        val effectsMap = mutableMapOf<String, Int>()
        val terpenesMap = mutableMapOf<String, Int>()
        val aromasMap = mutableMapOf<String, Int>()
        val methodsMap = mutableMapOf<String, Int>()

        val entryCal = Calendar.getInstance()
        sessions.forEach { entry ->
            ratingSum += entry.rating
            hitsSum += entry.hitCount
            if (entry.moodBefore > 0L && entry.moodAfter > 0L) {
                moodShifts.add((entry.moodAfter - entry.moodBefore).toDouble())
            }

            val type = StrainType.fromRaw(entry.strainType)
            typeMap[type] = (typeMap[type] ?: 0) + 1
            methodsMap[entry.method] = (methodsMap[entry.method] ?: 0) + 1

            entry.effects.forEach { eff -> effectsMap[eff] = (effectsMap[eff] ?: 0) + 1 }
            entry.terpenes.forEach { terp -> terpenesMap[terp] = (terpenesMap[terp] ?: 0) + 1 }
            entry.aromas.forEach { aroma -> aromasMap[aroma] = (aromasMap[aroma] ?: 0) + 1 }

            val millis = entry.effectiveTimestampMillis()
            if (millis >= sevenDaysAgoMillis) weeklyCount++
            entryCal.timeInMillis = millis
            val key = "${entryCal.get(Calendar.YEAR)}-${entryCal.get(Calendar.DAY_OF_YEAR)}"
            dayBuckets[key]?.let { it[0] = it[0] + 1 }
        }

        val cadence = orderedKeys.mapIndexed { idx, (key, label) ->
            DayCadencePoint(
                dayLabel = label,
                count = dayBuckets[key]?.firstOrNull() ?: 0,
                isToday = idx == orderedKeys.lastIndex
            )
        }

        return SessionInsights(
            totalSessions = sessions.size,
            weeklySessionsCount = weeklyCount,
            averageRating = ratingSum.toDouble() / sessions.size,
            averageMoodLift = if (moodShifts.isNotEmpty()) moodShifts.average() else null,
            totalHits = hitsSum,
            dailyCadence = cadence,
            typeCounts = typeMap,
            topEffects = effectsMap.entries.sortedByDescending { it.value }.take(6).map { NamedCount(it.key, it.value) },
            topTerpenes = terpenesMap.entries.sortedByDescending { it.value }.take(5).map { NamedCount(it.key, it.value) },
            topAromas = aromasMap.entries.sortedByDescending { it.value }.take(5).map { NamedCount(it.key, it.value) },
            methodBreakdown = methodsMap.entries.sortedByDescending { it.value }.map { NamedCount(it.key, it.value) },
            topRatedStrains = buildStrainProfiles(sessions).take(4)
        )
    }

    private fun buildEmpty7DayCadence(): List<DayCadencePoint> {
        val nowCal = Calendar.getInstance()
        val dayFormatLabels = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        return (6 downTo 0).mapIndexed { idx, offset ->
            val cal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            DayCadencePoint(
                dayLabel = dayFormatLabels[cal.get(Calendar.DAY_OF_WEEK) - 1],
                count = 0,
                isToday = idx == 6
            )
        }
    }

    private fun unwrapFirestoreError(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallback, rootError)
        return rootError.localizedMessage ?: fallback
    }

    companion object {
        private const val TAG = "SeshNoteVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
        private const val RARE_CARD_DROP_CHANCE = 0.35
        private const val MAX_FOR_YOU_NEWS_ITEMS = 12

        fun elapsedDaysSince(startedAt: Timestamp?): Long {
            if (startedAt == null) return 0L
            val diff = (System.currentTimeMillis() - startedAt.toDate().time).coerceAtLeast(0L)
            return TimeUnit.MILLISECONDS.toDays(diff) + 1L
        }
    }
}
