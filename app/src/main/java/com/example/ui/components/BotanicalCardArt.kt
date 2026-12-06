package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BotanicalCardCatalog
import com.example.data.BotanicalCardSpec
import com.example.data.CardArtMotif
import com.example.data.CardArtworkRegistry
import com.example.data.CardPosterOverlay
import com.example.data.CardRarity
import com.example.data.CollectibleCard
import com.example.data.StrainType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MakerAmberGlow
import com.example.ui.theme.MakerBadgeBg
import com.example.ui.theme.MakerBadgeText
import com.example.ui.theme.MakerGold
import com.example.ui.theme.RarityCommon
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

fun cardRarityColor(rarity: CardRarity): Color = when (rarity) {
    CardRarity.COMMON -> RarityCommon
    CardRarity.UNCOMMON -> RarityUncommon
    CardRarity.RARE -> RarityRare
    CardRarity.VERY_RARE -> RarityVeryRare
    CardRarity.MYTHICAL -> RarityMythical
    CardRarity.LEGENDARY -> RarityLegendary
}

fun cardRarityBorderBrush(rarity: CardRarity): Brush = when (rarity) {
    CardRarity.LEGENDARY -> Brush.linearGradient(
        listOf(RarityLegendaryHot, RarityLegendary, MakerAmberGlow, RarityLegendaryHot)
    )
    CardRarity.MYTHICAL -> Brush.linearGradient(
        listOf(RarityMythical, RarityVeryRare, RarityRare, RarityMythical)
    )
    CardRarity.VERY_RARE -> Brush.linearGradient(
        listOf(RarityVeryRare, RarityRare, RarityVeryRare.copy(alpha = 0.65f))
    )
    CardRarity.RARE -> Brush.linearGradient(
        listOf(RarityRare, RarityUncommon.copy(alpha = 0.8f), RarityRare)
    )
    CardRarity.UNCOMMON -> Brush.linearGradient(
        listOf(RarityUncommon.copy(alpha = 0.8f), RarityUncommon.copy(alpha = 0.35f))
    )
    CardRarity.COMMON -> Brush.linearGradient(
        listOf(RarityCommon.copy(alpha = 0.45f), RarityCommon.copy(alpha = 0.22f))
    )
}

/**
 * Verified gold founder/creator badge displayed strictly for the app maker.
 */
