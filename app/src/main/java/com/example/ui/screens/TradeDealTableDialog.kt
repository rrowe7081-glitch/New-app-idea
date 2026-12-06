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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BotanicalCardCatalog
import com.example.data.CardArtMotif
import com.example.data.CardRarity
import com.example.data.CardTrade
import com.example.data.CollectibleCard
import com.example.data.StrainType
import com.example.data.TradeFairness
import com.example.ui.components.BotanicalCardArtwork
import com.example.ui.components.FairnessMeterBar
import com.example.ui.components.HoldToConfirmButton
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.RarityPillBadge
import com.example.ui.components.cardRarityBorderBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityMythical
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon

@Composable
fun TradeDealTableDialog(
    trade: CardTrade,
    currentUserId: String,
    isSaving: Boolean,
    onInspectCard: (CollectibleCard) -> Unit,
    onStartPropose: () -> Unit,
    onStartCounter: () -> Unit,
    onAccept: () -> Unit,
    onClaim: () -> Unit,
    onDeclineOrWithdraw: (isWithdraw: Boolean) -> Unit,
    onCancel: () -> Unit,
    onSendKudos: (partnerId: String, isProposer: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isProposer = trade.proposerId == currentUserId
    val isResponder = trade.responderId == currentUserId
    val isParticipant = isProposer || isResponder
    val offeredCards = remember(trade) { trade.resolvedOfferedCards() }
    val responderCards = remember(trade) { trade.resolvedResponderCards() }

    val yourCards = if (isProposer) offeredCards else responderCards
    val partnerCards = if (isProposer) responderCards else offeredCards
    val yourLabel = if (isProposer) "Your Offer" else if (isResponder) "Your Offer" else "Your Offer (Pick 1–3)"
    val partnerName = when {
        isProposer && trade.responderId.isNotBlank() -> trade.responderName.ifBlank { "Collector" }
        isProposer && trade.isDirectInvite -> trade.targetUserName.ifBlank { "Invited Collector" }
        isProposer -> "Open Offer"
        else -> trade.proposerName.ifBlank { "Collector" }
    }
    val partnerIsMaker = if (isProposer) trade.responderIsMaker else trade.proposerIsMaker
    val partnerId = if (isProposer) trade.responderId else trade.proposerId

    val fairness = remember(yourCards, partnerCards) {
        TradeFairness.evaluate(
            yourPoints = TradeFairness.totalPoints(yourCards),
            partnerPoints = TradeFairness.totalPoints(partnerCards)
        )
    }

    val isMyTurn = when (trade.status) {
        "OPEN" -> !isProposer && (trade.targetUserId.isBlank() || trade.targetUserId == currentUserId)
        "PROPOSED", "COUNTERED" -> isParticipant && trade.effectiveLastActorId() != currentUserId
        "ACCEPTED" -> isParticipant && trade.effectiveAcceptedById() != currentUserId
        else -> false
    }

    val alreadySentKudos = (isProposer && trade.kudosByProposer) || (isResponder && trade.kudosByResponder)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 720.dp)
                .testTag("trade_deal_table_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusBadgePill(status = trade.status, isMyTurn = isMyTurn)
                            if (trade.isDirectInvite) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = RarityRare.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "DIRECT",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        ),
                                        color = RarityRare,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (trade.roundCount > 0L) {
                                Text(
                                    text = "Round ${trade.roundCount}/${TradeFairness.MAX_NEGOTIATION_ROUNDS}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "Trade Deal Table",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("deal_table_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close deal table",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Turn Banner
                val bannerText = when {
                    trade.status == "OPEN" && isProposer && trade.isDirectInvite ->
                        "Waiting for ${trade.targetUserName.ifBlank { "invited collector" }} to respond."
                    trade.status == "OPEN" && isProposer ->
                        "Listed publicly — collectors can propose 1–3 cards."
                    trade.status == "OPEN" && isMyTurn ->
                        "Your turn! Propose 1–3 cards to swap."
                    trade.status in setOf("PROPOSED", "COUNTERED") && isMyTurn ->
                        "Your turn — accept with Hold-to-Confirm or send a counter-offer."
                    trade.status in setOf("PROPOSED", "COUNTERED") && isParticipant ->
                        "Offer sent! Waiting for $partnerName to reply."
                    trade.status == "ACCEPTED" && isMyTurn ->
                        "Deal accepted! Hold below to unbox & claim your incoming cards."
                    trade.status == "ACCEPTED" && isParticipant ->
                        "You received your cards! Waiting for $partnerName to claim theirs."
                    trade.status == "COMPLETED" ->
                        "Swap finalized! Both collectors received their cards."
                    else -> "This trade listing is closed."
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isMyTurn) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (isMyTurn) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isMyTurn) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (isMyTurn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }

                // Side-by-side bundles
                DealBundleColumn(
                    title = partnerName,
                    isMaker = partnerIsMaker,
                    cards = partnerCards,
                    emptyHint = "No cards proposed yet",
                    onInspectCard = onInspectCard
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }

                DealBundleColumn(
                    title = yourLabel,
                    isMaker = false,
                    cards = yourCards,
                    emptyHint = if (trade.status == "OPEN" && !isProposer) "Tap Propose Swap below to pick 1–3 cards" else "None selected",
                    onInspectCard = onInspectCard
                )

                // Notes
                if (trade.wantedNote.isNotBlank() || trade.negotiationNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (trade.wantedNote.isNotBlank()) {
                                Text(
                                    text = "Looking for: \"${trade.wantedNote}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (trade.negotiationNote.isNotBlank()) {
                                Text(
                                    text = "Latest note: \"${trade.negotiationNote}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                // Fairness Meter
                FairnessMeterBar(assessment = fairness)

                // Actions
                when {
                    trade.status == "OPEN" && !isProposer && isMyTurn -> {
                        Button(
                            onClick = onStartPropose,
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("deal_table_propose_button")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Propose 1–3 Card Swap", fontWeight = FontWeight.Bold)
                        }
                        if (trade.targetUserId == currentUserId) {
                            TextButton(
                                onClick = onCancel,
                                enabled = !isSaving,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Decline Direct Invite", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    trade.status == "OPEN" && isProposer -> {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isSaving,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("deal_table_cancel_button")
                        ) {
                            Text("Cancel Listing", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    trade.status in setOf("PROPOSED", "COUNTERED") && isMyTurn -> {
                        HoldToConfirmButton(
                            label = "Hold to Lock & Accept Swap",
                            accentColor = RarityUncommon,
                            enabled = !isSaving,
                            testTag = "deal_table_hold_accept_button",
                            onConfirmed = onAccept
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (trade.roundCount < TradeFairness.MAX_NEGOTIATION_ROUNDS) {
                                OutlinedButton(
                                    onClick = onStartCounter,
                                    enabled = !isSaving,
                                    contentPadding = PaddingValues(vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("deal_table_counter_button")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Counter")
                                }
                            }
                            OutlinedButton(
                                onClick = { onDeclineOrWithdraw(false) },
                                enabled = !isSaving,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("deal_table_decline_button")
                            ) {
                                Text("Decline", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    trade.status in setOf("PROPOSED", "COUNTERED") && isParticipant -> {
                        OutlinedButton(
                            onClick = { onDeclineOrWithdraw(true) },
                            enabled = !isSaving,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("deal_table_withdraw_button")
                        ) {
                            Text("Withdraw Offer", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    trade.status == "ACCEPTED" && isMyTurn -> {
                        HoldToConfirmButton(
                            label = "Hold to Claim Incoming Cards",
                            accentColor = MakerGold,
                            enabled = !isSaving,
                            testTag = "deal_table_hold_claim_button",
                            onConfirmed = onClaim
                        )
                    }

                    trade.status in setOf("ACCEPTED", "COMPLETED") && isParticipant && partnerId.isNotBlank() -> {
                        OutlinedButton(
                            onClick = { onSendKudos(partnerId, isProposer) },
                            enabled = !alreadySentKudos && !isSaving,
                            border = BorderStroke(1.dp, if (alreadySentKudos) RarityUncommon else RarityMythical),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("deal_table_kudos_button")
                        ) {
                            Icon(
                                imageVector = if (alreadySentKudos) Icons.Rounded.Favorite else Icons.Rounded.ThumbUp,
                                contentDescription = null,
                                tint = if (alreadySentKudos) RarityUncommon else RarityMythical,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (alreadySentKudos) "Good Vibes Sent!" else "Send Good Vibes Kudos")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DealBundleColumn(
    title: String,
    isMaker: Boolean,
    cards: List<CollectibleCard>,
    emptyHint: String,
    onInspectCard: (CollectibleCard) -> Unit
) {
    val pts = remember(cards) { TradeFairness.totalPoints(cards) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isMaker) MakerCrownBadge(compact = true)
            }
            Text(
                text = "${cards.size} ${if (cards.size == 1) "card" else "cards"} · $pts pts",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (cards.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = emptyHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cards.forEach { card ->
                    val rarity = CardRarity.fromRaw(card.rarityTier)
                    val type = StrainType.fromRaw(card.strainType)
                    val spec = remember(card.catalogId, card.strainName) {
                        BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, cardRarityBorderBrush(rarity)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInspectCard(card) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(width = 44.dp, height = 60.dp)
                            ) {
                                BotanicalCardArtwork(
                                    motif = spec?.artMotif ?: CardArtMotif.COSMIC_BLOOM,
                                    cardSeed = card.cardSeed,
                                    strainType = type,
                                    rarity = rarity,
                                    animateShimmer = false,
                                    catalogId = card.catalogId.ifBlank { spec?.catalogId.orEmpty() },
                                    strainName = card.strainName,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = card.strainName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${type.label} · ${TradeFairness.pointsForRarity(rarity)} pts · Tap to inspect",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RarityPillBadge(rarity = rarity, compact = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(status: String, isMyTurn: Boolean) {
    val (bg, fg, label) = when {
        status == "ACCEPTED" && isMyTurn -> Triple(MakerGold.copy(alpha = 0.22f), MakerGold, "CLAIM READY")
        status in setOf("PROPOSED", "COUNTERED") && isMyTurn -> Triple(RarityUncommon.copy(alpha = 0.22f), RarityUncommon, "YOUR TURN")
        status == "COUNTERED" -> Triple(Color(0xFFE0A96D).copy(alpha = 0.2f), Color(0xFFE0A96D), "COUNTERED")
        status == "PROPOSED" -> Triple(RarityRare.copy(alpha = 0.2f), RarityRare, "PROPOSED")
        status == "COMPLETED" -> Triple(RarityUncommon.copy(alpha = 0.16f), RarityUncommon, "COMPLETED")
        status == "OPEN" -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, "OPEN")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, status)
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isMyTurn) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = fg, modifier = Modifier.size(11.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = fg
            )
        }
    }
}
