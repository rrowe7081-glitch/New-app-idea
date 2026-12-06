package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BotanicalCatalog
import com.example.data.StashStrain
import com.example.data.StrainType
import com.example.ui.components.StrainTypePill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.LogFormSeed
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StashScreen(
    stashState: UiState<List<StashStrain>>,
    isSaving: Boolean,
    onToggleFavorite: (StashStrain) -> Unit,
    onToggleInStock: (StashStrain) -> Unit,
    onQuickLog: (LogFormSeed) -> Unit,
    onSaveStrain: (
        editingId: String?,
        name: String,
        strainType: StrainType,
        thcPercent: Double,
        cbdPercent: Double,
        terpenes: List<String>,
        aromas: List<String>,
        favorite: Boolean,
        inStock: Boolean,
        notes: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteStrain: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var editingStrain by remember { mutableStateOf<StashStrain?>(null) }
    var pendingDelete by remember { mutableStateOf<StashStrain?>(null) }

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
                val stockCount = (stashState as? UiState.Success)?.data?.count { it.inStock } ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$stockCount in stock",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = {
                            editingStrain = null
                            showEditSheet = true
                        },
                        modifier = Modifier.testTag("stash_add_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(id = R.string.stash_add))
                    }
                }
            }

            when (stashState) {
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
                                text = stashState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val strains = stashState.data.sortedWith(
                        compareByDescending<StashStrain> { it.inStock }.thenByDescending { it.favorite }
                    )
                    if (strains.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.stash_empty_title),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(id = R.string.stash_empty_body),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            editingStrain = null
                                            showEditSheet = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text(stringResource(id = R.string.stash_add))
                                    }
                                }
                            }
                        }
                    } else {
                        items(strains, key = { it.id }) { strain ->
                            StashStrainCard(
                                strain = strain,
                                onToggleFavorite = { onToggleFavorite(strain) },
                                onToggleInStock = { onToggleInStock(strain) },
                                onQuickLog = {
                                    onQuickLog(
                                        LogFormSeed(
                                            prefillName = strain.name,
                                            prefillType = StrainType.fromRaw(strain.strainType),
                                            prefillThc = if (strain.thcPercent > 0.0) strain.thcPercent.toString() else "",
                                            prefillCbd = if (strain.cbdPercent > 0.0) strain.cbdPercent.toString() else "",
                                            prefillTerpenes = strain.terpenes.toSet(),
                                            prefillAromas = strain.aromas.toSet()
                                        )
                                    )
                                },
                                onEdit = {
                                    editingStrain = strain
                                    showEditSheet = true
                                },
                                onDelete = { pendingDelete = strain }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        StashEditSheet(
            editing = editingStrain,
            isSaving = isSaving,
            onDismiss = { showEditSheet = false },
            onSave = { id, name, type, thc, cbd, terps, aromas, fav, stock, notes ->
                onSaveStrain(id, name, type, thc, cbd, terps, aromas, fav, stock, notes) {
                    showEditSheet = false
                }
            }
        )
    }

    pendingDelete?.let { strain ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove ${strain.name}?") },
            text = { Text("This removes the strain from your personal stash shelf.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteStrain(strain.id)
                        pendingDelete = null
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(id = R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StashStrainCard(
    strain: StashStrain,
    onToggleFavorite: () -> Unit,
    onToggleInStock: () -> Unit,
    onQuickLog: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val type = StrainType.fromRaw(strain.strainType)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stash_card_${strain.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strain.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (strain.inStock) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val potency = buildList {
                        if (strain.thcPercent > 0.0) add("THC ${strain.thcPercent}%")
                        if (strain.cbdPercent > 0.0) add("CBD ${strain.cbdPercent}%")
                        add(if (strain.inStock) "In Stash" else "Out of Stock")
                    }.joinToString(" • ")
                    Text(
                        text = potency,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (strain.favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Toggle favorite",
                        tint = if (strain.favorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StrainTypePill(type = type)
            }

            if (strain.terpenes.isNotEmpty() || strain.aromas.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    strain.terpenes.forEach { MetadataMiniChip(it) }
                    strain.aromas.forEach { MetadataMiniChip(it) }
                }
            }

            if (strain.notes.isNotBlank()) {
                Text(
                    text = strain.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onToggleInStock) {
                        Text(if (strain.inStock) "Mark Empty" else "Restock")
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                        Icon(imageVector = Icons.Rounded.Edit, contentDescription = stringResource(id = R.string.action_edit))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(id = R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onQuickLog,
                    modifier = Modifier.testTag("stash_quicklog_${strain.id}")
                ) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(id = R.string.action_log_sesh))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun StashEditSheet(
    editing: StashStrain?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        type: StrainType,
        thc: Double,
        cbd: Double,
        terpenes: List<String>,
        aromas: List<String>,
        favorite: Boolean,
        inStock: Boolean,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var type by remember(editing) { mutableStateOf(if (editing != null) StrainType.fromRaw(editing.strainType) else StrainType.HYBRID) }
    var thcText by remember(editing) { mutableStateOf(if (editing != null && editing.thcPercent > 0.0) editing.thcPercent.toString() else "") }
    var cbdText by remember(editing) { mutableStateOf(if (editing != null && editing.cbdPercent > 0.0) editing.cbdPercent.toString() else "") }
    var terpenes by remember(editing) { mutableStateOf(editing?.terpenes?.toSet() ?: emptySet()) }
    var aromas by remember(editing) { mutableStateOf(editing?.aromas?.toSet() ?: emptySet()) }
    var favorite by remember(editing) { mutableStateOf(editing?.favorite ?: false) }
    var inStock by remember(editing) { mutableStateOf(editing?.inStock ?: true) }
    var notes by remember(editing) { mutableStateOf(editing?.notes ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editing == null) "Add to Stash" else "Edit Strain",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) { name = it; nameError = null } },
                label = { Text(stringResource(id = R.string.label_strain_name)) },
                isError = nameError != null,
                supportingText = nameError?.let { msg -> { Text(msg) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stash_name_input")
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StrainType.entries.forEach { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(t.label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

            Text(
                text = stringResource(id = R.string.label_terpenes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotanicalCatalog.defaultTerpenes.forEach { terp ->
                    FilterChip(
                        selected = terp in terpenes,
                        onClick = { terpenes = if (terp in terpenes) terpenes - terp else terpenes + terp },
                        label = { Text(terp) }
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.label_aromas),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotanicalCatalog.defaultAromas.forEach { aroma ->
                    FilterChip(
                        selected = aroma in aromas,
                        onClick = { aromas = if (aroma in aromas) aromas - aroma else aromas + aroma },
                        label = { Text(aroma) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pin as Favorite", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = favorite, onCheckedChange = { favorite = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Currently In Stock", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = inStock, onCheckedChange = { inStock = it })
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 500) notes = it },
                label = { Text(stringResource(id = R.string.label_notes)) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            val missingMsg = stringResource(id = R.string.error_strain_required)
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        nameError = missingMsg
                        return@Button
                    }
                    onSave(
                        editing?.id,
                        trimmed,
                        type,
                        thcText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0,
                        cbdText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0,
                        terpenes.toList(),
                        aromas.toList(),
                        favorite,
                        inStock,
                        notes
                    )
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(bottom = 12.dp)
                    .testTag("stash_save_button"),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(if (editing == null) "Save to Stash" else "Update Strain")
            }
        }
    }
}
