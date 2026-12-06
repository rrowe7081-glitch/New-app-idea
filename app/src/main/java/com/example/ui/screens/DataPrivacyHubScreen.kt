package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.BotanicalCardCatalog
import com.example.data.CardRarity
import com.example.data.CardTrade
import com.example.data.CollectibleCard
import com.example.data.CommunityPost
import com.example.data.PackProgress
import com.example.data.RealStrainCatalog
import com.example.data.SessionEntry
import com.example.data.SmokeSpot
import com.example.data.StashStrain
import com.example.data.NewsPreferences
import com.example.data.UserProfile
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DataPrivacyHubScreen(
    currentUserId: String,
    profile: UserProfile,
    sessions: List<SessionEntry>,
    stash: List<StashStrain>,
    spots: List<SmokeSpot>,
    ownPosts: List<CommunityPost>,
    followingCount: Int,
    ownedCards: List<CollectibleCard>,
    packProgress: PackProgress,
    cardTrades: List<CardTrade>,
    newsPreferences: NewsPreferences,
    onReplayTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val uniqueCardKeys = remember(ownedCards) {
        ownedCards.map {
            val id = it.catalogId.ifBlank { it.strainName.lowercase() }
            "${id}_${CardRarity.fromRaw(it.rarityTier).name}"
        }.toSet().size
    }
    val activeTradesCount = remember(cardTrades, currentUserId) {
        cardTrades.count {
            (it.proposerId == currentUserId || it.responderId == currentUserId) &&
                it.status in setOf("OPEN", "PROPOSED", "COUNTERED", "ACCEPTED")
        }
    }
    val completedTradesCount = remember(profile, cardTrades, currentUserId) {
        maxOf(
            profile.completedTrades.toInt(),
            cardTrades.count {
                (it.proposerId == currentUserId || it.responderId == currentUserId) &&
                    it.status == "COMPLETED"
            }
        )
    }

    val shareExport: () -> Unit = {
        val exportedAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val summaryText = buildString {
            appendLine("TerpKit Personal Data Summary ($exportedAt)")
            appendLine("Member: ${profile.displayName.ifBlank { "TerpKit Member" }}")
            if (profile.handle.isNotBlank()) appendLine("Handle: @${profile.handle.removePrefix("@")}")
            appendLine("App Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine()
            appendLine("--- Private Account Records ---")
            appendLine("Journal Sessions: ${sessions.size}")
            appendLine("Stash Shelf Jars: ${stash.size} (${stash.count { it.inStock }} in stock)")
            appendLine("Saved Smoke Spots: ${spots.size}")
            appendLine("Weekly Pack Progress: ${packProgress.daysTowardsNextPack}/7 days (${packProgress.unopenedPacks.size} unopened packs, ${packProgress.weeksCompleted} weeks completed)")
            appendLine("News Followed: ${newsPreferences.followedTopics.size} topics, ${newsPreferences.followedSources.size} sources")
            appendLine()
            appendLine("--- Collectible Cards & Trading ---")
            appendLine("Owned Cards: ${ownedCards.size} total ($uniqueCardKeys / ${BotanicalCardCatalog.totalUniqueCards} unique)")
            appendLine("Wishlist Items: ${profile.wishlistKeys.size}")
            appendLine("Active Trades: $activeTradesCount | Completed Trades: $completedTradesCount | Trade Kudos: ${profile.tradeKudos}")
            appendLine()
            appendLine("--- Community Activity ---")
            appendLine("Shared Posts: ${ownPosts.size} | Following: $followingCount")
            if (sessions.isNotEmpty()) {
                appendLine()
                appendLine("--- Recent Sessions (up to 15) ---")
                sessions.take(15).forEach { s ->
                    appendLine("• ${s.strainName} (${s.strainType}) · ${s.method} · ${s.rating}/5")
                }
            }
            if (spots.isNotEmpty()) {
                appendLine()
                appendLine("--- Saved Smoke Spots ---")
                spots.forEach { sp ->
                    appendLine("• ${sp.name} (${String.format(Locale.US, "%.4f, %.4f", sp.latitude, sp.longitude)})")
                }
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "TerpKit Personal Data Summary")
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }
        context.startActivity(Intent.createChooser(intent, "Share TerpKit Summary"))
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 56.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero brand & export card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_terpkit_logo),
                                    contentDescription = "TerpKit logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "All Your TerpKit Data",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${RealStrainCatalog.strains.size} real strains · ${BotanicalCardCatalog.totalUniqueCards} collectible cards",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = shareExport,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("data_hub_export_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Export Summary")
                            }
                            FilledTonalButton(
                                onClick = onReplayTutorial,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("data_hub_tutorial_button")
                            ) {
                                Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Tutorial")
                            }
                        }
                    }
                }
            }

            // Unified data metrics grid
            item {
                Text(
                    text = "ACCOUNT SNAPSHOT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DataMetricTile("Sessions", "${sessions.size}", "Private logs", Modifier.weight(1f))
                        DataMetricTile("Stash Jars", "${stash.size}", "${stash.count { it.inStock }} in stock", Modifier.weight(1f))
                        DataMetricTile("Smoke Spots", "${spots.size}", "Keyless pins", Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DataMetricTile(
                            label = "Art Cards",
                            value = "$uniqueCardKeys",
                            sublabel = "${ownedCards.size} total owned",
                            modifier = Modifier.weight(1f),
                            accent = MaterialTheme.colorScheme.tertiary
                        )
                        DataMetricTile(
                            label = "Weekly Packs",
                            value = "${packProgress.unopenedPacks.size}",
                            sublabel = "${packProgress.daysTowardsNextPack}/7 check-ins",
                            modifier = Modifier.weight(1f),
                            accent = MaterialTheme.colorScheme.tertiary
                        )
                        DataMetricTile(
                            label = "Trades",
                            value = "$completedTradesCount",
                            sublabel = "$activeTradesCount active",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DataMetricTile("Shared Posts", "${ownPosts.size}", "Community feed", Modifier.weight(1f))
                        DataMetricTile("Following", "$followingCount", "Members", Modifier.weight(1f))
                        DataMetricTile("Wishlist", "${profile.wishlistKeys.size}", "${newsPreferences.followedTopics.size} news topics", Modifier.weight(1f))
                    }
                }
            }

            // Security & Privacy transparency card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Security & Play Store Transparency",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        PrivacyRow(
                            icon = Icons.Rounded.Lock,
                            title = "Private to Your Account",
                            body = "Session journals, stash shelf, smoke spot coordinates, pack check-ins, card vault, and news preferences are strictly locked to your signed-in Google account."
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        PrivacyRow(
                            icon = Icons.Rounded.Public,
                            title = "Shared Only When You Choose",
                            body = "Only community posts you publish, your customizable member profile, and card trades you list are visible to other signed-in members."
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        PrivacyRow(
                            icon = Icons.Rounded.VerifiedUser,
                            title = "Zero Ads · Zero Embedded API Keys",
                            body = "No advertising SDKs, no real-money transactions, no broad storage permissions, and no Google Maps or third-party API keys bundled inside the app file."
                        )
                    }
                }
            }

            // Version & educational reference note
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TerpKit v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Strain lineage, terpenes, and typical lab ranges are provided for educational and personal journaling reference only. TerpKit does not sell, distribute, or provide medical advice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DataMetricTile(
    label: String,
    value: String,
    sublabel: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PrivacyRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
