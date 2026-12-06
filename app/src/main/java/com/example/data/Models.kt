package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StrainType(val label: String) {
    INDICA("Indica"),
    SATIVA("Sativa"),
    HYBRID("Hybrid"),
    CBD("CBD");

    companion object {
        fun fromRaw(raw: String?): StrainType =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: HYBRID
    }
}

enum class ConsumptionMethod(val label: String) {
    JOINT("Joint"),
    PIPE("Pipe"),
    BONG("Bong"),
    VAPE("Vape"),
    DAB("Dab"),
    EDIBLE("Edible"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): ConsumptionMethod =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: VAPE
    }
}

enum class CommunityMediaType(val raw: String) {
    NONE("NONE"),
    IMAGE("IMAGE"),
    VIDEO("VIDEO");

    companion object {
        fun fromRaw(raw: String?): CommunityMediaType =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class TimeOfDaySlot(val label: String, val defaultHour: Int) {
    MORNING("Morning", 9),
    AFTERNOON("Afternoon", 14),
    EVENING("Evening", 19),
    LATE_NIGHT("Late Night", 23);

    companion object {
        fun fromHour(hourOfDay: Int): TimeOfDaySlot = when (hourOfDay) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            in 17..20 -> EVENING
            else -> LATE_NIGHT
        }

        fun fromRaw(raw: String?): TimeOfDaySlot? =
            entries.firstOrNull {
                it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            }
    }
}

@Keep
@IgnoreExtraProperties
data class SessionMoment(
    val timestampSeconds: Long = 0L,
    val note: String = ""
)

@Keep
@IgnoreExtraProperties
data class SessionEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val strainName: String = "",
    val strainType: String = StrainType.HYBRID.label,
    val method: String = ConsumptionMethod.VAPE.label,
    val thcPercent: Double = 0.0,
    val cbdPercent: Double = 0.0,
    val dosage: String = "",
    val intention: String = "",
    val setting: String = "",
    val moodBefore: Long = 0L,
    val moodAfter: Long = 0L,
    val feelingRating: Long = 0L,
    val timeOfDay: String = "",
    val sessionTimestampMillis: Long = 0L,
    val hitCount: Long = 0L,
    val moments: List<SessionMoment> = emptyList(),
    val spotId: String = "",
    val spotName: String = "",
    val terpenes: List<String> = emptyList(),
    val aromas: List<String> = emptyList(),
    val effects: List<String> = emptyList(),
    val sideEffects: List<String> = emptyList(),
    val rating: Long = 5L,
    val durationSeconds: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveTimestampMillis(): Long =
        sessionTimestampMillis.takeIf { it > 0L }
            ?: createdAt?.toDate()?.time
            ?: System.currentTimeMillis()

    fun effectiveFeelingRating(): Int? =
        feelingRating.toInt().takeIf { it in 1..10 }
}

@Keep
@IgnoreExtraProperties
data class StashStrain(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val strainType: String = StrainType.HYBRID.label,
    val thcPercent: Double = 0.0,
    val cbdPercent: Double = 0.0,
    val terpenes: List<String> = emptyList(),
    val aromas: List<String> = emptyList(),
    val favorite: Boolean = false,
    val inStock: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmokeSpot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val notes: String = "",
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CollectibleCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val catalogId: String = "",
    val strainName: String = "",
    val strainType: String = StrainType.HYBRID.label,
    val effects: List<String> = emptyList(),
    val terpenes: List<String> = emptyList(),
    val thcLabel: String = "",
    val rarityTier: String = CardRarity.COMMON.label,
    val cardSeed: Long = 0L,
    @ServerTimestamp val unlockedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeCardItem(
    val cardId: String = "",
    val catalogId: String = "",
    val strainName: String = "",
    val strainType: String = StrainType.HYBRID.label,
    val rarityTier: String = CardRarity.COMMON.label,
    val thcLabel: String = "",
    val cardSeed: Long = 0L,
    val effects: List<String> = emptyList(),
    val terpenes: List<String> = emptyList()
) {
    fun toCollectibleCard(ownerId: String = "", fallbackId: String = ""): CollectibleCard = CollectibleCard(
        id = cardId.ifBlank { fallbackId },
        userId = ownerId,
        catalogId = catalogId,
        strainName = strainName,
        strainType = strainType,
        effects = effects,
        terpenes = terpenes,
        thcLabel = thcLabel,
        rarityTier = rarityTier.ifBlank { CardRarity.COMMON.label },
        cardSeed = cardSeed
    )

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "cardId" to cardId.trim().ifBlank { "vault_${catalogId.ifBlank { strainName }}" }.take(128),
        "catalogId" to catalogId.trim().take(60),
        "strainName" to strainName.trim().take(80),
        "strainType" to StrainType.fromRaw(strainType).label,
        "rarityTier" to CardRarity.fromRaw(rarityTier).label,
        "thcLabel" to thcLabel.trim().take(24),
        "cardSeed" to cardSeed.coerceIn(0L, 1_000_000L),
        "effects" to effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
        "terpenes" to terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5)
    )
}

