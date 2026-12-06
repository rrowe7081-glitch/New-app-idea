package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BotanicalCardCatalog
import com.example.data.CardArtMotif
import com.example.data.CardRarity
import com.example.data.CardTrade
import com.example.data.CollectibleCard
import com.example.data.StrainType
import com.example.data.TradeFairness
import com.example.data.UserProfile
import com.example.data.WonderTradeCapsule
import com.example.ui.components.BotanicalCardArtwork
import com.example.ui.components.FairnessMeterBar
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.RarityPillBadge
import com.example.ui.components.StackedBundlePreview
import com.example.ui.components.TraderReputationStrip
import com.example.ui.components.cardRarityBorderBrush
import com.example.ui.components.cardRarityColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerBadgeBg
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityMythical
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.example.ui.viewmodel.UiState

private enum class TradeSubTab(val label: String) {
    BOARD("Board"),
    MY_DEALS("My Deals"),
    WONDER("Wonder")
}

private enum class BoardQuickFilter(val label: String) {
    ALL("All"),
    MATCHES("Matches"),
    MAKER("Maker Drops")
}

@Composable
fun CardExchangeSection(
    tradesState: UiState<List<CardTrade>>,
    wonderTradesState: UiState<List<WonderTradeCapsule>>,
    currentUserProfile: UserProfile,
    currentUserId: String,
    isCurrentUserMaker: Boolean,
    ownedCards: List<CollectibleCard>,
    lockedCardIds: Set<String>,
    isSaving: Boolean,
    onOpenCreateTrade: () -> Unit,
    onOpenTradeTable: (CardTrade) -> Unit,
    onSubmitWonderTrade: (CollectibleCard, onDone: () -> Unit) -> Unit,
    onClaimWonderTrade: (WonderTradeCapsule) -> Unit,
    onCancelWonderTrade: (String) -> Unit
) {
    var subTab by rememberSaveable { mutableStateOf(TradeSubTab.BOARD) }
    var boardFilter by remember { mutableStateOf(BoardQuickFilter.ALL) }
    var rarityFilter by remember { mutableStateOf<CardRarity?>(null) }

    val allTrades = (tradesState as? UiState.Success)?.data.orEmpty()
    val allCapsules = (wonderTradesState as? UiState.Success)?.data.orEmpty()
    val wishlistSet = remember(currentUserProfile.wishlistKeys) {
        currentUserProfile.wishlistKeys.toSet()
    }

    val myDeals = remember(allTrades, currentUserId) {
        allTrades.filter { trade ->
            trade.status != "CANCELLED" && (
                trade.proposerId == currentUserId ||
                    trade.responderId == currentUserId ||
                    trade.targetUserId == currentUserId
                )
        }
    }
    val myActionCount = remember(myDeals, currentUserId) {
        myDeals.count { trade ->
            when (trade.status) {
                "OPEN" -> trade.targetUserId == currentUserId
                "PROPOSED", "COUNTERED" -> (trade.proposerId == currentUserId || trade.responderId == currentUserId) &&
                    trade.effectiveLastActorId() != currentUserId
                "ACCEPTED" -> (trade.proposerId == currentUserId || trade.responderId == currentUserId) &&
                    trade.effectiveAcceptedById() != currentUserId
                else -> false
            }
        }
    }
    val wonderReadyCount = remember(allCapsules, currentUserId) {
        allCapsules.count { it.senderId == currentUserId && it.status == "MATCHED" }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Trader Reputation & Sub-tab controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TraderReputationStrip(profile = currentUserProfile)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TradeSubTab.entries.forEach { tab ->
                    val badge = when {
                        tab == TradeSubTab.MY_DEALS && myActionCount > 0 -> " ($myActionCount)"
                        tab == TradeSubTab.WONDER && wonderReadyCount > 0 -> " ($wonderReadyCount)"
                        else -> ""
                    }
                    FilterChip(
                        selected = subTab == tab,
                        onClick = { subTab = tab },
                        label = {
                            Text(
                                text = "${tab.label}$badge",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (subTab == tab) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("trade_subtab_${tab.name.lowercase()}")
                    )
                }
                Spacer(Modifier.weight(1f))
                if (subTab != TradeSubTab.WONDER) {
                    Surface(
                        onClick = onOpenCreateTrade,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("trade_new_listing_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New trade listing",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "List",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        when (subTab) {
            TradeSubTab.WONDER -> {
                WonderTradeSection(
                    capsules = allCapsules,
                    ownedCards = ownedCards,
                    lockedCardIds = lockedCardIds,
                    currentUserId = currentUserId,
                    isSaving = isSaving,
                    onSubmitWonderTrade = onSubmitWonderTrade,
                    onClaimWonderTrade = onClaimWonderTrade,
                    onCancelWonderTrade = onCancelWonderTrade
                )
            }

            TradeSubTab.BOARD -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    items(BoardQuickFilter.entries) { f ->
                        FilterChip(
                            selected = boardFilter == f,
                            onClick = { boardFilter = f },
                            leadingIcon = if (f == BoardQuickFilter.MATCHES) {
                                { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(14.dp), tint = RarityMythical) }
                            } else if (f == BoardQuickFilter.MAKER) {
                                { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(14.dp), tint = MakerGold) }
                            } else null,
                            label = { Text(f.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    items(CardRarity.entries.reversed()) { r ->
                        val c = cardRarityColor(r)
                        FilterChip(
                            selected = rarityFilter == r,
                            onClick = { rarityFilter = if (rarityFilter == r) null else r },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                    )
                                    Text(r.shortLabel, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        )
                    }
                }

                when (tradesState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }

                    is UiState.Error -> Text(
                        text = tradesState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(20.dp)
                    )

                    is UiState.Success -> {
                        val openBoard = remember(allTrades, boardFilter, rarityFilter, wishlistSet, currentUserId) {
                            allTrades.filter { t ->
                                t.status == "OPEN" && (t.targetUserId.isBlank() || t.targetUserId == currentUserId)
                            }.filter { t ->
                                val cards = t.resolvedOfferedCards()
                                val matchesQuick = when (boardFilter) {
                                    BoardQuickFilter.ALL -> true
                                    BoardQuickFilter.MATCHES -> cards.any { TradeFairness.wishlistKeyForCard(it) in wishlistSet }
                                    BoardQuickFilter.MAKER -> t.proposerIsMaker
                                }
                                val matchesRarity = rarityFilter == null || cards.any {
                                    CardRarity.fromRaw(it.rarityTier) == rarityFilter
                                }
                                matchesQuick && matchesRarity
                            }
                        }

                        if (openBoard.isEmpty()) {
                            TradeEmptyStateCard(
                                title = when (boardFilter) {
                                    BoardQuickFilter.MATCHES -> "No wishlist matches yet"
                                    BoardQuickFilter.MAKER -> "No active Maker drops right now"
                                    else -> "The public board is quiet"
                                },
                                body = "List 1–3 cards from your collection or drop a blind capsule into Wonder Trade to get swaps rolling.",
                                ctaLabel = "Post a Trade Listing",
                                onCta = onOpenCreateTrade
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 96.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(openBoard, key = { it.id }) { trade ->
                                    val isMatch = trade.resolvedOfferedCards().any {
                                        TradeFairness.wishlistKeyForCard(it) in wishlistSet
                                    }
                                    TradeSummaryRowCard(
                                        trade = trade,
                                        currentUserId = currentUserId,
                                        isWishlistMatch = isMatch,
                                        onClick = { onOpenTradeTable(trade) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            TradeSubTab.MY_DEALS -> {
                if (myDeals.isEmpty()) {
                    TradeEmptyStateCard(
                        title = "No active deals yet",
                        body = "Tap any card on the public board to propose a 1–3 card swap, or list your own cards for offers.",
                        ctaLabel = "Create Trade Listing",
                        onCta = onOpenCreateTrade
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(myDeals, key = { it.id }) { trade ->
                            TradeSummaryRowCard(
                                trade = trade,
                                currentUserId = currentUserId,
                                isWishlistMatch = false,
                                onClick = { onOpenTradeTable(trade) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TradeEmptyStateCard(
    title: String,
    body: String,
    ctaLabel: String,
    onCta: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onCta,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(ctaLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TradeSummaryRowCard(
    trade: CardTrade,
    currentUserId: String,
    isWishlistMatch: Boolean,
    onClick: () -> Unit
) {
    val offered = remember(trade) { trade.resolvedOfferedCards() }
    val responder = remember(trade) { trade.resolvedResponderCards() }
    val isProposer = trade.proposerId == currentUserId
    val isParticipant = isProposer || trade.responderId == currentUserId

    val isMyTurn = when (trade.status) {
        "OPEN" -> trade.targetUserId == currentUserId
        "PROPOSED", "COUNTERED" -> isParticipant && trade.effectiveLastActorId() != currentUserId
        "ACCEPTED" -> isParticipant && trade.effectiveAcceptedById() != currentUserId
        else -> false
    }

    val leadRarity = offered
        .map { CardRarity.fromRaw(it.rarityTier) }
        .maxByOrNull { it.order } ?: CardRarity.COMMON
    val borderColor = when {
        isMyTurn -> MakerGold.copy(alpha = 0.85f)
        isWishlistMatch -> RarityMythical.copy(alpha = 0.8f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isMyTurn || isWishlistMatch) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trade_row_${trade.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StackedBundlePreview(cards = offered, cardWidth = 58.dp, cardHeight = 80.dp)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isMyTurn) {
                        val label = if (trade.status == "ACCEPTED") "CLAIM READY" else "YOUR TURN"
                        MiniTagPill(label, MakerGold)
                    } else if (trade.status != "OPEN") {
                        MiniTagPill(
                            trade.status,
                            if (trade.status == "COMPLETED") RarityUncommon else RarityRare
                        )
                    }
                    if (trade.isDirectInvite) {
                        MiniTagPill("DIRECT", RarityRare)
                    }
                    if (isWishlistMatch) {
                        MiniTagPill("WISHLIST MATCH", RarityMythical)
                    }
                }

                Text(
                    text = if (offered.size <= 1) {
                        trade.offeredStrainName
                    } else {
                        "${offered.first().strainName} + ${offered.size - 1} more"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isProposer) "By You" else "By ${trade.proposerName.ifBlank { "Collector" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (trade.proposerIsMaker) {
                        MakerCrownBadge(compact = true)
                    }
                    RarityPillBadge(rarity = leadRarity, compact = true)
                }

                val subline = when {
                    responder.isNotEmpty() -> "⇄ ${responder.size}-card offer from ${trade.responderName.ifBlank { "Collector" }} (${TradeFairness.totalPoints(responder)} pts)"
                    trade.wantedNote.isNotBlank() -> "\"${trade.wantedNote}\""
                    else -> "${TradeFairness.totalPoints(offered)} pts · Open to 1–3 card offers"
                }
                Text(
                    text = subline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MiniTagPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            ),
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MultiCardBundleBuilderSheet(
    title: String,
    confirmLabel: String,
    ownedCards: List<CollectibleCard>,
    lockedCardIds: Set<String>,
    isCurrentUserMaker: Boolean,
    currentUserId: String,
    initialSelectedCards: List<CollectibleCard> = emptyList(),
    partnerComparisonCards: List<CollectibleCard> = emptyList(),
    directTargetName: String = "",
    noteLabel: String = "What are you looking for? (Optional)",
    notePresets: List<String> = TradeFairness.presetVibeNotes,
    onDismiss: () -> Unit,
    onConfirm: (List<CollectibleCard>, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var useMakerVault by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selected by remember {
        mutableStateOf(initialSelectedCards.take(TradeFairness.MAX_BUNDLE_SIZE))
    }

    val vaultCards = remember(isCurrentUserMaker, useMakerVault, currentUserId) {
        if (isCurrentUserMaker && useMakerVault) BotanicalCardCatalog.buildFullVault(currentUserId) else emptyList()
    }
    val pool = remember(useMakerVault, ownedCards, vaultCards, search) {
        val base = if (useMakerVault) vaultCards else ownedCards
        val q = search.trim().lowercase()
        base.filter { c ->
            q.isEmpty() ||
                c.strainName.lowercase().contains(q) ||
                c.rarityTier.lowercase().contains(q) ||
                c.strainType.lowercase().contains(q)
        }
    }

    val myPoints = remember(selected) { TradeFairness.totalPoints(selected) }
    val partnerPoints = remember(partnerComparisonCards) { TradeFairness.totalPoints(partnerComparisonCards) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Selected ${selected.size} / ${TradeFairness.MAX_BUNDLE_SIZE} cards · $myPoints pts",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            if (directTargetName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RarityRare.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RarityRare.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Direct invite strictly for $directTargetName",
                        style = MaterialTheme.typography.labelMedium,
                        color = RarityRare,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (partnerComparisonCards.isNotEmpty()) {
                FairnessMeterBar(
                    assessment = TradeFairness.evaluate(myPoints, partnerPoints)
                )
            }

            if (isCurrentUserMaker) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !useMakerVault,
                        onClick = { useMakerVault = false },
                        label = { Text("My Collection (${ownedCards.size})") }
                    )
                    FilterChip(
                        selected = useMakerVault,
                        onClick = { useMakerVault = true },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (useMakerVault) MakerBadgeBg else MakerGold,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Maker Vault (${BotanicalCardCatalog.totalUniqueCards})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MakerGold,
                            selectedLabelColor = MakerBadgeBg
                        )
                    )
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search by strain or rarity…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Card picker list (1-3 multi-select)
            if (pool.isEmpty()) {
                Text(
                    text = "No cards available to pick. Unlock cards via sessions or weekly packs!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = pool,
                        key = { "${it.id}_${it.catalogId}_${it.rarityTier}_${it.cardSeed}" }
                    ) { card ->
                        val isAlreadyPicked = selected.any {
                            it.id == card.id && it.catalogId == card.catalogId && it.rarityTier == card.rarityTier && it.cardSeed == card.cardSeed
                        }
                        val isLocked = card.id.isNotBlank() &&
                            !card.id.startsWith("vault_") &&
                            card.id in lockedCardIds &&
                            initialSelectedCards.none { it.id == card.id }
                        val rarity = CardRarity.fromRaw(card.rarityTier)
                        val spec = remember(card.catalogId, card.strainName) {
                            BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isAlreadyPicked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                            border = BorderStroke(
                                width = if (isAlreadyPicked) 1.8.dp else 1.dp,
                                brush = if (isAlreadyPicked) {
                                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MakerGold))
                                } else {
                                    cardRarityBorderBrush(rarity)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = if (isLocked) 0.48f else 1f }
                                .clickable(enabled = !isLocked) {
                                    selected = if (isAlreadyPicked) {
                                        selected.filterNot {
                                            it.id == card.id && it.catalogId == card.catalogId && it.rarityTier == card.rarityTier && it.cardSeed == card.cardSeed
                                        }
                                    } else if (selected.size < TradeFairness.MAX_BUNDLE_SIZE) {
                                        selected + card
                                    } else {
                                        selected
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(width = 38.dp, height = 52.dp)
                                ) {
                                    BotanicalCardArtwork(
                                        motif = spec?.artMotif ?: CardArtMotif.COSMIC_BLOOM,
                                        cardSeed = card.cardSeed,
                                        strainType = StrainType.fromRaw(card.strainType),
                                        rarity = rarity,
                                        animateShimmer = false,
                                        catalogId = card.catalogId.ifBlank { spec?.catalogId.orEmpty() },
                                        strainName = card.strainName,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.strainName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isLocked) "Locked in another active trade" else "${card.strainType} · ${TradeFairness.pointsForRarity(rarity)} pts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RarityPillBadge(rarity = rarity, compact = true)
                                if (isAlreadyPicked) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                } else if (isLocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 140) note = it },
                label = { Text(noteLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                notePresets.take(4).forEach { preset ->
                    Surface(
                        onClick = { note = preset },
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Button(
                onClick = { onConfirm(selected, note.trim()) },
                enabled = selected.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("bundle_builder_confirm_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (selected.isEmpty()) "Select 1–3 Cards" else "$confirmLabel (${selected.size})",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
