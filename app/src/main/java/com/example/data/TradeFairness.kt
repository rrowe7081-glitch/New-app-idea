package com.example.data

import kotlin.math.max

enum class FairnessVerdict(val label: String, val isWarning: Boolean) {
    BALANCED("Balanced", false),
    GREAT_DEAL("Great Deal", false),
    GENEROUS("Generous", false),
    UNEVEN_CAUTION("Uneven · Double Check", true),
    PENDING("Pick Cards to Compare", false)
}

data class FairnessAssessment(
    val yourPoints: Int,
    val partnerPoints: Int,
    /** 0f = heavily in your favor (you give less), 0.5f = equal, 1f = heavily in partner's favor (you give more) */
    val needlePosition: Float,
    val verdict: FairnessVerdict,
    val summary: String
)

enum class TraderTier(val label: String, val minTrades: Long) {
    SEEDLING("Seedling", 0L),
    SWAPPER("Swapper", 3L),
    TERP_BROKER("Terp Broker", 10L),
    MASTER_COLLECTOR("Vault Legend", 25L);

    companion object {
        fun fromCompletedTrades(count: Long): TraderTier =
            entries.lastOrNull { count >= it.minTrades } ?: SEEDLING
    }
}

object TradeFairness {
    const val MAX_BUNDLE_SIZE = 3
    const val MAX_WISHLIST_SIZE = 30
    const val MAX_NEGOTIATION_ROUNDS = 20

    val presetVibeNotes = listOf(
        "Open to any fair swap",
        "Trading up for rarer tier",
        "Hunting Sativas",
        "Hunting Indicas",
        "Completing my set",
        "Check my wishlist!"
    )

    fun pointsForRarity(rarity: CardRarity): Int = when (rarity) {
        CardRarity.COMMON -> 10
        CardRarity.UNCOMMON -> 25
        CardRarity.RARE -> 60
        CardRarity.VERY_RARE -> 140
        CardRarity.MYTHICAL -> 320
        CardRarity.LEGENDARY -> 750
    }

    fun pointsForRarityRaw(raw: String?): Int = pointsForRarity(CardRarity.fromRaw(raw))

    fun totalPoints(cards: List<CollectibleCard>): Int =
        cards.sumOf { pointsForRarityRaw(it.rarityTier) }

    fun totalItemPoints(items: List<TradeCardItem>): Int =
        items.sumOf { pointsForRarityRaw(it.rarityTier) }

    fun evaluate(yourPoints: Int, partnerPoints: Int): FairnessAssessment {
        if (yourPoints <= 0 && partnerPoints <= 0) {
            return FairnessAssessment(0, 0, 0.5f, FairnessVerdict.PENDING, "Compare rarity value across bundles.")
        }
        if (partnerPoints <= 0) {
            return FairnessAssessment(yourPoints, 0, 0.5f, FairnessVerdict.PENDING, "$yourPoints pts offered — awaiting partner bundle.")
        }
        if (yourPoints <= 0) {
            return FairnessAssessment(0, partnerPoints, 0.15f, FairnessVerdict.GREAT_DEAL, "$partnerPoints pts incoming.")
        }

        val total = (yourPoints + partnerPoints).toFloat()
        val needle = (yourPoints.toFloat() / total).coerceIn(0.06f, 0.94f)
        val ratio = partnerPoints.toFloat() / max(1, yourPoints).toFloat()

        return when {
            ratio in 0.78f..1.28f -> FairnessAssessment(
                yourPoints = yourPoints,
                partnerPoints = partnerPoints,
                needlePosition = needle,
                verdict = FairnessVerdict.BALANCED,
                summary = "Close rarity value ($yourPoints vs $partnerPoints pts)."
            )
            ratio > 1.28f -> FairnessAssessment(
                yourPoints = yourPoints,
                partnerPoints = partnerPoints,
                needlePosition = needle,
                verdict = FairnessVerdict.GREAT_DEAL,
                summary = "You gain +${partnerPoints - yourPoints} rarity pts."
            )
            ratio >= 0.52f -> FairnessAssessment(
                yourPoints = yourPoints,
                partnerPoints = partnerPoints,
                needlePosition = needle,
                verdict = FairnessVerdict.GENEROUS,
                summary = "You give +${yourPoints - partnerPoints} more pts."
            )
            else -> FairnessAssessment(
                yourPoints = yourPoints,
                partnerPoints = partnerPoints,
                needlePosition = needle,
                verdict = FairnessVerdict.UNEVEN_CAUTION,
                summary = "You're giving ${yourPoints - partnerPoints} more rarity pts than you receive."
            )
        }
    }

    fun wishlistKey(catalogId: String, rarity: CardRarity): String =
        "${catalogId.trim().lowercase()}_${rarity.name}"

    fun wishlistKeyForCard(card: CollectibleCard): String {
        val spec = BotanicalCardCatalog.findByNameOrId(card.catalogId, card.strainName)
        val id = spec?.catalogId ?: card.catalogId.ifBlank { card.strainName.trim().lowercase() }
        return wishlistKey(id, CardRarity.fromRaw(card.rarityTier))
    }
}
