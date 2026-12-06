package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.random.Random

enum class CardArtMovement(
    val label: String,
    val shortLabel: String,
    val accentHex: Long,
    val badgeBgHex: Long
) {
    VINTAGE_BOTANICAL("Vintage Gold Ink", "Vintage Gold", 0xFFE5C17AL, 0xFF1F2A22L),
    TWILIGHT_SYNTHWAVE("Twilight Synthwave", "Synthwave", 0xFFE879F9L, 0xFF1F1230L),
    RETRO_70S("Retro 70s Poster", "Retro 70s", 0xFFF59E0BL, 0xFF2B1C0EL),
    NEON_CYBERPUNK("Neon Cyberpunk", "Cyberpunk", 0xFF00F5D4L, 0xFF0A1B24L),
    JAPANESE_UKIYOE("Ukiyo-e Woodblock", "Ukiyo-e", 0xFFD94A38L, 0xFF261E18L),
    STAINED_GLASS("Stained Glass Nouveau", "Stained Glass", 0xFF34D399L, 0xFF15192BL),
    COMIC_POP_ART("Comic Pop-Art", "Pop-Art", 0xFFFF5C8AL, 0xFF1D1829L),
    WATERCOLOR_GUIDE("Watercolor Field Guide", "Watercolor", 0xFF84A98CL, 0xFF2C2A24L),
    COSMIC_TAROT("Cosmic Tarot Gold", "Cosmic Tarot", 0xFFFBBF24L, 0xFF111428L)
}

enum class CardPosterOverlay {
    NONE,
    ART_DECO_ARCH,
    CELESTIAL_RINGS,
    SUNBURST_CREST,
    SYNTH_HORIZON,
    TERPENE_HEX,
    GROOVY_WAVES
}

data class CardArtStyleVariant(
    val tintTopHex: Long = 0x00000000L,
    val tintBottomHex: Long = 0x00000000L,
    val accentLineHex: Long = 0x00000000L,
    val tintAlpha: Float = 0f,
    val mirrorX: Boolean = false,
    val zoom: Float = 1f,
    val offsetYFraction: Float = 0f,
    val overlay: CardPosterOverlay = CardPosterOverlay.NONE
)

object CardArtworkRegistry {
    // 1. Vintage Gold Ink (10 core illustrated strains)
    val vintageBotanicalIds: Set<String> = setOf(
        "og-kush", "jack-herer", "hindu-kush", "durban-poison", "white-widow",
        "harlequin", "blue-cheese", "wedding-cake", "super-lemon-haze", "mimosa"
    )

    // 2. Twilight Synthwave (10 core illustrated strains)
    val twilightSynthwaveIds: Set<String> = setOf(
        "blue-dream", "northern-lights", "granddaddy-purple", "gelato", "runtz",
        "zkittlez", "mac-1", "gary-payton", "jealousy", "girl-scout-cookies"
    )

    // 3. Retro 70s Poster (10 core illustrated strains)
    val retro70sIds: Set<String> = setOf(
        "purple-haze", "acapulco-gold", "trainwreck", "chemdawg", "sour-diesel",
        "pineapple-express", "ak-47", "green-crack", "strawberry-cough", "gorilla-glue-4"
    )

    // 4. Neon Cyberpunk & Vaporwave (10 strains)
    val neonCyberpunkIds: Set<String> = setOf(
        "permanent-marker", "zoap", "rs11", "oreoz", "gmo-cookies",
        "kush-mints", "slurricane", "death-star", "bruce-banner", "alaskan-thunder-fuck"
    )

    // 5. Japanese Woodblock Ukiyo-e Ink (10 strains)
    val japaneseUkiyoeIds: Set<String> = setOf(
        "master-kush", "afghan-kush", "bubba-kush", "la-confidential", "skywalker-og",
        "white-rhino", "uk-cheese", "critical-kush", "blueberry", "g13"
    )

    // 6. Stained Glass & Art Nouveau (10 strains)
    val stainedGlassIds: Set<String> = setOf(
        "king-louis-xiii", "godfather-og", "ice-cream-cake", "do-si-dos", "purple-punch",
        "forbidden-fruit", "cherry-pie", "cinderella-99", "white-runtz", "biscotti"
    )

    // 7. Comic Pop-Art & Risograph (10 strains)
    val comicPopArtIds: Set<String> = setOf(
        "apple-fritter", "cereal-milk", "bubble-gum", "lemon-cherry-gelato", "tangie",
        "gelonade", "sunset-sherbet", "tropicana-cookies", "peanut-butter-breath", "nyc-diesel"
    )