@Composable
fun MakerCrownBadge(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MakerBadgeBg,
        border = BorderStroke(
            width = if (compact) 1.dp else 1.25.dp,
            brush = Brush.linearGradient(listOf(RarityLegendaryHot, MakerGold, MakerAmberGlow))
        ),
        modifier = modifier.testTag("maker_crown_badge")
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 10.dp,
                vertical = if (compact) 2.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "App Maker",
                tint = MakerGold,
                modifier = Modifier.size(if (compact) 11.dp else 14.dp)
            )
            Text(
                text = if (compact) "MAKER" else "APP MAKER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 9.sp else 10.sp,
                    letterSpacing = 0.9.sp
                ),
                color = MakerBadgeText,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RarityPillBadge(
    rarity: CardRarity,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = cardRarityColor(rarity)
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.dp else 3.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (rarity.hasFoilShimmer) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(if (compact) 10.dp else 12.dp)
                )
            }
            Text(
                text = if (compact) rarity.shortLabel else rarity.label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 9.sp else 10.sp,
                    letterSpacing = 0.6.sp
                ),
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BotanicalCardArtwork(
    motif: CardArtMotif,
    cardSeed: Long,
    strainType: StrainType,
    rarity: CardRarity,
    modifier: Modifier = Modifier,
    animateShimmer: Boolean = rarity.hasFoilShimmer,
    catalogId: String = "",
    strainName: String = ""
) {
    val rarityColor = cardRarityColor(rarity)
    val typeColor = strainTypeColor(strainType)
    val baseDark = MaterialTheme.colorScheme.background
    val surfaceDark = MaterialTheme.colorScheme.surface
    val artRes = remember(catalogId, strainName) {
        if (catalogId.isBlank() && strainName.isBlank()) null
        else CardArtworkRegistry.drawableResFor(catalogId, strainName)
    }

    val shimmerProgress = if (animateShimmer && rarity.hasFoilShimmer) {
        val transition = rememberInfiniteTransition(label = "card_foil_shimmer")
        val value by transition.animateFloat(
            initialValue = -1.35f,
            targetValue = 2.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (rarity) {
                        CardRarity.LEGENDARY -> 6400
                        CardRarity.MYTHICAL -> 7600
                        else -> 9200
                    },
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_sweep"
        )
        value
    } else {
        -99f
    }

    val starPoints = remember(cardSeed, rarity) {
        val rng = Random(cardSeed + rarity.order * 31L)
        val count = 10 + rarity.order * 7
        List(count) {
            Triple(
                rng.nextFloat(),
                rng.nextFloat(),
                0.8f + rng.nextFloat() * (1.4f + rarity.order * 0.25f)
            )
        }
    }

    if (artRes != null) {
        val rarityColorFilter = remember(rarity) {
            val matrix = ColorMatrix()
            when (rarity) {
                CardRarity.COMMON -> matrix.setToSaturation(0.84f)
                CardRarity.UNCOMMON -> matrix.setToSaturation(0.98f)
                CardRarity.RARE -> matrix.setToSaturation(1.06f)
                CardRarity.VERY_RARE -> matrix.setToSaturation(1.12f)
                CardRarity.MYTHICAL -> matrix.setToSaturation(1.18f)
                CardRarity.LEGENDARY -> matrix.setToSaturation(1.16f)
            }
            ColorFilter.colorMatrix(matrix)
        }
        val styleVariant = remember(catalogId, strainName) {
            CardArtworkRegistry.styleVariantFor(catalogId, strainName)
        }
        val resolvedCatalogId = remember(catalogId, strainName) {
            catalogId.ifBlank { BotanicalCardCatalog.findByNameOrId(catalogId, strainName)?.catalogId.orEmpty() }
        }
        val movement = remember(resolvedCatalogId) {
            CardArtworkRegistry.movementFor(resolvedCatalogId)
        }
        Box(modifier = modifier.clipToBounds()) {
            Image(
                painter = painterResource(id = artRes),
                contentDescription = strainName.ifBlank { "Botanical strain card artwork" },
                contentScale = ContentScale.Crop,
                colorFilter = rarityColorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = styleVariant.zoom
                        scaleX = if (styleVariant.mirrorX) -s else s
                        scaleY = s
                        translationY = size.height * styleVariant.offsetYFraction
                    }
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val minDim = minOf(w, h)

                // Unique per-strain atmospheric color grading & poster linework for expansion editions
                if (styleVariant.tintAlpha > 0f && styleVariant.tintTopHex != 0L) {
                    val topTint = Color(styleVariant.tintTopHex)
                    val bottomTint = Color(styleVariant.tintBottomHex)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                topTint.copy(alpha = styleVariant.tintAlpha),
                                topTint.copy(alpha = styleVariant.tintAlpha * 0.45f),
                                bottomTint.copy(alpha = styleVariant.tintAlpha * 0.72f)
                            )
                        )
                    )
                    if (styleVariant.overlay != CardPosterOverlay.NONE && styleVariant.accentLineHex != 0L) {
                        val accent = Color(styleVariant.accentLineHex)
                        drawPosterVariantOverlay(styleVariant.overlay, w, h, minDim, accent)
                    }
                }

                // Tasteful per-rarity color shift glaze
                when (rarity) {
                    CardRarity.COMMON -> {
                        drawRect(color = Color(0xFF0E1410).copy(alpha = 0.14f))
                    }
                    CardRarity.UNCOMMON -> {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    RarityUncommon.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    RarityUncommon.copy(alpha = 0.10f)
                                )
                            )
                        )
                    }
                    CardRarity.RARE -> {
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    RarityRare.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    RarityUncommon.copy(alpha = 0.10f)
                                )
                            )
                        )
                    }
                    CardRarity.VERY_RARE -> {
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    RarityVeryRare.copy(alpha = 0.18f),
                                    Color.Transparent,
                                    RarityRare.copy(alpha = 0.14f)
                                )
                            ),
                            blendMode = BlendMode.Screen
                        )
                    }
                    CardRarity.MYTHICAL -> {
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    RarityMythical.copy(alpha = 0.20f),
                                    RarityVeryRare.copy(alpha = 0.08f),
                                    RarityRare.copy(alpha = 0.14f)
                                )
                            ),
                            blendMode = BlendMode.Screen
                        )
                    }
                    CardRarity.LEGENDARY -> {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    RarityLegendaryHot.copy(alpha = 0.16f),
                                    RarityLegendary.copy(alpha = 0.10f),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.5f, h * 0.36f),
                                radius = minDim * 0.85f
                            ),
                            blendMode = BlendMode.Screen
                        )
                    }
                }

                // Micro-starlight motes for Mythical & Legendary
                if (rarity.order >= CardRarity.MYTHICAL.order) {
                    starPoints.take(if (rarity == CardRarity.LEGENDARY) 22 else 14).forEachIndexed { idx, (nx, ny, r) ->
                        val c = if (rarity == CardRarity.LEGENDARY) {
                            if (idx % 2 == 0) RarityLegendaryHot else Color.White
                        } else {
                            if (idx % 2 == 0) RarityMythical else Color.White
                        }
                        drawCircle(
                            color = c.copy(alpha = if (idx % 3 == 0) 0.65f else 0.32f),
                            radius = r * 0.68f,
                            center = Offset(nx * w, ny * h * 0.78f)
                        )
                    }
                }

                // Unique per-movement signature frame geometry, borders & corner ornaments
                drawMovementSignatureFrame(
                    movement = movement,
                    rarity = rarity,
                    rarityColor = rarityColor
                )

                // Slow, softly feathered diagonal foil sheen sweep (completely off-card before looping)
                if (shimmerProgress in -0.95f..2.15f) {
                    val bandWidth = w * 0.58f
                    val startX = w * shimmerProgress - bandWidth * 0.5f
                    val endX = startX + bandWidth
                    val shimmerColor = when (rarity) {
                        CardRarity.LEGENDARY -> RarityLegendaryHot.copy(alpha = 0.24f)
                        CardRarity.MYTHICAL -> RarityMythical.copy(alpha = 0.19f)
                        CardRarity.VERY_RARE -> RarityVeryRare.copy(alpha = 0.15f)
                        else -> Color.White.copy(alpha = 0.10f)
                    }
                    val coreWhite = Color.White.copy(alpha = if (rarity == CardRarity.LEGENDARY) 0.14f else 0.08f)
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                shimmerColor.copy(alpha = shimmerColor.alpha * 0.4f),
                                shimmerColor,
                                coreWhite,
                                shimmerColor,
                                shimmerColor.copy(alpha = shimmerColor.alpha * 0.4f),
                                Color.Transparent
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(endX, h * 0.65f)
                        ),
                        blendMode = BlendMode.Screen
                    )
                }
            }
        }
        return
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.48f)
        val minDim = minOf(w, h)

        // Deep atmospheric base gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    baseDark,
                    typeColor.copy(alpha = 0.24f + rarity.order * 0.03f),
                    rarityColor.copy(alpha = 0.16f + rarity.order * 0.035f),
                    surfaceDark
                )
            )
        )

        // Radial focal aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    rarityColor.copy(alpha = 0.34f + rarity.order * 0.045f),
                    typeColor.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = center,
                radius = minDim * 0.68f
            ),
            center = center,
            radius = minDim * 0.68f
        )

        // Motif-specific botanical illustration layer
        when (motif) {
            CardArtMotif.BOTANICAL_SUN -> drawBotanicalSunMotif(center, minDim, rarityColor, typeColor)
            CardArtMotif.AURORA_PEAKS -> drawAuroraPeaksMotif(w, h, rarityColor, typeColor)
            CardArtMotif.COSMIC_BLOOM -> drawCosmicBloomMotif(center, minDim, rarityColor, typeColor)
            CardArtMotif.STAINED_GLASS -> drawStainedGlassMotif(center, w, h, rarityColor, typeColor)
            CardArtMotif.MYSTIC_FERN -> drawMysticFernMotif(center, minDim, rarityColor, typeColor)
            CardArtMotif.CRYSTAL_PRISM -> drawCrystalPrismMotif(center, minDim, rarityColor, typeColor)
        }

        // Seeded starlight / pollen motes
        starPoints.forEachIndexed { idx, (nx, ny, radius) ->
            val sparkleColor = if (idx % 3 == 0) rarityColor else Color.White
            drawCircle(
                color = sparkleColor.copy(alpha = if (idx % 2 == 0) 0.55f else 0.28f),
                radius = radius,
                center = Offset(nx * w, ny * h)
            )
        }

        // Stylized central botanical 7-blade leaf emblem
        drawBotanicalLeafEmblem(
            center = Offset(w * 0.5f, h * 0.52f),
            scale = minDim * 0.33f,
            fillColor = rarityColor.copy(alpha = if (rarity == CardRarity.LEGENDARY) 0.42f else 0.26f),
            strokeColor = if (rarity == CardRarity.LEGENDARY) RarityLegendaryHot else rarityColor.copy(alpha = 0.88f)
        )

        // Ornamental double botanical frame arc for Rare+ cards
        if (rarity.order >= CardRarity.RARE.order) {
            val inset = minDim * 0.055f
            drawCircle(
                color = rarityColor.copy(alpha = 0.28f),
                radius = minDim * 0.41f,
                center = center,
                style = Stroke(width = 1.2f)
            )
            drawLine(
                color = rarityColor.copy(alpha = 0.38f),
                start = Offset(inset, inset),
                end = Offset(inset + minDim * 0.1f, inset),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = rarityColor.copy(alpha = 0.38f),
                start = Offset(w - inset, inset),
                end = Offset(w - inset - minDim * 0.1f, inset),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        }

        // Animated holographic / gold foil sweep
        if (shimmerProgress in -0.5f..1.5f) {
            val startX = w * shimmerProgress - w * 0.45f
            val endX = startX + w * 0.55f
            val shimmerColor = when (rarity) {
                CardRarity.LEGENDARY -> RarityLegendaryHot.copy(alpha = 0.34f)
                CardRarity.MYTHICAL -> RarityMythical.copy(alpha = 0.26f)
                CardRarity.VERY_RARE -> RarityVeryRare.copy(alpha = 0.22f)
                else -> Color.White.copy(alpha = 0.16f)
            }
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, shimmerColor, Color.White.copy(alpha = 0.14f), Color.Transparent),
                    start = Offset(startX, 0f),
                    end = Offset(endX, h)
                )
            )
        }
    }
}

