package com.example.data

import kotlin.random.Random

const val APP_MAKER_EMAIL = "rrowe7081@gmail.com"

fun isAppMakerEmail(email: String?): Boolean =
    email?.trim()?.equals(APP_MAKER_EMAIL, ignoreCase = true) == true

enum class CardRarity(
    val label: String,
    val shortLabel: String,
    val dropWeight: Double,
    val order: Int,
    val hasFoilShimmer: Boolean
) {
    COMMON("Common", "CMN", 0.40, 0, false),
    UNCOMMON("Uncommon", "UNC", 0.28, 1, false),
    RARE("Rare", "RARE", 0.16, 2, true),
    VERY_RARE("Very Rare", "VR", 0.09, 3, true),
    MYTHICAL("Mythical", "MYTH", 0.05, 4, true),
    LEGENDARY("Legendary", "LGND", 0.02, 5, true);

    companion object {
        fun fromRaw(raw: String?): CardRarity = when (raw?.trim()?.lowercase()) {
            "common" -> COMMON
            "uncommon" -> UNCOMMON
            "rare" -> RARE
            "very rare", "very_rare", "ultra rare" -> VERY_RARE
            "mythical", "mythic" -> MYTHICAL
            "legendary", "prismatic" -> LEGENDARY
            else -> COMMON
        }

        fun rollWeighted(random: Random = Random): CardRarity {
            val roll = random.nextDouble()
            var cumulative = 0.0
            for (rarity in entries) {
                cumulative += rarity.dropWeight
                if (roll <= cumulative) return rarity
            }
            return COMMON
        }
    }
}

enum class CardArtMotif {
    BOTANICAL_SUN,
    AURORA_PEAKS,
    COSMIC_BLOOM,
    STAINED_GLASS,
    MYSTIC_FERN,
    CRYSTAL_PRISM
}

data class BotanicalCardSpec(
    val catalogId: String,
    val editionNumber: Int,
    val strainName: String,
    val strainType: StrainType,
    val originRegion: String,
    val eraYear: String,
    val genetics: String,
    val thcLabel: String,
    val cbdLabel: String,
    val terpenes: List<String>,
    val aromas: List<String>,
    val effects: List<String>,
    val potencyScore: Int,
    val aromaScore: Int,
    val calmScore: Int,
    val artMotif: CardArtMotif,
    val baseSeed: Long,
    val history: String
) {
    val editionCode: String
        get() = "#${editionNumber.toString().padStart(3, '0')}"

    fun toCollectibleCard(
        rarity: CardRarity,
        ownerId: String = "",
        idOverride: String = ""
    ): CollectibleCard = CollectibleCard(
        id = idOverride.ifBlank { "vault_${catalogId}_${rarity.name.lowercase()}" },
        userId = ownerId,
        catalogId = catalogId,
        strainName = strainName,
        strainType = strainType.label,
        effects = effects.take(6),
        terpenes = terpenes.take(5),
        thcLabel = thcLabel,
        rarityTier = rarity.label,
        cardSeed = (baseSeed + rarity.order * 1777L) % 999_999L
    )
}

/**
 * 90 iconic real-life botanical strains x 6 rarity tiers = 540 unique collectible art cards.
 */
object BotanicalCardCatalog {
    val totalUniqueCards: Int
        get() = specs.size * CardRarity.entries.size

