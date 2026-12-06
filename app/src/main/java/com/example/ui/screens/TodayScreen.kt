package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CuratedDailyStrain
import com.example.data.SessionEntry
import com.example.data.StrainType
import com.example.ui.components.formatDuration
import com.example.ui.components.strainTypeColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.LiveTimerState
import com.example.ui.viewmodel.LogFormSeed
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    strainOfTheDay: CuratedDailyStrain,
    liveTimer: LiveTimerState,
    sessionsState: UiState<List<SessionEntry>>,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onIncrementHit: () -> Unit,
    onDecrementHit: () -> Unit,
    onAddMoment: (String) -> Unit,
    onRemoveMoment: (Int) -> Unit,
    onOpenLogForm: (LogFormSeed) -> Unit,
    onOpenJournal: () -> Unit,
    onSelectEntry: (SessionEntry) -> Unit,
    onOpenDailySlide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayDateLabel = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }
    var showMomentDialog by remember { mutableStateOf(false) }
    var momentInput by remember { mutableStateOf("") }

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
            // 1. Minimal Date & Reopen Daily Spotlight Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = todayDateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        onClick = onOpenDailySlide,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.testTag("reopen_daily_slide_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(7.dp),
                                shape = CircleShape,
                                color = strainTypeColor(strainOfTheDay.type)
                            ) {}
                            Text(
                                text = "Daily · ${strainOfTheDay.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Minimal Live Sesh Timer, Hit Tracker & Moment Highlight Bar
            item {
                val hasActiveData = liveTimer.elapsedSeconds > 0 || liveTimer.hitCount > 0 || liveTimer.moments.isNotEmpty()
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = formatDuration(liveTimer.elapsedSeconds),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 26.sp
                                    ),
                                    color = if (liveTimer.isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("live_timer_display")
                                )
                                Text(
                                    text = "${liveTimer.hitCount} ${if (liveTimer.hitCount == 1L) "hit" else "hits"}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.testTag("live_hit_display")
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (liveTimer.hitCount > 0L) {
                                    IconButton(
                                        onClick = onDecrementHit,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("hit_decrement_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Remove hit",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                FilledTonalButton(
                                    onClick = onIncrementHit,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("hit_add_button")
                                ) {
                                    Text(stringResource(id = R.string.hit_add_tap))
                                }

                                IconButton(
                                    onClick = { showMomentDialog = true },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("moment_add_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = stringResource(id = R.string.moment_add_tap),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                FilledTonalIconButton(
                                    onClick = onToggleTimer,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("timer_toggle_button"),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (liveTimer.isRunning) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (liveTimer.isRunning) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (liveTimer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (liveTimer.isRunning) stringResource(id = R.string.timer_pause) else stringResource(id = R.string.timer_start)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = liveTimer.moments.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                liveTimer.moments.forEachIndexed { idx, moment ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${formatDuration(moment.timestampSeconds)} · ${moment.note}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onRemoveMoment(idx) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove moment",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = hasActiveData) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onResetTimer,
                                    modifier = Modifier.testTag("timer_reset_button")
                                ) {
                                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text(stringResource(id = R.string.timer_reset))
                                }

                                FilledTonalButton(
                                    onClick = {
                                        onOpenLogForm(
                                            LogFormSeed(
                                                prefillDurationSeconds = liveTimer.elapsedSeconds,
                                                prefillHitCount = liveTimer.hitCount,
                                                prefillMoments = liveTimer.moments,
                                                clearTimerOnSave = true
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("timer_finish_log_button")
                                ) {
                                    Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text(stringResource(id = R.string.timer_finish_log))
                                }
                            }
                        }
                    }
                }
            }

            // 4. Recent Entries Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.recent_sessions_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onOpenJournal,
                        modifier = Modifier.testTag("today_see_all_button")
                    ) {
                        Text(stringResource(id = R.string.see_all))
                    }
                }
            }

            when (sessionsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = sessionsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                is UiState.Success -> {
                    val recent = sessionsState.data.take(5)
                    if (recent.isEmpty()) {
                        item {
                            EmptyJournalPromptCard(
                                onLogClick = { onOpenLogForm(LogFormSeed()) }
                            )
                        }
                    } else {
                        items(recent, key = { it.id }) { entry ->
                            SessionSummaryCard(
                                entry = entry,
                                onClick = { onSelectEntry(entry) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMomentDialog) {
        AlertDialog(
            onDismissRequest = { showMomentDialog = false },
            title = { Text(stringResource(id = R.string.moment_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Marked at ${formatDuration(liveTimer.elapsedSeconds)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = momentInput,
                        onValueChange = { if (it.length <= 160) momentInput = it },
                        placeholder = { Text(stringResource(id = R.string.moment_hint)) },
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("moment_note_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddMoment(momentInput)
                        momentInput = ""
                        showMomentDialog = false
                    },
                    enabled = momentInput.isNotBlank()
                ) {
                    Text("Save Moment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMomentDialog = false }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun MetadataMiniChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun SessionSummaryCard(
    entry: SessionEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val type = StrainType.fromRaw(entry.strainType)
    val feeling = entry.effectiveFeelingRating()
    val dateText = remember(entry.sessionTimestampMillis, entry.createdAt) {
        SimpleDateFormat("MMM d · h:mm a", Locale.getDefault())
            .format(java.util.Date(entry.effectiveTimestampMillis()))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("session_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(8.dp),
                        shape = CircleShape,
                        color = strainTypeColor(type)
                    ) {}
                    Text(
                        text = entry.strainName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (feeling != null) {
                    com.example.ui.components.SmileyFaceBadge(score = feeling)
                } else {
                    Text(
                        text = "${entry.rating}★",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Text(
                text = buildString {
                    append(type.label)
                    append(" · ")
                    append(entry.method)
                    if (entry.hitCount > 0L) {
                        append(" · ${entry.hitCount} hits")
                    }
                    if (entry.timeOfDay.isNotBlank()) {
                        append(" · ${entry.timeOfDay}")
                    } else if (entry.moodBefore > 0L && entry.moodAfter > 0L) {
                        val delta = entry.moodAfter - entry.moodBefore
                        val sign = if (delta >= 0) "+" else ""
                        append(" · Mood $sign$delta")
                    }
                    if (entry.spotName.isNotBlank()) {
                        append(" · ${entry.spotName}")
                    }
                    append(" · $dateText")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (entry.notes.isNotBlank()) {
                Text(
                    text = entry.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun EmptyJournalPromptCard(onLogClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.journal_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(id = R.string.journal_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            TextButton(
                onClick = onLogClick,
                modifier = Modifier.testTag("empty_journal_log_button")
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(id = R.string.action_log_sesh))
            }
        }
    }
}
