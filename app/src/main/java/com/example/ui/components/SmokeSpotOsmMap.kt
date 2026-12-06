package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.util.LruCache
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.data.SmokeSpot
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Collections
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

data class LiveGpsPoint(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float = 0f
)

data class CameraTargetCommand(
    val id: Int,
    val latitude: Double,
    val longitude: Double,
    val zoom: Double = 15.5
)

sealed interface GpsTrackStatus {
    data object PermissionNeeded : GpsTrackStatus
    data object Locating : GpsTrackStatus
    data class Tracking(val accuracyMeters: Int) : GpsTrackStatus
    data object Unavailable : GpsTrackStatus
}

// ---------------------------------------------------------------------------
// Crash-proof OkHttp Slippy-Tile Cache (100% pure Kotlin, zero BroadcastReceiver)
// ---------------------------------------------------------------------------
private object OsmTileStore {
    private val memoryCache = LruCache<String, ImageBitmap>(110)
    private val inFlight = Collections.synchronizedSet(mutableSetOf<String>())
    @Volatile
    private var legacyCacheCleaned = false

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun getMemory(key: String): ImageBitmap? = memoryCache.get(key)

    private fun clearLegacyCartoCacheOnce(context: Context) {
        if (legacyCacheCleaned) return
        legacyCacheCleaned = true
        runCatching {
            val legacyDir = File(context.applicationContext.cacheDir, "osm_tiles")
            if (legacyDir.exists()) legacyDir.deleteRecursively()
        }
    }

    suspend fun loadTile(
        context: Context,
        z: Int,
        x: Int,
        y: Int
    ): ImageBitmap? {
        val key = "${z}_${x}_${y}"
        memoryCache.get(key)?.let { return it }
        if (!inFlight.add(key)) return null

        return try {
            withContext(Dispatchers.IO) {
                clearLegacyCartoCacheOnce(context)
                val cacheDir = File(context.applicationContext.cacheDir, "osm_tiles_v2").apply {
                    if (!exists()) mkdirs()
                }
                val file = File(cacheDir, "$key.png")

                // 1. Read from private disk cache if present and fresh
                if (file.exists() && file.length() > 100L) {
                    val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                    if (bmp != null) {
                        val img = bmp.asImageBitmap()
                        memoryCache.put(key, img)
                        return@withContext img
                    }
                }

                // 2. Fetch live keyless raster tiles (OpenStreetMap primary, OSM-FR & OpenTopoMap fallbacks)
                val userAgent = "TerpKit/${BuildConfig.VERSION_NAME} (Android; ${context.packageName})"
                val servers = buildList {
                    add("https://tile.openstreetmap.org/$z/$x/$y.png")
                    add("https://a.tile.openstreetmap.fr/osmfr/$z/$x/$y.png")
                    if (z <= 17) {
                        add("https://tile.opentopomap.org/$z/$x/$y.png")
                    }
                }
                for (url in servers) {
                    val bytes = runCatching {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", userAgent)
                            .header("Accept", "image/png,image/*;q=0.8")
                            .build()
                        client.newCall(req).execute().use { resp ->
                            val contentType = resp.header("Content-Type").orEmpty()
                            if (resp.isSuccessful && contentType.startsWith("image/", ignoreCase = true)) {
                                resp.body?.bytes()
                            } else {
                                null
                            }
                        }
                    }.getOrNull()

                    if (bytes != null && bytes.size > 100) {
                        val bmp = runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
                        if (bmp != null) {
                            runCatching { file.writeBytes(bytes) }
                            val img = bmp.asImageBitmap()
                            memoryCache.put(key, img)
                            return@withContext img
                        }
                    }
                }
                null
            }
        } finally {
            inFlight.remove(key)
        }
    }
}

// ---------------------------------------------------------------------------
// Web Mercator projection helpers
// ---------------------------------------------------------------------------
private const val TILE_PX = 256.0
private const val MIN_LAT = -85.0511
private const val MAX_LAT = 85.0511
private const val MIN_ZOOM = 2.5
private const val MAX_ZOOM = 18.5

