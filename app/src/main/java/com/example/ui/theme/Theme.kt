package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SeshNoteDarkColorScheme = darkColorScheme(
    primary = SagePrimary,
    onPrimary = OnSagePrimary,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = EucalyptusSecondary,
    onSecondary = OnEucalyptusSecondary,
    secondaryContainer = EucalyptusContainer,
    onSecondaryContainer = OnEucalyptusContainer,
    tertiary = AmberTertiary,
    onTertiary = OnAmberTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = ObsidianMoss,
    onBackground = MistWhite,
    surface = ForestSlate,
    onSurface = MistWhite,
    surfaceVariant = ElevatedMoss,
    onSurfaceVariant = MutedSageText,
    surfaceContainerLowest = ObsidianMoss,
    surfaceContainerLow = ForestSlate,
    surfaceContainer = ElevatedMoss,
    surfaceContainerHigh = HighMoss,
    outline = HairlineMoss,
    outlineVariant = HairlineMoss,
    error = SoftError,
    onError = OnSoftError
)

private val SeshChillColorScheme = darkColorScheme(
    primary = ChillMintPrimary,
    onPrimary = ChillOnMintPrimary,
    primaryContainer = ChillMintContainer,
    onPrimaryContainer = ChillOnMintContainer,
    secondary = ChillTwilightSecondary,
    onSecondary = ChillOnTwilightSecondary,
    secondaryContainer = ChillTwilightContainer,
    onSecondaryContainer = ChillOnTwilightContainer,
    tertiary = ChillWarmAmber,
    onTertiary = ChillOnWarmAmber,
    tertiaryContainer = ChillWarmAmberContainer,
    onTertiaryContainer = ChillOnWarmAmberContainer,
    background = ChillTwilightBg,
    onBackground = ChillMistText,
    surface = ChillNightSurface,
    onSurface = ChillMistText,
    surfaceVariant = ChillElevatedSurface,
    onSurfaceVariant = ChillMutedText,
    surfaceContainerLowest = ChillTwilightBg,
    surfaceContainerLow = ChillNightSurface,
    surfaceContainer = ChillElevatedSurface,
    surfaceContainerHigh = ChillHighSurface,
    outline = ChillHairline,
    outlineVariant = ChillHairline,
    error = SoftError,
    onError = OnSoftError
)

private val SeshNoteShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SeshNoteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SeshNoteDarkColorScheme,
        typography = SeshNoteTypography,
        shapes = SeshNoteShapes,
        content = content
    )
}

@Composable
fun SeshChillTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SeshChillColorScheme,
        typography = SeshNoteTypography,
        shapes = SeshNoteShapes,
        content = content
    )
}