private fun DrawScope.drawPosterVariantOverlay(
    overlay: CardPosterOverlay,
    w: Float,
    h: Float,
    minDim: Float,
    accent: Color
) {
    val cx = w * 0.5f
    val cy = h * 0.41f
    when (overlay) {
        CardPosterOverlay.NONE -> Unit
        CardPosterOverlay.ART_DECO_ARCH -> {
            val archPad = minDim * 0.11f
            val archTop = h * 0.12f
            val archBottom = h * 0.72f
            val path = Path().apply {
                moveTo(archPad, archBottom)
                lineTo(archPad, archTop + (w - archPad * 2f) * 0.45f)
                quadraticTo(cx, archTop - minDim * 0.06f, w - archPad, archTop + (w - archPad * 2f) * 0.45f)
                lineTo(w - archPad, archBottom)
            }
            drawPath(path, color = accent.copy(alpha = 0.30f), style = Stroke(width = 1.6f))
            drawCircle(accent.copy(alpha = 0.22f), radius = minDim * 0.18f, center = Offset(cx, archTop + minDim * 0.24f), style = Stroke(width = 1.0f))
        }
        CardPosterOverlay.CELESTIAL_RINGS -> {
            drawCircle(accent.copy(alpha = 0.26f), radius = minDim * 0.35f, center = Offset(cx, cy), style = Stroke(width = 1.4f))
            drawCircle(accent.copy(alpha = 0.17f), radius = minDim * 0.44f, center = Offset(cx, cy), style = Stroke(width = 0.9f))
            for (i in 0 until 6) {
                val a = (i * 60.0 + 30.0) * (PI / 180.0)
                val px = cx + (cos(a) * minDim * 0.35f).toFloat()
                val py = cy + (sin(a) * minDim * 0.35f).toFloat()
                drawCircle(accent.copy(alpha = 0.48f), radius = minDim * 0.012f, center = Offset(px, py))
            }
        }
        CardPosterOverlay.SUNBURST_CREST -> {
            val rays = 12
            for (i in 0 until rays) {
                val a = (i * (360.0 / rays)) * (PI / 180.0)
                val inner = minDim * 0.26f
                val outer = if (i % 2 == 0) minDim * 0.46f else minDim * 0.37f
                drawLine(
                    color = accent.copy(alpha = 0.24f),
                    start = Offset(cx + (cos(a) * inner).toFloat(), cy + (sin(a) * inner).toFloat()),
                    end = Offset(cx + (cos(a) * outer).toFloat(), cy + (sin(a) * outer).toFloat()),
                    strokeWidth = if (i % 2 == 0) 1.5f else 0.9f,
                    cap = StrokeCap.Round
                )
            }
        }
        CardPosterOverlay.SYNTH_HORIZON -> {
            for (i in 0 until 5) {
                val y = h * (0.52f + i * 0.048f)
                drawLine(
                    color = accent.copy(alpha = 0.26f - i * 0.035f),
                    start = Offset(w * 0.08f, y),
                    end = Offset(w * 0.92f, y),
                    strokeWidth = 1.2f
                )
            }
            drawCircle(
                color = accent.copy(alpha = 0.24f),
                radius = minDim * 0.28f,
                center = Offset(cx, h * 0.36f),
                style = Stroke(width = 1.5f)
            )
        }
        CardPosterOverlay.TERPENE_HEX -> {
            val hex = Path()
            for (i in 0 until 6) {
                val a = (i * 60.0 - 90.0) * (PI / 180.0)
                val hx = cx + (cos(a) * minDim * 0.36f).toFloat()
                val hy = cy + (sin(a) * minDim * 0.36f).toFloat()
                if (i == 0) hex.moveTo(hx, hy) else hex.lineTo(hx, hy)
            }
            hex.close()
            drawPath(hex, color = accent.copy(alpha = 0.28f), style = Stroke(width = 1.5f))
            val innerHex = Path()
            for (i in 0 until 6) {
                val a = (i * 60.0 - 60.0) * (PI / 180.0)
                val hx = cx + (cos(a) * minDim * 0.29f).toFloat()
                val hy = cy + (sin(a) * minDim * 0.29f).toFloat()
                if (i == 0) innerHex.moveTo(hx, hy) else innerHex.lineTo(hx, hy)
            }
            innerHex.close()
            drawPath(innerHex, color = accent.copy(alpha = 0.16f), style = Stroke(width = 1.0f))
        }
        CardPosterOverlay.GROOVY_WAVES -> {
            for (i in 0 until 3) {
                val baseY = h * (0.20f + i * 0.20f)
                val wave = Path().apply {
                    moveTo(0f, baseY)
                    cubicTo(w * 0.28f, baseY - minDim * 0.07f, w * 0.68f, baseY + minDim * 0.07f, w, baseY)
                }
                drawPath(wave, color = accent.copy(alpha = 0.20f), style = Stroke(width = 1.4f, cap = StrokeCap.Round))
            }
        }
    }
}

