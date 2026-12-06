package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvatarFrameStyle
import com.example.data.CommunityPost
import com.example.data.MediaCodecHelper
import com.example.data.ProfileAccentTheme
import com.example.data.ProfileBannerTheme
import com.example.data.StrainType
import com.example.data.UserProfile
import com.example.ui.components.MakerCrownBadge
import com.example.ui.components.OrbitingProfileAvatar
import com.example.ui.components.ProfileBannerBackground
import com.example.ui.components.TraderReputationStrip
import com.example.ui.components.profileAccentColor
import com.example.ui.components.strainTypeColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    fallbackName: String,
    isOwnProfile: Boolean,
    isFollowing: Boolean,
    followingCount: Int,
    ownSessionCount: Int,
    userPosts: List<CommunityPost>,
    likedPostIds: Set<String>,
    isSaving: Boolean,
    onSaveProfile: (UserProfile, () -> Unit) -> Unit,
    onToggleFollow: (targetUserId: String, targetName: String) -> Unit,
    onToggleLike: (String) -> Unit,
    isCurrentUserMaker: Boolean = false,
    onStartDirectTrade: ((targetUserId: String, targetName: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showEditSheet by remember { mutableStateOf(false) }

    val resolvedName = profile.displayName.trim().ifBlank { fallbackName.ifBlank { "TerpKit Member" } }
    val bannerTheme = remember(profile.bannerTheme) { ProfileBannerTheme.fromRaw(profile.bannerTheme) }
    val accentTheme = remember(profile.accentTheme) { ProfileAccentTheme.fromRaw(profile.accentTheme) }
    val frameStyle = remember(profile.avatarFrame) { AvatarFrameStyle.fromRaw(profile.avatarFrame) }
    val accentColor = remember(accentTheme) { profileAccentColor(accentTheme) }
    val totalLikes = remember(userPosts) { userPosts.sumOf { it.likeCount } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Customizable Card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_hero_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Banner + Orbiting Avatar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(216.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ProfileBannerBackground(
                                bannerTheme = bannerTheme,
                                accentColor = accentColor,
                                modifier = Modifier.fillMaxSize()
                            )
                            OrbitingProfileAvatar(
                                avatarEmoji = profile.avatarEmoji,
                                avatarPhotoBase64 = profile.avatarPhotoBase64,
                                orbitingEmojis = profile.orbitingEmojis,
                                accentColor = accentColor,
                                frameStyle = frameStyle,
                                avatarSize = 104.dp
                            )
                        }

                        // Name, Handle, Status, Action & Bio
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = resolvedName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            if (profile.isMaker || (isOwnProfile && isCurrentUserMaker)) {
                                MakerCrownBadge(compact = false)
                            }

                            if (profile.handle.isNotBlank()) {
                                Text(
                                    text = "@${profile.handle.removePrefix("@")}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = accentColor
                                )
                            }

                            if (profile.statusText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accentColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(accentColor)
                                        )
                                        Text(
                                            text = profile.statusText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Bio
                            if (profile.bio.isNotBlank()) {
                                Text(
                                    text = profile.bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            } else if (isOwnProfile) {
                                TextButton(onClick = { showEditSheet = true }) {
                                    Text(
                                        text = stringResource(id = R.string.profile_bio_placeholder),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            // Trader Reputation Strip
                            TraderReputationStrip(
                                profile = profile,
                                compact = true
                            )

                            // Primary Action (Edit or Follow + Trade)
                            Spacer(Modifier.height(2.dp))
                            if (isOwnProfile) {
                                FilledTonalButton(
                                    onClick = { showEditSheet = true },
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = accentColor.copy(alpha = 0.2f),
                                        contentColor = accentColor
                                    ),
                                    modifier = Modifier.testTag("profile_edit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.size(8.dp))
                                    Text(stringResource(id = R.string.profile_edit))
                                }
                            } else if (profile.userId.isNotBlank()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isFollowing) {
                                        FilledTonalButton(
                                            onClick = { onToggleFollow(profile.userId, resolvedName) },
                                            shape = RoundedCornerShape(24.dp),
                                            modifier = Modifier.testTag("profile_follow_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PersonRemove,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.size(8.dp))
                                            Text("Following")
                                        }
                                    } else {
                                        Button(
                                            onClick = { onToggleFollow(profile.userId, resolvedName) },
                                            shape = RoundedCornerShape(24.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accentColor,
                                                contentColor = MaterialTheme.colorScheme.background
                                            ),
                                            modifier = Modifier.testTag("profile_follow_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PersonAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.size(8.dp))
                                            Text("Follow")
                                        }
                                    }
                                    if (onStartDirectTrade != null) {
                                        FilledTonalButton(
                                            onClick = { onStartDirectTrade(profile.userId, resolvedName) },
                                            shape = RoundedCornerShape(24.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier.testTag("profile_trade_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SwapHoriz,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.size(6.dp))
                                            Text("Trade")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatTile(
                        value = userPosts.size.toString(),
                        label = "Posts",
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatTile(
                        value = totalLikes.toString(),
                        label = "Likes",
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (isOwnProfile) {
                        ProfileStatTile(
                            value = followingCount.toString(),
                            label = "Following",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            value = ownSessionCount.toString(),
                            label = "Sessions",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        ProfileStatTile(
                            value = profile.orbitingEmojis.size.toString(),
                            label = "Charms",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Favorites & Vibe Tags Card
            if (profile.favoriteStrain.isNotBlank() || profile.preferredMethod.isNotBlank() || profile.vibeTags.isNotEmpty()) {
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
                            if (profile.favoriteStrain.isNotBlank() || profile.preferredMethod.isNotBlank()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (profile.favoriteStrain.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LocalFlorist,
                                                    contentDescription = null,
                                                    tint = accentColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Go-To: ${profile.favoriteStrain}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                    if (profile.preferredMethod.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Spa,
                                                    contentDescription = null,
                                                    tint = accentColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = profile.preferredMethod,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (profile.vibeTags.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    profile.vibeTags.forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = accentColor.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.32f))
                                        ) {
                                            Text(
                                                text = tag,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = accentColor,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section Title: Shared Sessions
            item {
                Text(
                    text = if (isOwnProfile) "Your Shared Sessions" else "Shared Sessions",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            if (userPosts.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                id = if (isOwnProfile) {
                                    R.string.profile_empty_posts_own
                                } else {
                                    R.string.profile_empty_posts_other
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(userPosts, key = { it.id }) { post ->
                    ProfilePostSummaryCard(
                        post = post,
                        isLiked = post.id in likedPostIds,
                        accentColor = accentColor,
                        onToggleLike = { onToggleLike(post.id) }
                    )
                }
            }
        }
    }

    if (showEditSheet && isOwnProfile) {
        EditProfileSheet(
            initialProfile = profile.copy(displayName = resolvedName),
            isSaving = isSaving,
            onDismiss = { showEditSheet = false },
            onSave = { updated ->
                onSaveProfile(updated) {
                    showEditSheet = false
                }
            }
        )
    }
}

@Composable
private fun ProfileStatTile(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePostSummaryCard(
    post: CommunityPost,
    isLiked: Boolean,
    accentColor: Color,
    onToggleLike: () -> Unit
) {
    val strainType = StrainType.fromRaw(post.strainType)
    val typeColor = strainTypeColor(strainType)
    val dateText = remember(post.createdAt) {
        post.createdAt?.toDate()?.let {
            SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(it)
        } ?: "Just now"
    }
    val thumbBitmap = remember(post.id, post.thumbnailBase64) {
        MediaCodecHelper.decodeBase64ToImageBitmap(post.thumbnailBase64)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(typeColor)
                    )
                    Text(
                        text = post.strainName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap,
                    contentDescription = post.strainName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (post.effects.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.effects.take(4).forEach { eff ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = eff,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        append(strainType.label)
                        if (post.hitCount > 0L) append(" · ${post.hitCount} hits")
                        if (post.areaLabel.isNotBlank()) append(" · ${post.areaLabel}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    onClick = onToggleLike,
                    shape = RoundedCornerShape(50),
                    color = if (isLiked) accentColor.copy(alpha = 0.18f) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like post",
                            tint = if (isLiked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = post.likeCount.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = if (isLiked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