private fun latLngToWorldPx(lat: Double, lng: Double, zoom: Double): Pair<Double, Double> {
    val clampedLat = lat.coerceIn(MIN_LAT, MAX_LAT)
    val scale = TILE_PX * 2.0.pow(zoom)
    val x = (lng + 180.0) / 360.0 * scale
    val rad = clampedLat * PI / 180.0
    val y = (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * scale
    return x to y
}

private fun worldPxToLatLng(worldX: Double, worldY: Double, zoom: Double): Pair<Double, Double> {
    val scale = TILE_PX * 2.0.pow(zoom)
    val lng = ((worldX / scale) * 360.0 - 180.0).let {
        var wrapped = it
        while (wrapped < -180.0) wrapped += 360.0
        while (wrapped > 180.0) wrapped -= 360.0
        wrapped
    }
    val n = PI - 2.0 * PI * (worldY / scale)
    val lat = (180.0 / PI * atan(sinh(n))).coerceIn(MIN_LAT, MAX_LAT)
    return lat to lng
}

private fun metersPerPixel(lat: Double, zoom: Double): Double {
    val cosLat = cos(lat.coerceIn(MIN_LAT, MAX_LAT) * PI / 180.0).coerceAtLeast(0.05)
    return 156543.03392 * cosLat / 2.0.pow(zoom)
}

// ---------------------------------------------------------------------------
// Crash-Proof Foreground Live GPS Tracker
// ---------------------------------------------------------------------------
@SuppressLint("MissingPermission")
@Composable
fun LiveGpsLocationEffect(
    hasPermission: Boolean,
    refreshNonce: Int,
    onLocationUpdate: (LiveGpsPoint) -> Unit,
    onStatusChange: (GpsTrackStatus) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnLocation by rememberUpdatedState(onLocationUpdate)
    val latestOnStatus by rememberUpdatedState(onStatusChange)

    DisposableEffect(hasPermission, refreshNonce, lifecycleOwner) {
        if (!hasPermission) {
            latestOnStatus(GpsTrackStatus.PermissionNeeded)
            return@DisposableEffect onDispose { }
        }

        val fusedClient = runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
        val cts = CancellationTokenSource()
        var receivedAnyFix = false

        fun publish(loc: Location) {
            if (loc.latitude.isNaN() || loc.longitude.isNaN()) return
            if (loc.latitude == 0.0 && loc.longitude == 0.0) return
            receivedAnyFix = true
            latestOnLocation(
                LiveGpsPoint(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    accuracyMeters = loc.accuracy.coerceAtLeast(0f)
                )
            )
            latestOnStatus(GpsTrackStatus.Tracking(loc.accuracy.roundToInt().coerceAtLeast(1)))
        }

        fun tryLocationManagerFallback() {
            val lm = runCatching {
                context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            }.getOrNull() ?: return
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            for (provider in providers) {
                val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                if (loc != null) {
                    publish(loc)
                    return
                }
            }
        }

        latestOnStatus(GpsTrackStatus.Locating)

        if (fusedClient == null) {
            tryLocationManagerFallback()
            if (!receivedAnyFix) latestOnStatus(GpsTrackStatus.Unavailable)
            return@DisposableEffect onDispose { cts.cancel() }
        }

        // 1. Instant cached fix
        runCatching {
            fusedClient.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) publish(loc) else tryLocationManagerFallback()
                }
                .addOnFailureListener { tryLocationManagerFallback() }
        }

        // 2. Active fresh high-accuracy fix for cold starts / emulators
        runCatching {
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        publish(loc)
                    } else if (!receivedAnyFix) {
                        tryLocationManagerFallback()
                        if (!receivedAnyFix) latestOnStatus(GpsTrackStatus.Unavailable)
                    }
                }
                .addOnFailureListener {
                    if (!receivedAnyFix) latestOnStatus(GpsTrackStatus.Unavailable)
                }
        }.onFailure {
            if (!receivedAnyFix) latestOnStatus(GpsTrackStatus.Unavailable)
        }

        // 3. Continuous foreground updates while screen is visible
        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 5_000L)
            .setMinUpdateIntervalMillis(2_500L)
            .setMinUpdateDistanceMeters(5f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::publish)
            }
        }

        fun startUpdates() {
            runCatching {
                fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
            }
        }

        fun stopUpdates() {
            runCatching { fusedClient.removeLocationUpdates(callback) }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> startUpdates()
                Lifecycle.Event.ON_PAUSE -> stopUpdates()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            startUpdates()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { cts.cancel() }
            stopUpdates()
        }
    }
}

