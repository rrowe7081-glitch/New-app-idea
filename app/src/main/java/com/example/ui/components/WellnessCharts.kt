package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StrainType
import com.example.ui.theme.CbdTeal
import com.example.ui.theme.HairlineMoss
import com.example.ui.theme.HybridSage
import com.example.ui.theme.IndicaLavender
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SativaAmber
import com.example.ui.viewmodel.DayCadencePoint
import com.example.ui.viewmodel.NamedCount
import kotlin.math.max

fun strainTypeColor(type: StrainType): Color = when (type) {
    StrainType.INDICA -> IndicaLavender
    StrainType.SATIVA -> SativaAmber
    StrainType.HYBRID -> HybridSage
    StrainType.CBD -> CbdTeal
}

@Composable
fun StrainTypePill(
    type: StrainType,
    modifier: Modifier = Modifier
) {
    val accent = strainTypeColor(type)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier.size(6.dp),
                shape = CircleShape,
                color = accent
            ) {}
            Text(
                text = type.label,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BotanicalRatingRow(
    rating: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Spa else Icons.Outlined.Spa,
                contentDescription = if (i == 1) "Rated $rating of 5" else null,
                tint = if (i <= rating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun WellnessProgressRing(
    progress: Float,
    ringColor: Color,
    trackColor: Color = HairlineMoss,
    size: Dp = 76.dp,
    strokeWidth: Dp = 8.dp,
    centerContent: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f),
        label = "ring_progress"
    )

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun WeeklyCadenceBarChart(
    points: List<DayCadencePoint>,
    modifier: Modifier = Modifier
) {
    val maxCount = max(1, points.maxOfOrNull { it.count } ?: 1)
    val activeBarColor = MaterialTheme.colorScheme.primary
    val mutedBarColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (pt.count > 0) {
                        Text(
                            text = pt.count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = if (pt.isToday) activeBarColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    val fraction = if (pt.count == 0) 0.08f else (pt.count.toFloat() / maxCount.toFloat()).coerceIn(0.14f, 1f)
                    Canvas(
                        modifier = Modifier
                            .width(18.dp)
                            .height(84.dp)
                    ) {
                        val radius = CornerRadius(size.width / 2f, size.width / 2f)
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = radius
                        )
                        val barHeight = size.height * fraction
                        drawRoundRect(
                            color = if (pt.isToday) activeBarColor else if (pt.count > 0) mutedBarColor else trackColor,
                            topLeft = Offset(0f, size.height - barHeight),
                            size = Size(size.width, barHeight),
                            cornerRadius = radius
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = pt.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (pt.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (pt.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StrainBalanceDonut(
    typeCounts: Map<StrainType, Int>,
    totalSessions: Int,
    modifier: Modifier = Modifier
) {
    val entries = StrainType.entries.map { it to (typeCounts[it] ?: 0) }
    val safeTotal = max(1, totalSessions)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val strokePx = 14.dp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                if (totalSessions == 0) {
                    drawArc(
                        color = HairlineMoss,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )
                } else {
                    var start = -90f
                    entries.forEach { (type, count) ->
                        if (count > 0) {
                            val sweep = (count.toFloat() / safeTotal.toFloat()) * 360f
                            val gap = if (entries.count { it.second > 0 } > 1) 4f else 0f
                            drawArc(
                                color = strainTypeColor(type),
                                startAngle = start + gap / 2f,
                                sweepAngle = (sweep - gap).coerceAtLeast(2f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            start += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = totalSessions.toString(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (totalSessions == 1) "entry" else "entries",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            entries.forEach { (type, count) ->
                val pct = if (totalSessions == 0) 0 else ((count * 100f) / totalSessions).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(10.dp),
                            shape = CircleShape,
                            color = strainTypeColor(type)
                        ) {}
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$count ($pct%)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun HorizontalMetricBars(
    items: List<NamedCount>,
    barColor: Color,
    emptyText: String,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        Text(
            text = emptyText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
        return
    }

    val maxCount = max(1, items.maxOf { it.count })
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            val fraction = (item.count.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.count}x",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                ) {
                    val radius = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset.Zero,
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = radius
                    )
                }
            }
        }
    }
}

fun formatDuration(seconds: Long): String {
    val mins = seconds / 60L
    val secs = seconds % 60L
    val hrs = mins / 60L
    val remMins = mins % 60L
    return if (hrs > 0) {
        String.format("%d:%02d:%02d", hrs, remMins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
