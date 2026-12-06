package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BotanicalCatalog
import com.example.data.ConsumptionMethod
import com.example.data.RealStrainCatalog
import com.example.data.SessionMoment
import com.example.data.SmokeSpot
import com.example.data.StashStrain
import com.example.data.StrainType
import com.example.data.TimeOfDaySlot
import com.example.ui.components.SmileyFeelingScale
import com.example.ui.components.formatDuration
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.LogFormSeed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogSessionSheet(
    seed: LogFormSeed,
    stashList: List<StashStrain>,
    spotsList: List<SmokeSpot>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        editingId: String?,
        strainName: String,
        strainType: StrainType,
        method: ConsumptionMethod,
        thcPercent: Double,
        cbdPercent: Double,
        dosage: String,
        intention: String,
        setting: String,
        moodBefore: Int,
        moodAfter: Int,
        feelingRating: Int,
        timeOfDay: String,
        sessionTimestampMillis: Long,
        hitCount: Long,
        moments: List<SessionMoment>,
        spotId: String,
        spotName: String,
        terpenes: List<String>,
        aromas: List<String>,
        effects: List<String>,
        sideEffects: List<String>,
        rating: Int,
        durationSeconds: Long,
        notes: String,
        clearTimerAfter: Boolean
    ) -> Unit
) {
    val editing = seed.editingEntry
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialTimestamp = remember(seed) {
        when {
            editing != null -> editing.effectiveTimestampMillis()
            seed.prefillSessionTimestampMillis > 0L -> seed.prefillSessionTimestampMillis
            else -> System.currentTimeMillis()
        }
    }
    var sessionTimestampMillis by remember(seed) { mutableLongStateOf(initialTimestamp) }
    var timeOfDay by remember(seed) {
        mutableStateOf(
            when {
                editing != null && editing.timeOfDay.isNotBlank() -> editing.timeOfDay
                seed.prefillTimeOfDay.isNotBlank() -> seed.prefillTimeOfDay
                else -> {
                    val cal = Calendar.getInstance().apply { timeInMillis = initialTimestamp }
                    TimeOfDaySlot.fromHour(cal.get(Calendar.HOUR_OF_DAY)).label
                }
            }
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var strainName by remember(seed) { mutableStateOf(editing?.strainName ?: seed.prefillName) }
    var strainType by remember(seed) {
        mutableStateOf(
            if (editing != null) StrainType.fromRaw(editing.strainType) else seed.prefillType
        )
    }
    var method by remember(seed) {
        mutableStateOf(
            when {
                editing != null -> ConsumptionMethod.fromRaw(editing.method)
                seed.prefillMethod != null -> seed.prefillMethod
                else -> ConsumptionMethod.VAPE
            }
        )
    }
    var intention by remember(seed) { mutableStateOf(editing?.intention ?: seed.prefillIntention) }
    var setting by remember(seed) { mutableStateOf(editing?.setting ?: "") }
    val moodBefore = editing?.moodBefore?.toInt() ?: 0
    val moodAfter = editing?.moodAfter?.toInt() ?: 0
    var feelingRating by remember(seed) {
        mutableIntStateOf(
            when {
                editing != null && editing.feelingRating in 1L..10L -> editing.feelingRating.toInt()
                editing != null && editing.moodAfter in 1L..5L -> (editing.moodAfter.toInt() * 2).coerceIn(1, 10)
                else -> 7
            }
        )
    }
    var hitCount by remember(seed) { mutableLongStateOf(editing?.hitCount ?: seed.prefillHitCount) }
    var moments by remember(seed) { mutableStateOf(editing?.moments ?: seed.prefillMoments) }
    var selectedSpotId by remember(seed) { mutableStateOf(editing?.spotId ?: seed.prefillSpotId) }
    var selectedSpotName by remember(seed) { mutableStateOf(editing?.spotName ?: seed.prefillSpotName) }
    var thcText by remember(seed) {
        mutableStateOf(
            when {
                editing != null && editing.thcPercent > 0.0 -> editing.thcPercent.toString()
                seed.prefillThc.isNotBlank() -> seed.prefillThc
                else -> ""
            }
        )
    }
    var cbdText by remember(seed) {
        mutableStateOf(
            when {
                editing != null && editing.cbdPercent > 0.0 -> editing.cbdPercent.toString()
                seed.prefillCbd.isNotBlank() -> seed.prefillCbd
                else -> ""
            }
        )
    }
    var dosage by remember(seed) { mutableStateOf(editing?.dosage ?: "") }
    var selectedTerpenes by remember(seed) {
        mutableStateOf(editing?.terpenes?.toSet() ?: seed.prefillTerpenes)
    }
    var selectedAromas by remember(seed) {
        mutableStateOf(editing?.aromas?.toSet() ?: seed.prefillAromas)
    }
    var selectedEffects by remember(seed) {
        mutableStateOf(editing?.effects?.toSet() ?: seed.prefillEffects)
    }
    var selectedSideEffects by remember(seed) {
        mutableStateOf(editing?.sideEffects?.toSet() ?: emptySet())
    }
    var rating by remember(seed) { mutableIntStateOf(editing?.rating?.toInt() ?: 4) }
    val durationSeconds by remember(seed) {
        mutableLongStateOf(editing?.durationSeconds ?: seed.prefillDurationSeconds)
    }
    var notes by remember(seed) { mutableStateOf(editing?.notes ?: "") }
    var showAdvancedDetails by remember(seed) {
        mutableStateOf(
            (editing != null && (editing.thcPercent > 0.0 || editing.cbdPercent > 0.0 || editing.dosage.isNotBlank() || editing.terpenes.isNotEmpty() || editing.aromas.isNotEmpty() || editing.sideEffects.isNotEmpty() || editing.setting.isNotBlank() || editing.intention.isNotBlank())) ||
                seed.prefillThc.isNotBlank() || seed.prefillTerpenes.isNotEmpty()
        )
    }
    var showMomentDialog by remember { mutableStateOf(false) }
    var momentInput by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    val catalogSuggestions = remember(strainName) {
        val q = strainName.trim()
        if (q.length < 2) emptyList()
        else RealStrainCatalog.strains.filter {
            it.name.contains(q, ignoreCase = true) && !it.name.equals(q, ignoreCase = true)
        }.take(4)
    }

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
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (editing == null) {
                    stringResource(id = R.string.log_form_title_new)
                } else {
                    stringResource(id = R.string.log_form_title_edit)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Quick-Fill Stash Row
            if (editing == null && stashList.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.quick_fill_stash),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        stashList.filter { it.inStock }.ifEmpty { stashList }.forEach { strain ->
                            AssistChip(
                                onClick = {
                                    strainName = strain.name
                                    strainType = StrainType.fromRaw(strain.strainType)
                                    thcText = if (strain.thcPercent > 0.0) strain.thcPercent.toString() else ""
                                    cbdText = if (strain.cbdPercent > 0.0) strain.cbdPercent.toString() else ""
                                    selectedTerpenes = strain.terpenes.toSet()
                                    selectedAromas = strain.aromas.toSet()
                                    nameError = null
                                },
                                label = { Text(strain.name) },
                                modifier = Modifier.testTag("quickfill_${strain.id}")
                            )
                        }
                    }
                }
            }

            // Strain Name + Real Strain Autocomplete Suggestions
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = strainName,
                    onValueChange = {
                        if (it.length <= 80) {
                            strainName = it
                            nameError = null
                        }
                    },
                    label = { Text(stringResource(id = R.string.label_strain_name)) },
                    placeholder = { Text(stringResource(id = R.string.hint_strain_name)) },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_strain_name_input")
                )

                if (catalogSuggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        catalogSuggestions.forEach { match ->
                            AssistChip(
                                onClick = {
                                    strainName = match.name
                                    strainType = match.type
                                    selectedTerpenes = match.terpenes.toSet()
                                    selectedAromas = match.aromas.toSet()
                                    if (thcText.isBlank()) thcText = ((match.thcMin + match.thcMax) / 2).toString()
                                    nameError = null
                                },
                                label = { Text("${match.name} · ${match.type.label}") }
                            )
                        }
                    }
                }
            }

            // Strain Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.label_strain_type),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StrainType.entries.forEach { type ->
                        FilterChip(
                            selected = strainType == type,
                            onClick = { strainType = type },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("form_type_${type.label.lowercase()}")
                        )
                    }
                }
            }

            // Method
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.label_method),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConsumptionMethod.entries.forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("form_method_${m.label.lowercase()}")
                        )
                    }
                }
            }

            // Date & Time of Day Picker + Quick Preset Chips
            val dateLabel = remember(sessionTimestampMillis) {
                SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(sessionTimestampMillis))
            }
            val timeLabel = remember(sessionTimestampMillis) {
                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(sessionTimestampMillis))
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.label_time_of_day),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("form_date_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("form_time_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                maxLines = 1
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeOfDaySlot.entries.forEach { slot ->
                            val selected = timeOfDay.equals(slot.label, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    timeOfDay = slot.label
                                    val cal = Calendar.getInstance().apply {
                                        timeInMillis = sessionTimestampMillis
                                        set(Calendar.HOUR_OF_DAY, slot.defaultHour)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                    sessionTimestampMillis = cal.timeInMillis
                                },
                                label = { Text(slot.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("form_tod_${slot.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 1–10 Doctor's-Office Smiley Face Feeling Scale
            SmileyFeelingScale(
                selectedScore = feelingRating,
                onSelect = { feelingRating = it }
            )

            // Effects & Mood
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.label_effects),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BotanicalCatalog.defaultEffects.forEach { effect ->
                        val selected = effect in selectedEffects
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedEffects = if (selected) {
                                    selectedEffects - effect
                                } else if (selectedEffects.size < 10) {
                                    selectedEffects + effect
                                } else {
                                    selectedEffects
                                }
                            },
                            label = { Text(effect) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Rating & Hit Counter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(id = R.string.label_rating),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { rating = i },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("form_rating_$i")
                            ) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Filled.Spa else Icons.Outlined.Spa,
                                    contentDescription = "Rate $i of 5",
                                    tint = if (i <= rating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(id = R.string.hit_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { hitCount = (hitCount - 1L).coerceAtLeast(0L) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Remove, contentDescription = "Decrease hits")
                        }
                        Text(
                            text = "$hitCount",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        IconButton(
                            onClick = { hitCount = (hitCount + 1L).coerceAtMost(500L) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Increase hits")
                        }
                    }
                }
            }

            if (durationSeconds > 0L) {
                Text(
                    text = "Session timer: ${formatDuration(durationSeconds)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Smoke Spot Picker (only shown if spots exist)
            if (spotsList.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(id = R.string.label_smoke_spot),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spotsList.forEach { spot ->
                            val selected = selectedSpotId == spot.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) {
                                        selectedSpotId = ""
                                        selectedSpotName = ""
                                    } else {
                                        selectedSpotId = spot.id
                                        selectedSpotName = spot.name
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(spot.name) }
                            )
                        }
                    }
                }
            }

            // Session Moments
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.label_session_moments),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { showMomentDialog = true }) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Highlight")
                    }
                }
                moments.forEachIndexed { idx, moment ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatDuration(moment.timestampSeconds)} · ${moment.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { moments = moments.filterIndexed { i, _ -> i != idx } },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove moment",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Personal Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 1000) notes = it },
                label = { Text(stringResource(id = R.string.label_notes)) },
                placeholder = { Text(stringResource(id = R.string.hint_notes)) },
                minLines = 3,
                maxLines = 6,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_notes_input")
            )

            // Expandable More Details (Potency, Terpenes, Aromas, Intention, Setting, Side Effects)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "More details",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = { showAdvancedDetails = !showAdvancedDetails },
                            modifier = Modifier.testTag("form_toggle_advanced")
                        ) {
                            Text(if (showAdvancedDetails) "Hide" else "Potency, terpenes & more")
                            Icon(
                                imageVector = if (showAdvancedDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }
                    }

                    AnimatedVisibility(visible = showAdvancedDetails) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = thcText,
                                    onValueChange = { thcText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                                    label = { Text(stringResource(id = R.string.label_thc_percent)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = cbdText,
                                    onValueChange = { cbdText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                                    label = { Text(stringResource(id = R.string.label_cbd_percent)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = dosage,
                                onValueChange = { if (it.length <= 40) dosage = it },
                                label = { Text(stringResource(id = R.string.label_dosage)) },
                                placeholder = { Text(stringResource(id = R.string.hint_dosage)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = stringResource(id = R.string.label_intention),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BotanicalCatalog.defaultIntentions.forEach { item ->
                                    val selected = intention == item
                                    FilterChip(
                                        selected = selected,
                                        onClick = { intention = if (selected) "" else item },
                                        label = { Text(item) }
                                    )
                                }
                            }

                            Text(
                                text = stringResource(id = R.string.label_setting),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BotanicalCatalog.defaultSettings.forEach { item ->
                                    val selected = setting == item
                                    FilterChip(
                                        selected = selected,
                                        onClick = { setting = if (selected) "" else item },
                                        label = { Text(item) }
                                    )
                                }
                            }

                            Text(
                                text = stringResource(id = R.string.label_terpenes),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BotanicalCatalog.defaultTerpenes.forEach { terp ->
                                    val selected = terp in selectedTerpenes
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedTerpenes = if (selected) selectedTerpenes - terp else selectedTerpenes + terp
                                        },
                                        label = { Text(terp) }
                                    )
                                }
                            }

                            Text(
                                text = stringResource(id = R.string.label_aromas),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BotanicalCatalog.defaultAromas.forEach { aroma ->
                                    val selected = aroma in selectedAromas
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedAromas = if (selected) selectedAromas - aroma else selectedAromas + aroma
                                        },
                                        label = { Text(aroma) }
                                    )
                                }
                            }

                            Text(
                                text = stringResource(id = R.string.label_side_effects),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BotanicalCatalog.defaultSideEffects.forEach { side ->
                                    val selected = side in selectedSideEffects
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedSideEffects = if (selected) {
                                                selectedSideEffects - side
                                            } else if (selectedSideEffects.size < 6) {
                                                selectedSideEffects + side
                                            } else {
                                                selectedSideEffects
                                            }
                                        },
                                        label = { Text(side) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val missingNameMsg = stringResource(id = R.string.error_strain_required)
            Button(
                onClick = {
                    val trimmed = strainName.trim()
                    if (trimmed.isEmpty()) {
                        nameError = missingNameMsg
                        return@Button
                    }
                    val parsedThc = thcText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                    val parsedCbd = cbdText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                    onSave(
                        editing?.id,
                        trimmed,
                        strainType,
                        method,
                        parsedThc,
                        parsedCbd,
                        dosage,
                        intention,
                        setting,
                        moodBefore,
                        moodAfter,
                        feelingRating,
                        timeOfDay,
                        sessionTimestampMillis,
                        hitCount,
                        moments,
                        selectedSpotId,
                        selectedSpotName,
                        selectedTerpenes.toList(),
                        selectedAromas.toList(),
                        selectedEffects.toList(),
                        selectedSideEffects.toList(),
                        rating,
                        durationSeconds,
                        notes,
                        seed.clearTimerOnSave
                    )
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(bottom = 8.dp)
                    .testTag("form_save_button"),
                shape = RoundedCornerShape(28.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (editing == null) {
                            stringResource(id = R.string.action_save_entry)
                        } else {
                            stringResource(id = R.string.action_update_entry)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showMomentDialog) {
        AlertDialog(
            onDismissRequest = { showMomentDialog = false },
            title = { Text(stringResource(id = R.string.moment_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = momentInput,
                    onValueChange = { if (it.length <= 160) momentInput = it },
                    placeholder = { Text(stringResource(id = R.string.moment_hint)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = momentInput.trim()
                        if (trimmed.isNotEmpty() && moments.size < 20) {
                            moments = moments + SessionMoment(durationSeconds, trimmed)
                        }
                        momentInput = ""
                        showMomentDialog = false
                    },
                    enabled = momentInput.isNotBlank()
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMomentDialog = false }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        )
    }

    if (showDatePicker) {
        val localCal = remember(sessionTimestampMillis) {
            Calendar.getInstance().apply { timeInMillis = sessionTimestampMillis }
        }
        val initialUtcMillis = remember(sessionTimestampMillis) {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    localCal.get(Calendar.YEAR),
                    localCal.get(Calendar.MONTH),
                    localCal.get(Calendar.DAY_OF_MONTH)
                )
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedUtc ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = pickedUtc
                            }
                            val updated = Calendar.getInstance().apply {
                                timeInMillis = sessionTimestampMillis
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            sessionTimestampMillis = updated.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val cal = remember(sessionTimestampMillis) {
            Calendar.getInstance().apply { timeInMillis = sessionTimestampMillis }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE)
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = Calendar.getInstance().apply {
                            timeInMillis = sessionTimestampMillis
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        sessionTimestampMillis = updated.timeInMillis
                        timeOfDay = TimeOfDaySlot.fromHour(timePickerState.hour).label
                        showTimePicker = false
                    }
                ) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        )
    }
}
