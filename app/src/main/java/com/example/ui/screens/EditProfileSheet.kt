package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarFrameStyle
import com.example.data.BotanicalCatalog
import com.example.data.ConsumptionMethod
import com.example.data.MediaCodecHelper
import com.example.data.ProfileAccentTheme
import com.example.data.ProfileBannerTheme
import com.example.data.UserProfile
import com.example.ui.components.OrbitingProfileAvatar
import com.example.ui.components.ProfileBannerBackground
import com.example.ui.components.profileAccentColor
import com.example.ui.components.profileBannerColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditProfileSheet(
    initialProfile: UserProfile,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var displayName by remember(initialProfile.userId) { mutableStateOf(initialProfile.displayName) }
    var handle by remember(initialProfile.userId) { mutableStateOf(initialProfile.handle) }
    var statusText by remember(initialProfile.userId) { mutableStateOf(initialProfile.statusText) }
    var bio by remember(initialProfile.userId) { mutableStateOf(initialProfile.bio) }
    var avatarEmoji by remember(initialProfile.userId) {
        mutableStateOf(initialProfile.avatarEmoji.ifBlank { "🌿" })
    }
    var avatarPhotoBase64 by remember(initialProfile.userId) { mutableStateOf(initialProfile.avatarPhotoBase64) }
    var orbitingEmojis by remember(initialProfile.userId) { mutableStateOf(initialProfile.orbitingEmojis.take(6)) }
    var bannerTheme by remember(initialProfile.userId) {
        mutableStateOf(ProfileBannerTheme.fromRaw(initialProfile.bannerTheme))
    }
    var accentTheme by remember(initialProfile.userId) {
        mutableStateOf(ProfileAccentTheme.fromRaw(initialProfile.accentTheme))
    }
    var avatarFrame by remember(initialProfile.userId) {
        mutableStateOf(AvatarFrameStyle.fromRaw(initialProfile.avatarFrame))
    }
    var favoriteStrain by remember(initialProfile.userId) { mutableStateOf(initialProfile.favoriteStrain) }
    var preferredMethod by remember(initialProfile.userId) { mutableStateOf(initialProfile.preferredMethod) }
    var vibeTags by remember(initialProfile.userId) { mutableStateOf(initialProfile.vibeTags.take(6)) }
    var isEncodingPhoto by remember { mutableStateOf(false) }

    val accentColor = remember(accentTheme) { profileAccentColor(accentTheme) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingPhoto = true
                val encoded = MediaCodecHelper.encodeImageToCompactBase64(context, uri)
                if (encoded.isNotBlank()) {
                    avatarPhotoBase64 = encoded
                }
                isEncodingPhoto = false
            }
        }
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.profile_edit),
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(id = R.string.action_cancel)
                    )
                }
            }

            // Live Interactive Preview Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(204.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileBannerBackground(
                        bannerTheme = bannerTheme,
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OrbitingProfileAvatar(
                            avatarEmoji = avatarEmoji,
                            avatarPhotoBase64 = avatarPhotoBase64,
                            orbitingEmojis = orbitingEmojis,
                            accentColor = accentColor,
                            frameStyle = avatarFrame,
                            avatarSize = 74.dp
                        )
                        Text(
                            text = displayName.trim().ifBlank { "Your Name" },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Photo Picker Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isEncodingPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_pick_photo_button")
                ) {
                    if (isEncodingPhoto) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(id = R.string.profile_pick_photo))
                }
                if (avatarPhotoBase64.isNotBlank()) {
                    OutlinedButton(
                        onClick = { avatarPhotoBase64 = "" },
                        modifier = Modifier.testTag("profile_remove_photo_button")
                    ) {
                        Text(stringResource(id = R.string.profile_remove_photo))
                    }
                }
            }

            // Center Avatar Emoji Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Avatar Emoji",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BotanicalCatalog.profileEmojiPalette.forEach { emoji ->
                        val selected = avatarPhotoBase64.isBlank() && avatarEmoji == emoji
                        Surface(
                            onClick = {
                                avatarEmoji = emoji
                                avatarPhotoBase64 = ""
                            },
                            shape = CircleShape,
                            color = if (selected) {
                                accentColor.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) accentColor else Color.Transparent
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 21.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            // Floating Emojis Around Avatar (up to 6)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.profile_orbit_title),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${orbitingEmojis.size}/6",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                }
                Text(
                    text = stringResource(id = R.string.profile_orbit_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BotanicalCatalog.profileEmojiPalette.forEach { emoji ->
                        val selected = emoji in orbitingEmojis
                        Surface(
                            onClick = {
                                orbitingEmojis = when {
                                    selected -> orbitingEmojis - emoji
                                    orbitingEmojis.size < 6 -> orbitingEmojis + emoji
                                    else -> orbitingEmojis
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                accentColor.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                width = if (selected) 1.75.dp else 1.dp,
                                color = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("orbit_emoji_${emoji.hashCode()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 19.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            // Banner Theme Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Banner Atmosphere",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileBannerTheme.entries.forEach { theme ->
                        val selected = theme == bannerTheme
                        val stops = remember(theme) { profileBannerColors(theme) }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { bannerTheme = theme }
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 68.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(stops))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Accent Color Dots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Accent Color",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAccentTheme.entries.forEach { theme ->
                        val swatch = profileAccentColor(theme)
                        val selected = theme == accentTheme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { accentTheme = theme }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (selected) 2.5.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = theme.label,
                                        tint = MaterialTheme.colorScheme.background,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) swatch else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Avatar Frame Style
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Avatar Frame",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarFrameStyle.entries.forEach { frame ->
                        FilterChip(
                            selected = avatarFrame == frame,
                            onClick = { avatarFrame = frame },
                            label = { Text(frame.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor.copy(alpha = 0.22f),
                                selectedLabelColor = accentColor
                            )
                        )
                    }
                }
            }

            // Identity & Bio Fields
            OutlinedTextField(
                value = displayName,
                onValueChange = { if (it.length <= 60) displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )

            OutlinedTextField(
                value = handle,
                onValueChange = { raw ->
                    val cleaned = raw.removePrefix("@").replace(Regex("[^A-Za-z0-9._-]"), "")
                    if (cleaned.length <= 32) handle = cleaned
                },
                label = { Text("Handle") },
                prefix = { Text("@") },
                placeholder = { Text("midnightterps") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_handle_input")
            )

            OutlinedTextField(
                value = statusText,
                onValueChange = { if (it.length <= 80) statusText = it },
                label = { Text("Current Vibe / Status") },
                placeholder = { Text("e.g. Vinyl & evening tea") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_status_input")
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 220) bio = it },
                label = { Text("Bio") },
                placeholder = { Text(stringResource(id = R.string.profile_bio_placeholder)) },
                minLines = 3,
                maxLines = 5,
                supportingText = {
                    Text(
                        text = "${bio.length}/220",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_bio_input")
            )

            // Favorites
            OutlinedTextField(
                value = favoriteStrain,
                onValueChange = { if (it.length <= 80) favoriteStrain = it },
                label = { Text("Go-To Strain (Optional)") },
                placeholder = { Text("e.g. Blue Dream, Gelato") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Preferred Method",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConsumptionMethod.entries.forEach { method ->
                        val selected = preferredMethod.equals(method.label, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                preferredMethod = if (selected) "" else method.label
                            },
                            label = { Text(method.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor.copy(alpha = 0.22f),
                                selectedLabelColor = accentColor
                            )
                        )
                    }
                }
            }

            // Personality Vibe Tags (up to 6)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.profile_vibes_title),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${vibeTags.size}/6",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                }
                Text(
                    text = stringResource(id = R.string.profile_vibes_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BotanicalCatalog.profileVibeTags.forEach { tag ->
                        val selected = tag in vibeTags
                        FilterChip(
                            selected = selected,
                            onClick = {
                                vibeTags = when {
                                    selected -> vibeTags - tag
                                    vibeTags.size < 6 -> vibeTags + tag
                                    else -> vibeTags
                                }
                            },
                            label = { Text(tag) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor.copy(alpha = 0.22f),
                                selectedLabelColor = accentColor
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    onSave(
                        initialProfile.copy(
                            displayName = displayName.trim().ifBlank { initialProfile.displayName.ifBlank { "Member" } },
                            handle = handle.trim(),
                            statusText = statusText.trim(),
                            bio = bio.trim(),
                            avatarEmoji = avatarEmoji.ifBlank { "🌿" },
                            avatarPhotoBase64 = avatarPhotoBase64,
                            orbitingEmojis = orbitingEmojis,
                            bannerTheme = bannerTheme.raw,
                            accentTheme = accentTheme.raw,
                            avatarFrame = avatarFrame.raw,
                            favoriteStrain = favoriteStrain.trim(),
                            preferredMethod = preferredMethod.trim(),
                            vibeTags = vibeTags
                        )
                    )
                },
                enabled = !isSaving && !isEncodingPhoto,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_save_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.background
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.profile_save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
