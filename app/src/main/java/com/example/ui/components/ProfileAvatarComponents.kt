package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarFrameStyle
import com.example.data.MediaCodecHelper
import com.example.data.ProfileAccentTheme
import com.example.data.ProfileBannerTheme
import com.example.data.UserProfile
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.BannerCosmicEnd
import com.example.ui.theme.BannerCosmicMid
import com.example.ui.theme.BannerCosmicStart
import com.example.ui.theme.BannerEmberEnd
import com.example.ui.theme.BannerEmberMid
import com.example.ui.theme.BannerEmberStart
import com.example.ui.theme.BannerForestEnd
import com.example.ui.theme.BannerForestMid
import com.example.ui.theme.BannerForestStart
import com.example.ui.theme.BannerLavenderEnd
import com.example.ui.theme.BannerLavenderMid
import com.example.ui.theme.BannerLavenderStart
import com.example.ui.theme.BannerSunsetEnd
import com.example.ui.theme.BannerSunsetMid
import com.example.ui.theme.BannerSunsetStart
import com.example.ui.theme.BannerTwilightEnd
import com.example.ui.theme.BannerTwilightMid
import com.example.ui.theme.BannerTwilightStart
import com.example.ui.theme.CbdTeal
import com.example.ui.theme.IndicaLavender
import com.example.ui.theme.ProfileAccentRose
import com.example.ui.theme.ProfileAccentSky
import com.example.ui.theme.SagePrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun profileAccentColor(theme: ProfileAccentTheme): Color = when (theme) {
    ProfileAccentTheme.SAGE -> SagePrimary
    ProfileAccentTheme.AMBER -> AmberTertiary
    ProfileAccentTheme.LAVENDER -> IndicaLavender
    ProfileAccentTheme.TEAL -> CbdTeal
    ProfileAccentTheme.ROSE -> ProfileAccentRose
    ProfileAccentTheme.SKY -> ProfileAccentSky
}

fun profileBannerColors(theme: ProfileBannerTheme): List<Color> = when (theme) {
    ProfileBannerTheme.FOREST -> listOf(BannerForestStart, BannerForestMid, BannerForestEnd)
    ProfileBannerTheme.TWILIGHT -> listOf(BannerTwilightStart, BannerTwilightMid, BannerTwilightEnd)
    ProfileBannerTheme.SUNSET -> listOf(BannerSunsetStart, BannerSunsetMid, BannerSunsetEnd)
    ProfileBannerTheme.LAVENDER -> listOf(BannerLavenderStart, BannerLavenderMid, BannerLavenderEnd)
    ProfileBannerTheme.COSMIC -> listOf(BannerCosmicStart, BannerCosmicMid, BannerCosmicEnd)
    ProfileBannerTheme.EMBER -> listOf(BannerEmberStart, BannerEmberMid, BannerEmberEnd)
}

@Composable
fun ProfileBannerBackground(
    bannerTheme: ProfileBannerTheme,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val stops = remember(bannerTheme) { profileBannerColors(bannerTheme) }
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = stops,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
        // Soft ambient botanical glow orbs
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.25f),
                radius = size.minDimension * 0.95f
            ),
            radius = size.minDimension * 0.95f,
            center = Offset(size.width * 0.2f, size.height * 0.25f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.72f),
                radius = size.minDimension * 0.85f
            ),
            radius = size.minDimension * 0.85f,
            center = Offset(size.width * 0.85f, size.height * 0.72f)
        )
    }
}

