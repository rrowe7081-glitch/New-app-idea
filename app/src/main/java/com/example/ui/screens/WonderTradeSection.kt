package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BotanicalCardCatalog
import com.example.data.CardArtMotif
import com.example.data.CardRarity
import com.example.data.CollectibleCard
import com.example.data.StrainType
import com.example.data.WonderTradeCapsule
import com.example.ui.components.BotanicalCardArtwork
import com.example.ui.components.HoldToConfirmButton
import com.example.ui.components.RarityPillBadge
import com.example.ui.components.cardRarityBorderBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityMythical
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityVeryRare

@Composable
fun WonderTradeSection(
    capsules: List<WonderTradeCapsule>,
    ownedCards: List<CollectibleCard>,
    lockedCardIds: Set<String>,
    currentUserId: String,
    isSaving: Boolean,
    onSubmitWonderTrade: (CollectibleCard, onDone: () -> Unit) -> Unit,
    onClaimWonderTrade: (WonderTradeCapsule) -> Unit,
    onCancelWonderTrade: (String) -> Unit
) {
    var selectedCard by remember { mutableStateOf<CollectibleCard?>(null) }

    val availablePoolCount = remember(capsules, currentUserId) {
        capsules.count { it.status == "WAITING" && it.senderId != currentUserId }
    }
    val myMatched = remember(capsules, currentUserId) {
        capsules.filter { it.senderId == currentUserId && it.status == "MATCHED" }
    }
    val myWaiting = remember(capsules, currentUserId) {
        capsules.filter { it.senderId == currentUserId && it.status == "WAITING" }
    }

    val spin = rememberInfiniteTransition(label = "wonder_orb")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mystery Capsule Hero
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.25.dp,
                    Brush.linearGradient(listOf(RarityVeryRare, RarityMythical, RarityRare))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    RarityVeryRare.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF151229),
                        border = BorderStroke(
                            2.dp,
                            Brush.sweepGradient(listOf(RarityVeryRare, RarityMythical, MakerGold, RarityRare, RarityVeryRare))
                        ),
                        modifier = Modifier
                            .size(68.dp)
                            .graphicsLayer { rotationZ = angle }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = "Mystery Wonder Trade",
                                tint = RarityVeryRare,
                                modifier = Modifier
                                    .size(30.dp)
                                    .graphicsLayer { rotationZ = -angle }
                            )
                        }
                    }
                    Text(
                        text = "Mystery Wonder Trade",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Seal 1 card in a blind capsule and swap with a random collector's mystery drop. Instant match when the pool has capsules!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RarityVeryRare.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, RarityVeryRare.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = if (availablePoolCount > 0) {
                                "$availablePoolCount MYSTERY ${if (availablePoolCount == 1) "CAPSULE" else "CAPSULES"} READY — INSTANT MATCH!"
                            } else {
                                "POOL OPEN — DROP FIRST CAPSULE"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = RarityVeryRare,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Matched Capsules Ready to Unbox!
        if (myMatched.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "MYSTERY READY TO UNBOX",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        ),
                        color = MakerGold
                    )
                    myMatched.forEach { cap ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF2B210B).copy(alpha = 0.8f),
                            border = BorderStroke(1.5.dp, MakerGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wonder_claim_card_${cap.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MakerGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Matched with ${cap.matcherName.ifBlank { "Collector" }}!",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Sent: ${cap.senderCard.rarityTier} ${cap.senderCard.strainName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onClaimWonderTrade(cap) },
                                    enabled = !isSaving,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MakerGold,
                                        contentColor = Color(0xFF0E1410)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("wonder_unbox_button_${cap.id}")
                                ) {
                                    Text("Unbox!", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Drop a card into the Wonder Pool
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pick 1 Card to Seal",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (ownedCards.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Unlock a card from a session or weekly pack first to join Wonder Trade.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ownedCards, key = { it.id.ifBlank { "${it.catalogId}_${it.cardSeed}" } }) { card ->
                            val isLocked = card.id in lockedCardIds
                            val isSelected = selectedCard?.id == card.id && selectedCard?.cardSeed == card.cardSeed
                            val rarity = CardRarity.fromRaw(card.rarityTier)
                            val spec = remember(card.catalogId, card.strainName) {
                                BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.2.dp else 1.dp,
                                    brush = if (isSelected) {
                                        Brush.linearGradient(listOf(RarityVeryRare, RarityMythical))
                                    } else {
                                        cardRarityBorderBrush(rarity)
                                    }
                                ),
                                modifier = Modifier
                                    .width(106.dp)
                                    .clickable(enabled = !isLocked) {
                                        selectedCard = if (isSelected) null else card
                                    }
                                    .graphicsLayer { alpha = if (isLocked) 0.45f else 1f }
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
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
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = RarityVeryRare,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(20.dp)
                                            )
                                        } else if (isLocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "In active trade",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = card.strainName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        RarityPillBadge(rarity = rarity, compact = true)
                                    }
                                }
                            }
                        }
                    }

                    val chosen = selectedCard
                    HoldToConfirmButton(
                        label = when {
                            chosen == null -> "Select a card above to seal"
                            availablePoolCount > 0 -> "Hold to Blind-Swap ${chosen.strainName}"
                            else -> "Hold to Seal ${chosen.strainName} in Pool"
                        },
                        accentColor = RarityVeryRare,
                        enabled = chosen != null && !isSaving,
                        testTag = "wonder_hold_seal_button",
                        onConfirmed = {
                            if (chosen != null) {
                                onSubmitWonderTrade(chosen) { selectedCard = null }
                            }
                        }
                    )
                }
            }
        }

        // Waiting capsules I dropped
        if (myWaiting.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "YOUR WAITING CAPSULES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    myWaiting.forEach { cap ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassTop,
                                    contentDescription = null,
                                    tint = RarityVeryRare,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${cap.senderCard.strainName} (${cap.senderCard.rarityTier})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Waiting for a collector match…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onCancelWonderTrade(cap.id) },
                                    enabled = !isSaving,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Recall", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}