    // 8. Watercolor Botanical Field Guide (10 strains)
    val watercolorGuideIds: Set<String> = setOf(
        "acdc", "cannatonic", "charlottes-web", "ringos-gift", "maui-wowie",
        "lambs-bread", "chocolope", "colombian-gold", "panama-red", "skunk-1"
    )

    // 9. Cosmic Tarot & Celestial Gold (10 strains)
    val cosmicTarotIds: Set<String> = setOf(
        "tahoe-og", "sfv-og", "kosher-kush", "triangle-kush", "fire-og",
        "larry-og", "super-silver-haze", "amnesia-haze", "headband", "golden-goat"
    )

    private val expansionBasePlate: Map<String, Int> = mapOf(
        // Neon Cyberpunk (alternating between prism greenhouse & rooftop bonsai cube)
        "permanent-marker" to R.drawable.img_art_cyberpunk_1,
        "zoap" to R.drawable.img_art_cyberpunk_2,
        "rs11" to R.drawable.img_art_cyberpunk_1,
        "oreoz" to R.drawable.img_art_cyberpunk_2,
        "gmo-cookies" to R.drawable.img_art_cyberpunk_1,
        "kush-mints" to R.drawable.img_art_cyberpunk_2,
        "slurricane" to R.drawable.img_art_cyberpunk_1,
        "death-star" to R.drawable.img_art_cyberpunk_2,
        "bruce-banner" to R.drawable.img_art_cyberpunk_1,
        "alaskan-thunder-fuck" to R.drawable.img_art_cyberpunk_2,

        // Japanese Ukiyo-e Woodblock (wave + Mt Fuji & moonlit bamboo koi waterfall)
        "master-kush" to R.drawable.img_art_ukiyoe_1,
        "afghan-kush" to R.drawable.img_art_ukiyoe_2,
        "bubba-kush" to R.drawable.img_art_ukiyoe_1,
        "la-confidential" to R.drawable.img_art_ukiyoe_2,
        "skywalker-og" to R.drawable.img_art_ukiyoe_1,
        "white-rhino" to R.drawable.img_art_ukiyoe_2,
        "uk-cheese" to R.drawable.img_art_ukiyoe_1,
        "critical-kush" to R.drawable.img_art_ukiyoe_2,
        "blueberry" to R.drawable.img_art_ukiyoe_1,
        "g13" to R.drawable.img_art_ukiyoe_2,

        // Stained Glass & Art Nouveau (emerald lotus cathedral & luna moth iris garden)
        "king-louis-xiii" to R.drawable.img_art_stained_1,
        "godfather-og" to R.drawable.img_art_stained_2,
        "ice-cream-cake" to R.drawable.img_art_stained_1,
        "do-si-dos" to R.drawable.img_art_stained_2,
        "purple-punch" to R.drawable.img_art_stained_1,
        "forbidden-fruit" to R.drawable.img_art_stained_2,
        "cherry-pie" to R.drawable.img_art_stained_1,
        "cinderella-99" to R.drawable.img_art_stained_2,
        "white-runtz" to R.drawable.img_art_stained_1,
        "biscotti" to R.drawable.img_art_stained_2,

        // Comic Pop-Art & Risograph (citrus protea & cosmic berry milkshake)
        "apple-fritter" to R.drawable.img_art_popart_1,
        "cereal-milk" to R.drawable.img_art_popart_2,
        "bubble-gum" to R.drawable.img_art_popart_2,
        "lemon-cherry-gelato" to R.drawable.img_art_popart_1,
        "tangie" to R.drawable.img_art_popart_1,
        "gelonade" to R.drawable.img_art_popart_1,
        "sunset-sherbet" to R.drawable.img_art_popart_2,
        "tropicana-cookies" to R.drawable.img_art_popart_1,
        "peanut-butter-breath" to R.drawable.img_art_popart_2,
        "nyc-diesel" to R.drawable.img_art_popart_2,

        // Watercolor Botanical Field Guide (lavender/eucalyptus & sunflower/rosemary/fig)
        "acdc" to R.drawable.img_art_watercolor_1,
        "cannatonic" to R.drawable.img_art_watercolor_2,
        "charlottes-web" to R.drawable.img_art_watercolor_1,
        "ringos-gift" to R.drawable.img_art_watercolor_2,
        "maui-wowie" to R.drawable.img_art_watercolor_2,
        "lambs-bread" to R.drawable.img_art_watercolor_1,
        "chocolope" to R.drawable.img_art_watercolor_2,
        "colombian-gold" to R.drawable.img_art_watercolor_2,
        "panama-red" to R.drawable.img_art_watercolor_1,
        "skunk-1" to R.drawable.img_art_watercolor_1,

        // Cosmic Tarot & Celestial Gold (crescent moon chalice & sunburst eye peaks)
        "tahoe-og" to R.drawable.img_art_tarot_1,
        "sfv-og" to R.drawable.img_art_tarot_2,
        "kosher-kush" to R.drawable.img_art_tarot_1,
        "triangle-kush" to R.drawable.img_art_tarot_2,
        "fire-og" to R.drawable.img_art_tarot_2,
        "larry-og" to R.drawable.img_art_tarot_1,
        "super-silver-haze" to R.drawable.img_art_tarot_1,
        "amnesia-haze" to R.drawable.img_art_tarot_2,
        "headband" to R.drawable.img_art_tarot_1,
        "golden-goat" to R.drawable.img_art_tarot_2
    )