fun CollectibleCard.toTradeCardItem(): TradeCardItem = TradeCardItem(
    cardId = id.trim().ifBlank { "vault_${catalogId.ifBlank { strainName }}" },
    catalogId = catalogId.trim(),
    strainName = strainName.trim(),
    strainType = StrainType.fromRaw(strainType).label,
    rarityTier = CardRarity.fromRaw(rarityTier).label,
    thcLabel = thcLabel.trim(),
    cardSeed = cardSeed.coerceIn(0L, 1_000_000L),
    effects = effects.take(6),
    terpenes = terpenes.take(5)
)

@Keep
@IgnoreExtraProperties
data class CardTrade(
    @DocumentId val id: String = "",
    val status: String = "OPEN", // OPEN, PROPOSED, COUNTERED, ACCEPTED, COMPLETED, CANCELLED
    val proposerId: String = "",
    val proposerName: String = "",
    val proposerIsMaker: Boolean = false,
    val targetUserId: String = "",
    val targetUserName: String = "",
    val offeredCardId: String = "",
    val offeredCatalogId: String = "",
    val offeredStrainName: String = "",
    val offeredStrainType: String = StrainType.HYBRID.label,
    val offeredRarity: String = CardRarity.COMMON.label,
    val offeredThcLabel: String = "",
    val offeredCardSeed: Long = 0L,
    val offeredEffects: List<String> = emptyList(),
    val offeredTerpenes: List<String> = emptyList(),
    val offeredCards: List<TradeCardItem> = emptyList(),
    val wantedNote: String = "",
    val responderId: String = "",
    val responderName: String = "",
    val responderIsMaker: Boolean = false,
    val responderCardId: String = "",
    val responderCatalogId: String = "",
    val responderStrainName: String = "",
    val responderStrainType: String = StrainType.HYBRID.label,
    val responderRarity: String = "",
    val responderThcLabel: String = "",
    val responderCardSeed: Long = 0L,
    val responderEffects: List<String> = emptyList(),
    val responderTerpenes: List<String> = emptyList(),
    val responderCards: List<TradeCardItem> = emptyList(),
    val lastActorId: String = "",
    val acceptedById: String = "",
    val roundCount: Long = 0L,
    val negotiationNote: String = "",
    val kudosByProposer: Boolean = false,
    val kudosByResponder: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isDirectInvite: Boolean
        get() = targetUserId.isNotBlank()

    fun effectiveLastActorId(): String = when {
        lastActorId.isNotBlank() -> lastActorId
        status == "PROPOSED" -> responderId
        else -> proposerId
    }

    fun effectiveAcceptedById(): String =
        acceptedById.ifBlank { proposerId }

    fun toOfferedCard(): CollectibleCard = CollectibleCard(
        id = offeredCardId.ifBlank { "trade_off_$id" },
        userId = proposerId,
        catalogId = offeredCatalogId,
        strainName = offeredStrainName,
        strainType = offeredStrainType,
        effects = offeredEffects,
        terpenes = offeredTerpenes,
        thcLabel = offeredThcLabel,
        rarityTier = offeredRarity,
        cardSeed = offeredCardSeed
    )

    fun toResponderCard(): CollectibleCard? {
        if (responderStrainName.isBlank()) return null
        return CollectibleCard(
            id = responderCardId.ifBlank { "trade_res_$id" },
            userId = responderId,
            catalogId = responderCatalogId,
            strainName = responderStrainName,
            strainType = responderStrainType,
            effects = responderEffects,
            terpenes = responderTerpenes,
            thcLabel = responderThcLabel,
            rarityTier = responderRarity.ifBlank { CardRarity.COMMON.label },
            cardSeed = responderCardSeed
        )
    }

    fun resolvedOfferedCards(): List<CollectibleCard> =
        if (offeredCards.isNotEmpty()) {
            offeredCards.mapIndexed { idx, item ->
                item.toCollectibleCard(ownerId = proposerId, fallbackId = "trade_off_${id}_$idx")
            }
        } else if (offeredStrainName.isNotBlank()) {
            listOf(toOfferedCard())
        } else {
            emptyList()
        }

    fun resolvedResponderCards(): List<CollectibleCard> =
        if (responderCards.isNotEmpty()) {
            responderCards.mapIndexed { idx, item ->
                item.toCollectibleCard(ownerId = responderId, fallbackId = "trade_res_${id}_$idx")
            }
        } else {
            toResponderCard()?.let(::listOf).orEmpty()
        }
}

