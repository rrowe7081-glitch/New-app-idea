package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WellnessSettings
import com.example.utils.TerpKitNotifier
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.HorizontalMetricBars
import com.example.ui.components.StrainBalanceDonut
import com.example.ui.components.StrainTypePill
import com.example.ui.components.WeeklyCadenceBarChart
import com.example.ui.components.WellnessProgressRing
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.EucalyptusSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.SeshNoteViewModel
import com.example.ui.viewmodel.SessionInsights
import com.example.ui.viewmodel.UiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsScreen(
    insights: SessionInsights,
    settingsState: UiState<WellnessSettings>,
    onUpdateWeeklyGoal: (Long) -> Unit,
    onStartTBreak: (Long) -> Unit,
    onEndTBreak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = (settingsState as? UiState.Success)?.data ?: WellnessSettings()
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }
    var selectedBreakGoal by remember(settings.tBreakGoalDays) {
        mutableLongStateOf(settings.tBreakGoalDays)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Summary KPI Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InsightMetricTile(
                        title = "Entries",
                        value = insights.totalSessions.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricTile(
                        title = "Avg Rating",
                        value = if (insights.totalSessions == 0) "—" else String.format(Locale.US, "%.1f", insights.averageRating),
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricTile(
                        title = "Mood Lift",
                        value = insights.averageMoodLift?.let {
                            val sign = if (it >= 0) "+" else ""
                            "$sign${String.format(Locale.US, "%.1f", it)}"
                        } ?: "—",
                        valueColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricTile(
                        title = "Total Hits",
                        value = insights.totalHits.toString(),
                        valueColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7-Day Cadence Bar Chart + Weekly Goal Stepper
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(id = R.string.insights_weekly_cadence),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${insights.weeklySessionsCount} of ${settings.weeklySessionGoal} weekly target",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onUpdateWeeklyGoal((settings.weeklySessionGoal - 1L).coerceAtLeast(1L))
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(imageVector = Icons.Rounded.Remove, contentDescription = "Decrease weekly target")
                                }
                                Text(
                                    text = "${settings.weeklySessionGoal}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                )
                                IconButton(
                                    onClick = {
                                        onUpdateWeeklyGoal((settings.weeklySessionGoal + 1L).coerceAtMost(50L))
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(imageVector = Icons.Rounded.Add, contentDescription = "Increase weekly target")
                                }
                            }
                        }

                        WeeklyCadenceBarChart(points = insights.dailyCadence)
                    }
                }
            }

            // What Works Best For You — Top Rated Strains Leaderboard
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "What Works Best For You",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (insights.topRatedStrains.isEmpty()) {
                            Text(
                                text = "Log a few sessions with ratings and mood check-ins to surface your top-performing strains.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            insights.topRatedStrains.forEachIndexed { idx, strain ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${strain.strainName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = buildString {
                                                append("${strain.sessionCount}x • ${String.format(Locale.US, "%.1f", strain.averageRating)}★")
                                                strain.averageMoodDelta?.let { d ->
                                                    val sign = if (d >= 0) "+" else ""
                                                    append(" • $sign${String.format(Locale.US, "%.1f", d)} mood")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StrainTypePill(type = strain.strainType)
                                }
                            }
                        }
                    }
                }
            }

            // Tolerance Break Tracker Card
            item {
                val breakDaysElapsed = if (settings.tBreakActive) {
                    SeshNoteViewModel.elapsedDaysSince(settings.tBreakStartedAt)
                } else {
                    0L
                }
                val breakGoal = settings.tBreakGoalDays.coerceAtLeast(1L)
                val progress = if (settings.tBreakActive) {
                    (breakDaysElapsed.toFloat() / breakGoal.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            WellnessProgressRing(
                                progress = progress,
                                ringColor = AmberTertiary,
                                size = 72.dp,
                                strokeWidth = 8.dp
                            ) {
                                Text(
                                    text = if (settings.tBreakActive) "${breakDaysElapsed}d" else "Off",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.tbreak_active_title),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (settings.tBreakActive) {
                                        "Day $breakDaysElapsed of $breakGoal — resetting endocannabinoid receptors"
                                    } else {
                                        "Take a structured reset anytime to refresh sensitivity and clarity."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!settings.tBreakActive) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3L, 7L, 14L, 30L).forEach { days ->
                                    FilterChip(
                                        selected = selectedBreakGoal == days,
                                        onClick = { selectedBreakGoal = days },
                                        label = { Text("$days days") }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                    TerpKitNotifier.showWellnessReminder(
                                        context,
                                        1001,
                                        "Tolerance Break Started",
                                        "Day 1 of $selectedBreakGoal started. Your receptors are resting and refreshing. Trust the flow!"
                                    )
                                    onStartTBreak(selectedBreakGoal)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tbreak_start_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            ) {
                                Text(stringResource(id = R.string.tbreak_start))
                            }
                        } else {
                            OutlinedButton(
                                onClick = onEndTBreak,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tbreak_end_button")
                            ) {
                                Text(stringResource(id = R.string.tbreak_end))
                            }
                        }
                    }
                }
            }

            // Strain Type Balance Donut Ring
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.insights_type_balance),
                            style = MaterialTheme.typography.titleMedium
                        )
                        StrainBalanceDonut(
                            typeCounts = insights.typeCounts,
                            totalSessions = insights.totalSessions
                        )
                    }
                }
            }

            // Top Effects & Moods
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.insights_top_effects),
                            style = MaterialTheme.typography.titleMedium
                        )
                        HorizontalMetricBars(
                            items = insights.topEffects,
                            barColor = MaterialTheme.colorScheme.primary,
                            emptyText = "Log effects on your sessions to see your top moods."
                        )
                    }
                }
            }

            // Top Terpenes
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.insights_top_terpenes),
                            style = MaterialTheme.typography.titleMedium
                        )
                        HorizontalMetricBars(
                            items = insights.topTerpenes,
                            barColor = MaterialTheme.colorScheme.tertiary,
                            emptyText = "Tag terpenes when logging to uncover which profiles suit you best."
                        )
                    }
                }
            }

            // Method Breakdown
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Preferred Methods",
                            style = MaterialTheme.typography.titleMedium
                        )
                        HorizontalMetricBars(
                            items = insights.methodBreakdown,
                            barColor = EucalyptusSecondary,
                            emptyText = "Your method distribution will appear after your first entry."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightMetricTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = valueColor,
                maxLines = 1
            )
        }
    }
}