    private val coreSpecs: List<BotanicalCardSpec> = listOf(
        BotanicalCardSpec(
            catalogId = "blue-dream",
            editionNumber = 1,
            strainName = "Blue Dream",
            strainType = StrainType.HYBRID,
            originRegion = "Santa Cruz, CA",
            eraYear = "2003",
            genetics = "Blueberry × Super Silver Haze",
            thcLabel = "17–24% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Myrcene", "Pinene", "Caryophyllene"),
            aromas = listOf("Berry", "Sweet", "Pine"),
            effects = listOf("Creative", "Uplifted", "Relaxed", "Euphoric"),
            potencyScore = 76,
            aromaScore = 88,
            calmScore = 72,
            artMotif = CardArtMotif.AURORA_PEAKS,
            baseSeed = 10421L,
            history = "Born along the foggy coast of Santa Cruz in 2003, Blue Dream united DJ Short's aromatic Blueberry with electric Haze genetics. It quickly became California's signature balanced hybrid, famous for dreamy daytime clarity and velvet berry smoke."
        ),
        BotanicalCardSpec(
            catalogId = "og-kush",
            editionNumber = 2,
            strainName = "OG Kush",
            strainType = StrainType.HYBRID,
            originRegion = "Florida → Los Angeles",
            eraYear = "1996",
            genetics = "Chemdawg × Lemon Thai × Hindu Kush",
            thcLabel = "19–26% THC",
            cbdLabel = "0.3% CBD",
            terpenes = listOf("Myrcene", "Limonene", "Caryophyllene"),
            aromas = listOf("Pine", "Diesel", "Lemon"),
            effects = listOf("Relaxed", "Euphoric", "Uplifted", "Hungry"),
            potencyScore = 86,
            aromaScore = 94,
            calmScore = 80,
            artMotif = CardArtMotif.BOTANICAL_SUN,
            baseSeed = 21903L,
            history = "Brought from Orlando to Los Angeles in 1996 by cultivator Josh D, OG Kush reshaped modern West Coast cannabis culture. Legend says 'OG' stands for 'Ocean Grown,' and its unmistakable fuel-pine perfume spawned hundreds of championship descendants."
        ),
        BotanicalCardSpec(
            catalogId = "sour-diesel",
            editionNumber = 3,
            strainName = "Sour Diesel",
            strainType = StrainType.SATIVA,
            originRegion = "New York Metro",
            eraYear = "1993",
            genetics = "Chemdawg 91 × Super Skunk",
            thcLabel = "18–25% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Myrcene"),
            aromas = listOf("Diesel", "Citrus", "Skunk"),
            effects = listOf("Energetic", "Uplifted", "Creative", "Focused"),
            potencyScore = 84,
            aromaScore = 96,
            calmScore = 44,
            artMotif = CardArtMotif.CRYSTAL_PRISM,
            baseSeed = 33019L,
            history = "An accidental pollination in the early 1990s East Coast underground gave rise to 'Sour D.' Beloved by New York musicians and artists, its sharp citrus-fuel punch turned late-night studio sessions into folklore."
        ),
        BotanicalCardSpec(
            catalogId = "girl-scout-cookies",
            editionNumber = 4,
            strainName = "Girl Scout Cookies",
            strainType = StrainType.HYBRID,
            originRegion = "San Francisco, CA",
            eraYear = "2010",
            genetics = "OG Kush × Durban Poison",
            thcLabel = "20–28% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Humulene"),
            aromas = listOf("Sweet", "Mint", "Earthy"),
            effects = listOf("Euphoric", "Relaxed", "Giggly", "Hungry"),
            potencyScore = 90,
            aromaScore = 92,
            calmScore = 76,
            artMotif = CardArtMotif.STAINED_GLASS,
            baseSeed = 44812L,
            history = "Bred in the Bay Area by the Cookie Fam collective, GSC ushered in the era of dessert cannabis. Its mint-dough sweetness and frosty purple calyxes earned multiple Cannabis Cups and founded the Gelato, Sherbet, and Runtz family tree."
        ),
        BotanicalCardSpec(
            catalogId = "wedding-cake",
            editionNumber = 5,
            strainName = "Wedding Cake",
            strainType = StrainType.INDICA,
            originRegion = "Los Angeles, CA",
            eraYear = "2016",
            genetics = "Triangle Kush × Animal Mints",
            thcLabel = "21–27% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Myrcene"),
            aromas = listOf("Vanilla", "Sweet", "Pepper"),
            effects = listOf("Relaxed", "Euphoric", "Calm", "Hungry"),
            potencyScore = 91,
            aromaScore = 89,
            calmScore = 88,
            artMotif = CardArtMotif.COSMIC_BLOOM,
            baseSeed = 51722L,
            history = "Selected by Seed Junky Genetics and named Leafly's 2019 Strain of the Year, Wedding Cake—also called Pink Cookies—pairs tangy vanilla frosting notes with heavy Kush serenity."
        ),
        BotanicalCardSpec(
            catalogId = "northern-lights",
            editionNumber = 6,
            strainName = "Northern Lights",
            strainType = StrainType.INDICA,
            originRegion = "Seattle → Amsterdam",
            eraYear = "1985",
            genetics = "Afghani × Thai",
            thcLabel = "16–21% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Myrcene", "Caryophyllene", "Pinene"),
            aromas = listOf("Pine", "Earthy", "Sweet"),
            effects = listOf("Sleepy", "Relaxed", "Calm", "Euphoric"),
            potencyScore = 74,
            aromaScore = 80,
            calmScore = 96,
            artMotif = CardArtMotif.AURORA_PEAKS,
            baseSeed = 60911L,
            history = "Sprouted on an island near Seattle before Sensi Seeds stabilized it in Amsterdam in 1985, Northern Lights is one of the purest indica pillars ever bred—sweeping early Cannabis Cups with resin-drenched pine buds."
        ),
        BotanicalCardSpec(
            catalogId = "granddaddy-purple",
            editionNumber = 7,
            strainName = "Granddaddy Purple",
            strainType = StrainType.INDICA,
            originRegion = "Bay Area, CA",
            eraYear = "2003",
            genetics = "Mendo Purps × Skunk × Afghani",
            thcLabel = "17–24% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Myrcene", "Caryophyllene", "Pinene"),
            aromas = listOf("Grape", "Berry", "Earthy"),
            effects = listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            potencyScore = 80,
            aromaScore = 91,
            calmScore = 95,
            artMotif = CardArtMotif.COSMIC_BLOOM,
            baseSeed = 71204L,
            history = "Introduced by Ken Estes in 2003, Granddaddy Purple became an icon of anthocyanin-rich violet flower. Its unmistakable Concord grape bouquet defined early-2000s Northern California evening rituals."
        ),
        BotanicalCardSpec(
            catalogId = "jack-herer",
            editionNumber = 8,
            strainName = "Jack Herer",
            strainType = StrainType.SATIVA,
            originRegion = "Amsterdam, NL",
            eraYear = "1994",
            genetics = "Haze × Northern Lights #5 × Shiva Skunk",
            thcLabel = "18–23% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Terpinolene", "Caryophyllene", "Pinene"),
            aromas = listOf("Pine", "Cedar", "Citrus"),
            effects = listOf("Focused", "Creative", "Uplifted", "Energetic"),
            potencyScore = 79,
            aromaScore = 87,
            calmScore = 52,
            artMotif = CardArtMotif.MYSTIC_FERN,
            baseSeed = 82451L,
            history = "Created in the Netherlands to honor the legendary activist and author of 'The Emperor Wears No Clothes,' Jack Herer was once distributed in Dutch pharmacies as a benchmark bright, clear-headed sativa."
        ),
        BotanicalCardSpec(
            catalogId = "gelato",
            editionNumber = 9,
            strainName = "Gelato #33",
            strainType = StrainType.HYBRID,
            originRegion = "San Francisco, CA",
            eraYear = "2014",
            genetics = "Sunset Sherbet × Thin Mint GSC",
            thcLabel = "20–25% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Humulene"),
            aromas = listOf("Sweet", "Citrus", "Cream"),
            effects = listOf("Euphoric", "Relaxed", "Creative", "Uplifted"),
            potencyScore = 88,
            aromaScore = 95,
            calmScore = 78,
            artMotif = CardArtMotif.STAINED_GLASS,
            baseSeed = 91508L,
            history = "Nicknamed 'Larry Bird' after the Celtics legend's jersey number, phenotype #33 from Sherbinskis and Jigga set the gold standard for creamy citrus-lavender aromatics and velvety hybrid balance."
        ),
        BotanicalCardSpec(
            catalogId = "pineapple-express",
            editionNumber = 10,
            strainName = "Pineapple Express",
            strainType = StrainType.HYBRID,
            originRegion = "Amsterdam / Pacific NW",
            eraYear = "2006",
            genetics = "Trainwreck × Hawaiian",
            thcLabel = "18–24% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Pinene"),
            aromas = listOf("Pineapple", "Citrus", "Cedar"),
            effects = listOf("Happy", "Uplifted", "Energetic", "Creative"),
            potencyScore = 78,
            aromaScore = 92,
            calmScore = 56,
            artMotif = CardArtMotif.BOTANICAL_SUN,
            baseSeed = 109442L,
            history = "Immortalized by the 2008 cult film, the real Pineapple Express cultivar actually gained fame right alongside it—fusing tangy Hawaiian landrace energy with zesty Trainwreck resin."
        ),
        BotanicalCardSpec(
            catalogId = "purple-haze",
            editionNumber = 11,
            strainName = "Purple Haze",
            strainType = StrainType.SATIVA,
            originRegion = "Santa Cruz / Counterculture",
            eraYear = "1972",
            genetics = "Purple Thai × Haze",
            thcLabel = "16–20% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Myrcene", "Caryophyllene", "Pinene"),
            aromas = listOf("Berry", "Spice", "Earthy"),
            effects = listOf("Euphoric", "Creative", "Energetic", "Uplifted"),
            potencyScore = 72,
            aromaScore = 84,
            calmScore = 48,
            artMotif = CardArtMotif.COSMIC_BLOOM,
            baseSeed = 118823L,
            history = "Sharing its name with Jimi Hendrix's 1967 psychedelic anthem, Purple Haze emerged from the Haze Brothers' experimental Santa Cruz plots—treasured for dreamy bursts of inspiration and violet-tipped colas."
        ),
        BotanicalCardSpec(
            catalogId = "white-widow",
            editionNumber = 12,
            strainName = "White Widow",
            strainType = StrainType.HYBRID,
            originRegion = "Amsterdam, NL",
            eraYear = "1994",
            genetics = "Brazilian Sativa × South Indian Indica",
            thcLabel = "18–23% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Myrcene", "Caryophyllene", "Pinene"),
            aromas = listOf("Earthy", "Woody", "Pepper"),
            effects = listOf("Euphoric", "Energetic", "Talkative", "Creative"),
            potencyScore = 82,
            aromaScore = 79,
            calmScore = 62,
            artMotif = CardArtMotif.CRYSTAL_PRISM,
            baseSeed = 127731L,
            history = "A staple on every Amsterdam coffeeshop menu since winning the 1995 High Times Cannabis Cup, White Widow earned its name from the snow-white blanket of crystalline trichomes coating its buds."
        ),
        BotanicalCardSpec(
            catalogId = "durban-poison",
            editionNumber = 13,
            strainName = "Durban Poison",
            strainType = StrainType.SATIVA,
            originRegion = "Durban, South Africa",
            eraYear = "1976",
            genetics = "Pure South African Landrace",
            thcLabel = "17–24% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Terpinolene", "Myrcene", "Ocimene"),
            aromas = listOf("Anise", "Pine", "Sweet"),
            effects = listOf("Energetic", "Focused", "Uplifted", "Creative"),
            potencyScore = 81,
            aromaScore = 86,
            calmScore = 38,
            artMotif = CardArtMotif.BOTANICAL_SUN,
            baseSeed = 136409L,
            history = "Collected from the port city of Durban in the late 1970s by legendary activist Ed Rosenthal, this pure sativa landrace is prized for rare THCV expression and crisp, espresso-like daytime clarity."
        ),
        BotanicalCardSpec(
            catalogId = "runtz",
            editionNumber = 14,
            strainName = "Runtz",
            strainType = StrainType.HYBRID,
            originRegion = "Los Angeles, CA",
            eraYear = "2018",
            genetics = "Zkittlez × Gelato",
            thcLabel = "19–29% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Linalool"),
            aromas = listOf("Candy", "Tropical", "Berry"),
            effects = listOf("Euphoric", "Giggly", "Relaxed", "Uplifted"),
            potencyScore = 92,
            aromaScore = 98,
            calmScore = 74,
            artMotif = CardArtMotif.STAINED_GLASS,
            baseSeed = 145900L,
            history = "Named after the colorful candy, Runtz took over global cannabis culture and won Leafly's 2020 Strain of the Year. Its sugary fruit-bowl smoke and glittering pastel buds defined a new generation of exotic flower."
        ),
        BotanicalCardSpec(
            catalogId = "zkittlez",
            editionNumber = 15,
            strainName = "Zkittlez",
            strainType = StrainType.INDICA,
            originRegion = "Mendocino, CA",
            eraYear = "2015",
            genetics = "Grape Ape × Grapefruit",
            thcLabel = "16–23% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Caryophyllene", "Linalool", "Humulene"),
            aromas = listOf("Tropical", "Berry", "Grapefruit"),
            effects = listOf("Calm", "Relaxed", "Focused", "Happy"),
            potencyScore = 77,
            aromaScore = 99,
            calmScore = 84,
            artMotif = CardArtMotif.CRYSTAL_PRISM,
            baseSeed = 154321L,
            history = "Bred by 3rd Gen Family and Terp Hogz in California's Emerald Triangle, Zkittlez proved flavor beats raw THC percentage—winning Best Indica at the Emerald Cup with an unforgettable rainbow-fruit terpene explosion."
        ),
        BotanicalCardSpec(
            catalogId = "gorilla-glue-4",
            editionNumber = 16,
            strainName = "Gorilla Glue #4",
            strainType = StrainType.HYBRID,
            originRegion = "Las Vegas, NV",
            eraYear = "2014",
            genetics = "Chem's Sister × Sour Dubb × Chocolate Diesel",
            thcLabel = "22–30% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Myrcene", "Limonene"),
            aromas = listOf("Diesel", "Pine", "Chocolate"),
            effects = listOf("Relaxed", "Euphoric", "Sleepy", "Calm"),
            potencyScore = 96,
            aromaScore = 88,
            calmScore = 92,
            artMotif = CardArtMotif.MYSTIC_FERN,
            baseSeed = 163218L,
            history = "Born by happy accident when Joesy Whales' plants pollinated unexpectedly, GG4 got its name because its resin literally glued trimmers' scissors shut during harvest. It swept the 2014 Michigan and Los Angeles Cups."
        ),
        BotanicalCardSpec(
            catalogId = "blue-cheese",
            editionNumber = 17,
            strainName = "Blue Cheese",
            strainType = StrainType.INDICA,
            originRegion = "London, UK",
            eraYear = "2006",
            genetics = "UK Cheese × Blueberry",
            thcLabel = "17–21% THC",
            cbdLabel = "0.4% CBD",
            terpenes = listOf("Caryophyllene", "Myrcene", "Limonene"),
            aromas = listOf("Berry", "Savory", "Cream"),
            effects = listOf("Relaxed", "Calm", "Sleepy", "Hungry"),
            potencyScore = 76,
            aromaScore = 89,
            calmScore = 90,
            artMotif = CardArtMotif.STAINED_GLASS,
            baseSeed = 172004L,
            history = "Bred by Big Buddha Seeds in the United Kingdom, Blue Cheese marries the famous funky Exodus UK Cheese clone with lush Oregon Blueberry for a deeply nostalgic, cozy evening cultivar."
        ),
        BotanicalCardSpec(
            catalogId = "ak-47",
            editionNumber = 18,
            strainName = "AK-47",
            strainType = StrainType.HYBRID,
            originRegion = "Amsterdam, NL",
            eraYear = "1992",
            genetics = "Colombian × Mexican × Thai × Afghani",
            thcLabel = "16–22% THC",
            cbdLabel = "0.4% CBD",
            terpenes = listOf("Myrcene", "Caryophyllene", "Pinene"),
            aromas = listOf("Floral", "Earthy", "Spice"),
            effects = listOf("Uplifted", "Relaxed", "Creative", "Social"),
            potencyScore = 79,
            aromaScore = 81,
            calmScore = 66,
            artMotif = CardArtMotif.MYSTIC_FERN,
            baseSeed = 181115L,
            history = "Despite its fierce moniker, Serious Seeds' four-way landrace hybrid is renowned for mellow, sociable warmth. It has claimed over 20 international awards across three decades."
        ),
        BotanicalCardSpec(
            catalogId = "green-crack",
            editionNumber = 19,
            strainName = "Green Crack",
            strainType = StrainType.SATIVA,
            originRegion = "Athens, GA",
            eraYear = "1989",
            genetics = "Skunk #1 × Sweet Leaf Indica",
            thcLabel = "17–24% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Myrcene", "Caryophyllene", "Pinene"),
            aromas = listOf("Mango", "Citrus", "Tangy"),
            effects = listOf("Energetic", "Focused", "Uplifted", "Happy"),
            potencyScore = 81,
            aromaScore = 90,
            calmScore = 36,
            artMotif = CardArtMotif.BOTANICAL_SUN,
            baseSeed = 190441L,
            history = "Originally called 'Cush' in late-1980s Georgia before Snoop Dogg famously renamed it after tasting its zippy mango buzz, this cultivar remains a favorite for trail hikes and deep creative focus."
        ),
        BotanicalCardSpec(
            catalogId = "strawberry-cough",
            editionNumber = 20,
            strainName = "Strawberry Cough",
            strainType = StrainType.SATIVA,
            originRegion = "Connecticut / East Coast",
            eraYear = "1999",
            genetics = "Haze × Strawberry Fields",
            thcLabel = "18–23% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Myrcene", "Pinene", "Caryophyllene"),
            aromas = listOf("Strawberry", "Sweet", "Earthy"),
            effects = listOf("Uplifted", "Happy", "Energetic", "Social"),
            potencyScore = 78,
            aromaScore = 93,
            calmScore = 54,
            artMotif = CardArtMotif.COSMIC_BLOOM,
            baseSeed = 204819L,
            history = "Cultivation icon Kyle Kushman carried a single gifted clone from Connecticut across the country, sharing its ripe strawberry aroma and famously expansive, giggly sativa exhale with growers everywhere."
        ),
        BotanicalCardSpec(
            catalogId = "acapulco-gold",
            editionNumber = 21,
            strainName = "Acapulco Gold",
            strainType = StrainType.SATIVA,
            originRegion = "Guerrero, Mexico",
            eraYear = "1964",
            genetics = "Heirloom Mexican Landrace",
            thcLabel = "18–23% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Myrcene", "Limonene"),
            aromas = listOf("Toffee", "Honey", "Earth"),
            effects = listOf("Euphoric", "Energetic", "Uplifted", "Creative"),
            potencyScore = 80,
            aromaScore = 88,
            calmScore = 49,
            artMotif = CardArtMotif.BOTANICAL_SUN,
            baseSeed = 215620L,
            history = "One of the most mythical heirloom sativas of the 1960s, Acapulco Gold ripened under coastal Mexican sun until its calyxes shimmered amber and burnt toffee—referenced in classic vinyl records and vintage literature."
        ),
        BotanicalCardSpec(
            catalogId = "hindu-kush",
            editionNumber = 22,
            strainName = "Hindu Kush",
            strainType = StrainType.INDICA,
            originRegion = "Hindu Kush Mountains",
            eraYear = "Ancient",
            genetics = "Pure Mountain Landrace",
            thcLabel = "15–20% THC",
            cbdLabel = "0.3% CBD",
            terpenes = listOf("Limonene", "Caryophyllene", "Pinene"),
            aromas = listOf("Sandalwood", "Pine", "Sweet"),
            effects = listOf("Calm", "Sleepy", "Relaxed", "Euphoric"),
            potencyScore = 73,
            aromaScore = 85,
            calmScore = 97,
            artMotif = CardArtMotif.AURORA_PEAKS,
            baseSeed = 229901L,
            history = "Thriving for centuries across the 500-mile mountain range between Pakistan and Afghanistan, Hindu Kush developed thick protective trichome coats prized by traditional hashmakers and modern breeders alike."
        ),
        BotanicalCardSpec(
            catalogId = "super-lemon-haze",
            editionNumber = 23,
            strainName = "Super Lemon Haze",
            strainType = StrainType.SATIVA,
            originRegion = "Amsterdam, NL",
            eraYear = "2008",
            genetics = "Lemon Skunk × Super Silver Haze",
            thcLabel = "19–25% THC",
            cbdLabel = "0.2% CBD",
            terpenes = listOf("Terpinolene", "Caryophyllene", "Limonene"),
            aromas = listOf("Lemon", "Candy", "Zest"),
            effects = listOf("Energetic", "Uplifted", "Creative", "Giggly"),
            potencyScore = 84,
            aromaScore = 94,
            calmScore = 45,
            artMotif = CardArtMotif.CRYSTAL_PRISM,
            baseSeed = 238714L,
            history = "A rare back-to-back High Times Cannabis Cup champion (2008 & 2009) from Green House Seeds, Super Lemon Haze sparkles like candied lemon peel and delivers effortless daytime sunshine."
        ),
        BotanicalCardSpec(
            catalogId = "trainwreck",
            editionNumber = 24,
            strainName = "Trainwreck",
            strainType = StrainType.HYBRID,
            originRegion = "Arcata, CA",
            eraYear = "1978",
            genetics = "Mexican × Thai × Afghani",
            thcLabel = "18–25% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Terpinolene", "Myrcene", "Pinene"),
            aromas = listOf("Pine", "Lemon", "Spice"),
            effects = listOf("Euphoric", "Creative", "Uplifted", "Relaxed"),
            potencyScore = 85,
            aromaScore = 86,
            calmScore = 58,
            artMotif = CardArtMotif.AURORA_PEAKS,
            baseSeed = 247510L,
            history = "Folklore traces Arcata Trainwreck to two Humboldt brothers who hurriedly harvested their hillside patch after a nearby freight train derailed in the late 1970s—preserving a soaring, spicy Northern California legend."
        ),
        BotanicalCardSpec(
            catalogId = "chemdawg",
            editionNumber = 25,
            strainName = "Chemdawg 91",
            strainType = StrainType.HYBRID,
            originRegion = "Grateful Dead Tour",
            eraYear = "1991",
            genetics = "Unknown Heirloom (Nepalese × Thai rumor)",
            thcLabel = "19–26% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Myrcene", "Limonene"),
            aromas = listOf("Diesel", "Chemical", "Pine"),
            effects = listOf("Euphoric", "Relaxed", "Creative", "Uplifted"),
            potencyScore = 89,
            aromaScore = 95,
            calmScore = 64,
            artMotif = CardArtMotif.CRYSTAL_PRISM,
            baseSeed = 256102L,
            history = "From just thirteen seeds found in an ounce bought at a 1991 Grateful Dead concert parking lot in Indiana, Chemdawg became the mysterious ancestor behind both Sour Diesel and OG Kush."
        ),
        BotanicalCardSpec(
            catalogId = "mimosa",
            editionNumber = 26,
            strainName = "Mimosa",
            strainType = StrainType.SATIVA,
            originRegion = "California",
            eraYear = "2017",
            genetics = "Clementine × Purple Punch",
            thcLabel = "19–27% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Myrcene", "Pinene", "Limonene"),
            aromas = listOf("Orange", "Citrus", "Berry"),
            effects = listOf("Uplifted", "Energetic", "Focused", "Happy"),
            potencyScore = 86,
            aromaScore = 96,
            calmScore = 55,
            artMotif = CardArtMotif.BOTANICAL_SUN,
            baseSeed = 265390L,
            history = "Bred by Symbiotic Genetics, Mimosa brings sparkling brunch energy with bursting tangerine-champagne terpenes and violet-flecked buds that keep mornings bright and motivated."
        ),
        BotanicalCardSpec(
            catalogId = "mac-1",
            editionNumber = 27,
            strainName = "MAC 1",
            strainType = StrainType.HYBRID,
            originRegion = "Los Angeles, CA",
            eraYear = "2016",
            genetics = "Alien Cookies × (Colombian × Starfighter)",
            thcLabel = "20–26% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Limonene", "Pinene", "Caryophyllene"),
            aromas = listOf("Cream", "Citrus", "Floral"),
            effects = listOf("Uplifted", "Relaxed", "Creative", "Euphoric"),
            potencyScore = 89,
            aromaScore = 91,
            calmScore = 76,
            artMotif = CardArtMotif.COSMIC_BLOOM,
            baseSeed = 274888L,
            history = "Short for Miracle Alien Cookies, breeder Capulator discovered MAC 1 after accidentally sending his last precious seeds through the washing machine—resulting in a dazzling, frost-caked clone-only trophy."
        ),
        BotanicalCardSpec(
            catalogId = "gary-payton",
            editionNumber = 28,
            strainName = "Gary Payton",
            strainType = StrainType.HYBRID,
            originRegion = "Oakland, CA",
            eraYear = "2019",
            genetics = "The Y × Snowman",
            thcLabel = "20–26% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Pinene"),
            aromas = listOf("Lavender", "Pepper", "Diesel"),
            effects = listOf("Focused", "Euphoric", "Relaxed", "Giggly"),
            potencyScore = 88,
            aromaScore = 90,
            calmScore = 70,
            artMotif = CardArtMotif.STAINED_GLASS,
            baseSeed = 283712L,
            history = "Crafted by Powerzzzup Genetics and Cookies to honor the Hall of Fame point guard, Gary Payton earned instant acclaim for razor-sharp 50/50 equilibrium and savory herbal-fuel richness."
        ),
        BotanicalCardSpec(
            catalogId = "jealousy",
            editionNumber = 29,
            strainName = "Jealousy",
            strainType = StrainType.HYBRID,
            originRegion = "Los Angeles, CA",
            eraYear = "2020",
            genetics = "Gelato 41 × Sherbet Bx1",
            thcLabel = "22–30% THC",
            cbdLabel = "0.1% CBD",
            terpenes = listOf("Caryophyllene", "Limonene", "Myrcene"),
            aromas = listOf("Plum", "Cream", "Diesel"),
            effects = listOf("Relaxed", "Euphoric", "Creative", "Giggly"),
            potencyScore = 95,
            aromaScore = 93,
            calmScore = 82,
            artMotif = CardArtMotif.AURORA_PEAKS,
            baseSeed = 292645L,
            history = "Bred by Seed Junky Genetics and crowned Leafly's 2022 Strain of the Year, Jealousy pairs dark midnight-purple flowers with velvety plum-gas complexity and a long, buoyant mental glide."
        ),
        BotanicalCardSpec(
            catalogId = "harlequin",
            editionNumber = 30,
            strainName = "Harlequin",
            strainType = StrainType.CBD,
            originRegion = "Mendocino / Global",
            eraYear = "2008",
            genetics = "Colombian Gold × Thai × Swiss Landrace",
            thcLabel = "4–8% THC",
            cbdLabel = "8–15% CBD",
            terpenes = listOf("Myrcene", "Pinene", "Caryophyllene"),
            aromas = listOf("Mango", "Musk", "Woody"),
            effects = listOf("Calm", "Focused", "Clear-Headed", "Relaxed"),
            potencyScore = 42,
            aromaScore = 82,
            calmScore = 94,
            artMotif = CardArtMotif.MYSTIC_FERN,
            baseSeed = 301500L,
            history = "A revered 5:2 CBD-to-THC pioneer, Harlequin descends from three classic sativas and a Nepali indica—celebrated for bringing serene body relief while keeping the mind lucid and grounded."
        )
    )

    val specs: List<BotanicalCardSpec> = (coreSpecs + BotanicalCardCatalogExpansion.specs)
        .distinctBy { it.catalogId.lowercase() }

    fun findByNameOrId(catalogId: String?, strainName: String?): BotanicalCardSpec? {
        if (!catalogId.isNullOrBlank()) {
            specs.firstOrNull { it.catalogId.equals(catalogId, ignoreCase = true) }?.let { return it }
        }
        if (!strainName.isNullOrBlank()) {
            val cleaned = strainName.trim().lowercase()
            specs.firstOrNull { it.strainName.lowercase() == cleaned }?.let { return it }
            specs.firstOrNull {
                cleaned.contains(it.strainName.lowercase()) || it.strainName.lowercase().contains(cleaned)
            }?.let { return it }
        }
        return null
    }

    fun pickRandomSpec(random: Random = Random): BotanicalCardSpec =
        specs[random.nextInt(specs.size)]

    /**
     * Generates all unique cards (90 real strains x 6 rarity tiers = 540), ordered by edition & rarity.
     */
    fun buildFullVault(ownerId: String): List<CollectibleCard> =
        specs.flatMap { spec ->
            CardRarity.entries.reversed().map { rarity ->
                spec.toCollectibleCard(rarity = rarity, ownerId = ownerId)
            }
        }
}