@Composable
fun OrbitingProfileAvatar(
    avatarEmoji: String,
    avatarPhotoBase64: String,
    orbitingEmojis: List<String>,
    accentColor: Color,
    frameStyle: AvatarFrameStyle,
    avatarSize: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val containerSize = avatarSize + 84.dp
    val badgeSize = if (avatarSize >= 96.dp) 30.dp else 24.dp
    val badgeFontSize = if (avatarSize >= 96.dp) 15.sp else 12.sp
    val mainEmojiSize = if (avatarSize >= 96.dp) 44.sp else 32.sp

    val decodedPhoto = remember(avatarPhotoBase64) {
        MediaCodecHelper.decodeBase64ToImageBitmap(avatarPhotoBase64)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "profile_orbit_drift")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_phase"
    )

    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        modifier = modifier.size(containerSize),
        contentAlignment = Alignment.Center
    ) {
        // Decorative frame ring & subtle orbit track
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val avatarRadius = avatarSize.toPx() / 2f

            if (orbitingEmojis.isNotEmpty()) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.16f),
                    radius = avatarRadius + 20.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            when (frameStyle) {
                AvatarFrameStyle.NONE -> {
                    drawCircle(
                        color = surfaceColor,
                        radius = avatarRadius + 3.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                AvatarFrameStyle.GLOW -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.42f),
                                accentColor.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = avatarRadius + 22.dp.toPx()
                        ),
                        radius = avatarRadius + 22.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.85f),
                        radius = avatarRadius + 3.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
                AvatarFrameStyle.DOUBLE -> {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.85f),
                        radius = avatarRadius + 3.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.40f),
                        radius = avatarRadius + 9.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.25.dp.toPx())
                    )
                }
                AvatarFrameStyle.BOTANICAL -> {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.75f),
                        radius = avatarRadius + 4.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    val dotCount = 12
                    val dotRingRadius = avatarRadius + 10.dp.toPx()
                    for (i in 0 until dotCount) {
                        val angle = (2.0 * PI * i / dotCount)
                        val px = center.x + (cos(angle) * dotRingRadius).toFloat()
                        val py = center.y + (sin(angle) * dotRingRadius).toFloat()
                        drawCircle(
                            color = accentColor.copy(alpha = if (i % 2 == 0) 0.8f else 0.35f),
                            radius = if (i % 2 == 0) 2.6.dp.toPx() else 1.7.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
                AvatarFrameStyle.PRISM -> {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                SagePrimary,
                                ProfileAccentSky,
                                IndicaLavender,
                                ProfileAccentRose,
                                AmberTertiary,
                                SagePrimary
                            ),
                            center = center
                        ),
                        radius = avatarRadius + 4.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.5.dp.toPx())
                    )
                }
            }
        }

        // Core circular avatar (photo or emoji)
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(surfaceHigh)
                .border(2.dp, surfaceColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (decodedPhoto != null) {
                Image(
                    bitmap = decodedPhoto,
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = avatarEmoji.ifBlank { "🌿" },
                    fontSize = mainEmojiSize,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Floating personality emojis around the profile picture
        val visibleEmojis = orbitingEmojis.take(6)
        if (visibleEmojis.isNotEmpty()) {
            val orbitRadiusDp = (avatarSize / 2f) + 20.dp
            val startAngleDeg = when (visibleEmojis.size) {
                1 -> -40.0
                2 -> -145.0
                3 -> -90.0
                4 -> -135.0
                else -> -90.0
            }
            visibleEmojis.forEachIndexed { idx, emoji ->
                val angleRad = Math.toRadians(startAngleDeg + (360.0 / visibleEmojis.size) * idx)
                val bobDp = sin((driftPhase + idx * 1.15f).toDouble()).toFloat() * 2.5f
                Surface(
                    shape = CircleShape,
                    color = surfaceColor.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .offset {
                            val rPx = orbitRadiusDp.toPx()
                            val x = (cos(angleRad) * rPx).roundToInt()
                            val y = (sin(angleRad) * rPx + bobDp.dp.toPx()).roundToInt()
                            IntOffset(x, y)
                        }
                        .size(badgeSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = emoji,
                            fontSize = badgeFontSize,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactProfileAvatar(
    profile: UserProfile?,
    fallbackInitial: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val accent = remember(profile?.accentTheme) {
        profileAccentColor(ProfileAccentTheme.fromRaw(profile?.accentTheme))
    }
    val decodedPhoto = remember(profile?.avatarPhotoBase64) {
        MediaCodecHelper.decodeBase64ToImageBitmap(profile?.avatarPhotoBase64.orEmpty())
    }
    val showOrbitBadge = size >= 34.dp
    val leadOrbit = if (showOrbitBadge) profile?.orbitingEmojis?.firstOrNull() else null

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.5.dp, accent.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when {
                decodedPhoto != null -> Image(
                    bitmap = decodedPhoto,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                profile != null && profile.avatarEmoji.isNotBlank() -> Text(
                    text = profile.avatarEmoji,
                    fontSize = (size.value * 0.46f).sp,
                    textAlign = TextAlign.Center
                )
                else -> Text(
                    text = fallbackInitial.take(1).uppercase().ifBlank { "M" },
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
            }
        }
        if (!leadOrbit.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, accent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = leadOrbit,
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