@SuppressLint("MissingPermission")
fun requestSingleFreshLocation(
    context: Context,
    onResult: (LiveGpsPoint?) -> Unit
) {
    val fusedClient = runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
    if (fusedClient == null) {
        onResult(null)
        return
    }
    val cts = CancellationTokenSource()
    runCatching {
        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
            .addOnSuccessListener { fresh ->
                if (fresh != null) {
                    onResult(LiveGpsPoint(fresh.latitude, fresh.longitude, fresh.accuracy))
                } else {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last ->
                            onResult(last?.let { LiveGpsPoint(it.latitude, it.longitude, it.accuracy) })
                        }
                        .addOnFailureListener { onResult(null) }
                }
            }
            .addOnFailureListener { onResult(null) }
    }.onFailure { onResult(null) }
}

suspend fun reverseGeocodeSpotLabel(
    context: Context,
    latitude: Double,
    longitude: Double
): String? = withContext(Dispatchers.IO) {
    if (!runCatching { Geocoder.isPresent() }.getOrDefault(false)) return@withContext null
    runCatching {
        val geocoder = Geocoder(context, Locale.getDefault())
        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(latitude, longitude, 1) { list ->
                    if (cont.isActive) cont.resume(list.firstOrNull())
                }
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }
        address?.let { addr ->
            val primary = addr.featureName
                ?.takeIf { it.isNotBlank() && !it.all { ch -> ch.isDigit() || ch == '-' } }
                ?: addr.thoroughfare?.takeIf { it.isNotBlank() }
                ?: addr.subLocality?.takeIf { it.isNotBlank() }
            val city = addr.locality?.takeIf { it.isNotBlank() }
            listOfNotNull(primary, city).distinct().joinToString(", ").ifBlank { null }
        }
    }.getOrNull()
}

fun formatDistanceLabel(from: LiveGpsPoint, toLat: Double, toLng: Double): String {
    val results = FloatArray(1)
    Location.distanceBetween(from.latitude, from.longitude, toLat, toLng, results)
    val meters = results[0]
    val miles = meters / 1609.344f
    return when {
        meters < 300f -> "${meters.roundToInt().coerceAtLeast(1)} m away"
        miles < 10f -> String.format(Locale.US, "%.1f mi away", miles)
        else -> String.format(Locale.US, "%.0f mi away", miles)
    }
}

