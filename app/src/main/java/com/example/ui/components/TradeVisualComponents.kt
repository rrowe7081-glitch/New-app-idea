package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BotanicalCardCatalog
import com.example.data.CardArtMotif
import com.example.data.CardRarity
import com.example.data.CollectibleCard
import com.example.data.FairnessAssessment
import com.example.data.FairnessVerdict
import com.example.data.StrainType
import com.example.data.TraderTier
import com.example.data.UserProfile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityMythical
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.example.ui.theme.RarityVeryRare
import com.example.ui.viewmodel.SwapCeremonyEvent
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun TraderReputationStrip(
    profile: UserProfile,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val tier = TraderTier.fromCompletedTrades(profile.completedTrades)
    val tierColor = when (tier) {
        TraderTier.SEEDLING -> RarityUncommon
        TraderTier.SWAPPER -> RarityRare
        TraderTier.TERP_BROKER -> RarityVeryRare
        TraderTier.MASTER_COLLECTOR -> RarityLegendary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 9.dp else 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = tierColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, tierColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = tier.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = tierColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RepMetricChip(
                    icon = Icons.Rounded.SwapHoriz,
                    value = "${profile.completedTrades}",
                    label = if (compact) "" else "swaps",
                    tint = MaterialTheme.colorScheme.primary
                )
                RepMetricChip(
                    icon = Icons.Rounded.LocalFireDepartment,
                    value = "${profile.tradeStreak}",
                    label = if (compact) "" else "streak",
                    tint = MaterialTheme.colorScheme.tertiary
                )
                RepMetricChip(
                    icon = Icons.Rounded.Favorite,
                    value = "${profile.tradeKudos}",
                    label = if (compact) "" else "kudos",
                    tint = RarityMythical
                )
            }
        }
    }
}

