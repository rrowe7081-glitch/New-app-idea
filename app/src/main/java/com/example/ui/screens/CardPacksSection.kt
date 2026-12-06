package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowRight
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CardPackType
import com.example.data.CardRarity
import com.example.data.CollectibleCard
import com.example.data.PackProgress
import com.example.ui.components.BotanicalCollectorCard
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.RarityPillBadge
import com.example.ui.components.cardRarityColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerAmberGlow
import com.example.ui.theme.MakerBadgeBg
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityLegendaryHot
import com.example.ui.theme.RarityMythical
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.example.ui.theme.RarityVeryRare
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private fun packPalette(type: CardPackType): Pair<Color, Color> = when (type) {
    CardPackType.DAILY -> Color(0xFF1D402C) to RarityUncommon
    CardPackType.VINTAGE_70S -> Color(0xFF422816) to Color(0xFFE69B4F)
    CardPackType.TWILIGHT -> Color(0xFF1F1B42) to RarityVeryRare
    CardPackType.GOLD_RARE -> Color(0xFF3E2D0F) to RarityLegendary
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardPacksSection(
    packProgress: PackProgress,
    ownedCards: List<CollectibleCard>,
    isCurrentUserMaker: Boolean,
    isSaving: Boolean,
    onRipOpenPack: (CardPackType, onRolled: (List<CollectibleCard>) -> Unit) -> Unit,
    onGrantMakerPack: (CardPackType) -> Unit,
    onInspectCard: (CollectibleCard) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var activePackOpening by remember { mutableStateOf<CardPackType?>(null) }
    var preExistingKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    val sealedPacks = packProgress.resolvedUnopenedPacks
    val groupedCounts = remember(sealedPacks) {
        CardPackType.entries.associateWith { type -> sealedPacks.count { it == type } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 7-Day Weekly Check-In Tracker
        item {
            WeeklyCheckInTrackerCard(packProgress = packProgress)
        }

        // Sealed Pack Inventory
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sealed Pack Vault",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (sealedPacks.isEmpty()) {
                            "Check in 7 days to unlock your next free booster pack"
                        } else {
                            "${sealedPacks.size} ${if (sealedPacks.size == 1) "pack" else "packs"} ready to rip open"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (sealedPacks.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${sealedPacks.size} READY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        if (sealedPacks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No sealed packs waiting",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val remaining = (CardPackType.DAYS_PER_PACK - packProgress.daysTowardsNextPack).coerceAtLeast(1)
                        Text(
                            text = "Open TerpKit on $remaining more ${if (remaining == 1) "day" else "days"} to claim a free ${packProgress.nextRewardPack.title}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CardPackType.entries.forEach { packType ->
                        val count = groupedCounts[packType] ?: 0
                        if (count > 0) {
                            SealedFoilPackRowCard(
                                packType = packType,
                                count = count,
                                enabled = !isSaving,
                                onOpenClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    preExistingKeys = ownedCards.map {
                                        "${it.catalogId.lowercase()}_${CardRarity.fromRaw(it.rarityTier).name}"
                                    }.toSet()
                                    activePackOpening = packType
                                }
                            )
                        }
                    }
                }
            }
        }

        // Rotating 4-Week Pack Showcase
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Weekly Rotation Guide",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CardPackType.entries.forEachIndexed { idx, type ->
                    val (bg, accent) = packPalette(type)
                    val isNext = packProgress.nextRewardPack == type
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isNext) bg.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isNext) 1.4.dp else 1.dp,
                            color = if (isNext) accent.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "W${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = accent
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = type.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isNext) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = accent.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "NEXT",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = type.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Maker-Only Pack Dispenser (strictly gated for verified App Maker)
        if (isCurrentUserMaker) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MakerBadgeBg.copy(alpha = 0.72f),
                    border = BorderStroke(
                        1.25.dp,
                        Brush.linearGradient(listOf(RarityLegendaryHot, MakerGold, MakerAmberGlow))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("maker_pack_dispenser")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MakerCrownBadge(compact = true)
                            Text(
                                text = "Maker Pack Dispenser",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = RarityLegendaryHot
                            )
                        }
                        Text(
                            text = "Only visible to you as the App Maker. Spawn any sealed foil pack anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CardPackType.entries.forEach { packType ->
                                val (_, accent) = packPalette(packType)
                                OutlinedButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onGrantMakerPack(packType)
                                    },
                                    enabled = !isSaving,
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("maker_spawn_pack_${packType.raw.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "+ ${packType.shortTitle}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    val openingType = activePackOpening
    if (openingType != null) {
        PackRipOpeningDialog(
            packType = openingType,
            preExistingKeys = preExistingKeys,
            isSaving = isSaving,
            onCommitRip = { callback -> onRipOpenPack(openingType, callback) },
            onInspectCard = { card -> onInspectCard(card) },
            onDismiss = { activePackOpening = null }
        )
    }
}