@Keep
@IgnoreExtraProperties
data class WonderTradeCapsule(
    @DocumentId val id: String = "",
    val status: String = "WAITING", // WAITING, MATCHED, CLAIMED, CANCELLED
    val senderId: String = "",
    val senderName: String = "",
    val senderIsMaker: Boolean = false,
    val senderCard: TradeCardItem = TradeCardItem(),
    val matcherId: String = "",
    val matcherName: String = "",
    val matcherIsMaker: Boolean = false,
    val matcherCard: TradeCardItem? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val strainName: String = "",
    val strainType: String = StrainType.HYBRID.label,
    val effects: List<String> = emptyList(),
    val hitCount: Long = 0L,
    val moodBefore: Long = 0L,
    val moodAfter: Long = 0L,
    val caption: String = "",
    val spotName: String = "",
    val hasLocation: Boolean = false,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val areaLabel: String = "",
    val mediaType: String = CommunityMediaType.NONE.raw,
    val thumbnailBase64: String = "",
    val localMediaUri: String = "",
    val likeCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowingEntry(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    val targetName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WellnessSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val weeklySessionGoal: Long = 5L,
    val tBreakActive: Boolean = false,
    val tBreakGoalDays: Long = 7L,
    val tBreakStartedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NewsPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val followedTopics: List<String> = emptyList(),
    val followedSources: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val hasAnyFollows: Boolean
        get() = followedTopics.isNotEmpty() || followedSources.isNotEmpty()
}

enum class ProfileBannerTheme(val raw: String, val label: String) {
    FOREST("FOREST", "Forest"),
    TWILIGHT("TWILIGHT", "Twilight"),
    SUNSET("SUNSET", "Sunset"),
    LAVENDER("LAVENDER", "Lavender"),
    COSMIC("COSMIC", "Cosmic"),
    EMBER("EMBER", "Ember");

    companion object {
        fun fromRaw(raw: String?): ProfileBannerTheme =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: FOREST
    }
}

enum class ProfileAccentTheme(val raw: String, val label: String) {
    SAGE("SAGE", "Sage"),
    AMBER("AMBER", "Amber"),
    LAVENDER("LAVENDER", "Lavender"),
    TEAL("TEAL", "Teal"),
    ROSE("ROSE", "Rose"),
    SKY("SKY", "Sky");

    companion object {
        fun fromRaw(raw: String?): ProfileAccentTheme =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: SAGE
    }
}

enum class AvatarFrameStyle(val raw: String, val label: String) {
    NONE("NONE", "Clean"),
    GLOW("GLOW", "Soft Glow"),
    DOUBLE("DOUBLE", "Double Ring"),
    BOTANICAL("BOTANICAL", "Botanical"),
    PRISM("PRISM", "Prism");

    companion object {
        fun fromRaw(raw: String?): AvatarFrameStyle =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: GLOW
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val bio: String = "",
    val statusText: String = "",
    val avatarEmoji: String = "🌿",
    val avatarPhotoBase64: String = "",
    val orbitingEmojis: List<String> = listOf("✨", "🌙", "🔥"),
    val bannerTheme: String = ProfileBannerTheme.FOREST.raw,
    val accentTheme: String = ProfileAccentTheme.SAGE.raw,
    val avatarFrame: String = AvatarFrameStyle.GLOW.raw,
    val favoriteStrain: String = "",
    val preferredMethod: String = "",
    val vibeTags: List<String> = emptyList(),
    val isMaker: Boolean = false,
    val wishlistKeys: List<String> = emptyList(),
    val completedTrades: Long = 0L,
    val tradeStreak: Long = 0L,
    val lastTradeDay: String = "",
    val tradeKudos: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class RealStrainInfo(
    val id: String,
    val name: String,
    val type: StrainType,
    val genetics: String,
    val thcMin: Int,
    val thcMax: Int,
    val cbdPercent: Double,
    val terpenes: List<String>,
    val aromas: List<String>,
    val effects: List<String>,
    val sideEffects: List<String>,
    val description: String,
    val bestTime: String
) {
    val thcRangeLabel: String
        get() = "$thcMin–$thcMax% THC"
    val cbdLabel: String
        get() = if (cbdPercent >= 1.0) "${cbdPercent.toInt()}% CBD" else "${cbdPercent}% CBD"
}

data class CuratedDailyStrain(
    val name: String,
    val type: StrainType,
    val genetics: String,
    val thcLabel: String,
    val cbdLabel: String,
    val terpenes: List<String>,
    val aromas: List<String>,
    val effects: List<String>,
    val note: String,
    val isFromStash: Boolean
)

object BotanicalCatalog {
    val defaultIntentions = listOf(
        "Unwind",
        "Sleep",
        "Create",
        "Focus",
        "Social",
        "Relief"
    )

    val defaultSettings = listOf(
        "Solo",
        "With Friends",
        "Outdoors",
        "Evening",
        "Morning"
    )

    val defaultTerpenes = listOf(
        "Myrcene",
        "Limonene",
        "Caryophyllene",
        "Pinene",
        "Linalool",
        "Terpinolene",
        "Humulene"
    )

    val defaultAromas = listOf(
        "Citrus",
        "Pine",
        "Earthy",
        "Sweet",
        "Diesel",
        "Floral",
        "Berry"
    )

    val defaultEffects = listOf(
        "Relaxed",
        "Calm",
        "Creative",
        "Focused",
        "Uplifted",
        "Euphoric",
        "Sleepy",
        "Giggly",
        "Hungry",
        "Energetic"
    )

    val defaultSideEffects = listOf(
        "Dry Mouth",
        "Red Eyes",
        "Couch Lock",
        "Foggy",
        "Anxious",
        "Dizzy"
    )

    val moodLabels = mapOf(
        1 to "Rough",
        2 to "Low",
        3 to "Okay",
        4 to "Good",
        5 to "Great"
    )

    val feelingLabels = mapOf(
        1 to "Awful",
        2 to "Rough",
        3 to "Unsettled",
        4 to "Low",
        5 to "Neutral",
        6 to "Okay",
        7 to "Chill",
        8 to "Uplifted",
        9 to "Great",
        10 to "Blissful"
    )

    val positiveMessages = listOf(
        "The only way to make sense out of change is to plunge into it, move with it, and join the dance. — Alan Watts",
        "Ancient herbalists understood that cannabis was not merely a plant, but an apothecary of peace bridging earth and consciousness.",
        "Trust the flow of the universe. Breathe in stillness, exhale tension, and let your mind expand gently.",
        "In 2737 BCE, Emperor Shen Nung documented cannabis as the Liberator of Sin — an ancient sacrament of balance.",
        "You are the universe experiencing itself in human form. Take a quiet moment to savor the vibration.",
        "Terpenes are nature's scented language;myrcene and limonene whisper secrets shared by pine forests and ancient blossoms.",
        "To plant a garden is to believe in tomorrow. Tend your inner state with kindness and curiosity.",
        "Flow like water, shine like the sun, and remember that peace is found in the present breath.",
        "For millennia across Eurasia and the Americas, sacred smoke has gathered seekers around the fire of community and reflection.",
        "When you change the way you look at things, the things you look at change. Enjoy the shift.",
        "Herbal wisdom teaches us patience: healing and clarity bloom at their own natural rhythm.",
        "Be like a tree: stay grounded, reach for the light, and let go of what you no longer need."
    )

    val profileEmojiPalette = listOf(
        "🌿", "✨", "🌙", "🔥", "🍃", "☁️",
        "🎧", "🌅", "🪐", "🦋", "🍄", "🌸",
        "☕", "🎨", "🌲", "⚡", "💫", "🌊",
        "🪴", "🕯️", "🎸", "🧘", "🍋", "💜"
    )

    val profileVibeTags = listOf(
        "Night Owl",
        "Terp Hunter",
        "Music Lover",
        "Nature Walks",
        "Creative",
        "Social Sesh",
        "Solo Chill",
        "Flavor Chaser",
        "Microdoser",
        "Stargazer",
        "Vinyl & Chill",
        "Early Bird"
    )
}
