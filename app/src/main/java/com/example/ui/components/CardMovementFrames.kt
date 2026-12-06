package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CardArtMovement
import com.example.data.CardRarity
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct outer silhouette shape per art movement so cards feel like unique collector decks.
 */
fun movementCardShape(movement: CardArtMovement, compact: Boolean = false): Shape {
    val r = if (compact) 16.dp else 26.dp
    return when (movement) {
        CardArtMovement.NEON_CYBERPUNK -> CutCornerShape(
            topStart = if (compact) 12.dp else 22.dp,
            topEnd = if (compact) 4.dp else 8.dp,
            bottomEnd = if (compact) 12.dp else 22.dp,
            bottomStart = if (compact) 4.dp else 8.dp
        )
        CardArtMovement.JAPANESE_UKIYOE -> RoundedCornerShape(if (compact) 6.dp else 10.dp)
        CardArtMovement.COMIC_POP_ART -> RoundedCornerShape(if (compact) 8.dp else 14.dp)
        CardArtMovement.WATERCOLOR_GUIDE -> RoundedCornerShape(if (compact) 10.dp else 16.dp)
        else -> RoundedCornerShape(r)
    }
}

/**
 * Distinct title font family per art movement.
 */
fun movementTitleFontFamily(movement: CardArtMovement): FontFamily = when (movement) {
    CardArtMovement.VINTAGE_BOTANICAL,
    CardArtMovement.JAPANESE_UKIYOE,
    CardArtMovement.WATERCOLOR_GUIDE,
    CardArtMovement.COSMIC_TAROT,
    CardArtMovement.STAINED_GLASS -> FontFamily.Serif
    CardArtMovement.NEON_CYBERPUNK -> JetBrainsMonoFontFamily
    CardArtMovement.TWILIGHT_SYNTHWAVE,
    CardArtMovement.RETRO_70S,
    CardArtMovement.COMIC_POP_ART -> FontFamily.SansSerif
}

/**
 * Compact movement style tag badge rendered on full-screen cards & detail views.
 */
@Composable
fun MovementStyleBadge(
    movement: CardArtMovement,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = Color(movement.accentHex)
    val bg = Color(movement.badgeBgHex)
    val shape = when (movement) {
        CardArtMovement.NEON_CYBERPUNK -> CutCornerShape(6.dp)
        CardArtMovement.JAPANESE_UKIYOE,
        CardArtMovement.WATERCOLOR_GUIDE -> RoundedCornerShape(4.dp)
        CardArtMovement.COMIC_POP_ART -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(999.dp)
    }
    Surface(
        shape = shape,
        color = bg.copy(alpha = 0.86f),
        border = BorderStroke(if (movement == CardArtMovement.COMIC_POP_ART) 1.5.dp else 1.dp, accent.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Text(
            text = if (compact) movement.shortLabel.uppercase() else movement.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = if (movement == CardArtMovement.NEON_CYBERPUNK) JetBrainsMonoFontFamily else movementTitleFontFamily(movement),
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 8.sp else 9.5.sp,
                letterSpacing = if (movement == CardArtMovement.NEON_CYBERPUNK) 0.9.sp else 0.7.sp
            ),
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.dp else 3.dp
            )
        )
    }
}

/**
 * Draws the unmistakable signature frame geometry, borders, corner ornaments, and decorative
 * accents for each of the 9 collectible card art movements.
 */