    private val perMovementSubTints: Map<CardArtMovement, List<Triple<Long, Long, Long>>> = mapOf(
        CardArtMovement.NEON_CYBERPUNK to listOf(
            Triple(0xFF00F5D4L, 0xFF1A0B2EL, 0xFF00F5D4L),
            Triple(0xFFFF2E93L, 0xFF0A192FL, 0xFFFF7AD9L),
            Triple(0xFFA3E635L, 0xFF101728L, 0xFFA3E635L),
            Triple(0xFF38BDF8L, 0xFF1E1038L, 0xFF7DD3FCL),
            Triple(0xFFC084FCL, 0xFF0E1D2BL, 0xFFE879F9L)
        ),
        CardArtMovement.JAPANESE_UKIYOE to listOf(
            Triple(0xFF1E3A5FL, 0xFF1B1917L, 0xFFD94A38L),
            Triple(0xFF7C2D12L, 0xFF1C1917L, 0xFFEAB308L),
            Triple(0xFF1F4E3DL, 0xFF141816L, 0xFFF3E8D2L),
            Triple(0xFF4C3558L, 0xFF1A161FL, 0xFFE5A98EL),
            Triple(0xFF5C4B28L, 0xFF1A1710L, 0xFFD94A38L)
        ),
        CardArtMovement.STAINED_GLASS to listOf(
            Triple(0xFF059669L, 0xFF1E1B4BL, 0xFFFDE68AL),
            Triple(0xFF9333EAL, 0xFF172554L, 0xFFF9A8D4L),
            Triple(0xFFD97706L, 0xFF1F1633L, 0xFFFCD34DL),
            Triple(0xFF0284C7L, 0xFF132A2EL, 0xFF6EE7B7L),
            Triple(0xFFBE123CL, 0xFF1B1430L, 0xFFFBBF24L)
        ),
        CardArtMovement.COMIC_POP_ART to listOf(
            Triple(0xFFFF5C8AL, 0xFF1E1B4BL, 0xFFFACC15L),
            Triple(0xFF06B6D4L, 0xFF2E1065L, 0xFF4ADE80L),
            Triple(0xFFFB923CL, 0xFF172554L, 0xFFFF5C8AL),
            Triple(0xFFA855F7L, 0xFF14281DL, 0xFF38BDF8L),
            Triple(0xFFEAB308L, 0xFF2B0F26L, 0xFF2DD4BFL)
        ),
        CardArtMovement.WATERCOLOR_GUIDE to listOf(
            Triple(0xFFD8E2DCL, 0xFF3A4F41L, 0xFF6B8F71L),
            Triple(0xFFE8DFF5L, 0xFF4A3F55L, 0xFF9F86C0L),
            Triple(0xFFFDE2C8L, 0xFF5C4033L, 0xFFC98A55L),
            Triple(0xFFD6E6F2L, 0xFF2C4257L, 0xFF6E93B5L),
            Triple(0xFFEAE2B7L, 0xFF4A442DL, 0xFFA69658L)
        ),
        CardArtMovement.COSMIC_TAROT to listOf(
            Triple(0xFF312E81L, 0xFF090B16L, 0xFFFBBF24L),
            Triple(0xFF4C1D95L, 0xFF0D0818L, 0xFFFDE68AL),
            Triple(0xFF115E59L, 0xFF061519L, 0xFFE5C17AL),
            Triple(0xFF701A75L, 0xFF120718L, 0xFFF59E0BL),
            Triple(0xFF1E3A8AL, 0xFF070E1FL, 0xFFFCD34DL)
        )
    )

