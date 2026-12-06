package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ConsumptionMethod
import com.example.data.CuratedDailyStrain
import com.example.data.RealStrainCatalog
import com.example.data.SmokeSpot
import com.example.data.StashStrain
import com.example.data.StrainType
import com.example.ui.components.formatDuration
import com.example.ui.components.strainTypeColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SeshChillTheme
import com.example.ui.viewmodel.LiveTimerState
import com.example.ui.viewmodel.LogFormSeed
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val quickMomentPresets = listOf(
    "Sunset vibe",
    "Deep laugh",
    "Music hit",
    "Peak calm",
    "Creative spark"
)

private val subtleGrainPoints = listOf(
    0.12f to 0.14f, 0.28f to 0.08f, 0.44f to 0.19f, 0.67f to 0.11f, 0.85f to 0.18f,
    0.08f to 0.36f, 0.22f to 0.42f, 0.51f to 0.31f, 0.74f to 0.39f, 0.92f to 0.34f,
    0.16f to 0.61f, 0.35f to 0.55f, 0.58f to 0.64f, 0.81f to 0.58f, 0.90f to 0.71f,
    0.10f to 0.82f, 0.31f to 0.78f, 0.49f to 0.88f, 0.69f to 0.83f, 0.86f to 0.90f,
    0.41f to 0.44f, 0.62f to 0.24f, 0.24f to 0.69f, 0.77f to 0.47f
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SmokeSessionScreen(
    liveTimer: LiveTimerState,
    strainOfTheDay: CuratedDailyStrain,
    stashList: List<StashStrain>,
    spotsList: List<SmokeSpot>,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onIncrementHit: () -> Unit,
    onDecrementHit: () -> Unit,
    onSelectStrain: (name: String, type: StrainType, method: ConsumptionMethod, thc: String) -> Unit,
    onSelectSpot: (spotId: String, spotName: String) -> Unit,
    onAddMoment: (String) -> Unit,
    onRemoveMoment: (Int) -> Unit,
    onFinishAndSave: (LogFormSeed) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val hasStarted = liveTimer.isRunning || liveTimer.elapsedSeconds > 0L || liveTimer.hitCount > 0L
    var isEditingSetup by rememberSaveable {
        mutableStateOf(liveTimer.activeStrainName.isBlank() && !hasStarted)
    }

    var strainNameInput by rememberSaveable { mutableStateOf(liveTimer.activeStrainName) }
    var strainTypeInput by remember { mutableStateOf(liveTimer.activeStrainType) }
    var methodInput by remember { mutableStateOf(liveTimer.activeMethod) }
    var thcInput by rememberSaveable { mutableStateOf(liveTimer.activeThc) }
    var spotIdInput by rememberSaveable { mutableStateOf(liveTimer.activeSpotId) }
    var spotNameInput by rememberSaveable { mutableStateOf(liveTimer.activeSpotName) }
    var strainNameError by remember { mutableStateOf<String?>(null) }

    var showMomentsSheet by remember { mutableStateOf(false) }
    var customMomentText by remember { mutableStateOf("") }

    var lastTapOffset by remember { mutableStateOf<Offset?>(null) }
    val tapBloom = remember { Animatable(0f) }
    val emberBoost = remember { Animatable(0f) }

    LaunchedEffect(liveTimer.activeStrainName, liveTimer.elapsedSeconds, liveTimer.hitCount, liveTimer.isRunning) {
        if (liveTimer.activeStrainName.isBlank() && !liveTimer.isRunning && liveTimer.elapsedSeconds == 0L && liveTimer.hitCount == 0L) {
            isEditingSetup = true
        }
    }

    BackHandler {
        if (isEditingSetup && liveTimer.activeStrainName.isNotBlank()) {
            isEditingSetup = false
        } else {
            onClose()
        }
    }

    SeshChillTheme {
        val bgColor = MaterialTheme.colorScheme.background
        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryColor = MaterialTheme.colorScheme.secondary
        val tertiaryColor = MaterialTheme.colorScheme.tertiary
        val onBg = MaterialTheme.colorScheme.onBackground
        val glassSurface = Color.White.copy(alpha = 0.055f)
        val glassBorder = Color.White.copy(alpha = 0.11f)

        // Slow, organic ambient aurora motion
        val infiniteTransition = rememberInfiniteTransition(label = "ambient_mesh")
        val driftPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "drift_phase"
        )
        val breathPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breath_phase"
        )

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bgColor)
                .imePadding()
        ) {
            // Layered Atmospheric Mesh Gradient Canvas (2026 ambient minimalism)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val activeBoost = if (liveTimer.isRunning) 1.0f else 0.65f
                val hitWarmth = emberBoost.value

                // Top-left eucalyptus aurora blob
                val blob1Center = Offset(
                    x = w * (0.22f + 0.12f * cos(driftPhase)),
                    y = h * (0.20f + 0.07f * sin(driftPhase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = (0.16f + 0.05f * breathPhase) * activeBoost),
                            primaryColor.copy(alpha = 0.04f * activeBoost),
                            Color.Transparent
                        ),
                        center = blob1Center,
                        radius = w * 0.95f
                    ),
                    radius = w * 0.95f,
                    center = blob1Center
                )

                // Mid-right twilight indigo blob
                val blob2Center = Offset(
                    x = w * (0.82f + 0.10f * sin(driftPhase * 0.8f)),
                    y = h * (0.48f + 0.08f * cos(driftPhase * 0.8f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondaryColor.copy(alpha = (0.14f + 0.04f * (1f - breathPhase)) * activeBoost),
                            Color.Transparent
                        ),
                        center = blob2Center,
                        radius = w * 0.88f
                    ),
                    radius = w * 0.88f,
                    center = blob2Center
                )

                // Warm candlelit amber ember glow (pulses softly when a hit is logged)
                val blob3Center = Offset(
                    x = w * (0.50f + 0.08f * cos(driftPhase * 1.2f)),
                    y = h * (0.58f + 0.05f * sin(driftPhase))
                )
                val amberAlpha = (if (hasStarted) 0.11f else 0.05f) + hitWarmth * 0.16f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tertiaryColor.copy(alpha = amberAlpha),
                            tertiaryColor.copy(alpha = amberAlpha * 0.25f),
                            Color.Transparent
                        ),
                        center = blob3Center,
                        radius = w * (0.72f + hitWarmth * 0.22f)
                    ),
                    radius = w * (0.72f + hitWarmth * 0.22f),
                    center = blob3Center
                )

                // Whisper-quiet starlight dust dots
                subtleGrainPoints.forEachIndexed { idx, (px, py) ->
                    val twinkle = if (idx % 2 == 0) breathPhase else 1f - breathPhase
                    drawCircle(
                        color = onBg.copy(alpha = 0.03f + 0.035f * twinkle),
                        radius = if (idx % 3 == 0) 2.2f else 1.4f,
                        center = Offset(w * px, h * py)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Ultra-clean Frosted Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onClose,
                        shape = CircleShape,
                        color = glassSurface,
                        border = BorderStroke(0.8.dp, glassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sesh_mode_close")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Minimize Sesh Mode",
                                tint = onBg.copy(alpha = 0.9f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Minimal status label centered
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (!isEditingSetup && hasStarted) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (liveTimer.isRunning) {
                                            primaryColor.copy(alpha = 0.55f + 0.45f * breathPhase)
                                        } else {
                                            onBg.copy(alpha = 0.35f)
                                        }
                                    )
                            )
                        }
                        Text(
                            text = when {
                                isEditingSetup -> "SESH"
                                !hasStarted -> "READY"
                                liveTimer.isRunning -> "LIVE"
                                else -> "PAUSED"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 2.6.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = onBg.copy(alpha = 0.65f)
                        )
                    }

                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = !isEditingSetup && (hasStarted || liveTimer.activeStrainName.isNotBlank()),
                            enter = fadeIn(tween(180)) + scaleIn(tween(180)),
                            exit = fadeOut(tween(140)) + scaleOut(tween(140))
                        ) {
                            Surface(
                                onClick = {
                                    onResetTimer()
                                    strainNameInput = ""
                                    strainTypeInput = StrainType.HYBRID
                                    methodInput = ConsumptionMethod.VAPE
                                    thcInput = ""
                                    spotIdInput = ""
                                    spotNameInput = ""
                                    strainNameError = null
                                    lastTapOffset = null
                                    isEditingSetup = true
                                },
                                shape = CircleShape,
                                color = glassSurface,
                                border = BorderStroke(0.8.dp, glassBorder),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sesh_reset_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = stringResource(id = R.string.timer_reset),
                                        tint = onBg.copy(alpha = 0.72f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = isEditingSetup,
                    transitionSpec = {
                        (fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 20 })
                            .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 20 })
                    },
                    label = "sesh_stage_transition",
                    modifier = Modifier.weight(1f)
                ) { showSetup ->
                    if (showSetup) {
                        SeshSetupStage(
                            strainName = strainNameInput,
                            strainType = strainTypeInput,
                            method = methodInput,
                            thcText = thcInput,
                            selectedSpotId = spotIdInput,
                            spotName = spotNameInput,
                            strainNameError = strainNameError,
                            strainOfTheDay = strainOfTheDay,
                            stashList = stashList,
                            spotsList = spotsList,
                            isUpdatingActive = hasStarted,
                            glassSurface = glassSurface,
                            glassBorder = glassBorder,
                            onStrainNameChange = {
                                strainNameInput = it
                                strainNameError = null
                            },
                            onStrainTypeChange = { strainTypeInput = it },
                            onMethodChange = { methodInput = it },
                            onThcChange = { thcInput = it },
                            onSelectSavedSpot = { id, name ->
                                spotIdInput = id
                                spotNameInput = name
                            },
                            onCustomSpotNameChange = { text ->
                                spotIdInput = ""
                                spotNameInput = text
                            },
                            onContinue = {
                                val trimmed = strainNameInput.trim()
                                if (trimmed.isEmpty()) {
                                    strainNameError = "Please enter the strain you're smoking"
                                } else {
                                    onSelectStrain(trimmed, strainTypeInput, methodInput, thcInput.trim())
                                    onSelectSpot(spotIdInput, spotNameInput.trim())
                                    isEditingSetup = false
                                }
                            }
                        )
                    } else {
                        val numberScale = remember { Animatable(1f) }
                        val orbitAngle by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = (2.0 * PI).toFloat(),
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 12000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "orbit_angle"
                        )

                        val triggerTapAt: (Offset?) -> Unit = { offset ->
                            lastTapOffset = offset
                            if (!hasStarted) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleTimer()
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onIncrementHit()
                            }
                            scope.launch {
                                numberScale.snapTo(1.12f)
                                numberScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 460f)
                                )
                            }
                            scope.launch {
                                tapBloom.snapTo(0.01f)
                                tapBloom.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                                )
                                tapBloom.snapTo(0f)
                            }
                            scope.launch {
                                emberBoost.snapTo(1f)
                                emberBoost.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Full-Bleed Tap-Anywhere Canvas
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .pointerInput(hasStarted) {
                                        detectTapGestures(
                                            onTap = { tapPos -> triggerTapAt(tapPos) }
                                        )
                                    }
                                    .testTag(if (!hasStarted) "sesh_tap_to_start_area" else "sesh_hit_add"),
                                contentAlignment = Alignment.Center
                            ) {
                                // Interactive Light Bloom at the exact tap coordinate
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val p = tapBloom.value
                                    val origin = lastTapOffset ?: center
                                    if (p > 0f) {
                                        val tint = if (hasStarted) tertiaryColor else primaryColor
                                        val maxR = size.minDimension * 0.62f
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    tint.copy(alpha = (1f - p) * 0.24f),
                                                    tint.copy(alpha = (1f - p) * 0.06f),
                                                    Color.Transparent
                                                ),
                                                center = origin,
                                                radius = (maxR * p).coerceAtLeast(1f)
                                            ),
                                            radius = maxR * p,
                                            center = origin
                                        )
                                    }
                                }

                                // Top Minimal Strain Pill (tappable to edit details)
                                Surface(
                                    onClick = {
                                        strainNameInput = liveTimer.activeStrainName
                                        strainTypeInput = liveTimer.activeStrainType
                                        methodInput = liveTimer.activeMethod
                                        thcInput = liveTimer.activeThc
                                        spotIdInput = liveTimer.activeSpotId
                                        spotNameInput = liveTimer.activeSpotName
                                        strainNameError = null
                                        isEditingSetup = true
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = glassSurface,
                                    border = BorderStroke(0.8.dp, glassBorder),
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 12.dp, start = 24.dp, end = 24.dp)
                                        .testTag("sesh_edit_strain_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(strainTypeColor(liveTimer.activeStrainType))
                                        )
                                        Text(
                                            text = buildString {
                                                append(liveTimer.activeStrainName.ifBlank { "Strain" })
                                                append("  ·  ")
                                                append(liveTimer.activeMethod.label)
                                                if (liveTimer.activeSpotName.isNotBlank()) {
                                                    append("  ·  ")
                                                    append(liveTimer.activeSpotName)
                                                }
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Normal,
                                                letterSpacing = 0.2.sp
                                            ),
                                            color = onBg.copy(alpha = 0.88f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 270.dp)
                                        )
                                    }
                                }

                                // Soft Ethereal Hairline Orbit + Living Centerpiece
                                Box(
                                    modifier = Modifier.size(300.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val r = size.minDimension * 0.43f
                                        val breathe = r * (0.96f + 0.05f * breathPhase)
                                        val orbColor = if (hasStarted) tertiaryColor else primaryColor

                                        // Soft feathered inner glow (no heavy border)
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    orbColor.copy(alpha = 0.13f + 0.05f * breathPhase + emberBoost.value * 0.12f),
                                                    primaryColor.copy(alpha = 0.04f),
                                                    Color.Transparent
                                                ),
                                                radius = breathe * 1.18f
                                            ),
                                            radius = breathe * 1.18f
                                        )

                                        // Ultra-fine hairline orbit
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.09f),
                                            radius = r,
                                            style = Stroke(width = 1.dp.toPx())
                                        )

                                        // Single luminous satellite dot drifting gently when active/ready
                                        val dotX = center.x + r * cos(orbitAngle)
                                        val dotY = center.y + r * sin(orbitAngle)
                                        drawCircle(
                                            color = orbColor.copy(alpha = 0.28f),
                                            radius = 7.dp.toPx(),
                                            center = Offset(dotX, dotY)
                                        )
                                        drawCircle(
                                            color = orbColor.copy(alpha = 0.92f),
                                            radius = 2.6.dp.toPx(),
                                            center = Offset(dotX, dotY)
                                        )
                                    }

                                    // Center Editorial Typography
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.scale(numberScale.value)
                                    ) {
                                        if (!hasStarted) {
                                            Text(
                                                text = "Begin",
                                                style = MaterialTheme.typography.displayLarge.copy(
                                                    fontSize = 52.sp,
                                                    fontWeight = FontWeight.Light,
                                                    letterSpacing = (-1).sp
                                                ),
                                                color = onBg
                                            )
                                            Text(
                                                text = "00:00",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    letterSpacing = 2.sp
                                                ),
                                                color = onBg.copy(alpha = 0.42f),
                                                modifier = Modifier.testTag("live_timer_display")
                                            )
                                        } else {
                                            AnimatedContent(
                                                targetState = liveTimer.hitCount,
                                                transitionSpec = {
                                                    (fadeIn(tween(140)) + slideInVertically(tween(160)) { it / 5 })
                                                        .togetherWith(fadeOut(tween(110)) + slideOutVertically(tween(110)) { -it / 5 })
                                                },
                                                label = "hit_counter_tick"
                                            ) { count ->
                                                Text(
                                                    text = "$count",
                                                    style = MaterialTheme.typography.displayLarge.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 96.sp,
                                                        fontWeight = FontWeight.Light,
                                                        lineHeight = 98.sp,
                                                        letterSpacing = (-3).sp
                                                    ),
                                                    color = onBg,
                                                    modifier = Modifier.testTag("live_hit_display")
                                                )
                                            }
                                            Text(
                                                text = if (liveTimer.hitCount == 1L) "hit" else "hits",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Normal,
                                                    letterSpacing = 2.4.sp
                                                ),
                                                color = tertiaryColor.copy(alpha = 0.88f)
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = formatDuration(liveTimer.elapsedSeconds),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    letterSpacing = 1.6.sp
                                                ),
                                                color = onBg.copy(alpha = 0.56f),
                                                modifier = Modifier.testTag("live_timer_display")
                                            )
                                        }
                                    }
                                }

                                // Quiet bottom hint text floating inside canvas
                                Text(
                                    text = if (!hasStarted) {
                                        stringResource(id = R.string.sesh_mode_tap_to_start)
                                    } else {
                                        stringResource(id = R.string.sesh_mode_tap_to_hit)
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = onBg.copy(alpha = 0.46f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 26.dp, start = 32.dp, end = 32.dp)
                                )
                            }

                            // Modern Floating Glass Control Dock
                            AnimatedVisibility(
                                visible = hasStarted,
                                enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 2 },
                                exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 2 }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(34.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                                        border = BorderStroke(0.8.dp, glassBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            // Undo Hit icon button
                                            if (liveTimer.hitCount > 0L) {
                                                Surface(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onDecrementHit()
                                                    },
                                                    shape = CircleShape,
                                                    color = glassSurface,
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("sesh_hit_remove")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Remove,
                                                            contentDescription = "Undo hit",
                                                            tint = onBg.copy(alpha = 0.82f),
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            // Pause / Resume icon button
                                            Surface(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onToggleTimer()
                                                },
                                                shape = CircleShape,
                                                color = glassSurface,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("sesh_timer_toggle")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (liveTimer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                        contentDescription = if (liveTimer.isRunning) {
                                                            stringResource(id = R.string.timer_pause)
                                                        } else {
                                                            "Resume"
                                                        },
                                                        tint = onBg.copy(alpha = 0.9f),
                                                        modifier = Modifier.size(21.dp)
                                                    )
                                                }
                                            }

                                            // Moments glass pill button
                                            Surface(
                                                onClick = { showMomentsSheet = true },
                                                shape = CircleShape,
                                                color = if (liveTimer.moments.isNotEmpty()) {
                                                    primaryColor.copy(alpha = 0.16f)
                                                } else {
                                                    glassSurface
                                                },
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("sesh_moments_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AutoAwesome,
                                                        contentDescription = "Moments",
                                                        tint = if (liveTimer.moments.isNotEmpty()) primaryColor else onBg.copy(alpha = 0.82f),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    if (liveTimer.moments.isNotEmpty()) {
                                                        Text(
                                                            text = "${liveTimer.moments.size}",
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontFamily = JetBrainsMonoFontFamily
                                                            ),
                                                            color = primaryColor
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(Modifier.weight(1f))

                                            // Finish & Save primary capsule
                                            Button(
                                                onClick = {
                                                    onFinishAndSave(
                                                        LogFormSeed(
                                                            prefillName = liveTimer.activeStrainName,
                                                            prefillType = liveTimer.activeStrainType,
                                                            prefillMethod = liveTimer.activeMethod,
                                                            prefillThc = liveTimer.activeThc,
                                                            prefillSpotId = liveTimer.activeSpotId,
                                                            prefillSpotName = liveTimer.activeSpotName,
                                                            prefillDurationSeconds = liveTimer.elapsedSeconds,
                                                            prefillHitCount = liveTimer.hitCount,
                                                            prefillMoments = liveTimer.moments,
                                                            clearTimerOnSave = true
                                                        )
                                                    )
                                                },
                                                shape = RoundedCornerShape(50),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = primaryColor,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("sesh_finish_save")
                                            ) {
                                                Text(
                                                    text = "Finish",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showMomentsSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showMomentsSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.sesh_mode_moments_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickMomentPresets.forEach { preset ->
                            ModernPillChip(
                                label = "+ $preset",
                                selected = false,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddMoment(preset)
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customMomentText,
                            onValueChange = { if (it.length <= 160) customMomentText = it },
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.sesh_mode_moment_custom_hint),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (customMomentText.isNotBlank()) {
                                        onAddMoment(customMomentText)
                                        customMomentText = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.04f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
                                focusedBorderColor = primaryColor.copy(alpha = 0.7f),
                                unfocusedBorderColor = glassBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sesh_moment_input")
                        )

                        Surface(
                            onClick = {
                                if (customMomentText.isNotBlank()) {
                                    onAddMoment(customMomentText)
                                    customMomentText = ""
                                }
                            },
                            enabled = customMomentText.isNotBlank(),
                            shape = CircleShape,
                            color = if (customMomentText.isNotBlank()) {
                                primaryColor
                            } else {
                                glassSurface
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sesh_moment_submit")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Add moment",
                                    tint = if (customMomentText.isNotBlank()) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        onBg.copy(alpha = 0.4f)
                                    }
                                )
                            }
                        }
                    }

                    if (liveTimer.moments.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            liveTimer.moments.forEachIndexed { idx, moment ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${formatDuration(moment.timestampSeconds)}  ·  ${moment.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onRemoveMoment(idx) },
                                        modifier = Modifier.size(36.dp)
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

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeshSetupStage(
    strainName: String,
    strainType: StrainType,
    method: ConsumptionMethod,
    thcText: String,
    selectedSpotId: String,
    spotName: String,
    strainNameError: String?,
    strainOfTheDay: CuratedDailyStrain,
    stashList: List<StashStrain>,
    spotsList: List<SmokeSpot>,
    isUpdatingActive: Boolean,
    glassSurface: Color,
    glassBorder: Color,
    onStrainNameChange: (String) -> Unit,
    onStrainTypeChange: (StrainType) -> Unit,
    onMethodChange: (ConsumptionMethod) -> Unit,
    onThcChange: (String) -> Unit,
    onSelectSavedSpot: (id: String, name: String) -> Unit,
    onCustomSpotNameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    val catalogSuggestions = remember(strainName) {
        val q = strainName.trim()
        if (q.length < 2) emptyList()
        else RealStrainCatalog.strains.filter {
            it.name.contains(q, ignoreCase = true) && !it.name.equals(q, ignoreCase = true)
        }.take(4)
    }

    val quickStrains = remember(strainOfTheDay, stashList) {
        buildList {
            stashList.filter { it.inStock }.ifEmpty { stashList }.take(6).forEach { stash ->
                add(
                    Triple(
                        stash.name,
                        StrainType.fromRaw(stash.strainType),
                        if (stash.thcPercent > 0.0) stash.thcPercent.toString() else ""
                    )
                )
            }
            if (none { it.first.equals(strainOfTheDay.name, ignoreCase = true) }) {
                add(Triple(strainOfTheDay.name, strainOfTheDay.type, ""))
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.055f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.035f),
        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
        unfocusedBorderColor = glassBorder,
        focusedTextColor = MaterialTheme.colorScheme.onBackground,
        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(id = R.string.sesh_mode_strain_pick),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-0.6).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(id = R.string.sesh_mode_setup_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
            }

            // Glass Strain Details Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(glassSurface)
                    .border(0.8.dp, glassBorder, RoundedCornerShape(28.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = strainName,
                    onValueChange = { if (it.length <= 80) onStrainNameChange(it) },
                    label = { Text(stringResource(id = R.string.label_strain_name)) },
                    placeholder = { Text(stringResource(id = R.string.hint_strain_name)) },
                    isError = strainNameError != null,
                    supportingText = strainNameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sesh_strain_input")
                )

                if (catalogSuggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        catalogSuggestions.forEach { match ->
                            ModernPillChip(
                                label = "${match.name} · ${match.type.label}",
                                selected = false,
                                dotColor = strainTypeColor(match.type),
                                onClick = {
                                    onStrainNameChange(match.name)
                                    onStrainTypeChange(match.type)
                                    if (thcText.isBlank()) {
                                        onThcChange(((match.thcMin + match.thcMax) / 2).toString())
                                    }
                                }
                            )
                        }
                    }
                }

                if (quickStrains.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "QUICK PICK",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickStrains.forEach { (name, type, thc) ->
                                ModernPillChip(
                                    label = name,
                                    selected = strainName.equals(name, ignoreCase = true),
                                    dotColor = strainTypeColor(type),
                                    onClick = {
                                        onStrainNameChange(name)
                                        onStrainTypeChange(type)
                                        if (thc.isNotBlank()) onThcChange(thc)
                                    }
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TYPE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StrainType.entries.forEach { type ->
                            ModernPillChip(
                                label = type.label,
                                selected = strainType == type,
                                dotColor = strainTypeColor(type),
                                onClick = { onStrainTypeChange(type) },
                                modifier = Modifier.testTag("sesh_type_${type.label.lowercase()}")
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "METHOD",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConsumptionMethod.entries.forEach { m ->
                            ModernPillChip(
                                label = m.label,
                                selected = method == m,
                                onClick = { onMethodChange(m) },
                                modifier = Modifier.testTag("sesh_method_${m.label.lowercase()}")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = thcText,
                    onValueChange = { raw ->
                        onThcChange(raw.filter { it.isDigit() || it == '.' }.take(5))
                    },
                    label = { Text("THC % (Optional)") },
                    placeholder = { Text("e.g. 22.5") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sesh_thc_input")
                )
            }

            // Glass Optional Location Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(glassSurface)
                    .border(0.8.dp, glassBorder, RoundedCornerShape(28.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "LOCATION · OPTIONAL",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }

                if (spotsList.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spotsList.take(8).forEach { spot ->
                            val selected = selectedSpotId == spot.id && spot.id.isNotBlank()
                            ModernPillChip(
                                label = spot.name,
                                selected = selected,
                                onClick = {
                                    if (selected) onSelectSavedSpot("", "")
                                    else onSelectSavedSpot(spot.id, spot.name)
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = spotName,
                    onValueChange = { if (it.length <= 80) onCustomSpotNameChange(it) },
                    placeholder = { Text(stringResource(id = R.string.sesh_mode_location_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onContinue() }),
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sesh_location_input")
                )
            }

            Spacer(Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Button(
                onClick = onContinue,
                enabled = strainName.isNotBlank(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = Color.White.copy(alpha = 0.08f),
                    disabledContentColor = Color.White.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("sesh_setup_continue")
            ) {
                Text(
                    text = if (isUpdatingActive) {
                        "Back to Sesh"
                    } else {
                        stringResource(id = R.string.sesh_mode_continue)
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun ModernPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dotColor: Color? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val bg = if (selected) primary.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.045f)
    val border = if (selected) primary.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.10f)
    val textColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(0.8.dp, border, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}