@Composable
private fun RepMetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = if (label.isNotEmpty()) "$value $label" else value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun FairnessMeterBar(
    assessment: FairnessAssessment,
    modifier: Modifier = Modifier
) {
    val verdictColor = when (assessment.verdict) {
        FairnessVerdict.BALANCED -> RarityUncommon
        FairnessVerdict.GREAT_DEAL -> RarityRare
        FairnessVerdict.GENEROUS -> MaterialTheme.colorScheme.secondary
        FairnessVerdict.UNEVEN_CAUTION -> Color(0xFFE0A96D)
        FairnessVerdict.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val animatedNeedle by animateFloatAsState(
        targetValue = assessment.needlePosition.coerceIn(0.05f, 0.95f),
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "fairness_needle"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (assessment.verdict.isWarning) 1.25.dp else 1.dp,
            color = verdictColor.copy(alpha = if (assessment.verdict.isWarning) 0.7f else 0.35f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YOU ${assessment.yourPoints} pts",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = verdictColor.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (assessment.verdict.isWarning) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = verdictColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = assessment.verdict.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = verdictColor
                        )
                    }
                }
                Text(
                    text = "THEM ${assessment.partnerPoints} pts",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Track with equilibrium marker & animated needle
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val trackH = 6.dp.toPx()
                val cy = size.height / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            RarityRare.copy(alpha = 0.55f),
                            RarityUncommon.copy(alpha = 0.85f),
                            Color(0xFFE0A96D).copy(alpha = 0.75f)
                        )
                    ),
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = androidx.compose.ui.geometry.Size(size.width, trackH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH, trackH)
                )
                // Center tick
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(size.width * 0.5f, 1f),
                    end = Offset(size.width * 0.5f, size.height - 1f),
                    strokeWidth = 1.5f
                )
                // Needle thumb
                val nx = size.width * animatedNeedle
                drawCircle(color = Color(0xFF0E1410), radius = 7.dp.toPx(), center = Offset(nx, cy))
                drawCircle(color = verdictColor, radius = 5.dp.toPx(), center = Offset(nx, cy))
            }

            Text(
                text = assessment.summary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun HoldToConfirmButton(
    label: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    holdDurationMillis: Int = 1150,
    testTag: String = "hold_to_confirm_button",
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    var holding by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = accentColor.copy(alpha = if (enabled) 0.16f else 0.08f),
        border = BorderStroke(
            width = 1.5.dp,
            color = accentColor.copy(alpha = if (enabled) 0.85f else 0.3f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        holding = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val animJob = scope.launch {
                            progress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = holdDurationMillis, easing = FastOutSlowInEasing)
                            )
                            if (progress.value >= 0.99f) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmed()
                                progress.snapTo(0f)
                            }
                        }
                        tryAwaitRelease()
                        holding = false
                        animJob.cancel()
                        if (progress.value < 0.99f) {
                            scope.launch {
                                progress.animateTo(0f, tween(180))
                            }
                        }
                    }
                )
            }
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                    .background(accentColor)
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (progress.value > 0.55f) Color(0xFF0E1410) else accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (holding) "Keep holding to lock…" else label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (progress.value > 0.55f) Color(0xFF0E1410) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StackedBundlePreview(
    cards: List<CollectibleCard>,
    cardWidth: Dp = 66.dp,
    cardHeight: Dp = 92.dp,
    modifier: Modifier = Modifier
) {
    val shown = cards.take(3)
    val fanOffset = if (shown.size <= 1) 0.dp else 14.dp
    val totalWidth = cardWidth + fanOffset * (shown.size - 1).coerceAtLeast(0)

    Box(
        modifier = modifier
            .width(totalWidth)
            .height(cardHeight + 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        shown.forEachIndexed { idx, card ->
            val rarity = CardRarity.fromRaw(card.rarityTier)
            val type = StrainType.fromRaw(card.strainType)
            val spec = remember(card.catalogId, card.strainName) {
                BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
            }
            val motif = spec?.artMotif ?: CardArtMotif.COSMIC_BLOOM
            val angle = when (shown.size) {
                1 -> 0f
                2 -> if (idx == 0) -4f else 4f
                else -> (idx - 1) * 5.5f
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.25.dp, cardRarityBorderBrush(rarity)),
                modifier = Modifier
                    .offset(x = fanOffset * idx)
                    .size(width = cardWidth, height = cardHeight)
                    .graphicsLayer { rotationZ = angle }
            ) {
                BotanicalCardArtwork(
                    motif = motif,
                    cardSeed = card.cardSeed,
                    strainType = type,
                    rarity = rarity,
                    animateShimmer = false,
                    catalogId = card.catalogId.ifBlank { spec?.catalogId.orEmpty() },
                    strainName = card.strainName,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        if (cards.size > 1) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${cards.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun SwapCeremonyDialog(
    event: SwapCeremonyEvent,
    onSendKudos: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var kudosSent by remember(event) { mutableStateOf(false) }
    val anim = remember { Animatable(0f) }

    val particles = remember(event) {
        val rng = Random(event.incoming.hashCode().toLong() + 99L)
        val colors = listOf(RarityLegendary, RarityMythical, RarityVeryRare, RarityRare, RarityUncommon, Color.White)
        List(48) {
            Triple(
                rng.nextFloat() * 2f * PI.toFloat(),
                0.35f + rng.nextFloat() * 0.72f,
                colors[it % colors.size]
            )
        }
    }

    LaunchedEffect(event) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
    }

    val topRarity = event.incoming
        .map { CardRarity.fromRaw(it.rarityTier) }
        .maxByOrNull { it.order } ?: CardRarity.RARE
    val accent = cardRarityColor(topRarity)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B08).copy(alpha = 0.95f)),
            contentAlignment = Alignment.Center
        ) {
            // Confetti burst
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = anim.value
                val cx = size.width * 0.5f
                val cy = size.height * 0.42f
                val maxR = minOf(size.width, size.height) * 0.65f
                particles.forEach { (angle, speed, color) ->
                    val dist = p * maxR * speed
                    val x = cx + cos(angle) * dist
                    val y = cy + sin(angle) * dist + p * p * 160f
                    drawCircle(
                        color = color.copy(alpha = (1f - p * 0.85f).coerceIn(0f, 1f)),
                        radius = 6f * (1f - p * 0.3f),
                        center = Offset(x, y)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (event.isWonderTrade) "WONDER SWAP REVEALED" else "SWAP COMPLETE",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = accent
                        )
                    }
                }

                // Incoming cards reveal
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer {
                        val s = 0.78f + anim.value * 0.22f
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    event.incoming.take(3).forEach { card ->
                        Box(
                            modifier = Modifier.width(
                                when (event.incoming.size) {
                                    1 -> 196.dp
                                    2 -> 146.dp
                                    else -> 104.dp
                                }
                            )
                        ) {
                            BotanicalCollectorCard(
                                card = card,
                                onClick = {},
                                showEdition = false,
                                animateShimmer = true
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (event.incoming.size == 1) {
                            "${event.incoming.first().strainName} joined your vault!"
                        } else {
                            "${event.incoming.size} new cards joined your vault!"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Traded with ${event.partnerName.ifBlank { "Collector" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (event.partnerIsMaker) {
                            MakerCrownBadge(compact = true)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (event.partnerId.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (!kudosSent) {
                                    kudosSent = true
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSendKudos()
                                }
                            },
                            enabled = !kudosSent,
                            border = BorderStroke(1.dp, if (kudosSent) RarityUncommon else RarityMythical),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("swap_ceremony_kudos_button")
                        ) {
                            Icon(
                                imageVector = if (kudosSent) Icons.Rounded.Favorite else Icons.Rounded.ThumbUp,
                                contentDescription = null,
                                tint = if (kudosSent) RarityUncommon else RarityMythical,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (kudosSent) "Vibes Sent!" else "Send Kudos",
                                color = Color.White
                            )
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MakerGold,
                            contentColor = Color(0xFF0E1410)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("swap_ceremony_done_button")
                    ) {
                        Text("Awesome!", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