    fun movementFor(catalogId: String?): CardArtMovement = when (catalogId?.trim()?.lowercase()) {
        in vintageBotanicalIds -> CardArtMovement.VINTAGE_BOTANICAL
        in twilightSynthwaveIds -> CardArtMovement.TWILIGHT_SYNTHWAVE
        in retro70sIds -> CardArtMovement.RETRO_70S
        in neonCyberpunkIds -> CardArtMovement.NEON_CYBERPUNK
        in japaneseUkiyoeIds -> CardArtMovement.JAPANESE_UKIYOE
        in stainedGlassIds -> CardArtMovement.STAINED_GLASS
        in comicPopArtIds -> CardArtMovement.COMIC_POP_ART
        in watercolorGuideIds -> CardArtMovement.WATERCOLOR_GUIDE
        in cosmicTarotIds -> CardArtMovement.COSMIC_TAROT
        else -> CardArtMovement.VINTAGE_BOTANICAL
    }

    /**
     * Subtle per-strain framing & light color shift so the 2 bespoke master plates inside
     * each of the 6 new movements give all 10 strains their own unique collectible look
     * without muddying the original artwork.
     */
    fun styleVariantFor(catalogId: String?, strainName: String?): CardArtStyleVariant {
        val spec = BotanicalCardCatalog.findByNameOrId(catalogId, strainName) ?: return CardArtStyleVariant()
        if (spec.editionNumber <= 30) return CardArtStyleVariant()

        val movement = movementFor(spec.catalogId)
        val palettes = perMovementSubTints[movement] ?: return CardArtStyleVariant()
        val idx = (spec.editionNumber - 31).coerceAtLeast(0)
        val slotInSeries = ((spec.baseSeed + idx) % 10L).toInt()
        val palette = palettes[slotInSeries % palettes.size]

        // Keep light/paper movements super clean (low alpha tint); jewel/neon slightly richer
        val baseAlpha = when (movement) {
            CardArtMovement.WATERCOLOR_GUIDE -> 0.08f
            CardArtMovement.JAPANESE_UKIYOE -> 0.10f
            CardArtMovement.COMIC_POP_ART -> 0.11f
            CardArtMovement.STAINED_GLASS -> 0.13f
            CardArtMovement.COSMIC_TAROT -> 0.14f
            CardArtMovement.NEON_CYBERPUNK -> 0.15f
            else -> 0.14f
        }
        return CardArtStyleVariant(
            tintTopHex = palette.first,
            tintBottomHex = palette.second,
            accentLineHex = palette.third,
            tintAlpha = if (slotInSeries < 2) 0f else baseAlpha + (slotInSeries % 3) * 0.025f,
            mirrorX = slotInSeries % 2 == 1,
            zoom = 1.0f + (slotInSeries % 4) * 0.035f,
            offsetYFraction = when (slotInSeries % 3) {
                0 -> -0.02f
                1 -> 0.018f
                else -> 0f
            },
            overlay = CardPosterOverlay.NONE
        )
    }

