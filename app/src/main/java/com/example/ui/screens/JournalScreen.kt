package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SessionEntry
import com.example.data.StrainType
import com.example.ui.components.BotanicalRatingRow
import com.example.ui.components.ConsumptionCalendarSection
import com.example.ui.components.SmileyFaceBadge
import com.example.ui.components.StrainTypePill
import com.example.ui.components.formatDuration
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.DailyConsumptionSummary
import com.example.ui.viewmodel.LogFormSeed
import com.example.ui.viewmodel.StrainProfileSummary
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class JournalMode { TIMELINE, CALENDAR, BY_STRAIN }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    sessionsState: UiState<List<SessionEntry>>,
    filteredSessions: List<SessionEntry>,
    dailyConsumptionMap: Map<String, DailyConsumptionSummary>,
    strainProfiles: List<StrainProfileSummary>,
    searchQuery: String,
    selectedTypeFilter: StrainType?,
    onSearchQueryChange: (String) -> Unit,
    onSelectTypeFilter: (StrainType?) -> Unit,
    onSelectEntry: (SessionEntry) -> Unit,
    onOpenLogForm: (LogFormSeed) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by rememberSaveable { mutableStateOf(JournalMode.TIMELINE) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = mode == JournalMode.TIMELINE,
                        onClick = { mode = JournalMode.TIMELINE },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        modifier = Modifier.testTag("journal_mode_timeline")
                    ) {
                        Text(
                            text = stringResource(id = R.string.journal_view_timeline),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SegmentedButton(
                        selected = mode == JournalMode.CALENDAR,
                        onClick = { mode = JournalMode.CALENDAR },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        modifier = Modifier.testTag("journal_mode_calendar")
                    ) {
                        Text(
                            text = stringResource(id = R.string.journal_view_calendar),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SegmentedButton(
                        selected = mode == JournalMode.BY_STRAIN,
                        onClick = { mode = JournalMode.BY_STRAIN },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        modifier = Modifier.testTag("journal_mode_bystrain")
                    ) {
                        Text(
                            text = stringResource(id = R.string.journal_view_by_strain),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (mode != JournalMode.CALENDAR) {
                item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.journal_search_hint),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTypeFilter == null,
                        onClick = { onSelectTypeFilter(null) },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_all")
                    )
                    StrainType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedTypeFilter == type,
                            onClick = {
                                onSelectTypeFilter(if (selectedTypeFilter == type) null else type)
                            },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_${type.label.lowercase()}")
                        )
                    }
                }
            }
            }

            when (sessionsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = sessionsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (mode == JournalMode.CALENDAR) {
                        item {
                            ConsumptionCalendarSection(
                                dailyMap = dailyConsumptionMap,
                                onSelectEntry = onSelectEntry,
                                onLogForDateMillis = { dateMillis ->
                                    onOpenLogForm(
                                        LogFormSeed(prefillSessionTimestampMillis = dateMillis)
                                    )
                                }
                            )
                        }
                    } else if (sessionsState.data.isEmpty()) {
                        item {
                            EmptyJournalPromptCard(
                                onLogClick = { onOpenLogForm(LogFormSeed()) }
                            )
                        }
                    } else if (filteredSessions.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No entries match your search or strain filter.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else if (mode == JournalMode.TIMELINE) {
                        items(filteredSessions, key = { it.id }) { entry ->
                            SessionSummaryCard(
                                entry = entry,
                                onClick = { onSelectEntry(entry) }
                            )
                        }
                    } else {
                        items(strainProfiles, key = { it.strainName.lowercase() }) { profile ->
                            StrainProfileCard(
                                profile = profile,
                                onOpenLatest = { onSelectEntry(profile.entries.first()) },
                                onLogAgain = {
                                    onOpenLogForm(
                                        LogFormSeed(
                                            prefillName = profile.strainName,
                                            prefillType = profile.strainType,
                                            prefillTerpenes = profile.topTerpenes.toSet()
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StrainProfileCard(
    profile: StrainProfileSummary,
    onOpenLatest: () -> Unit,
    onLogAgain: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.strainName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("${profile.sessionCount} ")
                            append(if (profile.sessionCount == 1) "session" else "sessions")
                            append(" • Avg ${String.format(Locale.US, "%.1f", profile.averageRating)}★")
                            profile.averageMoodDelta?.let { delta ->
                                val sign = if (delta >= 0) "+" else ""
                                append(" • $sign${String.format(Locale.US, "%.1f", delta)} mood")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                StrainTypePill(type = profile.strainType)
            }

            if (profile.topEffects.isNotEmpty() || profile.topTerpenes.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetadataMiniChip(text = "Top: ${profile.favoriteMethod}")
                    profile.topEffects.forEach { MetadataMiniChip(it) }
                    profile.topTerpenes.forEach { MetadataMiniChip(it) }
                }
            }

            if (profile.latestNotes.isNotBlank()) {
                Text(
                    text = "\"${profile.latestNotes}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenLatest) {
                    Text("Latest entry")
                }
                FilledTonalButton(onClick = onLogAgain) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Log again")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SessionDetailSheet(
    entry: SessionEntry,
    onDismiss: () -> Unit,
    onEdit: (SessionEntry) -> Unit,
    onDelete: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val formattedDate = remember(entry.sessionTimestampMillis, entry.createdAt, entry.timeOfDay) {
        val base = SimpleDateFormat("EEEE, MMM d • h:mm a", Locale.getDefault())
            .format(Date(entry.effectiveTimestampMillis()))
        if (entry.timeOfDay.isNotBlank()) "$base (${entry.timeOfDay})" else base
    }
    val feeling = entry.effectiveFeelingRating()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.strainName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StrainTypePill(type = StrainType.fromRaw(entry.strainType))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BotanicalRatingRow(rating = entry.rating.toInt())
                if (feeling != null) {
                    SmileyFaceBadge(score = feeling, showLabel = true)
                }
            }

            // Potency, Hits, Spot, Mood & Method Metrics Row
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailMetric("Method", entry.method)
                    if (entry.timeOfDay.isNotBlank()) DetailMetric("Time of Day", entry.timeOfDay)
                    if (entry.hitCount > 0L) DetailMetric("Hits", "${entry.hitCount}", MaterialTheme.colorScheme.tertiary)
                    if (entry.durationSeconds > 0) DetailMetric("Duration", formatDuration(entry.durationSeconds))
                    if (entry.moodBefore > 0L && entry.moodAfter > 0L) {
                        val delta = entry.moodAfter - entry.moodBefore
                        val sign = if (delta >= 0) "+" else ""
                        val beforeLabel = com.example.data.BotanicalCatalog.moodLabels[entry.moodBefore.toInt()] ?: entry.moodBefore.toString()
                        val afterLabel = com.example.data.BotanicalCatalog.moodLabels[entry.moodAfter.toInt()] ?: entry.moodAfter.toString()
                        DetailMetric(
                            "Mood Shift",
                            "$beforeLabel → $afterLabel ($sign$delta)",
                            MaterialTheme.colorScheme.primary
                        )
                    }
                    if (entry.spotName.isNotBlank()) DetailMetric("Smoke Spot", entry.spotName)
                    if (entry.intention.isNotBlank()) DetailMetric("Intention", entry.intention)
                    if (entry.setting.isNotBlank()) DetailMetric("Setting", entry.setting)
                    if (entry.thcPercent > 0.0) DetailMetric("THC", "${entry.thcPercent}%")
                    if (entry.cbdPercent > 0.0) DetailMetric("CBD", "${entry.cbdPercent}%")
                    if (entry.dosage.isNotBlank()) DetailMetric("Dosage", entry.dosage)
                }
            }

            if (entry.moments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.label_session_moments),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            entry.moments.forEach { moment ->
                                Text(
                                    text = "${formatDuration(moment.timestampSeconds)} · ${moment.note}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (entry.effects.isNotEmpty()) {
                DetailChipSection(title = stringResource(id = R.string.label_effects), items = entry.effects)
            }
            if (entry.terpenes.isNotEmpty()) {
                DetailChipSection(title = stringResource(id = R.string.label_terpenes), items = entry.terpenes)
            }
            if (entry.aromas.isNotEmpty()) {
                DetailChipSection(title = stringResource(id = R.string.label_aromas), items = entry.aromas)
            }
            if (entry.sideEffects.isNotEmpty()) {
                DetailChipSection(title = stringResource(id = R.string.label_side_effects), items = entry.sideEffects)
            }

            if (entry.notes.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.label_notes),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = entry.notes,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_delete_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                ) {
                    Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(id = R.string.action_delete))
                }
                OutlinedButton(
                    onClick = { onEdit(entry) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_edit_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(id = R.string.action_edit))
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(id = R.string.delete_confirm_title)) },
            text = { Text(stringResource(id = R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(entry.id)
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailMetric(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = valueColor
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailChipSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                MetadataMiniChip(text = item)
            }
        }
    }
}
