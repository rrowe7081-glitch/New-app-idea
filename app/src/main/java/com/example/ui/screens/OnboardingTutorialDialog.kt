package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BotanicalCardCatalog
import com.example.data.RealStrainCatalog
import com.example.ui.theme.JetBrainsMonoFontFamily

private data class TutorialStepSpec(
    val shortTab: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val bullets: List<String>,
    val icon: ImageVector?,
    val useBrandLogo: Boolean = false,
    val useTertiaryAccent: Boolean = false
)

@Composable
fun OnboardingTutorialDialog(
    onDismiss: () -> Unit,
    onFinish: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val totalStrains = RealStrainCatalog.strains.size
    val totalCardStrains = BotanicalCardCatalog.specs.size
    val totalCards = BotanicalCardCatalog.totalUniqueCards

    val steps = remember(totalStrains, totalCardStrains, totalCards) {
        listOf(
            TutorialStepSpec(
                shortTab = "Welcome",
                eyebrow = "STEP 1 OF 6 · ORIENTATION",
                title = "Welcome to TerpKit",
                description = "Your calm, all-in-one botanical toolkit. Everything is organized in one clean side drawer plus 1-tap quick-jump pills on your Home screen.",
                bullets = listOf(
                    "Open the top-left menu anytime to move between Social, Toolkit, and Collect & Trade",
                    "Tap the notification dot on the menu icon when you have unopened packs or trade turns",
                    "Replay this walkthrough anytime from App Tutorial in the side drawer"
                ),
                icon = null,
                useBrandLogo = true
            ),
            TutorialStepSpec(
                shortTab = "Feed",
                eyebrow = "STEP 2 OF 6 · SOCIAL",
                title = "Home Feed & News",
                description = "Browse community sessions, follow your favorite members, and stay caught up on cannabis culture and policy updates.",
                bullets = listOf(
                    "Switch smoothly between For You and Following feeds",
                    "Tap any author to view their customizable profile, charms, and trader reputation",
                    "Follow specific news topics or sources with zero ads or tracking"
                ),
                icon = Icons.Rounded.Forum
            ),
            TutorialStepSpec(
                shortTab = "Sesh",
                eyebrow = "STEP 3 OF 6 · TOOLKIT",
                title = "Sesh Mode & Journal",
                description = "Track live sessions calmly with the built-in timer and hit counter, then save private entries to build meaningful insights over time.",
                bullets = listOf(
                    "Tap the Sesh Mode pill in the top bar from any screen to start a live session",
                    "Log dosage, method, mood before & after, effects, and private notes",
                    "Review your weekly trends, favorite terpenes, and T-break tracker in Insights"
                ),
                icon = Icons.Rounded.Timer
            ),
            TutorialStepSpec(
                shortTab = "Strains",
                eyebrow = "STEP 4 OF 6 · REFERENCE",
                title = "Strain Finder & Stash",
                description = "Explore $totalStrains real-life cannabis cultivars with documented lineage, dominant terpenes, aroma profiles, and typical lab potency ranges.",
                bullets = listOf(
                    "Filter by Indica, Sativa, Hybrid, CBD, effects, or dominant terpene",
                    "Save strains you own to your personal Stash Shelf with favorite & stock toggles",
                    "Tap any strain to quick-log a session with prefilled profile tags"
                ),
                icon = Icons.Rounded.Explore
            ),
            TutorialStepSpec(
                shortTab = "Spots",
                eyebrow = "STEP 5 OF 6 · PRIVACY-FIRST",
                title = "Keyless Smoke Spots",
                description = "Save your favorite scenic spots privately on TerpKit's built-in topographic coordinate pinboard—no third-party map API key required.",
                bullets = listOf(
                    "Pin your current GPS location in 1 tap or enter coordinates manually",
                    "Tap any plotted pin or saved spot card to focus and inspect notes",
                    "Use Open in Maps to launch native directions in your device's map app"
                ),
                icon = Icons.Rounded.LocationOn
            ),
            TutorialStepSpec(
                shortTab = "Cards",
                eyebrow = "STEP 6 OF 6 · COLLECT & TRADE",
                title = "Art Cards, Packs & Swaps",
                description = "Collect $totalCards real-strain art cards across $totalCardStrains iconic cultivars, 3 art movements, and 6 rarity tiers—100% free to earn and trade.",
                bullets = listOf(
                    "Check in 7 days to earn free weekly foil packs (Daily, Vintage 70s, Twilight, Gold Rare)",
                    "Swipe to rip open sealed foil packs and flip each card one by one",
                    "Swap 1–3 card bundles, try blind Wonder Trades, and heart locked cards for Wishlist alerts"
                ),
                icon = Icons.Rounded.AutoAwesome,
                useTertiaryAccent = true
            )
        )
    }

    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabListState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        tabListState.animateScrollToItem((currentIndex - 1).coerceAtLeast(0))
    }

    val activeStep = steps[currentIndex]
    val accentColor = if (activeStep.useTertiaryAccent) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 18.dp)
                .testTag("onboarding_tutorial_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header row: label + skip/close
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TERPKIT GUIDE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        ),
                        color = accentColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("tutorial_skip_button")
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("tutorial_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close tutorial",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Tabbed step selector strip
                LazyRow(
                    state = tabListState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(steps) { idx, step ->
                        val selected = idx == currentIndex
                        val completed = idx < currentIndex
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentIndex = idx
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                selected -> accentColor.copy(alpha = 0.2f)
                                completed -> MaterialTheme.colorScheme.surfaceContainerHigh
                                else -> Color.Transparent
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    selected -> accentColor
                                    completed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                }
                            ),
                            modifier = Modifier.testTag("tutorial_tab_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = step.shortTab,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / steps.size.toFloat() },
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                )

                // Animated step body
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (fadeIn(tween(200)) + slideInHorizontally(tween(200)) { if (forward) it / 8 else -it / 8 })
                            .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { if (forward) -it / 8 else it / 8 })
                    },
                    label = "tutorial_step_content",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) { idx ->
                    val step = steps[idx]
                    val stepAccent = if (step.useTertiaryAccent) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (step.useBrandLogo) {
                                Surface(
                                    shape = CircleShape,
                                    border = BorderStroke(1.5.dp, stepAccent.copy(alpha = 0.65f)),
                                    modifier = Modifier.size(58.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_terpkit_logo),
                                        contentDescription = "TerpKit emblem",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else if (step.icon != null) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(stepAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = null,
                                        tint = stepAccent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = step.eyebrow,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = stepAccent
                                )
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                step.bullets.forEach { line ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = stepAccent,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(16.dp)
                                        )
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Footer navigation row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentIndex--
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("tutorial_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text("Back")
                        }
                    } else {
                        Spacer(Modifier.size(4.dp))
                    }

                    val isLast = currentIndex == steps.lastIndex
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isLast) onFinish() else currentIndex++
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("tutorial_next_button")
                    ) {
                        Text(if (isLast) "Start Exploring" else "Next")
                        if (!isLast) {
                            Spacer(Modifier.size(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
