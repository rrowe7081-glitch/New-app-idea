package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SessionEntry
import com.example.data.StrainType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.DailyConsumptionSummary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val weekdayHeaders = listOf("S", "M", "T", "W", "T", "F", "S")

fun dayKeyFromMillis(millis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return dayKeyFor(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    )
}

fun dayKeyFor(year: Int, monthZeroBased: Int, dayOfMonth: Int): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth)

@Composable
fun ConsumptionCalendarSection(
    dailyMap: Map<String, DailyConsumptionSummary>,
    onSelectEntry: (SessionEntry) -> Unit,
    onLogForDateMillis: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayCal = remember { Calendar.getInstance() }
    val todayKey = remember {
        dayKeyFor(
            todayCal.get(Calendar.YEAR),
            todayCal.get(Calendar.MONTH),
            todayCal.get(Calendar.DAY_OF_MONTH)
        )
    }

    var displayedYear by rememberSaveable { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayedMonth by rememberSaveable { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDayKey by rememberSaveable { mutableStateOf(todayKey) }

    val monthMeta = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val title = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        Triple(title, firstDayOfWeek, daysInMonth)
    }
    val (monthTitle, leadingBlanks, daysInMonth) = monthMeta

    val monthStats = remember(dailyMap, displayedYear, displayedMonth, daysInMonth) {
        var totalSessions = 0
        var totalHits = 0L
        var activeDays = 0
        var maxScore = 1L
        for (d in 1..daysInMonth) {
            val summary = dailyMap[dayKeyFor(displayedYear, displayedMonth, d)]
            if (summary != null && summary.sessionCount > 0) {
                totalSessions += summary.sessionCount
                totalHits += summary.totalHits
                activeDays++
                val weight = if (summary.totalHits > 0L) summary.totalHits else summary.sessionCount.toLong()
                if (weight > maxScore) maxScore = weight
            }
        }
        arrayOf(totalSessions.toLong(), totalHits, activeDays.toLong(), maxScore)
    }

    val monthSessions = monthStats[0].toInt()
    val monthHits = monthStats[1]
    val monthActiveDays = monthStats[2].toInt()
    val monthMaxWeight = monthStats[3].coerceAtLeast(1L)

    val selectedSummary = dailyMap[selectedDayKey]
    val selectedDateInfo = remember(selectedDayKey) {
        val parts = selectedDayKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: todayCal.get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: (todayCal.get(Calendar.MONTH) + 1)) - 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: todayCal.get(Calendar.DAY_OF_MONTH)
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m)
            set(Calendar.DAY_OF_MONTH, d)
            set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, now.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fullLabel = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(cal.time)
        val shortLabel = SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.time)
        Triple(cal.timeInMillis, fullLabel, shortLabel)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Monthly Summary KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CalendarStatTile(
                label = stringResource(id = R.string.calendar_sessions_label),
                value = monthSessions.toString(),
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            CalendarStatTile(
                label = stringResource(id = R.string.calendar_hits_label),
                value = monthHits.toString(),
                valueColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            CalendarStatTile(
                label = stringResource(id = R.string.calendar_active_days_label),
                value = "$monthActiveDays/$daysInMonth",
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        // Month Grid Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Month navigation header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (displayedMonth == 0) {
                                displayedMonth = 11
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = stringResource(id = R.string.calendar_prev_month)
                        )
                    }
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = {
                            if (displayedMonth == 11) {
                                displayedMonth = 0
                                displayedYear += 1
                            } else {
                                displayedMonth += 1
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("calendar_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = stringResource(id = R.string.calendar_next_month)
                        )
                    }
                }

                // Weekday headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weekdayHeaders.forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Calendar week rows
                val totalCells = leadingBlanks + daysInMonth
                val rowCount = (totalCells + 6) / 7
                for (week in 0 until rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = week * 7 + col
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum !in 1..daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(0.88f))
                            } else {
                                val key = dayKeyFor(displayedYear, displayedMonth, dayNum)
                                val summary = dailyMap[key]
                                val isSelected = key == selectedDayKey
                                val isToday = key == todayKey
                                val weight = if (summary != null) {
                                    if (summary.totalHits > 0L) summary.totalHits else summary.sessionCount.toLong()
                                } else {
                                    0L
                                }
                                val intensity = if (weight > 0L) {
                                    (0.14f + 0.34f * (weight.toFloat() / monthMaxWeight.toFloat())).coerceIn(0.14f, 0.48f)
                                } else {
                                    0f
                                }

                                val cellBg = when {
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    intensity > 0f -> MaterialTheme.colorScheme.primary.copy(alpha = intensity)
                                    else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.45f)
                                }
                                val cellBorder = when {
                                    isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    isToday -> BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f))
                                    else -> null
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cellBg,
                                    border = cellBorder,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.88f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedDayKey = key }
                                        .testTag("calendar_day_$dayNum")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp
                                            ),
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                                isToday -> MaterialTheme.colorScheme.tertiary
                                                summary != null -> MaterialTheme.colorScheme.onSurface
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        if (summary != null && summary.sessionCount > 0) {
                                            Text(
                                                text = if (summary.totalHits > 0L) {
                                                    "${summary.sessionCount}s·${summary.totalHits}h"
                                                } else {
                                                    "${summary.sessionCount}s"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 8.sp,
                                                    lineHeight = 9.sp
                                                ),
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Clip
                                            )
                                        } else {
                                            Box(modifier = Modifier.height(9.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Legend row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "s = sessions · h = hits",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Less",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        listOf(0.08f, 0.20f, 0.34f, 0.48f).forEach { alpha ->
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
                            )
                        }
                        Text(
                            text = "More",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Selected Day Agenda Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedDateInfo.second,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val countText = if (selectedSummary != null && selectedSummary.sessionCount > 0) {
                            buildString {
                                append("${selectedSummary.sessionCount} ")
                                append(if (selectedSummary.sessionCount == 1) "session" else "sessions")
                                if (selectedSummary.totalHits > 0L) {
                                    append(" · ${selectedSummary.totalHits} hits")
                                }
                                selectedSummary.averageFeeling?.let { avg ->
                                    append(" · Avg ${String.format(Locale.US, "%.1f", avg)}/10")
                                }
                            }
                        } else {
                            "0 sessions"
                        }
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    FilledTonalButton(
                        onClick = { onLogForDateMillis(selectedDateInfo.first) },
                        modifier = Modifier.testTag("calendar_log_selected_day")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(id = R.string.calendar_log_for_day, selectedDateInfo.third))
                    }
                }

                if (selectedSummary == null || selectedSummary.entries.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.calendar_no_sessions_day),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    selectedSummary.entries.forEachIndexed { idx, entry ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        }
                        CalendarSessionRow(
                            entry = entry,
                            onClick = { onSelectEntry(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalendarSessionRow(
    entry: SessionEntry,
    onClick: () -> Unit
) {
    val type = StrainType.fromRaw(entry.strainType)
    val timeText = remember(entry.sessionTimestampMillis, entry.createdAt) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(entry.effectiveTimestampMillis()))
    }
    val feeling = entry.effectiveFeelingRating()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(9.dp),
                shape = CircleShape,
                color = strainTypeColor(type)
            ) {}
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.strainName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(entry.method)
                        if (entry.hitCount > 0L) append(" · ${entry.hitCount} hits")
                        if (entry.timeOfDay.isNotBlank()) append(" · ${entry.timeOfDay}")
                        append(" · $timeText")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (feeling != null) {
            SmileyFaceBadge(score = feeling)
        } else {
            Text(
                text = "${entry.rating}★",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}
