package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.SmokeSpot
import com.example.ui.components.CameraTargetCommand
import com.example.ui.components.GpsTrackStatus
import com.example.ui.components.LiveGpsLocationEffect
import com.example.ui.components.LiveGpsPoint
import com.example.ui.components.SmokeSpotOsmMapCard
import com.example.ui.components.formatDistanceLabel
import com.example.ui.components.requestSingleFreshLocation
import com.example.ui.components.reverseGeocodeSpotLabel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.LogFormSeed
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch
import java.util.Locale

private enum class PinSourceLabel { LIVE_GPS, MAP_TAP, MANUAL }

@Composable
fun SmokeSpotsScreen(
    spotsState: UiState<List<SmokeSpot>>,
    isSaving: Boolean,
    onSaveSpot: (name: String, lat: Double, lng: Double, notes: String, onDone: () -> Unit) -> Unit,
    onDeleteSpot: (String) -> Unit,
    onLogAtSpot: (LogFormSeed) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var didAutoPromptPermission by rememberSaveable { mutableStateOf(false) }
    var pendingPinAfterGrant by remember { mutableStateOf(false) }

    var gpsRefreshNonce by remember { mutableIntStateOf(0) }
    var liveLocation by remember { mutableStateOf<LiveGpsPoint?>(null) }
    var gpsStatus by remember {
        mutableStateOf<GpsTrackStatus>(
            if (hasLocationPermission) GpsTrackStatus.Locating else GpsTrackStatus.PermissionNeeded
        )
    }
    var isFetchingSinglePin by remember { mutableStateOf(false) }

    var shouldAutoFollow by remember { mutableStateOf(true) }
    var cameraCmdCounter by remember { mutableIntStateOf(0) }
    var cameraCommand by remember { mutableStateOf<CameraTargetCommand?>(null) }

    fun moveCamera(lat: Double, lng: Double, zoom: Double = 15.8) {
        cameraCmdCounter += 1
        cameraCommand = CameraTargetCommand(cameraCmdCounter, lat, lng, zoom)
    }

    var selectedSpotId by remember { mutableStateOf<String?>(null) }
    var draftPin by remember { mutableStateOf<LiveGpsPoint?>(null) }
    var draftPlaceLabel by remember { mutableStateOf<String?>(null) }

    // Save Spot Dialog State
    var showPinDialog by remember { mutableStateOf(false) }
    var pinSource by remember { mutableStateOf(PinSourceLabel.LIVE_GPS) }
    var spotName by remember { mutableStateOf("") }
    var spotNotes by remember { mutableStateOf("") }
    var latText by remember { mutableStateOf("") }
    var lngText by remember { mutableStateOf("") }
    var dialogPlaceHint by remember { mutableStateOf<String?>(null) }
    var showManualCoords by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var spotToDelete by remember { mutableStateOf<SmokeSpot?>(null) }

    fun openSaveDialogFor(point: LiveGpsPoint?, source: PinSourceLabel, preResolvedLabel: String? = null) {
        pinSource = source
        spotName = ""
        spotNotes = ""
        formError = null
        dialogPlaceHint = preResolvedLabel
        if (point != null) {
            latText = String.format(Locale.US, "%.5f", point.latitude)
            lngText = String.format(Locale.US, "%.5f", point.longitude)
            showManualCoords = false
            if (preResolvedLabel == null) {
                scope.launch {
                    dialogPlaceHint = reverseGeocodeSpotLabel(context, point.latitude, point.longitude)
                }
            }
        } else {
            latText = ""
            lngText = ""
            showManualCoords = true
        }
        showPinDialog = true
    }

    fun triggerPinAtCurrentLocation() {
        val current = liveLocation
        if (current != null) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            draftPin = null
            draftPlaceLabel = null
            moveCamera(current.latitude, current.longitude, 16.0)
            openSaveDialogFor(current, PinSourceLabel.LIVE_GPS)
            return
        }
        isFetchingSinglePin = true
        gpsStatus = GpsTrackStatus.Locating
        requestSingleFreshLocation(context) { fresh ->
            isFetchingSinglePin = false
            if (fresh != null) {
                liveLocation = fresh
                gpsStatus = GpsTrackStatus.Tracking(fresh.accuracyMeters.toInt().coerceAtLeast(1))
                moveCamera(fresh.latitude, fresh.longitude, 16.0)
                openSaveDialogFor(fresh, PinSourceLabel.LIVE_GPS)
            } else {
                gpsStatus = GpsTrackStatus.Unavailable
                formError = null
                openSaveDialogFor(null, PinSourceLabel.MANUAL)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            shouldAutoFollow = true
            gpsRefreshNonce += 1
            if (pendingPinAfterGrant) {
                pendingPinAfterGrant = false
                triggerPinAtCurrentLocation()
            }
        } else {
            gpsStatus = GpsTrackStatus.PermissionNeeded
            if (pendingPinAfterGrant) {
                pendingPinAfterGrant = false
            }
        }
    }

    val requestLocationPermission: (pinAfter: Boolean) -> Unit = { pinAfter ->
        pendingPinAfterGrant = pinAfter
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Automatically request foreground location once on first visit so GPS tracks right away
    LaunchedEffect(Unit) {
        if (!hasLocationPermission && !didAutoPromptPermission) {
            didAutoPromptPermission = true
            requestLocationPermission(false)
        }
    }

    // Continuous foreground live GPS tracking while Smoke Spots is open
    LiveGpsLocationEffect(
        hasPermission = hasLocationPermission,
        refreshNonce = gpsRefreshNonce,
        onLocationUpdate = { pt ->
            val wasNull = liveLocation == null
            liveLocation = pt
            if (shouldAutoFollow && (wasNull || cameraCommand == null)) {
                moveCamera(pt.latitude, pt.longitude, 15.5)
            }
        },
        onStatusChange = { status ->
            gpsStatus = status
        }
    )

    // Reverse-geocode tapped map draft pin asynchronously
    LaunchedEffect(draftPin?.latitude, draftPin?.longitude) {
        val pin = draftPin
        draftPlaceLabel = if (pin != null) {
            reverseGeocodeSpotLabel(context, pin.latitude, pin.longitude)
        } else {
            null
        }
    }

    val openInMaps: (Double, Double, String) -> Unit = { lat, lng, label ->
        val encoded = Uri.encode(label.ifBlank { "Smoke Spot" })
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encoded)")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }.onFailure {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }

    val spots = (spotsState as? UiState.Success)?.data ?: emptyList()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live interactive OpenStreetMap card (free, keyless)
            item {
                SmokeSpotOsmMapCard(
                    spots = spots,
                    selectedSpotId = selectedSpotId,
                    liveLocation = liveLocation,
                    gpsStatus = gpsStatus,
                    draftPin = draftPin,
                    draftPlaceLabel = draftPlaceLabel,
                    cameraCommand = cameraCommand,
                    onMapTap = { lat, lng ->
                        shouldAutoFollow = false
                        selectedSpotId = null
                        draftPin = LiveGpsPoint(lat, lng)
                    },
                    onSelectSpot = { sp ->
                        shouldAutoFollow = false
                        draftPin = null
                        selectedSpotId = sp.id
                        moveCamera(sp.latitude, sp.longitude, 16.0)
                    },
                    onUserManualPan = {
                        shouldAutoFollow = false
                    },
                    onRecenterClicked = {
                        if (!hasLocationPermission) {
                            requestLocationPermission(false)
                        } else if (liveLocation != null) {
                            shouldAutoFollow = true
                            val pt = liveLocation!!
                            moveCamera(pt.latitude, pt.longitude, 16.0)
                        } else {
                            shouldAutoFollow = true
                            gpsRefreshNonce += 1
                        }
                    },
                    onStatusPillClicked = {
                        if (!hasLocationPermission) {
                            requestLocationPermission(false)
                        } else {
                            shouldAutoFollow = true
                            gpsRefreshNonce += 1
                            liveLocation?.let { moveCamera(it.latitude, it.longitude, 15.8) }
                        }
                    },
                    onConfirmDraftPin = {
                        val pin = draftPin ?: return@SmokeSpotOsmMapCard
                        openSaveDialogFor(pin, PinSourceLabel.MAP_TAP, draftPlaceLabel)
                    },
                    onDismissDraftPin = {
                        draftPin = null
                        draftPlaceLabel = null
                    },
                    mapHeight = 350.dp
                )
            }

            // Primary action bar: One-tap Pin Here at live GPS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            if (hasLocationPermission) {
                                triggerPinAtCurrentLocation()
                            } else {
                                requestLocationPermission(true)
                            }
                        },
                        enabled = !isFetchingSinglePin && !isSaving,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("spots_pin_gps_button")
                    ) {
                        if (isFetchingSinglePin) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.size(8.dp))
                            Text("Finding your location…")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = if (hasLocationPermission) {
                                    "Pin Here (My Location)"
                                } else {
                                    "Allow GPS & Pin Here"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Or tap anywhere on the map above to drop a pin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Saved spots section header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Saved Smoke Spots (${spots.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = { openSaveDialogFor(liveLocation, PinSourceLabel.MANUAL) },
                        modifier = Modifier.testTag("spots_add_more_button")
                    ) {
                        Text("More", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            when (spotsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = spotsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (spots.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = "No smoke spots saved yet",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Tap Pin Here to save your current spot, or tap any park, lookout, or patio on the map.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(spots, key = { it.id }) { spot ->
                            val isSelected = spot.id == selectedSpotId
                            val distanceText = remember(liveLocation, spot.latitude, spot.longitude) {
                                liveLocation?.let { formatDistanceLabel(it, spot.latitude, spot.longitude) }
                            }
                            SmokeSpotListCard(
                                spot = spot,
                                isSelected = isSelected,
                                distanceLabel = distanceText,
                                onSelect = {
                                    shouldAutoFollow = false
                                    draftPin = null
                                    selectedSpotId = spot.id
                                    moveCamera(spot.latitude, spot.longitude, 16.2)
                                },
                                onLogHere = {
                                    onLogAtSpot(
                                        LogFormSeed(
                                            prefillSpotId = spot.id,
                                            prefillSpotName = spot.name
                                        )
                                    )
                                },
                                onOpenMaps = {
                                    openInMaps(spot.latitude, spot.longitude, spot.name)
                                },
                                onDelete = { spotToDelete = spot }
                            )
                        }
                    }
                }
            }
        }
    }

    // Streamlined Save Spot Dialog (manual lat/lng collapsed under "More")
    if (showPinDialog) {
        SaveSmokeSpotDialog(
            pinSource = pinSource,
            placeHint = dialogPlaceHint,
            liveLocation = liveLocation,
            spotName = spotName,
            onSpotNameChange = { spotName = it; formError = null },
            spotNotes = spotNotes,
            onSpotNotesChange = { spotNotes = it },
            latText = latText,
            onLatChange = { latText = it; formError = null },
            lngText = lngText,
            onLngChange = { lngText = it; formError = null },
            showManualCoords = showManualCoords,
            onToggleManualCoords = { showManualCoords = !showManualCoords },
            onUseLiveGps = {
                liveLocation?.let { pt ->
                    latText = String.format(Locale.US, "%.5f", pt.latitude)
                    lngText = String.format(Locale.US, "%.5f", pt.longitude)
                    pinSource = PinSourceLabel.LIVE_GPS
                    formError = null
                    scope.launch {
                        dialogPlaceHint = reverseGeocodeSpotLabel(context, pt.latitude, pt.longitude)
                    }
                }
            },
            formError = formError,
            isSaving = isSaving,
            onDismiss = { if (!isSaving) showPinDialog = false },
            onSave = {
                val trimmedName = spotName.trim()
                val lat = latText.trim().toDoubleOrNull()
                val lng = lngText.trim().toDoubleOrNull()
                when {
                    trimmedName.isEmpty() -> formError = "Give this spot a name."
                    lat == null || lat !in -90.0..90.0 -> {
                        showManualCoords = true
                        formError = "Valid latitude (-90 to 90) needed — try tapping the map or using GPS."
                    }
                    lng == null || lng !in -180.0..180.0 -> {
                        showManualCoords = true
                        formError = "Valid longitude (-180 to 180) needed — try tapping the map or using GPS."
                    }
                    else -> {
                        onSaveSpot(trimmedName, lat, lng, spotNotes.trim()) {
                            showPinDialog = false
                            draftPin = null
                            draftPlaceLabel = null
                            moveCamera(lat, lng, 16.0)
                        }
                    }
                }
            }
        )
    }

    spotToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { spotToDelete = null },
            title = { Text("Delete spot?") },
            text = { Text("Remove \"${target.name}\" from your saved smoke spots?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSpot(target.id)
                        if (selectedSpotId == target.id) selectedSpotId = null
                        spotToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { spotToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SmokeSpotListCard(
    spot: SmokeSpot,
    isSelected: Boolean,
    distanceLabel: String?,
    onSelect: () -> Unit,
    onLogHere: () -> Unit,
    onOpenMaps: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.4.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onSelect)
            .testTag("smoke_spot_card_${spot.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = (if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                        .copy(alpha = 0.16f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spot.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (distanceLabel != null) {
                                append(distanceLabel)
                                append("  •  ")
                            }
                            append(String.format(Locale.US, "%.4f, %.4f", spot.latitude, spot.longitude))
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp).testTag("delete_spot_${spot.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${spot.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (spot.notes.isNotBlank()) {
                Text(
                    text = spot.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onLogHere,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f).testTag("log_at_spot_${spot.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(5.dp))
                    Text("Log Here", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onOpenMaps,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f).testTag("open_maps_spot_${spot.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.size(5.dp))
                    Text("Directions", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun SaveSmokeSpotDialog(
    pinSource: PinSourceLabel,
    placeHint: String?,
    liveLocation: LiveGpsPoint?,
    spotName: String,
    onSpotNameChange: (String) -> Unit,
    spotNotes: String,
    onSpotNotesChange: (String) -> Unit,
    latText: String,
    onLatChange: (String) -> Unit,
    lngText: String,
    onLngChange: (String) -> Unit,
    showManualCoords: Boolean,
    onToggleManualCoords: () -> Unit,
    onUseLiveGps: () -> Unit,
    formError: String?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Smoke Spot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val hasCoords = latText.toDoubleOrNull() != null && lngText.toDoubleOrNull() != null
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (pinSource == PinSourceLabel.LIVE_GPS) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    !hasCoords -> "No GPS fix yet — enter coordinates below"
                                    pinSource == PinSourceLabel.LIVE_GPS -> "Using your live GPS location"
                                    pinSource == PinSourceLabel.MAP_TAP -> "Pinned from map"
                                    else -> "Custom coordinates"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (placeHint != null) {
                                Text(
                                    text = "Near $placeHint",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = spotName,
                    onValueChange = onSpotNameChange,
                    label = { Text("Spot Name") },
                    placeholder = { Text(placeHint ?: "Sunset Ridge, Back Patio…") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth().testTag("spot_name_input")
                )

                if (placeHint != null && spotName.isBlank()) {
                    TextButton(
                        onClick = { onSpotNameChange(placeHint) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Text("Use \"$placeHint\"", style = MaterialTheme.typography.labelMedium)
                    }
                }

                OutlinedTextField(
                    value = spotNotes,
                    onValueChange = onSpotNotesChange,
                    label = { Text("Notes / Vibe (optional)") },
                    placeholder = { Text("Quiet bench, great sunset view…") },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth().testTag("spot_notes_input")
                )

                // Optional manual coordinates hidden under expandable "More"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleManualCoords)
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("spot_more_coords_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "More (edit coordinates)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = if (showManualCoords) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showManualCoords) "Hide coordinates" else "Show coordinates",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(visible = showManualCoords) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = latText,
                                onValueChange = onLatChange,
                                label = { Text("Latitude") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("spot_lat_input")
                            )
                            OutlinedTextField(
                                value = lngText,
                                onValueChange = onLngChange,
                                label = { Text("Longitude") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("spot_lng_input")
                            )
                        }
                        if (liveLocation != null) {
                            TextButton(
                                onClick = onUseLiveGps,
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.size(5.dp))
                                Text("Fill from my live GPS", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                if (formError != null) {
                    Text(
                        text = formError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !isSaving,
                modifier = Modifier.testTag("spot_save_confirm_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel")
            }
        }
    )
}
