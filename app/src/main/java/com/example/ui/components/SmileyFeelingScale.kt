package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BotanicalCatalog
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.EucalyptusSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SagePrimary
import com.example.ui.theme.SoftError

fun feelingScoreColor(score: Int): Color {
    val clamped = score.coerceIn(1, 10)
    return when {
        clamped <= 3 -> lerp(SoftError, AmberTertiary, (clamped - 1) / 3f)
        clamped <= 6 -> lerp(AmberTertiary, EucalyptusSecondary, (clamped - 3) / 3f)
        else -> lerp(EucalyptusSecondary, SagePrimary, (clamped - 6) / 4f)
    }
}

@Composable
fun SmileyFeelingScale(
    selectedScore: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLabel = BotanicalCatalog.feelingLabels[selectedScore]
    val activeTint = if (selectedScore in 1..10) feelingScoreColor(selectedScore) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "How Do You Feel? (1–10)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (selectedScore in 1..10 && activeLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = activeTint.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, activeTint.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "$selectedScore/10 · $activeLabel",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = activeTint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Tap a face",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Row 1: 1–5 (Awful → Neutral)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (score in 1..5) {
                    SmileyFaceCell(
                        score = score,
                        selected = selectedScore == score,
                        onClick = { onSelect(score) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Row 2: 6–10 (Okay → Blissful)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (score in 6..10) {
                    SmileyFaceCell(
                        score = score,
                        selected = selectedScore == score,
                        onClick = { onSelect(score) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "1 · Awful",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftError.copy(alpha = 0.85f)
                )
                Text(
                    text = "5 · Neutral",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "10 · Blissful",
                    style = MaterialTheme.typography.labelSmall,
                    color = SagePrimary.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun SmileyFaceCell(
    score: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = BotanicalCatalog.feelingLabels[score].orEmpty()
    val tint = feelingScoreColor(score)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "smiley_scale_$score"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) tint.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) tint else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                role = Role.RadioButton,
                onClick = onClick
            )
            .semantics {
                this.selected = selected
                contentDescription = "Feeling $score out of 10, $label"
            }
            .testTag("form_feeling_$score")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SmileyFaceIcon(
                score = score,
                tint = if (selected) tint else tint.copy(alpha = 0.78f),
                size = 28.dp,
                filled = selected
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (selected) tint else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SmileyFaceBadge(
    score: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val clamped = score.coerceIn(1, 10)
    val tint = feelingScoreColor(clamped)
    val label = BotanicalCatalog.feelingLabels[clamped].orEmpty()
    Surface(
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            SmileyFaceIcon(
                score = clamped,
                tint = tint,
                size = 16.dp,
                filled = true
            )
            Text(
                text = if (showLabel && label.isNotEmpty()) "$clamped/10 · $label" else "$clamped/10",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = tint
            )
        }
    }
}

/**
 * Draws a crisp doctor's-office style clinical face for scores 1..10.
 * 1–2: deep frown + furrowed brows (1 adds a subtle teardrop)
 * 3–4: downturned frown + slightly sloped brows
 * 5: flat neutral line
 * 6: gentle smirk / slight smile
 * 7–8: warm open smile
 * 9–10: big joyful grin + happy arched eyes on 10
 */
@Composable
fun SmileyFaceIcon(
    score: Int,
    tint: Color,
    size: Dp = 28.dp,
    filled: Boolean = false,
    modifier: Modifier = Modifier
) {
    val clamped = score.coerceIn(1, 10)
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = (minOf(w, h) / 2f) * 0.90f
        val cx = w / 2f
        val cy = h / 2f
        val strokeW = (radius * 0.14f).coerceAtLeast(1.4f)

        // Face circle background tint + crisp outline
        drawCircle(
            color = tint.copy(alpha = if (filled) 0.22f else 0.08f),
            radius = radius,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = tint,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW)
        )

        val eyeOffsetX = radius * 0.34f
        val eyeY = cy - radius * 0.16f
        val eyeRadius = (radius * 0.095f).coerceAtLeast(1.2f)

        // Eyes & Brows
        when {
            clamped == 10 -> {
                // Happy squinting arc eyes (^ ^)
                val arcW = radius * 0.18f
                val arcH = radius * 0.16f
                listOf(-eyeOffsetX, eyeOffsetX).forEach { dx ->
                    val path = Path().apply {
                        moveTo(cx + dx - arcW, eyeY + arcH * 0.3f)
                        quadraticTo(cx + dx, eyeY - arcH, cx + dx + arcW, eyeY + arcH * 0.3f)
                    }
                    drawPath(path, color = tint, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                }
            }
            clamped <= 2 -> {
                // Furrowed brows + dot eyes
                drawCircle(tint, radius = eyeRadius, center = Offset(cx - eyeOffsetX, eyeY + radius * 0.04f))
                drawCircle(tint, radius = eyeRadius, center = Offset(cx + eyeOffsetX, eyeY + radius * 0.04f))
                drawLine(
                    color = tint,
                    start = Offset(cx - eyeOffsetX - radius * 0.15f, eyeY - radius * 0.18f),
                    end = Offset(cx - eyeOffsetX + radius * 0.14f, eyeY - radius * 0.08f),
                    strokeWidth = strokeW * 0.85f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(cx + eyeOffsetX + radius * 0.15f, eyeY - radius * 0.18f),
                    end = Offset(cx + eyeOffsetX - radius * 0.14f, eyeY - radius * 0.08f),
                    strokeWidth = strokeW * 0.85f,
                    cap = StrokeCap.Round
                )
                if (clamped == 1) {
                    // Subtle teardrop
                    drawCircle(
                        color = tint.copy(alpha = 0.85f),
                        radius = eyeRadius * 0.72f,
                        center = Offset(cx - eyeOffsetX - radius * 0.06f, eyeY + radius * 0.25f)
                    )
                }
            }
            clamped in 3..4 -> {
                // Concerned slightly angled brows + dot eyes
                drawCircle(tint, radius = eyeRadius, center = Offset(cx - eyeOffsetX, eyeY))
                drawCircle(tint, radius = eyeRadius, center = Offset(cx + eyeOffsetX, eyeY))
                drawLine(
                    color = tint,
                    start = Offset(cx - eyeOffsetX - radius * 0.13f, eyeY - radius * 0.17f),
                    end = Offset(cx - eyeOffsetX + radius * 0.11f, eyeY - radius * 0.23f),
                    strokeWidth = strokeW * 0.75f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(cx + eyeOffsetX + radius * 0.13f, eyeY - radius * 0.17f),
                    end = Offset(cx + eyeOffsetX - radius * 0.11f, eyeY - radius * 0.23f),
                    strokeWidth = strokeW * 0.75f,
                    cap = StrokeCap.Round
                )
            }
            else -> {
                // Clean friendly dot eyes
                drawCircle(tint, radius = eyeRadius, center = Offset(cx - eyeOffsetX, eyeY))
                drawCircle(tint, radius = eyeRadius, center = Offset(cx + eyeOffsetX, eyeY))
            }
        }

        // Mouth curvature mapped smoothly from -1f (deep frown) at 1 to +1f (big grin) at 10
        val mouthWidth = radius * when {
            clamped <= 2 -> 0.42f
            clamped == 5 -> 0.36f
            clamped >= 9 -> 0.50f
            else -> 0.44f
        }
        val mouthBaseY = cy + radius * when {
            clamped <= 2 -> 0.44f
            clamped in 3..4 -> 0.38f
            clamped == 5 -> 0.32f
            clamped in 6..7 -> 0.28f
            else -> 0.22f
        }
        val curveDelta = radius * when (clamped) {
            1 -> -0.34f
            2 -> -0.26f
            3 -> -0.18f
            4 -> -0.10f
            5 -> 0.0f
            6 -> 0.12f
            7 -> 0.22f
            8 -> 0.31f
            9 -> 0.40f
            else -> 0.46f
        }

        val mouthPath = Path().apply {
            moveTo(cx - mouthWidth, mouthBaseY)
            quadraticTo(cx, mouthBaseY + curveDelta, cx + mouthWidth, mouthBaseY)
            if (clamped >= 9) {
                close()
            }
        }
        if (clamped >= 9) {
            drawPath(mouthPath, color = tint.copy(alpha = 0.28f))
        }
        drawPath(
            path = mouthPath,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }
}