    @DrawableRes
    fun drawableResFor(catalogId: String?, strainName: String?): Int? {
        val resolvedId = BotanicalCardCatalog.findByNameOrId(catalogId, strainName)?.catalogId
            ?: catalogId?.trim()?.lowercase()
        return when (resolvedId) {
            "blue-dream" -> R.drawable.img_card_blue_dream
            "og-kush" -> R.drawable.img_card_og_kush
            "sour-diesel" -> R.drawable.img_card_sour_diesel
            "girl-scout-cookies" -> R.drawable.img_card_girl_scout_cookies
            "wedding-cake" -> R.drawable.img_card_wedding_cake
            "northern-lights" -> R.drawable.img_card_northern_lights
            "granddaddy-purple" -> R.drawable.img_card_granddaddy_purple
            "jack-herer" -> R.drawable.img_card_jack_herer
            "gelato" -> R.drawable.img_card_gelato
            "pineapple-express" -> R.drawable.img_card_pineapple_express
            "purple-haze" -> R.drawable.img_card_purple_haze
            "white-widow" -> R.drawable.img_card_white_widow
            "durban-poison" -> R.drawable.img_card_durban_poison
            "runtz" -> R.drawable.img_card_runtz
            "zkittlez" -> R.drawable.img_card_zkittlez
            "gorilla-glue-4" -> R.drawable.img_card_gorilla_glue_4
            "blue-cheese" -> R.drawable.img_card_blue_cheese
            "ak-47" -> R.drawable.img_card_ak_47
            "green-crack" -> R.drawable.img_card_green_crack
            "strawberry-cough" -> R.drawable.img_card_strawberry_cough
            "acapulco-gold" -> R.drawable.img_card_acapulco_gold
            "hindu-kush" -> R.drawable.img_card_hindu_kush
            "super-lemon-haze" -> R.drawable.img_card_super_lemon_haze
            "trainwreck" -> R.drawable.img_card_trainwreck
            "chemdawg" -> R.drawable.img_card_chemdawg
            "mimosa" -> R.drawable.img_card_mimosa
            "mac-1" -> R.drawable.img_card_mac_1
            "gary-payton" -> R.drawable.img_card_gary_payton
            "jealousy" -> R.drawable.img_card_jealousy
            "harlequin" -> R.drawable.img_card_harlequin
            else -> expansionBasePlate[resolvedId]
        }
    }
}