private fun DrawScope.drawBotanicalSunMotif(center: Offset, minDim: Float, accent: Color, secondary: Color) {
    val rays = 16
    for (i in 0 until rays) {
        val angle = (i * (360f / rays)) * (PI / 180.0)
        val inner = minDim * 0.20f
        val outer = if (i % 2 == 0) minDim * 0.48f else minDim * 0.36f
        drawLine(
            color = (if (i % 2 == 0) accent else secondary).copy(alpha = 0.36f),
            start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
            end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
            strokeWidth = if (i % 2 == 0) 2.2f else 1.2f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        color = accent.copy(alpha = 0.22f),
        radius = minDim * 0.24f,
        center = center,
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawAuroraPeaksMotif(w: Float, h: Float, accent: Color, secondary: Color) {
    val ribbon = Path().apply {
        moveTo(0f, h * 0.34f)
        cubicTo(w * 0.3f, h * 0.14f, w * 0.65f, h * 0.46f, w, h * 0.22f)
        lineTo(w, h * 0.42f)
        cubicTo(w * 0.65f, h * 0.60f, w * 0.32f, h * 0.28f, 0f, h * 0.50f)
        close()
    }
    drawPath(
        path = ribbon,
        brush = Brush.horizontalGradient(
            listOf(secondary.copy(alpha = 0.24f), accent.copy(alpha = 0.36f), secondary.copy(alpha = 0.18f))
        )
    )
    val mountain = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.78f)
        lineTo(w * 0.26f, h * 0.58f)
        lineTo(w * 0.48f, h * 0.74f)
        lineTo(w * 0.76f, h * 0.52f)
        lineTo(w, h * 0.72f)
        lineTo(w, h)
        close()
    }
    drawPath(path = mountain, color = Color.Black.copy(alpha = 0.28f))
}

private fun DrawScope.drawCosmicBloomMotif(center: Offset, minDim: Float, accent: Color, secondary: Color) {
    for (ring in 1..4) {
        drawCircle(
            color = (if (ring % 2 == 0) accent else secondary).copy(alpha = 0.26f - ring * 0.03f),
            radius = minDim * (0.14f + ring * 0.09f),
            center = center,
            style = Stroke(width = 1.4f)
        )
    }
    for (i in 0 until 8) {
        val deg = i * 45f
        rotate(degrees = deg, pivot = center) {
            val petal = Path().apply {
                moveTo(center.x, center.y)
                quadraticTo(
                    center.x + minDim * 0.12f,
                    center.y - minDim * 0.22f,
                    center.x,
                    center.y - minDim * 0.38f
                )
                quadraticTo(
                    center.x - minDim * 0.12f,
                    center.y - minDim * 0.22f,
                    center.x,
                    center.y
                )
                close()
            }
            drawPath(petal, color = accent.copy(alpha = 0.10f))
        }
    }
}

private fun DrawScope.drawStainedGlassMotif(center: Offset, w: Float, h: Float, accent: Color, secondary: Color) {
    val lines = listOf(
        Offset(0f, 0f) to Offset(w, h),
        Offset(w, 0f) to Offset(0f, h),
        Offset(w * 0.5f, 0f) to Offset(w * 0.5f, h),
        Offset(0f, h * 0.5f) to Offset(w, h * 0.5f)
    )
    lines.forEach { (start, end) ->
        drawLine(accent.copy(alpha = 0.18f), start, end, strokeWidth = 1.2f)
    }
    val diamond = Path().apply {
        moveTo(center.x, center.y - minOf(w, h) * 0.42f)
        lineTo(center.x + minOf(w, h) * 0.34f, center.y)
        lineTo(center.x, center.y + minOf(w, h) * 0.42f)
        lineTo(center.x - minOf(w, h) * 0.34f, center.y)
        close()
    }
    drawPath(diamond, color = secondary.copy(alpha = 0.14f))
    drawPath(diamond, color = accent.copy(alpha = 0.42f), style = Stroke(width = 1.8f))
}

private fun DrawScope.drawMysticFernMotif(center: Offset, minDim: Float, accent: Color, secondary: Color) {
    for (side in listOf(-1f, 1f)) {
        val arch = Path().apply {
            moveTo(center.x + side * minDim * 0.46f, center.y + minDim * 0.44f)
            quadraticTo(
                center.x + side * minDim * 0.24f,
                center.y - minDim * 0.05f,
                center.x + side * minDim * 0.38f,
                center.y - minDim * 0.44f
            )
        }
        drawPath(arch, color = secondary.copy(alpha = 0.34f), style = Stroke(width = 2f, cap = StrokeCap.Round))
    }
    drawCircle(
        color = accent.copy(alpha = 0.24f),
        radius = minDim * 0.30f,
        center = Offset(center.x, center.y - minDim * 0.06f),
        style = Stroke(width = 1.5f)
    )
}

private fun DrawScope.drawCrystalPrismMotif(center: Offset, minDim: Float, accent: Color, secondary: Color) {
    val sides = 6
    val outerHex = Path()
    val innerHex = Path()
    for (i in 0 until sides) {
        val a = (i * 60.0 - 90.0) * (PI / 180.0)
        val ox = center.x + (cos(a) * minDim * 0.42f).toFloat()
        val oy = center.y + (sin(a) * minDim * 0.42f).toFloat()
        val ix = center.x + (cos(a) * minDim * 0.25f).toFloat()
        val iy = center.y + (sin(a) * minDim * 0.25f).toFloat()
        if (i == 0) {
            outerHex.moveTo(ox, oy)
            innerHex.moveTo(ix, iy)
        } else {
            outerHex.lineTo(ox, oy)
            innerHex.lineTo(ix, iy)
        }
        drawLine(accent.copy(alpha = 0.26f), Offset(ix, iy), Offset(ox, oy), strokeWidth = 1.2f)
    }
    outerHex.close()
    innerHex.close()
    drawPath(outerHex, color = secondary.copy(alpha = 0.14f))
    drawPath(outerHex, color = accent.copy(alpha = 0.48f), style = Stroke(width = 1.8f))
    drawPath(innerHex, color = accent.copy(alpha = 0.32f), style = Stroke(width = 1.2f))
}

private fun DrawScope.drawBotanicalLeafEmblem(
    center: Offset,
    scale: Float,
    fillColor: Color,
    strokeColor: Color
) {
    val base = Offset(center.x, center.y + scale * 0.56f)
    val blades = listOf(
        0f to 1.18f,
        -28f to 0.96f,
        28f to 0.96f,
        -56f to 0.72f,
        56f to 0.72f,
        -82f to 0.44f,
        82f to 0.44f
    )
    blades.forEach { (angleDeg, lengthFactor) ->
        rotate(degrees = angleDeg, pivot = base) {
            val len = scale * lengthFactor
            val width = len * 0.20f
            val path = Path().apply {
                moveTo(base.x, base.y)
                cubicTo(
                    base.x - width, base.y - len * 0.36f,
                    base.x - width * 0.72f, base.y - len * 0.76f,
                    base.x, base.y - len
                )
                cubicTo(
                    base.x + width * 0.72f, base.y - len * 0.76f,
                    base.x + width, base.y - len * 0.36f,
                    base.x, base.y
                )
                close()
            }
            drawPath(path = path, color = fillColor)
            drawPath(path = path, color = strokeColor, style = Stroke(width = 1.7f))
            drawLine(
                color = strokeColor.copy(alpha = 0.55f),
                start = base,
                end = Offset(base.x, base.y - len * 0.84f),
                strokeWidth = 0.9f
            )
        }
    }
    // Stem
    drawLine(
        color = strokeColor,
        start = base,
        end = Offset(base.x, base.y + scale * 0.30f),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
}

@Composable
fun BotanicalCollectorCard(
    card: CollectibleCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showEdition: Boolean = true,
    duplicateCount: Int = 1,
    animateShimmer: Boolean = true
) {
    val rarity = CardRarity.fromRaw(card.rarityTier)
    val type = StrainType.fromRaw(card.strainType)
    val spec = remember(card.catalogId, card.strainName) {
        BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
    }
    val motif = spec?.artMotif ?: CardArtMotif.entries[(card.cardSeed % CardArtMotif.entries.size).toInt().coerceAtLeast(0)]
    val rarityColor = cardRarityColor(rarity)
    val movement = remember(card.catalogId, spec?.catalogId) {
        CardArtworkRegistry.movementFor(card.catalogId.ifBlank { spec?.catalogId })
    }
    val cardShape = remember(movement) { movementCardShape(movement, compact = true) }

    Surface(
        onClick = onClick,
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (rarity.order >= CardRarity.MYTHICAL.order) 1.8.dp else 1.25.dp,
            brush = cardRarityBorderBrush(rarity)
        ),
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .testTag("botanical_card_${card.catalogId.ifBlank { card.strainName }}_${rarity.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BotanicalCardArtwork(
                motif = motif,
                cardSeed = card.cardSeed,
                strainType = type,
                rarity = rarity,
                animateShimmer = animateShimmer,
                catalogId = card.catalogId.ifBlank { spec?.catalogId.orEmpty() },
                strainName = card.strainName,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle dark scrim at bottom for sharp text legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            // Top badges row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityPillBadge(rarity = rarity, compact = true)
                if (duplicateCount > 1) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = rarityColor.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "×$duplicateCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (showEdition && spec != null) {
                    Text(
                        text = spec.editionCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }

            // Bottom title + quick stats
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                MovementStyleBadge(movement = movement, compact = true)
                Text(
                    text = card.strainName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = movementTitleFontFamily(movement),
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = type.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = strainTypeColor(type)
                    )
                    Text(
                        text = card.thcLabel.ifBlank { spec?.thcLabel.orEmpty() },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (spec != null) {
                    Text(
                        text = "${spec.eraYear} · ${spec.originRegion}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BotanicalCardDetailDialog(
    card: CollectibleCard,
    onDismiss: () -> Unit,
    onOfferForTrade: (() -> Unit)? = null,
    onMintCopy: (() -> Unit)? = null,
    isMakerVaultView: Boolean = false
) {
    var isFlipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "card_flip_rotation"
    )
    val density = LocalDensity.current.density
    val rarity = CardRarity.fromRaw(card.rarityTier)
    val type = StrainType.fromRaw(card.strainType)
    val rarityColor = cardRarityColor(rarity)
    val spec = remember(card.catalogId, card.strainName) {
        BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
    }
    val motif = spec?.artMotif ?: CardArtMotif.COSMIC_BLOOM
    val detailMovement = remember(card.catalogId, spec?.catalogId) {
        CardArtworkRegistry.movementFor(card.catalogId.ifBlank { spec?.catalogId })
    }
    val detailShape = remember(detailMovement) { movementCardShape(detailMovement, compact = false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar with flip + close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { isFlipped = !isFlipped },
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("card_detail_flip_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isFlipped) Icons.Rounded.AutoAwesome else Icons.Rounded.HistoryEdu,
                            contentDescription = null,
                            tint = rarityColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isFlipped) "Show Art" else "Stats & History",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .testTag("card_detail_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close card preview",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Flipping art card container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(470.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 14f * density
                    }
                    .clickable { isFlipped = !isFlipped }
            ) {
                if (rotation <= 90f) {
                    // FRONT FACE: Full-bleed botanical art
                    Surface(
                        shape = detailShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, cardRarityBorderBrush(rarity)),
                        modifier = Modifier.fillMaxSize()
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
                                    .height(210.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                                MaterialTheme.colorScheme.background.copy(alpha = 0.98f)
                                            )
                                        )
                                    )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                                    .align(Alignment.TopCenter),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RarityPillBadge(rarity = rarity, compact = false)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f)
                                ) {
                                    Text(
                                        text = spec?.editionCode ?: "#${(card.cardSeed % 999).toString().padStart(3, '0')}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp)
                                    .align(Alignment.BottomStart),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MovementStyleBadge(movement = detailMovement, compact = false)
                                Text(
                                    text = card.strainName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = movementTitleFontFamily(detailMovement),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildString {
                                        append(type.label)
                                        val thc = card.thcLabel.ifBlank { spec?.thcLabel.orEmpty() }
                                        if (thc.isNotBlank()) append("  ·  $thc")
                                        if (spec != null) append("  ·  ${spec.cbdLabel}")
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = rarityColor
                                )
                                if (spec != null) {
                                    Text(
                                        text = "${spec.originRegion} (${spec.eraYear})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val effectList = card.effects.ifEmpty { spec?.effects.orEmpty() }.take(4)
                                    effectList.forEach { eff ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = rarityColor.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = eff,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Flip,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Tap card to flip for full stats & strain history",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // BACK FACE: Detailed stats, genetics, terpenes & history lore
                    Surface(
                        shape = detailShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, cardRarityBorderBrush(rarity)),
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.strainName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = spec?.genetics ?: "${type.label} Cultivar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RarityPillBadge(rarity = rarity, compact = true)
                            }

                            if (spec != null) {
                                // Stat Bars
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "BOTANICAL STATS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            letterSpacing = 1.sp
                                        ),
                                        color = rarityColor
                                    )
                                    CardStatBar("Potency", spec.potencyScore, rarityColor)
                                    CardStatBar("Aroma", spec.aromaScore, strainTypeColor(type))
                                    CardStatBar("Calm", spec.calmScore, MaterialTheme.colorScheme.secondary)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CardMetaBox("ORIGIN", spec.originRegion, Modifier.weight(1f))
                                    CardMetaBox("ERA", spec.eraYear, Modifier.weight(0.55f))
                                }

                                val movement = remember(spec.catalogId) {
                                    CardArtworkRegistry.movementFor(spec.catalogId)
                                }
                                CardMetaBox("ART SERIES", movement.label, Modifier.fillMaxWidth())

                                // Strain History & Lore
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.25f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.HistoryEdu,
                                                contentDescription = null,
                                                tint = rarityColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "STRAIN HISTORY",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    letterSpacing = 0.9.sp
                                                ),
                                                color = rarityColor
                                            )
                                        }
                                        Text(
                                            text = spec.history,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            val terps = card.terpenes.ifEmpty { spec?.terpenes.orEmpty() }
                            if (terps.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "TERPENES & AROMAS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            letterSpacing = 0.9.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        terps.forEach { t ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = t,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        spec?.aromas.orEmpty().forEach { aroma ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = aroma,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Seed #${card.cardSeed}  ·  ${card.thcLabel.ifBlank { spec?.thcLabel.orEmpty() }}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isMakerVaultView && onMintCopy != null) {
                    Button(
                        onClick = onMintCopy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MakerGold,
                            contentColor = MakerBadgeBg
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_detail_mint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mint Copy", fontWeight = FontWeight.Bold)
                    }
                }
                if (onOfferForTrade != null) {
                    OutlinedButton(
                        onClick = onOfferForTrade,
                        border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_detail_trade_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = rarityColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("List for Trade", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardStatBar(label: String, score: Int, color: Color) {
    val clamped = score.coerceIn(0, 100)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(62.dp)
        )
        LinearProgressIndicator(
            progress = { clamped / 100f },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Text(
            text = clamped.toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(28.dp)
        )
    }
}

@Composable
private fun CardMetaBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