fun DrawScope.drawMovementSignatureFrame(
    movement: CardArtMovement,
    rarity: CardRarity,
    rarityColor: Color
) {
    val w = size.width
    val h = size.height
    val m = minOf(w, h)
    val accent = Color(movement.accentHex)
    val boost = 0.65f + (rarity.order * 0.07f).coerceAtMost(0.35f)

    when (movement) {
        CardArtMovement.VINTAGE_BOTANICAL -> {
            // Double hairline antique gold frame + apothecary corner ticks
            val outer = m * 0.032f
            val inner = m * 0.056f
            drawRect(
                color = accent.copy(alpha = 0.70f * boost),
                topLeft = Offset(outer, outer),
                size = Size(w - outer * 2f, h - outer * 2f),
                style = Stroke(width = 1.6f)
            )
            drawRect(
                color = accent.copy(alpha = 0.42f * boost),
                topLeft = Offset(inner, inner),
                size = Size(w - inner * 2f, h - inner * 2f),
                style = Stroke(width = 0.9f)
            )
            val d = m * 0.018f
            listOf(
                Offset(inner, inner), Offset(w - inner, inner),
                Offset(inner, h - inner), Offset(w - inner, h - inner)
            ).forEach { c ->
                drawCircle(accent.copy(alpha = 0.8f * boost), radius = d * 0.55f, center = c)
            }
        }

        CardArtMovement.TWILIGHT_SYNTHWAVE -> {
            // Neon magenta/cyan gradient rim + sleek horizontal chrome scan ticks
            val pad = m * 0.03f
            val neonBrush = Brush.linearGradient(
                listOf(Color(0xFFFF2E93), Color(0xFFA855F7), Color(0xFF00F5D4))
            )
            drawRoundRect(
                brush = neonBrush,
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2f, h - pad * 2f),
                cornerRadius = CornerRadius(m * 0.06f, m * 0.06f),
                alpha = 0.72f * boost,
                style = Stroke(width = 2.4f)
            )
            // Subtle side equalizer notches
            val notchW = m * 0.04f
            for (i in 0..3) {
                val y = h * (0.28f + i * 0.04f)
                val len = notchW * (1f - i * 0.18f)
                drawLine(Color(0xFF00F5D4).copy(alpha = 0.55f), Offset(pad, y), Offset(pad + len, y), strokeWidth = 1.8f)
                drawLine(Color(0xFFFF2E93).copy(alpha = 0.55f), Offset(w - pad, y), Offset(w - pad - len, y), strokeWidth = 1.8f)
            }
        }

        CardArtMovement.RETRO_70S -> {
            // Warm vintage cream outer mat + groovy triple top/bottom poster stripes
            val mat = m * 0.038f
            drawRect(
                color = Color(0xFFF6E7C8).copy(alpha = 0.85f),
                topLeft = Offset(mat * 0.5f, mat * 0.5f),
                size = Size(w - mat, h - mat),
                style = Stroke(width = mat)
            )
            val stripeColors = listOf(Color(0xFFE07A2FL), Color(0xFFF2B632L), Color(0xFF8F3D2CL))
            stripeColors.forEachIndexed { i, sc ->
                val yTop = mat + 3f + i * 3.5f
                drawLine(sc.copy(alpha = 0.85f), Offset(mat, yTop), Offset(w - mat, yTop), strokeWidth = 2.6f)
            }
        }

        CardArtMovement.NEON_CYBERPUNK -> {
            // Chamfered cut-corner HUD frame + targeting brackets + scanline grid bar
            val pad = m * 0.032f
            val cut = m * 0.11f
            val hudPath = Path().apply {
                moveTo(pad + cut, pad)
                lineTo(w - pad, pad)
                lineTo(w - pad, h - pad - cut)
                lineTo(w - pad - cut, h - pad)
                lineTo(pad, h - pad)
                lineTo(pad, pad + cut)
                close()
            }
            drawPath(
                path = hudPath,
                brush = Brush.linearGradient(listOf(Color(0xFF00F5D4), Color(0xFFFF2E93), Color(0xFFA3E635))),
                style = Stroke(width = 2.5f)
            )
            // Corner diagonal slash accents
            drawLine(
                Color(0xFF00F5D4).copy(alpha = 0.9f),
                Offset(pad, pad + cut * 0.65f),
                Offset(pad + cut * 0.65f, pad),
                strokeWidth = 3.2f,
                cap = StrokeCap.Square
            )
            drawLine(
                Color(0xFFA3E635).copy(alpha = 0.9f),
                Offset(w - pad - cut * 0.65f, h - pad),
                Offset(w - pad, h - pad - cut * 0.65f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Square
            )
            // Micro scan ticks on right edge
            for (i in 0..5) {
                val ty = h * (0.18f + i * 0.025f)
                drawLine(
                    Color(0xFF00F5D4).copy(alpha = if (i % 2 == 0) 0.75f else 0.35f),
                    Offset(w - pad - m * 0.035f, ty),
                    Offset(w - pad - 2f, ty),
                    strokeWidth = 1.6f
                )
            }
        }

        CardArtMovement.JAPANESE_UKIYOE -> {
            // Warm washi paper outer mat + sumi-e ink inner frame + vermilion red Hanko artist seal
            val mat = m * 0.044f
            drawRect(
                color = Color(0xFFF1E6CE).copy(alpha = 0.92f),
                topLeft = Offset(mat * 0.5f, mat * 0.5f),
                size = Size(w - mat, h - mat),
                style = Stroke(width = mat)
            )
            drawRect(
                color = Color(0xFF1F1D1A).copy(alpha = 0.88f),
                topLeft = Offset(mat, mat),
                size = Size(w - mat * 2f, h - mat * 2f),
                style = Stroke(width = 2.2f)
            )
            // Vermilion red Hanko stamp seal in upper-right inside margin
            val stampW = m * 0.072f
            val stampH = m * 0.145f
            val sx = w - mat - stampW - m * 0.032f
            val sy = mat + m * 0.14f
            drawRoundRect(
                color = Color(0xFFC93728).copy(alpha = 0.92f),
                topLeft = Offset(sx, sy),
                size = Size(stampW, stampH),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Stylized geometric ink strokes inside seal
            val inPad = stampW * 0.24f
            drawRect(
                color = Color(0xFFF6ECDA).copy(alpha = 0.88f),
                topLeft = Offset(sx + inPad, sy + inPad),
                size = Size(stampW - inPad * 2f, stampH - inPad * 2f),
                style = Stroke(width = 1.2f)
            )
            drawLine(
                Color(0xFFF6ECDA).copy(alpha = 0.88f),
                Offset(sx + stampW * 0.5f, sy + inPad),
                Offset(sx + stampW * 0.5f, sy + stampH - inPad),
                strokeWidth = 1.2f
            )
            drawLine(
                Color(0xFFF6ECDA).copy(alpha = 0.88f),
                Offset(sx + inPad, sy + stampH * 0.48f),
                Offset(sx + stampW - inPad, sy + stampH * 0.48f),
                strokeWidth = 1.2f
            )
        }

        CardArtMovement.STAINED_GLASS -> {
            // Cathedral Gothic pointed arch frame + dark lead-came ribs + jewel rosettes
            val border = m * 0.042f
            drawRect(
                color = Color(0xFF121520).copy(alpha = 0.92f),
                topLeft = Offset(border * 0.5f, border * 0.5f),
                size = Size(w - border, h - border),
                style = Stroke(width = border)
            )
            val archPath = Path().apply {
                moveTo(border, h * 0.34f)
                quadraticTo(border, border * 1.1f, w * 0.5f, border * 1.05f)
                quadraticTo(w - border, border * 1.1f, w - border, h * 0.34f)
            }
            drawPath(archPath, color = Color(0xFF121520).copy(alpha = 0.88f), style = Stroke(width = 5.5f))
            drawPath(
                archPath,
                brush = Brush.horizontalGradient(listOf(Color(0xFFFDE68A), Color(0xFF34D399), Color(0xFFFDE68A))),
                style = Stroke(width = 1.8f)
            )
            // Corner jewel-tone stained glass rosettes
            val r = m * 0.028f
            val corners = listOf(
                Offset(border + r, border + r) to Color(0xFFF59E0B),
                Offset(w - border - r, border + r) to Color(0xFFA855F7)
            )
            corners.forEach { (pt, jewel) ->
                drawCircle(Color(0xFF121520), radius = r * 1.1f, center = pt)
                drawCircle(jewel.copy(alpha = 0.9f), radius = r * 0.72f, center = pt)
                drawCircle(Color.White.copy(alpha = 0.65f), radius = r * 0.25f, center = Offset(pt.x - r * 0.2f, pt.y - r * 0.2f))
            }
        }

        CardArtMovement.COMIC_POP_ART -> {
            // Bold comic book black ink border + bright pop inner rim + halftone dot band
            val ink = m * 0.04f
            drawRect(
                color = Color(0xFF121016),
                topLeft = Offset(ink * 0.5f, ink * 0.5f),
                size = Size(w - ink, h - ink),
                style = Stroke(width = ink)
            )
            drawRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(ink * 1.15f, ink * 1.15f),
                size = Size(w - ink * 2.3f, h - ink * 2.3f),
                style = Stroke(width = 2.6f)
            )
            // Subtle Ben-Day halftone dots along left & right vertical edges
            val dotR = m * 0.0085f
            val step = m * 0.036f
            var y = h * 0.16f
            while (y < h * 0.62f) {
                drawCircle(Color(0xFFFF5C8A).copy(alpha = 0.65f), radius = dotR, center = Offset(ink * 1.85f, y))
                drawCircle(Color(0xFF06B6D4).copy(alpha = 0.65f), radius = dotR, center = Offset(w - ink * 1.85f, y + step * 0.5f))
                y += step
            }
        }

        CardArtMovement.WATERCOLOR_GUIDE -> {
            // Gallery cream specimen mat + delicate sepia drafting border + botanical corner ticks
            val mat = m * 0.052f
            drawRect(
                color = Color(0xFFF7F2E7).copy(alpha = 0.94f),
                topLeft = Offset(mat * 0.5f, mat * 0.5f),
                size = Size(w - mat, h - mat),
                style = Stroke(width = mat)
            )
            drawRect(
                color = Color(0xFF5A4E3C).copy(alpha = 0.65f),
                topLeft = Offset(mat, mat),
                size = Size(w - mat * 2f, h - mat * 2f),
                style = Stroke(width = 1.2f)
            )
            val inner = mat + m * 0.018f
            drawRect(
                color = Color(0xFF6B8F71).copy(alpha = 0.45f),
                topLeft = Offset(inner, inner),
                size = Size(w - inner * 2f, h - inner * 2f),
                style = Stroke(width = 0.8f)
            )
            // Fine specimen ruler ticks along left margin
            for (i in 0..6) {
                val ry = h * (0.24f + i * 0.055f)
                val tick = if (i % 2 == 0) m * 0.03f else m * 0.016f
                drawLine(Color(0xFF5A4E3C).copy(alpha = 0.55f), Offset(mat, ry), Offset(mat + tick, ry), strokeWidth = 1f)
            }
        }

        CardArtMovement.COSMIC_TAROT -> {
            // Ornate gilded tarot border + top astrolabe arc + four-point stars in corners
            val pad = m * 0.036f
            val gold = Color(0xFFF6D06F).copy(alpha = 0.86f * boost)
            drawRoundRect(
                color = gold,
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2f, h - pad * 2f),
                cornerRadius = CornerRadius(m * 0.04f, m * 0.04f),
                style = Stroke(width = 2.0f)
            )
            val inner = pad * 1.85f
            drawRect(
                color = gold.copy(alpha = 0.48f),
                topLeft = Offset(inner, inner),
                size = Size(w - inner * 2f, h - inner * 2f),
                style = Stroke(width = 0.9f)
            )
            // Top astrolabe semi-halo
            drawCircle(
                color = gold.copy(alpha = 0.55f),
                radius = m * 0.22f,
                center = Offset(w * 0.5f, inner),
                style = Stroke(width = 1.1f)
            )
            // Four-point tarot stars at top corners
            val sr = m * 0.032f
            listOf(Offset(inner, inner), Offset(w - inner, inner)).forEach { c ->
                val star = Path().apply {
                    for (i in 0 until 8) {
                        val angle = i * PI / 4.0
                        val rad = if (i % 2 == 0) sr else sr * 0.28f
                        val px = c.x + (cos(angle) * rad).toFloat()
                        val py = c.y + (sin(angle) * rad).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(star, color = gold)
            }
        }
    }

    // Subtle outer rarity glow boost on Very Rare+ regardless of movement
    if (rarity.order >= CardRarity.VERY_RARE.order) {
        drawRect(
            color = rarityColor.copy(alpha = 0.16f + rarity.order * 0.04f),
            style = Stroke(width = 2.0f)
        )
    }
}