enum class CardPackType(
    val raw: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val cardCount: Int,
    val guaranteedMinRarity: CardRarity,
    val badgeText: String
) {
    DAILY(
        raw = "DAILY",
        title = "Daily Botanical Pack",
        shortTitle = "Daily",
        subtitle = "3 cards · All 9 art styles (90 strains)",
        cardCount = 3,
        guaranteedMinRarity = CardRarity.COMMON,
        badgeText = "3 CARDS"
    ),
    VINTAGE_70S(
        raw = "VINTAGE_70S",
        title = "Artisan Ink & Poster Pack",
        shortTitle = "Artisan",
        subtitle = "3 cards · Retro 70s, Ukiyo-e & Pop-Art · 1 Uncommon+",
        cardCount = 3,
        guaranteedMinRarity = CardRarity.UNCOMMON,
        badgeText = "UNCOMMON+"
    ),
    TWILIGHT(
        raw = "TWILIGHT",
        title = "Neon & Twilight Pack",
        shortTitle = "Neon",
        subtitle = "3 cards · Synthwave, Cyberpunk & Tarot · 1 Rare+",
        cardCount = 3,
        guaranteedMinRarity = CardRarity.RARE,
        badgeText = "RARE+"
    ),
    GOLD_RARE(
        raw = "GOLD_RARE",
        title = "Gold Rare Reserve Pack",
        shortTitle = "Gold Rare",
        subtitle = "4 cards · All 9 art styles · 1 Very Rare+",
        cardCount = 4,
        guaranteedMinRarity = CardRarity.VERY_RARE,
        badgeText = "VERY RARE+"
    );

    fun rollCards(ownerId: String, random: Random = Random): List<CollectibleCard> {
        val themedSpecs = when (this) {
            DAILY, GOLD_RARE -> BotanicalCardCatalog.specs
            VINTAGE_70S -> BotanicalCardCatalog.specs.filter {
                it.catalogId in CardArtworkRegistry.retro70sIds ||
                    it.catalogId in CardArtworkRegistry.japaneseUkiyoeIds ||
                    it.catalogId in CardArtworkRegistry.comicPopArtIds ||
                    it.catalogId in CardArtworkRegistry.watercolorGuideIds
            }
            TWILIGHT -> BotanicalCardCatalog.specs.filter {
                it.catalogId in CardArtworkRegistry.twilightSynthwaveIds ||
                    it.catalogId in CardArtworkRegistry.neonCyberpunkIds ||
                    it.catalogId in CardArtworkRegistry.cosmicTarotIds ||
                    it.catalogId in CardArtworkRegistry.stainedGlassIds
            }
        }.ifEmpty { BotanicalCardCatalog.specs }

        val pickedSpecs = mutableListOf<BotanicalCardSpec>()
        repeat(cardCount) { idx ->
            val pool = if (this == VINTAGE_70S || this == TWILIGHT) {
                if (idx < 2 || random.nextDouble() < 0.78) themedSpecs else BotanicalCardCatalog.specs
            } else {
                BotanicalCardCatalog.specs
            }
            val unused = pool.filter { candidate -> pickedSpecs.none { it.catalogId == candidate.catalogId } }
            val chosen = (unused.ifEmpty { pool })[random.nextInt((unused.ifEmpty { pool }).size)]
            pickedSpecs.add(chosen)
        }

        val rolled = pickedSpecs.mapIndexed { idx, spec ->
            val isGuaranteedSlot = idx == cardCount - 1
            val rarity = rollPackRarity(isGuaranteedSlot, random)
            spec.toCollectibleCard(rarity = rarity, ownerId = ownerId).copy(
                id = "",
                cardSeed = (spec.baseSeed + rarity.order * 1777L + random.nextInt(0, 999)) % 999_999L
            )
        }
        return rolled.sortedBy { CardRarity.fromRaw(it.rarityTier).order }
    }

    private fun rollPackRarity(isGuaranteedSlot: Boolean, random: Random): CardRarity {
        val weights: List<Pair<CardRarity, Double>> = when (this) {
            DAILY -> listOf(
                CardRarity.COMMON to 0.36,
                CardRarity.UNCOMMON to 0.29,
                CardRarity.RARE to 0.18,
                CardRarity.VERY_RARE to 0.10,
                CardRarity.MYTHICAL to 0.05,
                CardRarity.LEGENDARY to 0.02
            )
            VINTAGE_70S -> if (isGuaranteedSlot) {
                listOf(
                    CardRarity.UNCOMMON to 0.42,
                    CardRarity.RARE to 0.30,
                    CardRarity.VERY_RARE to 0.16,
                    CardRarity.MYTHICAL to 0.08,
                    CardRarity.LEGENDARY to 0.04
                )
            } else {
                listOf(
                    CardRarity.COMMON to 0.28,
                    CardRarity.UNCOMMON to 0.34,
                    CardRarity.RARE to 0.21,
                    CardRarity.VERY_RARE to 0.10,
                    CardRarity.MYTHICAL to 0.05,
                    CardRarity.LEGENDARY to 0.02
                )
            }
            TWILIGHT -> if (isGuaranteedSlot) {
                listOf(
                    CardRarity.RARE to 0.48,
                    CardRarity.VERY_RARE to 0.28,
                    CardRarity.MYTHICAL to 0.16,
                    CardRarity.LEGENDARY to 0.08
                )
            } else {
                listOf(
                    CardRarity.COMMON to 0.20,
                    CardRarity.UNCOMMON to 0.32,
                    CardRarity.RARE to 0.26,
                    CardRarity.VERY_RARE to 0.13,
                    CardRarity.MYTHICAL to 0.06,
                    CardRarity.LEGENDARY to 0.03
                )
            }
            GOLD_RARE -> if (isGuaranteedSlot) {
                listOf(
                    CardRarity.VERY_RARE to 0.45,
                    CardRarity.MYTHICAL to 0.35,
                    CardRarity.LEGENDARY to 0.20
                )
            } else {
                listOf(
                    CardRarity.UNCOMMON to 0.18,
                    CardRarity.RARE to 0.36,
                    CardRarity.VERY_RARE to 0.25,
                    CardRarity.MYTHICAL to 0.14,
                    CardRarity.LEGENDARY to 0.07
                )
            }
        }
        val roll = random.nextDouble()
        var sum = 0.0
        for ((rarity, weight) in weights) {
            sum += weight
            if (roll <= sum) return rarity
        }
        return weights.last().first
    }

    companion object {
        const val DAYS_PER_PACK = 7
        const val MAX_UNOPENED_PACKS = 24

        fun fromRaw(raw: String?): CardPackType =
            entries.firstOrNull { it.raw.equals(raw?.trim(), ignoreCase = true) } ?: DAILY

        fun weeklyRewardFor(weeksCompleted: Long): CardPackType {
            val cycle = entries
            val idx = ((weeksCompleted.coerceAtLeast(0L)) % cycle.size).toInt()
            return cycle[idx]
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PackProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val checkInDays: List<String> = emptyList(),
    val lastCheckInDay: String = "",
    val weeksCompleted: Long = 0L,
    val unopenedPacks: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val nextRewardPack: CardPackType
        get() = CardPackType.weeklyRewardFor(weeksCompleted)

    val daysTowardsNextPack: Int
        get() = checkInDays.distinct().size.coerceIn(0, CardPackType.DAYS_PER_PACK)

    val resolvedUnopenedPacks: List<CardPackType>
        get() = unopenedPacks.map { CardPackType.fromRaw(it) }
}
