package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.BotanicalCardCatalog
import com.example.data.BotanicalCardSpec
import com.example.data.CardArtMotif
import com.example.data.CardArtMovement
import com.example.data.CardArtworkRegistry
import com.example.data.CardPackType
import com.example.data.CardRarity
import com.example.data.CardTrade
import com.example.data.CollectibleCard
import com.example.data.PackProgress
import com.example.data.StrainType
import com.example.data.TradeFairness
import com.example.data.UserProfile
import com.example.data.WonderTradeCapsule
import com.example.ui.components.BotanicalCardArtwork
import com.example.ui.components.BotanicalCardDetailDialog
import com.example.ui.components.BotanicalCollectorCard
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.RarityPillBadge
import com.example.ui.components.SwapCeremonyDialog
import com.example.ui.components.cardRarityBorderBrush
import com.example.ui.components.cardRarityColor
import com.example.ui.components.strainTypeColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerBadgeBg
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityMythical
import com.example.ui.viewmodel.SwapCeremonyEvent
import com.example.ui.viewmodel.UiState

enum class CardsHubTab(val label: String) {
    COLLECTION("Collection"),
    PACKS("Packs"),
    TRADE("Trade"),
    INDEX("Index"),
    VAULT("Vault")
}

@Composable
fun RareCardsScreen(
    cardsState: UiState<List<CollectibleCard>>,
    cardTradesState: UiState<List<CardTrade>>,
    wonderTradesState: UiState<List<WonderTradeCapsule>>,
    packProgress: PackProgress,
    currentUserProfile: UserProfile,
    lockedCardIds: Set<String>,
    swapCeremonyEvent: SwapCeremonyEvent?,
    currentUserId: String,
    isCurrentUserMaker: Boolean,
    isSaving: Boolean,
    requestedInitialTab: CardsHubTab? = null,
    onConsumeInitialTab: () -> Unit = {},
    pendingDirectTradeTarget: Pair<String, String>? = null,
    onConsumeDirectTradeTarget: () -> Unit = {},
    onMintMakerCard: (BotanicalCardSpec, CardRarity) -> Unit,
    onGrantMakerPack: (CardPackType) -> Unit,
    onRipOpenPack: (CardPackType, (List<CollectibleCard>) -> Unit) -> Unit,
    onToggleWishlist: (String, CardRarity) -> Unit,
    onCreateTrade: (List<CollectibleCard>, String, String, String, () -> Unit) -> Unit,
    onProposeSwap: (String, List<CollectibleCard>, String, () -> Unit) -> Unit,
    onCounterTrade: (CardTrade, List<CollectibleCard>, String, () -> Unit) -> Unit,
    onAcceptTrade: (CardTrade, () -> Unit) -> Unit,
    onDeclineOrWithdraw: (String, Boolean) -> Unit,
    onClaimTrade: (CardTrade, () -> Unit) -> Unit,
    onCancelTrade: (String) -> Unit,
    onSendTradeKudos: (String?, String, Boolean) -> Unit,
    onDismissSwapCeremony: () -> Unit,
    onSubmitWonderTrade: (CollectibleCard, () -> Unit) -> Unit,
    onClaimWonderTrade: (WonderTradeCapsule) -> Unit,
    onCancelWonderTrade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val visibleTabs = remember(isCurrentUserMaker) {
        if (isCurrentUserMaker) {
            listOf(CardsHubTab.COLLECTION, CardsHubTab.PACKS, CardsHubTab.TRADE, CardsHubTab.VAULT, CardsHubTab.INDEX)
        } else {
            listOf(CardsHubTab.COLLECTION, CardsHubTab.PACKS, CardsHubTab.TRADE, CardsHubTab.INDEX)
        }
    }
    var selectedTab by rememberSaveable { mutableStateOf(CardsHubTab.COLLECTION) }
    var rarityFilter by remember { mutableStateOf<CardRarity?>(null) }
    var movementFilter by remember { mutableStateOf<CardArtMovement?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var inspectedCard by remember { mutableStateOf<CollectibleCard?>(null) }
    var inspectedIsVault by remember { mutableStateOf(false) }

    var showCreateTradeSheet by remember { mutableStateOf(false) }
    var preselectedTradeCards by remember { mutableStateOf<List<CollectibleCard>>(emptyList()) }
    var activeDirectTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var activeDealTableTradeId by remember { mutableStateOf<String?>(null) }
    var tradeToProposeOn by remember { mutableStateOf<CardTrade?>(null) }
    var tradeToCounterOn by remember { mutableStateOf<CardTrade?>(null) }

    LaunchedEffect(requestedInitialTab) {
        if (requestedInitialTab != null && requestedInitialTab in visibleTabs) {
            selectedTab = requestedInitialTab
            onConsumeInitialTab()
        }
    }

    LaunchedEffect(pendingDirectTradeTarget) {
        if (pendingDirectTradeTarget != null) {
            activeDirectTarget = pendingDirectTradeTarget
            preselectedTradeCards = emptyList()
            selectedTab = CardsHubTab.TRADE
            showCreateTradeSheet = true
            onConsumeDirectTradeTarget()
        }
    }

    val ownedCards = (cardsState as? UiState.Success)?.data ?: emptyList()
    val allTrades = (cardTradesState as? UiState.Success)?.data ?: emptyList()
    val allWonders = (wonderTradesState as? UiState.Success)?.data ?: emptyList()
    val wishlistSet = remember(currentUserProfile.wishlistKeys) {
        currentUserProfile.wishlistKeys.toSet()
    }
    val ownedKeyCounts = remember(ownedCards) {
        ownedCards.groupingBy { card ->
            val spec = BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
            val idKey = spec?.catalogId ?: card.strainName.trim().lowercase()
            "${idKey}_${CardRarity.fromRaw(card.rarityTier).name}"
        }.eachCount()
    }
    val uniqueOwnedCount = remember(ownedKeyCounts, isCurrentUserMaker) {
        if (isCurrentUserMaker) BotanicalCardCatalog.totalUniqueCards else ownedKeyCounts.size
    }
    val unopenedPackCount = packProgress.unopenedPacks.size
    val pendingTradeActionCount = remember(allTrades, allWonders, currentUserId) {
        val tCount = allTrades.count { trade ->
            when (trade.status) {
                "OPEN" -> trade.targetUserId == currentUserId
                "PROPOSED", "COUNTERED" -> (trade.proposerId == currentUserId || trade.responderId == currentUserId) &&
                    trade.effectiveLastActorId() != currentUserId
                "ACCEPTED" -> (trade.proposerId == currentUserId || trade.responderId == currentUserId) &&
                    trade.effectiveAcceptedById() != currentUserId
                else -> false
            }
        }
        val wCount = allWonders.count { it.senderId == currentUserId && it.status == "MATCHED" }
        tCount + wCount
    }

    val vaultCards = remember(isCurrentUserMaker, currentUserId) {
        if (isCurrentUserMaker) BotanicalCardCatalog.buildFullVault(currentUserId) else emptyList()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Compact progress header + tab bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isCurrentUserMaker) MakerGold.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "$uniqueOwnedCount / ${BotanicalCardCatalog.totalUniqueCards}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isCurrentUserMaker) MakerGold else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Unique Art Cards",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isCurrentUserMaker) {
                                MakerCrownBadge(compact = true)
                            }
                        }
                        LinearProgressIndicator(
                            progress = {
                                (uniqueOwnedCount.toFloat() / BotanicalCardCatalog.totalUniqueCards.toFloat())
                                    .coerceIn(0f, 1f)
                            },
                            color = if (isCurrentUserMaker) MakerGold else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }

                // Hub Tab Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(visibleTabs) { tab ->
                        val isSelected = selectedTab == tab
                        val badgeSuffix = when {
                            tab == CardsHubTab.PACKS && unopenedPackCount > 0 -> " ($unopenedPackCount)"
                            tab == CardsHubTab.TRADE && pendingTradeActionCount > 0 -> " ($pendingTradeActionCount)"
                            tab == CardsHubTab.VAULT -> " · ${BotanicalCardCatalog.totalUniqueCards}"
                            tab == CardsHubTab.INDEX -> " · ${BotanicalCardCatalog.specs.size}"
                            else -> ""
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTab = tab
                            },
                            leadingIcon = when (tab) {
                                CardsHubTab.VAULT -> {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = if (isSelected) MakerBadgeBg else MakerGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                CardsHubTab.PACKS -> {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Style,
                                            contentDescription = null,
                                            tint = if (unopenedPackCount > 0 && !isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                else -> null
                            },
                            label = {
                                Text(
                                    text = "${tab.label}$badgeSuffix",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = if (tab == CardsHubTab.VAULT) {
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MakerGold,
                                    selectedLabelColor = MakerBadgeBg
                                )
                            } else {
                                FilterChipDefaults.filterChipColors()
                            },
                            modifier = Modifier.testTag("cards_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (selectedTab) {
                CardsHubTab.COLLECTION -> {
                    val filteredOwned = remember(ownedCards, rarityFilter) {
                        ownedCards.filter { card ->
                            rarityFilter == null || CardRarity.fromRaw(card.rarityTier) == rarityFilter
                        }.sortedWith(
                            compareByDescending<CollectibleCard> { CardRarity.fromRaw(it.rarityTier).order }
                                .thenByDescending { it.unlockedAt?.seconds ?: 0L }
                        )
                    }

                    RarityFilterRow(
                        selected = rarityFilter,
                        onSelect = { rarityFilter = it }
                    )

                    when (cardsState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = cardsState.message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                        is UiState.Success -> {
                            if (filteredOwned.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Text(
                                            text = if (rarityFilter == null) "Start your botanical collection" else "No ${rarityFilter!!.label} cards yet",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(id = R.string.cards_empty_body),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isCurrentUserMaker) {
                                            Button(
                                                onClick = { selectedTab = CardsHubTab.VAULT },
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Text("Open Maker Master Vault (${BotanicalCardCatalog.totalUniqueCards})")
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 158.dp),
                                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(
                                        items = filteredOwned,
                                        key = { it.id.ifBlank { "${it.strainName}_${it.cardSeed}_${it.rarityTier}" } }
                                    ) { card ->
                                        BotanicalCollectorCard(
                                            card = card,
                                            onClick = {
                                                inspectedCard = card
                                                inspectedIsVault = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                CardsHubTab.VAULT -> {
                    if (isCurrentUserMaker) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search all ${BotanicalCardCatalog.totalUniqueCards} vault cards...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                        )
                        RarityFilterRow(
                            selected = rarityFilter,
                            onSelect = { rarityFilter = it }
                        )
                        val filteredVault = remember(vaultCards, rarityFilter, searchQuery) {
                            val q = searchQuery.trim().lowercase()
                            vaultCards.filter { card ->
                                val rMatch = rarityFilter == null || CardRarity.fromRaw(card.rarityTier) == rarityFilter
                                val qMatch = q.isEmpty() ||
                                    card.strainName.lowercase().contains(q) ||
                                    card.strainType.lowercase().contains(q)
                                rMatch && qMatch
                            }
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 158.dp),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "Maker-Only Master Vault · Tap any card to flip stats & history, mint a copy, or list for community trade.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MakerGold.copy(alpha = 0.9f),
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            items(filteredVault, key = { it.id }) { card ->
                                val key = "${card.catalogId}_${CardRarity.fromRaw(card.rarityTier).name}"
                                BotanicalCollectorCard(
                                    card = card,
                                    duplicateCount = ownedKeyCounts[key] ?: 0,
                                    animateShimmer = CardRarity.fromRaw(card.rarityTier).order >= CardRarity.MYTHICAL.order,
                                    onClick = {
                                        inspectedCard = card
                                        inspectedIsVault = true
                                    }
                                )
                            }
                        }
                    }
                }

                CardsHubTab.PACKS -> {
                    CardPacksSection(
                        packProgress = packProgress,
                        ownedCards = ownedCards,
                        isCurrentUserMaker = isCurrentUserMaker,
                        isSaving = isSaving,
                        onRipOpenPack = onRipOpenPack,
                        onGrantMakerPack = onGrantMakerPack,
                        onInspectCard = { card ->
                            inspectedCard = card
                            inspectedIsVault = false
                        }
                    )
                }

                CardsHubTab.TRADE -> {
                    CardExchangeSection(
                        tradesState = cardTradesState,
                        wonderTradesState = wonderTradesState,
                        currentUserProfile = currentUserProfile,
                        currentUserId = currentUserId,
                        isCurrentUserMaker = isCurrentUserMaker,
                        ownedCards = ownedCards,
                        lockedCardIds = lockedCardIds,
                        isSaving = isSaving,
                        onOpenCreateTrade = {
                            activeDirectTarget = null
                            preselectedTradeCards = emptyList()
                            showCreateTradeSheet = true
                        },
                        onOpenTradeTable = { trade ->
                            activeDealTableTradeId = trade.id
                        },
                        onSubmitWonderTrade = onSubmitWonderTrade,
                        onClaimWonderTrade = onClaimWonderTrade,
                        onCancelWonderTrade = onCancelWonderTrade
                    )
                }

                CardsHubTab.INDEX -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search ${BotanicalCardCatalog.specs.size} real-life strains...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = movementFilter == null,
                                onClick = { movementFilter = null },
                                label = { Text("All (${BotanicalCardCatalog.specs.size})") }
                            )
                        }
                        items(CardArtMovement.entries) { movement ->
                            val seriesCount = remember(movement) {
                                BotanicalCardCatalog.specs.count { CardArtworkRegistry.movementFor(it.catalogId) == movement }
                            }
                            FilterChip(
                                selected = movementFilter == movement,
                                onClick = {
                                    movementFilter = if (movementFilter == movement) null else movement
                                },
                                label = { Text("${movement.shortLabel} ($seriesCount)") }
                            )
                        }
                    }
                    val filteredSpecs = remember(searchQuery, movementFilter) {
                        val q = searchQuery.trim().lowercase()
                        BotanicalCardCatalog.specs.filter { spec ->
                            val matchesSeries = movementFilter == null ||
                                CardArtworkRegistry.movementFor(spec.catalogId) == movementFilter
                            val matchesQuery = q.isEmpty() ||
                                spec.strainName.lowercase().contains(q) ||
                                spec.originRegion.lowercase().contains(q) ||
                                spec.genetics.lowercase().contains(q) ||
                                spec.terpenes.any { it.lowercase().contains(q) }
                            matchesSeries && matchesQuery
                        }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Showing ${filteredSpecs.size} real-life strains · 6 rarities each (${BotanicalCardCatalog.totalUniqueCards} total). Tap locked tiers to toggle your Trade Wishlist!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(filteredSpecs, key = { it.catalogId }) { spec ->
                            StrainIndexRow(
                                spec = spec,
                                ownedKeyCounts = ownedKeyCounts,
                                wishlistSet = wishlistSet,
                                isCurrentUserMaker = isCurrentUserMaker,
                                onSelectRarity = { rarity ->
                                    val key = "${spec.catalogId}_${rarity.name}"
                                    val isOwned = (ownedKeyCounts[key] ?: 0) > 0
                                    if (isOwned || isCurrentUserMaker) {
                                        inspectedCard = ownedCards.firstOrNull {
                                            BotanicalCardCatalog.findByNameOrId(it.catalogId, it.strainName)?.catalogId == spec.catalogId &&
                                                CardRarity.fromRaw(it.rarityTier) == rarity
                                        } ?: spec.toCollectibleCard(rarity, currentUserId)
                                        inspectedIsVault = isCurrentUserMaker && !isOwned
                                    } else {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleWishlist(spec.catalogId, rarity)
                                    }
                                },
                                onToggleWishlist = { rarity ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleWishlist(spec.catalogId, rarity)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Full art Front / Back flip showcase dialog
    inspectedCard?.let { card ->
        val spec = BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
        val rarity = CardRarity.fromRaw(card.rarityTier)
        val isOwnedRealCard = card.userId == currentUserId &&
            card.id.isNotBlank() &&
            !card.id.startsWith("vault_") &&
            !card.id.startsWith("trade_")
        BotanicalCardDetailDialog(
            card = card,
            isMakerVaultView = inspectedIsVault && isCurrentUserMaker,
            onDismiss = { inspectedCard = null },
            onOfferForTrade = if (isOwnedRealCard || (isCurrentUserMaker && inspectedIsVault)) {
                {
                    activeDirectTarget = null
                    preselectedTradeCards = listOf(card)
                    inspectedCard = null
                    showCreateTradeSheet = true
                }
            } else null,
            onMintCopy = if (isCurrentUserMaker && inspectedIsVault && spec != null) {
                {
                    onMintMakerCard(spec, rarity)
                    inspectedCard = null
                }
            } else null
        )
    }

    // Live Trade Deal Table Dialog
    val activeDealTrade = remember(activeDealTableTradeId, allTrades) {
        activeDealTableTradeId?.let { id -> allTrades.firstOrNull { it.id == id } }
    }
    if (activeDealTrade != null) {
        TradeDealTableDialog(
            trade = activeDealTrade,
            currentUserId = currentUserId,
            isSaving = isSaving,
            onInspectCard = { card ->
                inspectedCard = card
                inspectedIsVault = false
            },
            onStartPropose = {
                tradeToProposeOn = activeDealTrade
            },
            onStartCounter = {
                tradeToCounterOn = activeDealTrade
            },
            onAccept = {
                onAcceptTrade(activeDealTrade) {
                    activeDealTableTradeId = null
                }
            },
            onClaim = {
                onClaimTrade(activeDealTrade) {
                    activeDealTableTradeId = null
                }
            },
            onDeclineOrWithdraw = { isWithdraw ->
                onDeclineOrWithdraw(activeDealTrade.id, isWithdraw)
                activeDealTableTradeId = null
            },
            onCancel = {
                onCancelTrade(activeDealTrade.id)
                activeDealTableTradeId = null
            },
            onSendKudos = { partnerId, isProposer ->
                onSendTradeKudos(activeDealTrade.id, partnerId, isProposer)
            },
            onDismiss = { activeDealTableTradeId = null }
        )
    }

    if (showCreateTradeSheet) {
        val target = activeDirectTarget
        MultiCardBundleBuilderSheet(
            title = if (target != null) "Direct Trade with ${target.second}" else "List 1–3 Cards for Trade",
            confirmLabel = if (target != null) "Send Direct Invite" else "Post Trade Listing",
            ownedCards = ownedCards,
            lockedCardIds = lockedCardIds,
            isCurrentUserMaker = isCurrentUserMaker,
            currentUserId = currentUserId,
            initialSelectedCards = preselectedTradeCards,
            directTargetName = target?.second.orEmpty(),
            onDismiss = {
                showCreateTradeSheet = false
                preselectedTradeCards = emptyList()
                activeDirectTarget = null
            },
            onConfirm = { chosen, wantedNote ->
                onCreateTrade(
                    chosen,
                    wantedNote,
                    target?.first.orEmpty(),
                    target?.second.orEmpty()
                ) {
                    showCreateTradeSheet = false
                    preselectedTradeCards = emptyList()
                    activeDirectTarget = null
                    selectedTab = CardsHubTab.TRADE
                }
            }
        )
    }

    tradeToProposeOn?.let { targetTrade ->
        MultiCardBundleBuilderSheet(
            title = "Offer 1–3 Cards",
            confirmLabel = "Send Swap Offer",
            ownedCards = ownedCards,
            lockedCardIds = lockedCardIds,
            isCurrentUserMaker = isCurrentUserMaker,
            currentUserId = currentUserId,
            partnerComparisonCards = targetTrade.resolvedOfferedCards(),
            noteLabel = "Add a quick trade note (Optional)",
            onDismiss = { tradeToProposeOn = null },
            onConfirm = { chosen, note ->
                onProposeSwap(targetTrade.id, chosen, note) {
                    tradeToProposeOn = null
                }
            }
        )
    }

    tradeToCounterOn?.let { targetTrade ->
        val amProposer = targetTrade.proposerId == currentUserId
        MultiCardBundleBuilderSheet(
            title = "Send Counter-Offer",
            confirmLabel = "Update Offer",
            ownedCards = ownedCards,
            lockedCardIds = lockedCardIds,
            isCurrentUserMaker = isCurrentUserMaker,
            currentUserId = currentUserId,
            initialSelectedCards = if (amProposer) targetTrade.resolvedOfferedCards() else targetTrade.resolvedResponderCards(),
            partnerComparisonCards = if (amProposer) targetTrade.resolvedResponderCards() else targetTrade.resolvedOfferedCards(),
            noteLabel = "Counter-offer note (Optional)",
            onDismiss = { tradeToCounterOn = null },
            onConfirm = { chosen, note ->
                onCounterTrade(targetTrade, chosen, note) {
                    tradeToCounterOn = null
                }
            }
        )
    }

    if (swapCeremonyEvent != null) {
        SwapCeremonyDialog(
            event = swapCeremonyEvent,
            onSendKudos = {
                onSendTradeKudos(
                    swapCeremonyEvent.tradeId,
                    swapCeremonyEvent.partnerId,
                    swapCeremonyEvent.isProposer
                )
            },
            onDismiss = onDismissSwapCeremony
        )
    }
}

@Composable
private fun RarityFilterRow(
    selected: CardRarity?,
    onSelect: (CardRarity?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text("All") }
            )
        }
        items(CardRarity.entries.reversed()) { rarity ->
            val accent = cardRarityColor(rarity)
            FilterChip(
                selected = selected == rarity,
                onClick = { onSelect(if (selected == rarity) null else rarity) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(rarity.label)
                    }
                }
            )
        }
    }
}

@Composable
private fun StrainIndexRow(
    spec: BotanicalCardSpec,
    ownedKeyCounts: Map<String, Int>,
    wishlistSet: Set<String>,
    isCurrentUserMaker: Boolean,
    onSelectRarity: (CardRarity) -> Unit,
    onToggleWishlist: (CardRarity) -> Unit
) {
    val ownedTiersCount = if (isCurrentUserMaker) 6 else {
        CardRarity.entries.count { (ownedKeyCounts["${spec.catalogId}_${it.name}"] ?: 0) > 0 }
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = spec.editionCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = spec.strainName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${spec.strainType.label} · ${spec.originRegion} (${spec.eraYear})",
                        style = MaterialTheme.typography.bodySmall,
                        color = strainTypeColor(spec.strainType)
                    )
                }
                Text(
                    text = "$ownedTiersCount/6",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (ownedTiersCount == 6) MakerGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CardRarity.entries.forEach { rarity ->
                    val unlocked = isCurrentUserMaker || (ownedKeyCounts["${spec.catalogId}_${rarity.name}"] ?: 0) > 0
                    val wishlisted = TradeFairness.wishlistKey(spec.catalogId, rarity) in wishlistSet
                    val accent = cardRarityColor(rarity)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            unlocked -> accent.copy(alpha = 0.18f)
                            wishlisted -> RarityMythical.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                wishlisted && !unlocked -> RarityMythical.copy(alpha = 0.85f)
                                unlocked -> accent.copy(alpha = 0.8f)
                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clickable {
                                if (unlocked) onSelectRarity(rarity) else onToggleWishlist(rarity)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                unlocked -> Text(
                                    text = rarity.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = accent
                                )
                                wishlisted -> Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Wishlisted ${rarity.label}",
                                    tint = RarityMythical,
                                    modifier = Modifier.size(14.dp)
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Add ${rarity.label} to wishlist",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RareCardUnlockDialog(
    card: CollectibleCard,
    onDismiss: () -> Unit
) {
    val rarity = CardRarity.fromRaw(card.rarityTier)
    val type = StrainType.fromRaw(card.strainType)
    val rarityColor = cardRarityColor(rarity)
    val spec = remember(card.catalogId, card.strainName) {
        BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
    }
    val motif = spec?.artMotif ?: CardArtMotif.COSMIC_BLOOM

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, cardRarityBorderBrush(rarity)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rare_card_unlock_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = rarityColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "CARD UNLOCKED!",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = rarityColor
                    )
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.8.dp, cardRarityBorderBrush(rarity)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        BotanicalCardArtwork(
                            motif = motif,
                            cardSeed = card.cardSeed,
                            strainType = type,
                            rarity = rarity,
                            animateShimmer = true,
                            catalogId = card.catalogId.ifBlank { spec?.catalogId.orEmpty() },
                            strainName = card.strainName,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.94f))
                                    )
                                )
                        )
                        RarityPillBadge(
                            rarity = rarity,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = card.strainName,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${type.label} · ${card.thcLabel}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = rarityColor
                            )
                        }
                    }
                }

                if (spec != null) {
                    Text(
                        text = spec.history,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("rare_card_unlock_dismiss")
                ) {
                    Text("Collect Card", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