@Composable
private fun WeeklyCheckInTrackerCard(packProgress: PackProgress) {
    val stamped = packProgress.daysTowardsNextPack
    val nextPack = packProgress.nextRewardPack
    val (bg, accent) = packPalette(nextPack)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_pack_checkin_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(bg.copy(alpha = 0.48f), Color.Transparent)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "WEEKLY CHECK-IN REWARD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            letterSpacing = 1.sp
                        ),
                        color = accent
                    )
                    Text(
                        text = nextPack.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Open the app 7 different days to earn a free foil pack",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "$stamped / ${CardPackType.DAYS_PER_PACK}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (day in 1..CardPackType.DAYS_PER_PACK) {
                    val done = day <= stamped
                    val isRewardDay = day == CardPackType.DAYS_PER_PACK
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                done -> accent
                                isRewardDay -> accent.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                width = if (done || isRewardDay) 1.5.dp else 1.dp,
                                color = if (done || isRewardDay) accent else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when {
                                    done -> Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Day $day checked in",
                                        tint = Color(0xFF0E1410),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    isRewardDay -> Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "Pack reward day",
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    else -> Text(
                                        text = "$day",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isRewardDay) "PACK" else "D$day",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp
                            ),
                            color = if (done || isRewardDay) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (packProgress.weeksCompleted > 0L) {
                Text(
                    text = "Weeks completed: ${packProgress.weeksCompleted} · Today is stamped automatically.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SealedFoilPackRowCard(
    packType: CardPackType,
    count: Int,
    enabled: Boolean,
    onOpenClick: () -> Unit
) {
    val (bg, accent) = packPalette(packType)
    val transition = rememberInfiniteTransition(label = "foil_pack_row_${packType.raw}")
    val sweep by transition.animateFloat(
        initialValue = -1.1f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "foil_sweep"
    )

    Surface(
        onClick = onOpenClick,
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sealed_pack_${packType.raw.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val sx = size.width * sweep - size.width * 0.25f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, accent.copy(alpha = 0.20f), Color.Transparent),
                        start = Offset(sx, 0f),
                        end = Offset(sx + size.width * 0.35f, size.height)
                    )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0E1410).copy(alpha = 0.72f),
                    border = BorderStroke(1.2.dp, accent),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_terpkit_logo),
                            contentDescription = packType.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = packType.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (count > 1) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "×$count",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${packType.cardCount} cards · Guaranteed ${packType.badgeText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent
                ) {
                    Text(
                        text = "Rip Open",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0E1410),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PackRipOpeningDialog(
    packType: CardPackType,
    preExistingKeys: Set<String>,
    isSaving: Boolean,
    onCommitRip: (onRolled: (List<CollectibleCard>) -> Unit) -> Unit,
    onInspectCard: (CollectibleCard) -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val (bg, accent) = packPalette(packType)

    var tearProgress by remember { mutableFloatStateOf(0f) }
    var seamWidthPx by remember { mutableFloatStateOf(600f) }
    var isRipped by remember { mutableStateOf(false) }
    var isCommitting by remember { mutableStateOf(false) }
    var rolledCards by remember { mutableStateOf<List<CollectibleCard>>(emptyList()) }
    var flippedIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showConfetti by remember { mutableStateOf(false) }

    val confettiAnim = remember { Animatable(0f) }
    val confettiParticles = remember {
        val rng = Random(4207L)
        List(44) {
            Triple(
                rng.nextFloat() * 2f * PI.toFloat(),
                0.35f + rng.nextFloat() * 0.65f,
                listOf(RarityLegendary, RarityMythical, RarityVeryRare, RarityRare, RarityUncommon, Color.White)[it % 6]
            )
        }
    }

    LaunchedEffect(showConfetti) {
        if (showConfetti) {
            confettiAnim.snapTo(0f)
            confettiAnim.animateTo(1f, animationSpec = tween(1100, easing = FastOutSlowInEasing))
            showConfetti = false
        }
    }

    fun triggerRip() {
        if (isCommitting || isRipped) return
        isCommitting = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onCommitRip { cards ->
            rolledCards = cards
            isRipped = true
            isCommitting = false
        }
    }

    val allFlipped = rolledCards.isNotEmpty() && flippedIndices.size >= rolledCards.size

    Dialog(
        onDismissRequest = { if (!isCommitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B08).copy(alpha = 0.96f))
        ) {
            // Top close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = packType.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = if (!isRipped) "Swipe across top foil seam to tear" else "Tap each card to reveal",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent
                    )
                }
                IconButton(
                    onClick = { if (!isCommitting) onDismiss() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .testTag("pack_rip_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close pack opening",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (!isRipped) {
                // Sealed Foil Pack ready to rip
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(268.dp)
                            .height(386.dp)
                            .onSizeChanged { seamWidthPx = it.width.toFloat().coerceAtLeast(180f) }
                    ) {
                        // Main foil pouch body
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = bg,
                            border = BorderStroke(2.2.dp, accent),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 34.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                accent.copy(alpha = 0.22f),
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.12f),
                                                accent.copy(alpha = 0.18f)
                                            )
                                        )
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFF0E1410).copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                                    ) {
                                        Text(
                                            text = "TERPKIT · ${packType.badgeText}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.9.sp
                                            ),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF0E1410),
                                        border = BorderStroke(2.dp, accent),
                                        modifier = Modifier.size(112.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_terpkit_logo),
                                            contentDescription = "TerpKit emblem",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = packType.shortTitle.uppercase(),
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.6.sp
                                            ),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${packType.cardCount} COLLECTIBLE CARDS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }

                        // Tearable serrated top foil strip
                        val stripRotation = -tearProgress * 18f
                        val stripShiftX = tearProgress * 76f
                        val stripShiftY = -tearProgress * 26f
                        Surface(
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                            color = accent.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .align(Alignment.TopCenter)
                                .graphicsLayer {
                                    rotationZ = stripRotation
                                    translationX = stripShiftX
                                    translationY = stripShiftY
                                    alpha = (1f - tearProgress * 0.45f).coerceIn(0.4f, 1f)
                                }
                                .pointerInput(Unit) {
                                    detectHorizontalDragGestures(
                                        onDragEnd = {
                                            if (tearProgress >= 0.72f) {
                                                triggerRip()
                                            } else {
                                                tearProgress = 0f
                                            }
                                        },
                                        onDragCancel = { tearProgress = 0f },
                                        onHorizontalDrag = { _, dragAmount ->
                                            if (dragAmount > 0f) {
                                                tearProgress = (tearProgress + dragAmount / (seamWidthPx * 0.8f)).coerceIn(0f, 1f)
                                                if (tearProgress >= 0.92f) {
                                                    triggerRip()
                                                }
                                            }
                                        }
                                    )
                                }
                                .testTag("pack_foil_tear_seam")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardDoubleArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF0E1410),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isCommitting) "TEARING…" else "SWIPE TO RIP",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color(0xFF0E1410)
                                )
                            }
                        }
                    }

                    // Accessible tap fallback button
                    OutlinedButton(
                        onClick = { triggerRip() },
                        enabled = !isCommitting && !isSaving,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
                        modifier = Modifier.testTag("pack_rip_tap_fallback")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isCommitting) "Opening Pack…" else "Tap to Tear Open",
                            color = Color.White
                        )
                    }
                }
            } else {
                // Revealed cards grid — flip one by one!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 86.dp, bottom = 24.dp, start = 18.dp, end = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val rows = rolledCards.chunked(2)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                    ) {
                        rows.forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEachIndexed { colIdx, card ->
                                    val cardIndex = rowIdx * 2 + colIdx
                                    val isFlipped = cardIndex in flippedIndices
                                    val rarity = CardRarity.fromRaw(card.rarityTier)
                                    val isNew = "${card.catalogId.lowercase()}_${rarity.name}" !in preExistingKeys

                                    FlipRevealPackCard(
                                        card = card,
                                        rarity = rarity,
                                        isFlipped = isFlipped,
                                        isNew = isNew,
                                        modifier = Modifier.weight(1f),
                                        onTap = {
                                            if (!isFlipped) {
                                                haptics.performHapticFeedback(
                                                    if (rarity.order >= CardRarity.VERY_RARE.order) {
                                                        HapticFeedbackType.LongPress
                                                    } else {
                                                        HapticFeedbackType.TextHandleMove
                                                    }
                                                )
                                                flippedIndices = flippedIndices + cardIndex
                                                if (rarity.order >= CardRarity.VERY_RARE.order) {
                                                    showConfetti = true
                                                }
                                            } else {
                                                onInspectCard(card)
                                            }
                                        }
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!allFlipped) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    flippedIndices = rolledCards.indices.toSet()
                                    if (rolledCards.any { CardRarity.fromRaw(it.rarityTier).order >= CardRarity.VERY_RARE.order }) {
                                        showConfetti = true
                                    }
                                },
                                border = BorderStroke(1.dp, accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("pack_flip_all_button")
                            ) {
                                Text("Flip All", color = accent, fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color(0xFF0E1410)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("pack_done_button")
                        ) {
                            Text(
                                text = if (allFlipped) "Add to Vault & Done" else "Skip to Vault",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Confetti burst overlay on Very Rare+ reveals
            AnimatedVisibility(
                visible = confettiAnim.value in 0.01f..0.99f,
                enter = fadeIn(tween(80)),
                exit = fadeOut(tween(180))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = confettiAnim.value
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.44f
                    val maxR = minOf(size.width, size.height) * 0.62f
                    confettiParticles.forEach { (angle, speed, color) ->
                        val dist = p * maxR * speed
                        val x = cx + cos(angle) * dist
                        val y = cy + sin(angle) * dist + p * p * 180f
                        drawCircle(
                            color = color.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                            radius = 6f * (1f - p * 0.35f),
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipRevealPackCard(
    card: CollectibleCard,
    rarity: CardRarity,
    isFlipped: Boolean,
    isNew: Boolean,
    modifier: Modifier = Modifier,
    onTap: () -> Unit
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "pack_card_flip"
    )
    val glow = cardRarityColor(rarity)

    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clickable(onClick = onTap)
    ) {
        if (rotation <= 90f) {
            // Face-down card back with subtle rarity edge hint
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF111B14),
                border = BorderStroke(
                    width = if (rarity.order >= CardRarity.VERY_RARE.order) 2.2.dp else 1.4.dp,
                    color = glow.copy(alpha = if (rarity.order >= CardRarity.RARE.order) 0.85f else 0.45f)
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_terpkit_logo),
                        contentDescription = "Tap to flip card",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "TAP TO FLIP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = glow
                    )
                }
            }
        } else {
            // Revealed card face
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                BotanicalCollectorCard(
                    card = card,
                    onClick = onTap,
                    animateShimmer = true,
                    modifier = Modifier.fillMaxSize()
                )
                if (isNew) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MakerGold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "NEW!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp
                            ),
                            color = Color(0xFF0E1410),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