// ---------------------------------------------------------------------------
// 100% Native Jetpack Compose Interactive OpenStreetMap Card
// ---------------------------------------------------------------------------
@Composable
fun SmokeSpotOsmMapCard(
    spots: List<SmokeSpot>,
    selectedSpotId: String?,
    liveLocation: LiveGpsPoint?,
    gpsStatus: GpsTrackStatus,
    draftPin: LiveGpsPoint?,
    draftPlaceLabel: String?,
    cameraCommand: CameraTargetCommand?,
    onMapTap: (Double, Double) -> Unit,
    onSelectSpot: (SmokeSpot) -> Unit,
    onUserManualPan: () -> Unit,
    onRecenterClicked: () -> Unit,
    onStatusPillClicked: () -> Unit,
    onConfirmDraftPin: () -> Unit,
    onDismissDraftPin: () -> Unit,
    mapHeight: Dp = 350.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary

    // Map camera state (latitude, longitude, zoom)
    var centerLat by remember {
        mutableDoubleStateOf(
            liveLocation?.latitude ?: spots.firstOrNull()?.latitude ?: 39.8283
        )
    }
    var centerLng by remember {
        mutableDoubleStateOf(
            liveLocation?.longitude ?: spots.firstOrNull()?.longitude ?: -98.5795
        )
    }
    var zoom by remember {
        mutableDoubleStateOf(
            if (liveLocation != null || spots.isNotEmpty()) 14.5 else 3.8
        )
    }

    // Increment whenever a newly fetched tile finishes decoding to trigger clean Canvas redraw
    var tileVersion by remember { mutableIntStateOf(0) }

    // Smooth camera animation on command
    var lastAppliedCommandId by remember { mutableIntStateOf(-1) }
    LaunchedEffect(cameraCommand?.id) {
        val cmd = cameraCommand ?: return@LaunchedEffect
        if (cmd.id == lastAppliedCommandId) return@LaunchedEffect
        lastAppliedCommandId = cmd.id

        val startLat = centerLat
        val startLng = centerLng
        val startZoom = zoom
        val targetZoom = cmd.zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        val anim = Animatable(0f)
        anim.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing)) {
            val t = value.toDouble()
            centerLat = startLat + (cmd.latitude - startLat) * t
            centerLng = startLng + (cmd.longitude - startLng) * t
            zoom = startZoom + (targetZoom - startZoom) * t
        }
    }

    // Subtle pulsing live GPS ring
    val pulseTransition = rememberInfiniteTransition(label = "gps_dot_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val latestSpots by rememberUpdatedState(spots)
    val latestOnMapTap by rememberUpdatedState(onMapTap)
    val latestOnSelectSpot by rememberUpdatedState(onSelectSpot)
    val latestOnUserPan by rememberUpdatedState(onUserManualPan)

    val tileRenderScale = (density.density * 0.85f).coerceIn(1.0f, 2.2f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        color = Color(0xFFEBE6DB),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(mapHeight)
            .testTag("smoke_spots_osm_map")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFEBE6DB))
        ) {
            val viewportW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val viewportH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
            val intZoom = zoom.roundToInt().coerceIn(2, 18)
            val effectiveTileSize = (TILE_PX * 2.0.pow(zoom - intZoom) * tileRenderScale).toFloat()
            val maxTileIndex = (1 shl intZoom)

            val (centerWorldX, centerWorldY) = latLngToWorldPx(centerLat, centerLng, zoom)
            val worldToScreenScale = tileRenderScale.toDouble()

            // Determine visible tile coordinates & fetch any missing ones asynchronously
            val visibleTiles = remember(centerLat, centerLng, zoom, viewportW, viewportH) {
                val halfW = viewportW / (2.0 * worldToScreenScale)
                val halfH = viewportH / (2.0 * worldToScreenScale)
                val zoomScaleDiff = 2.0.pow(intZoom - zoom)
                val minTx = floor((centerWorldX - halfW) * zoomScaleDiff / TILE_PX).toInt() - 1
                val maxTx = floor((centerWorldX + halfW) * zoomScaleDiff / TILE_PX).toInt() + 1
                val minTy = floor((centerWorldY - halfH) * zoomScaleDiff / TILE_PX).toInt().coerceAtLeast(0)
                val maxTy = floor((centerWorldY + halfH) * zoomScaleDiff / TILE_PX).toInt().coerceAtMost(maxTileIndex - 1)
                buildList {
                    for (ty in minTy..maxTy) {
                        for (tx in minTx..maxTx) {
                            val wrappedX = ((tx % maxTileIndex) + maxTileIndex) % maxTileIndex
                            add(Triple(intZoom, tx, ty) to wrappedX)
                        }
                    }
                }
            }

            LaunchedEffect(visibleTiles) {
                visibleTiles.forEach { (coord, wrappedX) ->
                    val (tz, _, ty) = coord
                    val key = "${tz}_${wrappedX}_${ty}"
                    if (OsmTileStore.getMemory(key) == null) {
                        launch {
                            val loaded = OsmTileStore.loadTile(context, tz, wrappedX, ty)
                            if (loaded != null) tileVersion += 1
                        }
                    }
                }
            }

            // Native multi-touch pan + pinch-zoom + single-tap marker/pin drop
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(viewportW, viewportH) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            var totalMove = 0f
                            var multiTouchUsed = false
                            val downPos = firstDown.position

                            do {
                                val event = awaitPointerEvent()
                                val pointerCount = event.changes.count { it.pressed }
                                if (pointerCount > 1) multiTouchUsed = true

                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()

                                if (panChange != Offset.Zero || zoomChange != 1f) {
                                    totalMove += hypot(panChange.x, panChange.y)

                                    if (zoomChange != 1f && multiTouchUsed) {
                                        val centroid = event.calculateCentroid(useCurrent = true)
                                        val (cwX, cwY) = latLngToWorldPx(centerLat, centerLng, zoom)
                                        val beforeWorldX = cwX + (centroid.x - viewportW / 2.0) / worldToScreenScale
                                        val beforeWorldY = cwY + (centroid.y - viewportH / 2.0) / worldToScreenScale
                                        val (anchorLat, anchorLng) = worldPxToLatLng(beforeWorldX, beforeWorldY, zoom)

                                        val newZoom = (zoom + ln(zoomChange.toDouble()) / ln(2.0)).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                        zoom = newZoom

                                        val (afterAnchorX, afterAnchorY) = latLngToWorldPx(anchorLat, anchorLng, newZoom)
                                        val newCenterX = afterAnchorX - (centroid.x - viewportW / 2.0) / worldToScreenScale
                                        val newCenterY = afterAnchorY - (centroid.y - viewportH / 2.0) / worldToScreenScale
                                        val (nLat, nLng) = worldPxToLatLng(newCenterX, newCenterY, newZoom)
                                        centerLat = nLat
                                        centerLng = nLng
                                        latestOnUserPan()
                                    }

                                    if (panChange != Offset.Zero && totalMove > 4f) {
                                        val (cwX, cwY) = latLngToWorldPx(centerLat, centerLng, zoom)
                                        val newCenterX = cwX - panChange.x / worldToScreenScale
                                        val newCenterY = cwY - panChange.y / worldToScreenScale
                                        val (nLat, nLng) = worldPxToLatLng(newCenterX, newCenterY, zoom)
                                        centerLat = nLat
                                        centerLng = nLng
                                        latestOnUserPan()
                                    }

                                    event.changes.forEach { ch ->
                                        if (ch.positionChanged()) ch.consume()
                                    }
                                }
                            } while (event.changes.any { it.pressed })

                            // Treat clean short touch without drag/pinch as a tap
                            if (!multiTouchUsed && totalMove < 18f) {
                                val (cwX, cwY) = latLngToWorldPx(centerLat, centerLng, zoom)
                                val hitRadiusPx = 28.dp.toPx()

                                // Check saved spot markers first
                                val hitSpot = latestSpots.minByOrNull { sp ->
                                    val (sx, sy) = latLngToWorldPx(sp.latitude, sp.longitude, zoom)
                                    val px = (viewportW / 2.0 + (sx - cwX) * worldToScreenScale).toFloat()
                                    val py = (viewportH / 2.0 + (sy - cwY) * worldToScreenScale).toFloat() - 12.dp.toPx()
                                    hypot(downPos.x - px, downPos.y - py)
                                }?.takeIf { sp ->
                                    val (sx, sy) = latLngToWorldPx(sp.latitude, sp.longitude, zoom)
                                    val px = (viewportW / 2.0 + (sx - cwX) * worldToScreenScale).toFloat()
                                    val py = (viewportH / 2.0 + (sy - cwY) * worldToScreenScale).toFloat() - 12.dp.toPx()
                                    hypot(downPos.x - px, downPos.y - py) <= hitRadiusPx
                                }

                                if (hitSpot != null) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnSelectSpot(hitSpot)
                                } else {
                                    val tapWorldX = cwX + (downPos.x - viewportW / 2.0) / worldToScreenScale
                                    val tapWorldY = cwY + (downPos.y - viewportH / 2.0) / worldToScreenScale
                                    val (tLat, tLng) = worldPxToLatLng(tapWorldX, tapWorldY, zoom)
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnMapTap(tLat, tLng)
                                }
                            }
                        }
                    }
            ) {
                // Read tileVersion inside draw scope so newly loaded tiles immediately draw
                @Suppress("UNUSED_VARIABLE")
                val v = tileVersion

                // Soft parchment grid backdrop so map never looks black while tiles stream in
                drawRect(Color(0xFFEBE6DB))
                val gridStep = 48.dp.toPx()
                val gridColor = Color(0xFFDAD3C3)
                var gx = 0f
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += gridStep
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += gridStep
                }

                // Draw visible OpenStreetMap / Carto Voyager raster tiles
                val zoomScaleDiff = 2.0.pow(zoom - intZoom)
                val tileDrawPx = effectiveTileSize.roundToInt().coerceAtLeast(1) + 1
                visibleTiles.forEach { (coord, wrappedX) ->
                    val (tz, tx, ty) = coord
                    val bmp = OsmTileStore.getMemory("${tz}_${wrappedX}_${ty}") ?: return@forEach
                    val tileWorldX = tx * TILE_PX * zoomScaleDiff
                    val tileWorldY = ty * TILE_PX * zoomScaleDiff
                    val screenX = (size.width / 2.0 + (tileWorldX - centerWorldX) * worldToScreenScale).roundToInt()
                    val screenY = (size.height / 2.0 + (tileWorldY - centerWorldY) * worldToScreenScale).roundToInt()
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(screenX, screenY),
                        dstSize = IntSize(tileDrawPx, tileDrawPx)
                    )
                }

                // Helper to project any lat/lng to screen Offset
                fun project(lat: Double, lng: Double): Offset {
                    val (wx, wy) = latLngToWorldPx(lat, lng, zoom)
                    return Offset(
                        x = (size.width / 2.0 + (wx - centerWorldX) * worldToScreenScale).toFloat(),
                        y = (size.height / 2.0 + (wy - centerWorldY) * worldToScreenScale).toFloat()
                    )
                }

                // Live GPS accuracy circle + pulsing blue dot
                if (liveLocation != null) {
                    val u = project(liveLocation.latitude, liveLocation.longitude)
                    val mpp = metersPerPixel(liveLocation.latitude, zoom) / worldToScreenScale
                    val accRadiusPx = (liveLocation.accuracyMeters / mpp).toFloat().coerceIn(14.dp.toPx(), 110.dp.toPx())
                    drawCircle(
                        color = Color(0xFF2563EB).copy(alpha = 0.14f),
                        radius = accRadiusPx,
                        center = u
                    )
                    drawCircle(
                        color = Color(0xFF2563EB).copy(alpha = 0.42f),
                        radius = accRadiusPx,
                        center = u,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFF2563EB).copy(alpha = pulseAlpha),
                        radius = 10.dp.toPx() * pulseScale,
                        center = u
                    )
                    drawCircle(color = Color.White, radius = 8.5.dp.toPx(), center = u)
                    drawCircle(color = Color(0xFF2563EB), radius = 6.dp.toPx(), center = u)
                }

                // Saved smoke spot pins (draw unselected first, selected on top)
                spots.filter { it.id != selectedSpotId }.forEach { sp ->
                    drawTeardropPin(
                        tip = project(sp.latitude, sp.longitude),
                        fill = primaryColor,
                        stroke = Color.White,
                        radiusPx = 10.5.dp.toPx()
                    )
                }
                spots.firstOrNull { it.id == selectedSpotId }?.let { sp ->
                    drawTeardropPin(
                        tip = project(sp.latitude, sp.longitude),
                        fill = accentColor,
                        stroke = Color(0xFF141C16),
                        radiusPx = 13.5.dp.toPx()
                    )
                }

                // Draft tapped pin preview
                if (draftPin != null) {
                    val d = project(draftPin.latitude, draftPin.longitude)
                    drawCircle(
                        color = Color(0xFFE8A838).copy(alpha = 0.25f),
                        radius = 18.dp.toPx(),
                        center = d
                    )
                    drawTeardropPin(
                        tip = d,
                        fill = Color(0xFFE8A838),
                        stroke = Color.White,
                        radiusPx = 13.5.dp.toPx()
                    )
                }
            }

            // Top-left live GPS status pill
            GpsStatusOverlayPill(
                status = gpsStatus,
                onClick = onStatusPillClicked,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )

            // Bottom-right recenter + zoom controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = if (draftPin != null) 72.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    shadowElevation = 3.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val start = zoom
                                    val target = (zoom + 1.2).coerceAtMost(MAX_ZOOM)
                                    val a = Animatable(0f)
                                    a.animateTo(1f, tween(200)) { zoom = start + (target - start) * value }
                                }
                            },
                            modifier = Modifier.size(44.dp).testTag("map_zoom_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Zoom in",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        )
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val start = zoom
                                    val target = (zoom - 1.2).coerceAtLeast(MIN_ZOOM)
                                    val a = Animatable(0f)
                                    a.animateTo(1f, tween(200)) { zoom = start + (target - start) * value }
                                }
                            },
                            modifier = Modifier.size(44.dp).testTag("map_zoom_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Zoom out",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRecenterClicked()
                        },
                        modifier = Modifier.size(48.dp).testTag("map_recenter_button")
                    ) {
                        if (gpsStatus is GpsTrackStatus.Locating && liveLocation == null) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Recenter on my location",
                                tint = if (liveLocation != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Bottom-left OpenStreetMap attribution
            if (draftPin == null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "© OpenStreetMap contributors",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // Floating save bar when user taps anywhere on the map
            AnimatedVisibility(
                visible = draftPin != null,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLocationAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = draftPlaceLabel ?: "Dropped pin on map",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap Save to name this smoke spot",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onConfirmDraftPin)
                                .testTag("map_save_draft_pin_button")
                        ) {
                            Text(
                                text = "Save spot",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismissDraftPin,
                            modifier = Modifier.size(36.dp).testTag("map_dismiss_draft_pin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel pin",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawTeardropPin(
    tip: Offset,
    fill: Color,
    stroke: Color,
    radiusPx: Float
) {
    val headCenter = Offset(tip.x, tip.y - radiusPx * 1.9f)
    // Soft ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(tip.x - radiusPx * 0.55f, tip.y - radiusPx * 0.22f),
        size = androidx.compose.ui.geometry.Size(radiusPx * 1.1f, radiusPx * 0.42f)
    )
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(headCenter.x - radiusPx * 0.88f, headCenter.y + radiusPx * 0.42f)
        lineTo(headCenter.x + radiusPx * 0.88f, headCenter.y + radiusPx * 0.42f)
        close()
    }
    drawPath(path, color = fill)
    drawCircle(color = fill, radius = radiusPx, center = headCenter)
    drawCircle(color = stroke, radius = radiusPx, center = headCenter, style = Stroke(width = 2.2.dp.toPx()))
    drawCircle(color = Color.White, radius = radiusPx * 0.36f, center = headCenter)
}

@Composable
private fun GpsStatusOverlayPill(
    status: GpsTrackStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (label, icon, tint) = when (status) {
        is GpsTrackStatus.Tracking -> Triple(
            "Live GPS • ±${status.accuracyMeters}m",
            Icons.Rounded.GpsFixed,
            Color(0xFF22C55E)
        )
        is GpsTrackStatus.Locating -> Triple(
            "Locating GPS…",
            Icons.Rounded.GpsNotFixed,
            MaterialTheme.colorScheme.tertiary
        )
        is GpsTrackStatus.PermissionNeeded -> Triple(
            "Enable Live GPS",
            Icons.Rounded.GpsOff,
            MaterialTheme.colorScheme.tertiary
        )
        is GpsTrackStatus.Unavailable -> Triple(
            "Retry GPS • Tap map to pin",
            Icons.Rounded.GpsOff,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.93f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag("map_gps_status_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
