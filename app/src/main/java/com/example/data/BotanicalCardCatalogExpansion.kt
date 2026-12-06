package com.example.data

/**
 * 60 additional 100% real-life cannabis cultivars (Editions #031–#090), expanding
 * [BotanicalCardCatalog] to 90 iconic real strains × 6 rarity tiers = 540 collectible cards.
 * Balanced across three distinct art series: 20 Vintage Gold Ink, 20 Twilight Synthwave,
 * and 20 Retro 70s Poster (30 per series total including core editions #001–#030).
 */
internal object BotanicalCardCatalogExpansion {

    private fun spec(
        id: String,
        num: Int,
        name: String,
        type: StrainType,
        origin: String,
        era: String,
        genetics: String,
        thc: String,
        cbd: String,
        terps: List<String>,
        aromas: List<String>,
        effects: List<String>,
        potency: Int,
        aroma: Int,
        calm: Int,
        motif: CardArtMotif,
        seed: Long,
        history: String
    ) = BotanicalCardSpec(
        catalogId = id,
        editionNumber = num,
        strainName = name,
        strainType = type,
        originRegion = origin,
        eraYear = era,
        genetics = genetics,
        thcLabel = thc,
        cbdLabel = cbd,
        terpenes = terps,
        aromas = aromas,
        effects = effects,
        potencyScore = potency,
        aromaScore = aroma,
        calmScore = calm,
        artMotif = motif,
        baseSeed = seed,
        history = history
    )

    val specs: List<BotanicalCardSpec> = listOf(
        // ══════════════════════════════════════════════════════════════════
        //  VINTAGE GOLD INK SERIES — Common Classics, OGs, Kushes & CBD (#031–#050)
        // ══════════════════════════════════════════════════════════════════
        spec(
            "bubba-kush", 31, "Bubba Kush", StrainType.INDICA, "Los Angeles, CA", "1996",
            "OG Kush × Northern Lights", "18–24% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Coffee", "Cocoa", "Earthy"),
            listOf("Sleepy", "Relaxed", "Calm", "Hungry"), 83, 88, 95, CardArtMotif.MYSTIC_FERN, 311042L,
            "Named after grower Matt 'Bubba' Berger, this tranquil 1996 California cut became the gold standard for rich mocha-hash aroma and restorative late-night stillness."
        ),
        spec(
            "tahoe-og", 32, "Tahoe OG", StrainType.INDICA, "Lake Tahoe, CA", "1990s",
            "OG Kush Phenotype", "19–25% THC", "0.2% CBD",
            listOf("Limonene", "Myrcene", "Caryophyllene"), listOf("Pine", "Lemon", "Earthy"),
            listOf("Sleepy", "Relaxed", "Calm", "Hungry"), 87, 89, 93, CardArtMotif.AURORA_PEAKS, 321455L,
            "Preserved near Lake Tahoe in the late 1990s and later popularized in seed form by Cali Connection, Tahoe OG pairs crisp alpine lemon-pine with fast-acting evening calm."
        ),
        spec(
            "sfv-og", 33, "SFV OG", StrainType.HYBRID, "San Fernando Valley, CA", "2000s",
            "OG Kush × Afghani", "19–25% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Pine", "Citrus", "Diesel"),
            listOf("Relaxed", "Uplifted", "Euphoric", "Calm"), 85, 90, 82, CardArtMotif.BOTANICAL_SUN, 331812L,
            "Born in Southern California's San Fernando Valley, this pungent OG Kush offshoot delivers sharp lemon-cleaner pine notes with grounded comfort that stays clear enough for afternoon unwinds."
        ),
        spec(
            "kosher-kush", 34, "Kosher Kush", StrainType.INDICA, "Los Angeles, CA", "2010",
            "Los Angeles OG Kush Cut", "20–27% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Earthy", "Pine", "Citrus"),
            listOf("Sleepy", "Relaxed", "Euphoric", "Calm"), 90, 91, 94, CardArtMotif.STAINED_GLASS, 342109L,
            "Originally circulated as a clone-only Los Angeles gem before winning back-to-back High Times Cannabis Cups with DNA Genetics, Kosher Kush is celebrated for rich forest-floor aroma and deep sleep."
        ),
        spec(
            "master-kush", 35, "Master Kush", StrainType.INDICA, "Amsterdam, NL", "1992",
            "Hindu Kush × Skunk #1", "18–24% THC", "0.3% CBD",
            listOf("Myrcene", "Caryophyllene", "Limonene"), listOf("Earthy", "Citrus", "Incense"),
            listOf("Relaxed", "Sleepy", "Euphoric", "Calm"), 82, 86, 91, CardArtMotif.BOTANICAL_SUN, 352901L,
            "Bred by Dutch White Label Seed Company in southern Amsterdam's Bijlmer neighborhood, Master Kush earned Cannabis Cups in 1992 and 1993 for its vintage charas-hash perfume and serene focus."
        ),
        spec(
            "afghan-kush", 36, "Afghan Kush", StrainType.INDICA, "Hindu Kush Mountains", "1970s",
            "Afghan Landrace", "16–21% THC", "0.5% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Earthy", "Pine", "Herbal"),
            listOf("Sleepy", "Relaxed", "Calm", "Hungry"), 78, 84, 96, CardArtMotif.MYSTIC_FERN, 363014L,
            "Cultivated for centuries along the rugged Afghanistan–Pakistan mountain border for traditional hand-rubbed hashish, Afghan Kush stands among cannabis's purest foundational indica landraces."
        ),
        spec(
            "triangle-kush", 37, "Triangle Kush", StrainType.INDICA, "Florida", "1990s",
            "Florida OG Heirloom", "20–26% THC", "0.1% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Citrus", "Pine", "Earthy"),
            listOf("Relaxed", "Euphoric", "Creative", "Sleepy"), 89, 92, 86, CardArtMotif.CRYSTAL_PRISM, 373882L,
            "Named after Florida's 1990s growing triangle of Jacksonville, Miami, and Tampa, Triangle Kush is the revered parent behind Wedding Cake and countless modern championship hybrids."
        ),
        spec(
            "la-confidential", 38, "LA Confidential", StrainType.INDICA, "Los Angeles, CA", "2004",
            "OG LA Affie × Afghani", "18–25% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Caryophyllene"), listOf("Pine", "Skunk", "Floral"),
            listOf("Sleepy", "Relaxed", "Calm", "Euphoric"), 84, 86, 92, CardArtMotif.STAINED_GLASS, 384511L,
            "Released by DNA Genetics in the mid-2000s, LA Confidential claimed multiple High Times Indica honors for smooth pine-spice smoke and velvet nighttime tranquility."
        ),
        spec(
            "king-louis-xiii", 39, "King Louis XIII", StrainType.INDICA, "Southern California", "2008",
            "OG Kush × LA Confidential", "20–26% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Pine", "Musk", "Diesel"),
            listOf("Sleepy", "Relaxed", "Calm", "Hungry"), 88, 90, 95, CardArtMotif.BOTANICAL_SUN, 395120L,
            "A dense, evergreen-scented Southern California favorite whose regal name reflects its thick trichome coat, unmistakable pine-musk perfume, and heavy late-night calm."
        ),
        spec(
            "fire-og", 40, "Fire OG", StrainType.INDICA, "Los Angeles, CA", "2005",
            "OG Kush × SFV OG Kush", "20–26% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Lemon", "Diesel", "Pine"),
            listOf("Relaxed", "Euphoric", "Sleepy", "Hungry"), 90, 91, 88, CardArtMotif.BOTANICAL_SUN, 405790L,
            "Named for its vibrant, flame-orange pistils, Fire OG earned a reputation among West Coast connoisseurs as one of the sharpest, strongest expressions of the classic OG Kush family."
        ),
        spec(
            "larry-og", 41, "Larry OG", StrainType.HYBRID, "Orange County, CA", "2006",
            "OG Kush × SFV OG", "18–24% THC", "0.2% CBD",
            listOf("Limonene", "Myrcene", "Caryophyllene"), listOf("Lemon", "Pine", "Sweet"),
            listOf("Relaxed", "Euphoric", "Uplifted", "Hungry"), 83, 88, 84, CardArtMotif.MYSTIC_FERN, 416304L,
            "Also known as Lemon Larry, this Orange County original pairs bright citrus-pine aroma with easygoing, functional evening comfort—and later fathered Purple Punch."
        ),
        spec(
            "skywalker-og", 42, "Skywalker OG", StrainType.INDICA, "California", "2009",
            "Skywalker × OG Kush", "20–26% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Limonene"), listOf("Diesel", "Pine", "Pepper"),
            listOf("Sleepy", "Relaxed", "Euphoric", "Calm"), 89, 89, 93, CardArtMotif.COSMIC_BLOOM, 427008L,
            "Marrying Dutch Passion's fruity Skywalker with classic California OG Kush produced a spicy, fuel-forward indica beloved for stargazing stillness and deep physical relief."
        ),
        spec(
            "godfather-og", 43, "Godfather OG", StrainType.INDICA, "Southern California", "2013",
            "XXX OG × Alpha OG", "23–30% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Earthy", "Grape", "Pine"),
            listOf("Sleepy", "Relaxed", "Euphoric", "Calm"), 96, 87, 96, CardArtMotif.CRYSTAL_PRISM, 437645L,
            "Crowned Best Indica at the 2013 High Times Los Angeles Cannabis Cup, Godfather OG gained fame for record-testing resin density and warm spicy-grape sedation."
        ),
        spec(
            "uk-cheese", 44, "UK Cheese", StrainType.HYBRID, "Luton, England", "1989",
            "Skunk #1 Phenotype", "16–22% THC", "0.2% CBD",
            listOf("Caryophyllene", "Myrcene", "Limonene"), listOf("Cheese", "Earthy", "Skunk"),
            listOf("Euphoric", "Relaxed", "Uplifted", "Giggly"), 77, 96, 78, CardArtMotif.STAINED_GLASS, 448199L,
            "Discovered in a pack of Sensi Seeds Skunk #1 in late-1980s England and preserved by the Exodus Collective, UK Cheese stunned the world with its unmistakable tangy cheddar bouquet."
        ),
        spec(
            "critical-kush", 45, "Critical Kush", StrainType.INDICA, "Amsterdam, NL", "2012",
            "Critical Mass × OG Kush", "19–25% THC", "0.5% CBD",
            listOf("Myrcene", "Caryophyllene", "Limonene"), listOf("Earthy", "Pine", "Citrus"),
            listOf("Sleepy", "Relaxed", "Calm", "Hungry"), 86, 85, 92, CardArtMotif.MYSTIC_FERN, 458812L,
            "Created by Barney's Farm by fusing high-yielding Critical Mass with resinous OG Kush, Critical Kush delivers aromatic herbal spice and dependable late-night unwinding."
        ),
        spec(
            "white-rhino", 46, "White Rhino", StrainType.INDICA, "Amsterdam, NL", "1996",
            "White Widow × North American Indica", "18–24% THC", "0.3% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Woody", "Earthy", "Sweet"),
            listOf("Sleepy", "Relaxed", "Euphoric", "Hungry"), 84, 83, 91, CardArtMotif.CRYSTAL_PRISM, 469402L,
            "Bred by Green House Seeds as a heavier indica cousin to White Widow, White Rhino took 2nd place at the 1996 Bio Cannabis Cup for its frosty, stout colas and grounding calm."
        ),
        spec(
            "acdc", 47, "ACDC", StrainType.CBD, "California", "2011",
            "Cannatonic Phenotype", "1–3% THC", "14–18% CBD",
            listOf("Myrcene", "Pinene", "Caryophyllene"), listOf("Earthy", "Pine", "Sweet"),
            listOf("Calm", "Relaxed", "Focused", "Uplifted"), 28, 80, 97, CardArtMotif.MYSTIC_FERN, 479911L,
            "Selected from Cannatonic seeds by Dr. William Courtney, ACDC became a landmark 20:1 CBD-to-THC cultivar celebrated for serene daytime composure with virtually no intoxication."
        ),
        spec(
            "cannatonic", 48, "Cannatonic", StrainType.CBD, "Spain", "2008",
            "MK Ultra × G13 Haze", "4–7% THC", "10–14% CBD",
            listOf("Myrcene", "Pinene", "Linalool"), listOf("Citrus", "Pine", "Earthy"),
            listOf("Calm", "Relaxed", "Focused", "Uplifted"), 38, 82, 95, CardArtMotif.BOTANICAL_SUN, 480515L,
            "Bred by Resin Seeds in Spain, Cannatonic helped ignite the modern CBD movement after winning at the 2008 High Times Cannabis Cup with its remarkably balanced cannabinoid profile."
        ),
        spec(
            "charlottes-web", 49, "Charlotte's Web", StrainType.CBD, "Colorado Springs, CO", "2011",
            "High-CBD Hemp Cultivar", "0.3–2% THC", "15–19% CBD",
            listOf("Myrcene", "Pinene", "Caryophyllene"), listOf("Pine", "Citrus", "Woody"),
            listOf("Calm", "Focused", "Relaxed", "Uplifted"), 22, 79, 98, CardArtMotif.BOTANICAL_SUN, 491233L,
            "Developed in Colorado by the Stanley Brothers, Charlotte's Web reshaped global awareness around non-intoxicating hemp and high-CBD botanical genetics."
        ),
        spec(
            "ringos-gift", 50, "Ringo's Gift", StrainType.CBD, "Humboldt County, CA", "2014",
            "Harle-Tsu × ACDC", "1–3% THC", "13–17% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Earthy", "Mint", "Pine"),
            listOf("Calm", "Focused", "Relaxed", "Uplifted"), 26, 83, 96, CardArtMotif.MYSTIC_FERN, 501844L,
            "Named in honor of legendary CBD breeder Lawrence Ringo of SoHum Seeds, this Humboldt heirloom won Best CBD Flower at the 2015 Barcelona High Times Cannabis Cup."
        ),

        // ══════════════════════════════════════════════════════════════════
        //  TWILIGHT SYNTHWAVE SERIES — Modern Desserts, Cookies & Exotics (#051–#070)
        // ══════════════════════════════════════════════════════════════════
        spec(
            "lemon-cherry-gelato", 51, "Lemon Cherry Gelato", StrainType.HYBRID, "California", "2020",
            "Sunset Sherbet × Girl Scout Cookies", "21–28% THC", "0.2% CBD",
            listOf("Caryophyllene", "Limonene", "Humulene"), listOf("Cherry", "Lemon", "Berry"),
            listOf("Relaxed", "Giggly", "Euphoric", "Calm"), 92, 96, 82, CardArtMotif.COSMIC_BLOOM, 512301L,
            "A phenomenon across modern US dispensaries, Lemon Cherry Gelato exploded out of California with candied red-berry and tart lemon-sorbet terpenes draped in purple frost."
        ),
        spec(
            "permanent-marker", 52, "Permanent Marker", StrainType.HYBRID, "Los Angeles, CA", "2022",
            "Biscotti × Jealousy × Sherb Bx", "24–31% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Floral", "Candy", "Diesel"),
            listOf("Relaxed", "Creative", "Euphoric", "Calm"), 96, 97, 84, CardArtMotif.CRYSTAL_PRISM, 522918L,
            "Bred by JBeezy of Seed Junky Genetics and selected with Doja Pak, Permanent Marker won Leafly's 2023 Strain of the Year for its unmistakable soapy-floral candy-gas punch."
        ),
        spec(
            "ice-cream-cake", 53, "Ice Cream Cake", StrainType.INDICA, "Los Angeles, CA", "2018",
            "Wedding Cake × Gelato #33", "20–26% THC", "0.1% CBD",
            listOf("Limonene", "Caryophyllene", "Linalool"), listOf("Vanilla", "Cream", "Sweet"),
            listOf("Sleepy", "Relaxed", "Calm", "Hungry"), 89, 93, 94, CardArtMotif.AURORA_PEAKS, 533490L,
            "Another Seed Junky Genetics cornerstone, Ice Cream Cake wraps Wedding Cake's doughy potency inside Gelato #33's velvety vanilla cream for total late-evening surrender."
        ),
        spec(
            "do-si-dos", 54, "Do-Si-Dos", StrainType.INDICA, "Portland, OR", "2016",
            "Girl Scout Cookies × Face Off OG", "21–29% THC", "0.2% CBD",
            listOf("Limonene", "Caryophyllene", "Linalool"), listOf("Mint", "Floral", "Earthy"),
            listOf("Relaxed", "Sleepy", "Euphoric", "Calm"), 93, 92, 91, CardArtMotif.STAINED_GLASS, 544012L,
            "Bred by Archive Seed Bank and named Leafly's 2021 Strain of the Year, Do-Si-Dos stunned growers with lime-lavender leaves coated in thick, glittering trichomes."
        ),
        spec(
            "apple-fritter", 55, "Apple Fritter", StrainType.HYBRID, "Northern California", "2013",
            "Sour Apple × Animal Cookies", "22–28% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Pinene"), listOf("Apple", "Pastry", "Vanilla"),
            listOf("Relaxed", "Giggly", "Euphoric", "Uplifted"), 93, 92, 80, CardArtMotif.COSMIC_BLOOM, 554677L,
            "Crafted by Lumpy's Flowers in Northern California, Apple Fritter earned top honors for genuinely tasting like a warm, glazed apple pastry backed by serious Cookies potency."
        ),
        spec(
            "gmo-cookies", 56, "GMO Cookies", StrainType.INDICA, "Spain → Michigan", "2015",
            "Chemdawg × Girl Scout Cookies", "24–30% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Garlic", "Diesel", "Coffee"),
            listOf("Relaxed", "Euphoric", "Sleepy", "Hungry"), 96, 95, 92, CardArtMotif.CRYSTAL_PRISM, 565221L,
            "Hunted by Skunkmasterflex from Mamiko Seeds stock, GMO ('Garlic, Mushroom & Onion') flipped the dessert trend on its head with unforgettable savory funk and massive resin yields."
        ),
        spec(
            "purple-punch", 57, "Purple Punch", StrainType.INDICA, "Maui, HI → California", "2013",
            "Larry OG × Granddaddy Purple", "18–24% THC", "0.2% CBD",
            listOf("Caryophyllene", "Limonene", "Pinene"), listOf("Grape", "Blueberry", "Vanilla"),
            listOf("Sleepy", "Relaxed", "Euphoric", "Calm"), 83, 94, 92, CardArtMotif.AURORA_PEAKS, 575810L,
            "Originally bred by Supernova Gardens in Hawaii, Purple Punch's dazzling lilac-frosted buds and grape-candy aroma quickly made it a beloved parent of Mimosa and Slurricane."
        ),
        spec(
            "sunset-sherbet", 58, "Sunset Sherbet", StrainType.INDICA, "San Francisco, CA", "2014",
            "Girl Scout Cookies × Pink Panties", "18–24% THC", "0.2% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Berry", "Citrus", "Cream"),
            listOf("Relaxed", "Calm", "Uplifted", "Euphoric"), 84, 93, 86, CardArtMotif.BOTANICAL_SUN, 586432L,
            "Created by Bay Area breeder Mr. Sherbinski, Sunset Sherbet launched an entire modern dynasty by serving as the direct parent of Gelato and countless contemporary exotics."
        ),
        spec(
            "cereal-milk", 59, "Cereal Milk", StrainType.HYBRID, "San Francisco, CA", "2019",
            "Y Life × Snowman", "19–25% THC", "0.2% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Cream", "Berry", "Sweet"),
            listOf("Uplifted", "Creative", "Relaxed", "Giggly"), 85, 93, 74, CardArtMotif.COSMIC_BLOOM, 597015L,
            "Sister cultivar to Gary Payton bred by Powerzzzup Genetics and Cookies, Cereal Milk became an instant classic for its nostalgic, sweet ice-cream-and-berry milk finish."
        ),
        spec(
            "biscotti", 60, "Biscotti", StrainType.INDICA, "San Francisco, CA", "2017",
            "Gelato #25 × Sour Florida OG", "21–27% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Cookie", "Honey", "Diesel"),
            listOf("Relaxed", "Euphoric", "Creative", "Calm"), 90, 91, 86, CardArtMotif.STAINED_GLASS, 607601L,
            "Popularized by the Cookie Fam and Connected Cannabis, Biscotti delivers warm toasted-cookie spice with a whisper of Florida gas and long-lasting evening tranquility."
        ),
        spec(
            "kush-mints", 61, "Kush Mints", StrainType.HYBRID, "Los Angeles, CA", "2018",
            "Animal Mints × Bubba Kush", "22–28% THC", "0.2% CBD",
            listOf("Limonene", "Caryophyllene", "Pinene"), listOf("Mint", "Pine", "Cookie"),
            listOf("Relaxed", "Euphoric", "Uplifted", "Calm"), 92, 91, 84, CardArtMotif.CRYSTAL_PRISM, 618123L,
            "A crown jewel from Seed Junky Genetics, Kush Mints cools rich Bubba coffee-earthiness with crisp menthol-cookie sweetness, anchoring scores of award-winning crosses."
        ),
        spec(
            "peanut-butter-breath", 62, "Peanut Butter Breath", StrainType.HYBRID, "Michigan", "2017",
            "Do-Si-Dos × Mendo Breath", "20–28% THC", "0.2% CBD",
            listOf("Caryophyllene", "Limonene", "Pinene"), listOf("Nutty", "Earthy", "Herbal"),
            listOf("Relaxed", "Calm", "Sleepy", "Hungry"), 90, 90, 89, CardArtMotif.MYSTIC_FERN, 628734L,
            "Bred by ThugPug Genetics in Michigan, Peanut Butter Breath broke the mold with its unmistakably nutty, roasted-herb terpene profile and deeply cozy sedative glow."
        ),
        spec(
            "slurricane", 63, "Slurricane", StrainType.INDICA, "Pacific Northwest", "2017",
            "Do-Si-Dos × Purple Punch", "20–28% THC", "0.1% CBD",
            listOf("Limonene", "Caryophyllene", "Myrcene"), listOf("Berry", "Cream", "Grape"),
            listOf("Sleepy", "Relaxed", "Calm", "Euphoric"), 91, 92, 94, CardArtMotif.AURORA_PEAKS, 639302L,
            "Crafted by In House Genetics, Slurricane is famous for snow-blanketed violet flowers that smell like sweet berry cream and drift gently into serene late-night sleep."
        ),
        spec(
            "tropicana-cookies", 64, "Tropicana Cookies", StrainType.SATIVA, "California", "2017",
            "GSC × Tangie", "17–24% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Humulene"), listOf("Orange", "Citrus", "Cinnamon"),
            listOf("Energetic", "Focused", "Uplifted", "Creative"), 81, 95, 58, CardArtMotif.BOTANICAL_SUN, 649910L,
            "Bred by Oni Seed Co, Tropicana Cookies stops eyes immediately with its near-black purple buds and explosive fresh-squeezed blood-orange aroma."
        ),
        spec(
            "forbidden-fruit", 65, "Forbidden Fruit", StrainType.INDICA, "Northern California", "2016",
            "Cherry Pie × Tangie", "17–23% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Limonene"), listOf("Grapefruit", "Cherry", "Tropical"),
            listOf("Relaxed", "Sleepy", "Calm", "Euphoric"), 80, 97, 89, CardArtMotif.COSMIC_BLOOM, 650412L,
            "Widely prized for possessing one of the loudest, most intoxicating aromas in cannabis—layers of passionfruit, sweet cherry, and ruby grapefruit on deep plum-colored buds."
        ),
        spec(
            "zoap", 66, "Zoap", StrainType.HYBRID, "Oakland, CA", "2020",
            "Rainbow Sherbet × Pink Guava", "21–27% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Humulene"), listOf("Floral", "Apricot", "Citrus"),
            listOf("Giggly", "Relaxed", "Euphoric", "Uplifted"), 90, 95, 76, CardArtMotif.STAINED_GLASS, 661022L,
            "Pheno-hunted by Deep East Farms from DeoFarms genetics, Zoap sparked the modern 'soapy-floral' terpene wave with sparkling apricot-cherry sweetness and balanced joy."
        ),
        spec(
            "rs11", 67, "RS11", StrainType.HYBRID, "California", "2020",
            "Pink Guava × OZ Kush", "22–29% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Guava", "Berry", "Gas"),
            listOf("Calm", "Relaxed", "Euphoric", "Focused"), 93, 94, 83, CardArtMotif.AURORA_PEAKS, 671640L,
            "Short for Rainbow Sherbet #11, this DeoFarms and Doja Pak sensation pairs crisp tropical-guava tartness with a remarkably calm, composed cerebral glide."
        ),
        spec(
            "oreoz", 68, "Oreoz", StrainType.HYBRID, "Michigan", "2019",
            "Cookies and Cream × Secret Weapon", "23–30% THC", "0.1% CBD",
            listOf("Caryophyllene", "Myrcene", "Limonene"), listOf("Cocoa", "Vanilla", "Diesel"),
            listOf("Relaxed", "Calm", "Hungry", "Sleepy"), 95, 86, 88, CardArtMotif.CRYSTAL_PRISM, 682255L,
            "Bred by 3rd Coast Genetics, Oreoz became an instant visual trophy thanks to ultra-dark violet flowers dusted in stark white resin and toasted s'mores aroma."
        ),
        spec(
            "white-runtz", 69, "White Runtz", StrainType.HYBRID, "Los Angeles, CA", "2019",
            "Gelato × Zkittlez", "21–27% THC", "0.2% CBD",
            listOf("Caryophyllene", "Limonene", "Linalool"), listOf("Peach", "Candy", "Citrus"),
            listOf("Relaxed", "Euphoric", "Giggly", "Calm"), 90, 95, 82, CardArtMotif.COSMIC_BLOOM, 692890L,
            "The frosty, sugar-coated phenotype of the legendary Runtz line, revered for silky tropical-peach candy smoke and soothing, long-lasting evening warmth."
        ),
        spec(
            "gelonade", 70, "Gelonade", StrainType.SATIVA, "Sacramento, CA", "2018",
            "Lemon Tree × Gelato #41", "21–26% THC", "0.1% CBD",
            listOf("Caryophyllene", "Limonene", "Myrcene"), listOf("Lemon", "Cream", "Diesel"),
            listOf("Energetic", "Uplifted", "Giggly", "Creative"), 88, 94, 62, CardArtMotif.BOTANICAL_SUN, 703412L,
            "Created by Connected Cannabis Co. and awarded 1st place Best Sativa at the 2018 High Times NorCal Cup, Gelonade explodes with tangy lemon-sorbet zest."
        ),

        // ══════════════════════════════════════════════════════════════════
        //  RETRO 70s POSTER SERIES — Landraces, Hazes, Skunks & Classics (#071–#090)
        // ══════════════════════════════════════════════════════════════════
        spec(
            "maui-wowie", 71, "Maui Wowie", StrainType.SATIVA, "Maui, Hawaii", "1960s",
            "Hawaiian Landrace", "15–21% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Limonene"), listOf("Pineapple", "Tropical", "Pine"),
            listOf("Uplifted", "Creative", "Energetic", "Giggly"), 74, 92, 60, CardArtMotif.BOTANICAL_SUN, 714002L,
            "Raised in the rich volcanic soil of Maui during the late 1960s, Maui Wowie became the quintessential island sativa—sun-drenched pineapple sweetness and breezy optimism."
        ),
        spec(
            "panama-red", 72, "Panama Red", StrainType.SATIVA, "Panama", "1960s",
            "Panamanian Landrace", "15–20% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Limonene"), listOf("Earthy", "Spice", "Sweet"),
            listOf("Energetic", "Euphoric", "Creative", "Uplifted"), 72, 85, 52, CardArtMotif.BOTANICAL_SUN, 724618L,
            "Immortalized in 1970s rock songs and counterculture lore, Panama Red was famed for its reddish-copper hairs and soaring, psychedelic-tinged daytime lift."
        ),
        spec(
            "lambs-bread", 73, "Lamb's Bread", StrainType.SATIVA, "Jamaica", "1970s",
            "Jamaican Landrace", "16–21% THC", "0.3% CBD",
            listOf("Caryophyllene", "Myrcene", "Limonene"), listOf("Earthy", "Pine", "Cheese"),
            listOf("Uplifted", "Energetic", "Creative", "Euphoric"), 76, 86, 60, CardArtMotif.COSMIC_BLOOM, 735233L,
            "Also spelled Lamb's Breath, this revered bright-green Jamaican island sativa is closely tied to reggae heritage for its joyful, introspective, and sunny uplift."
        ),
        spec(
            "colombian-gold", 74, "Colombian Gold", StrainType.SATIVA, "Santa Marta, Colombia", "1970s",
            "Colombian Landrace", "16–21% THC", "0.2% CBD",
            listOf("Limonene", "Myrcene", "Caryophyllene"), listOf("Lemon", "Lime", "Skunk"),
            listOf("Uplifted", "Focused", "Energetic", "Euphoric"), 75, 88, 56, CardArtMotif.BOTANICAL_SUN, 745849L,
            "Grown in the misty Santa Marta mountains, Colombian Gold delivered sun-cured golden flowers and later supplied the sparkling sativa backbone for Skunk #1."
        ),
        spec(
            "skunk-1", 75, "Skunk #1", StrainType.HYBRID, "Central Coast, CA", "1978",
            "Afghani × Acapulco Gold × Colombian Gold", "15–20% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Caryophyllene"), listOf("Skunk", "Earthy", "Sweet"),
            listOf("Uplifted", "Creative", "Relaxed", "Energetic"), 74, 94, 70, CardArtMotif.STAINED_GLASS, 756401L,
            "Stabilized by Sam the Skunkman and Sacred Seeds in late-1970s California before traveling to Amsterdam, Skunk #1 revolutionized breeding as the first true uniform hybrid."
        ),
        spec(
            "blueberry", 76, "Blueberry", StrainType.INDICA, "Oregon", "1979",
            "Afghani × Thai × Purple Thai", "16–22% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Blueberry", "Vanilla", "Earthy"),
            listOf("Relaxed", "Sleepy", "Euphoric", "Calm"), 78, 96, 90, CardArtMotif.AURORA_PEAKS, 767019L,
            "Crafted in the late 1970s by legendary breeder DJ Short, Blueberry claimed Best Indica at the 2000 High Times Cannabis Cup and birthed Blue Dream and Blue Cheese."
        ),
        spec(
            "super-silver-haze", 77, "Super Silver Haze", StrainType.SATIVA, "Amsterdam, NL", "1997",
            "Skunk #1 × Northern Lights × Haze", "18–24% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Limonene"), listOf("Citrus", "Pine", "Spice"),
            listOf("Energetic", "Uplifted", "Creative", "Focused"), 84, 91, 48, CardArtMotif.CRYSTAL_PRISM, 777634L,
            "Bred by Green House Seeds' Neville Schoenmakers and Shantibaba, Super Silver Haze made history by winning three straight High Times Cannabis Cups in 1997, 1998, and 1999."
        ),
        spec(
            "amnesia-haze", 78, "Amnesia Haze", StrainType.SATIVA, "Amsterdam, NL", "2004",
            "South Asian × Jamaican Landrace", "20–25% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Lemon", "Earthy", "Pepper"),
            listOf("Euphoric", "Energetic", "Uplifted", "Creative"), 87, 90, 46, CardArtMotif.COSMIC_BLOOM, 788201L,
            "A fixture on nearly every Amsterdam coffeeshop menu, Amnesia Haze earned 1st place at the 2004 High Times Cannabis Cup for its radiant citrus zest and soaring head high."
        ),
        spec(
            "alaskan-thunder-fuck", 79, "Alaskan Thunder Fuck", StrainType.SATIVA, "Matanuska Valley, AK", "1970s",
            "Matanuska Valley Sativa", "17–24% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Caryophyllene"), listOf("Pine", "Menthol", "Lemon"),
            listOf("Euphoric", "Energetic", "Uplifted", "Creative"), 83, 89, 54, CardArtMotif.AURORA_PEAKS, 798845L,
            "Originated in Alaska's fertile Matanuska Valley during the 1970s, this hardy northern legend delivers crisp menthol-pine lemon notes and a slowly building euphoric rush."
        ),
        spec(
            "headband", 80, "Headband", StrainType.HYBRID, "California", "2000s",
            "OG Kush × Sour Diesel", "19–25% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Diesel", "Lemon", "Earthy"),
            listOf("Relaxed", "Euphoric", "Creative", "Uplifted"), 86, 92, 74, CardArtMotif.STAINED_GLASS, 809412L,
            "Uniting East Coast Sour Diesel with West Coast OG Kush, Headband earned its playful name from the smooth, gentle halo of pressure felt around the crown of the head."
        ),
        spec(
            "bruce-banner", 81, "Bruce Banner", StrainType.HYBRID, "Denver, CO", "2009",
            "OG Kush × Strawberry Diesel", "21–29% THC", "0.2% CBD",
            listOf("Caryophyllene", "Myrcene", "Limonene"), listOf("Diesel", "Strawberry", "Sweet"),
            listOf("Energetic", "Euphoric", "Creative", "Uplifted"), 94, 91, 56, CardArtMotif.CRYSTAL_PRISM, 810023L,
            "Bred by Jason Holck of Dark Horse Genetics in Colorado, Bruce Banner #3 made headlines in 2013 as one of the highest-THC flowers ever tested at the High Times Cannabis Cup."
        ),
        spec(
            "tangie", 82, "Tangie", StrainType.SATIVA, "Los Angeles, CA", "2013",
            "California Orange × Skunk #1", "18–22% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Limonene"), listOf("Tangerine", "Citrus", "Pine"),
            listOf("Energetic", "Uplifted", "Creative", "Focused"), 79, 97, 54, CardArtMotif.BOTANICAL_SUN, 820644L,
            "DNA Genetics resurrected the spirit of 1990s Tangerine Dream with Tangie, sweeping over a dozen Cannabis Cups for its unmistakable freshly-peeled tangerine perfume."
        ),
        spec(
            "chocolope", 83, "Chocolope", StrainType.SATIVA, "Amsterdam, NL", "2006",
            "Chocolate Thai × Cannalope Haze", "18–23% THC", "0.2% CBD",
            listOf("Myrcene", "Pinene", "Caryophyllene"), listOf("Coffee", "Cocoa", "Earthy"),
            listOf("Energetic", "Uplifted", "Creative", "Focused"), 81, 90, 56, CardArtMotif.MYSTIC_FERN, 831255L,
            "Honoring the beloved 1980s Chocolate Thai without its lengthy flowering window, Chocolope delivers warm roasted-coffee and sweet cocoa notes built for bright mornings."
        ),
        spec(
            "golden-goat", 84, "Golden Goat", StrainType.SATIVA, "Topeka, KS", "2005",
            "Hawaiian × Romulan × Island Sweet Skunk", "17–23% THC", "0.3% CBD",
            listOf("Terpinolene", "Caryophyllene", "Myrcene"), listOf("Tropical", "Citrus", "Spice"),
            listOf("Creative", "Euphoric", "Uplifted", "Energetic"), 82, 91, 58, CardArtMotif.BOTANICAL_SUN, 841866L,
            "Born by happy accident in Topeka, Kansas when an Island Sweet Skunk pollinated a Hawaiian-Romulan cut, Golden Goat became a Colorado dispensary staple for joyful sparkle."
        ),
        spec(
            "cinderella-99", 85, "Cinderella 99", StrainType.SATIVA, "Colorado", "1999",
            "Jack Herer × Shiva Skunk", "18–23% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Pineapple", "Grapefruit", "Sweet"),
            listOf("Energetic", "Creative", "Uplifted", "Focused"), 82, 92, 50, CardArtMotif.COSMIC_BLOOM, 852477L,
            "Crafted by Brothers Grimm from a single seed found inside a Sensi Seeds Jack Herer bud bought in Amsterdam, 'Cindy 99' blooms with bright tropical pineapple energy."
        ),
        spec(
            "nyc-diesel", 86, "NYC Diesel", StrainType.HYBRID, "New York → Amsterdam", "2001",
            "Sour Diesel × Afghani × Hawaiian", "18–23% THC", "0.2% CBD",
            listOf("Myrcene", "Limonene", "Caryophyllene"), listOf("Grapefruit", "Diesel", "Lime"),
            listOf("Uplifted", "Euphoric", "Relaxed", "Creative"), 81, 93, 66, CardArtMotif.CRYSTAL_PRISM, 863088L,
            "Bred by Soma Seeds and winner of multiple High Times Cannabis Cups in the early 2000s, NYC Diesel swaps harsh fuel for bright ruby-grapefruit aromatics and social warmth."
        ),
        spec(
            "cherry-pie", 87, "Cherry Pie", StrainType.HYBRID, "Bay Area, CA", "2011",
            "Granddaddy Purple × F1 Durban", "18–24% THC", "0.3% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Cherry", "Sweet", "Earthy"),
            listOf("Relaxed", "Giggly", "Creative", "Euphoric"), 82, 92, 76, CardArtMotif.STAINED_GLASS, 873699L,
            "Born in the same San Francisco Bay Area circles as Girl Scout Cookies, Cherry Pie weaves tart baked-cherry sweetness into cheerful, stress-melting afternoon balance."
        ),
        spec(
            "bubble-gum", 88, "Bubble Gum", StrainType.HYBRID, "Indiana → Amsterdam", "1993",
            "Indiana Heirloom Hybrid", "16–21% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Pinene"), listOf("Bubblegum", "Berry", "Floral"),
            listOf("Euphoric", "Relaxed", "Uplifted", "Creative"), 75, 93, 74, CardArtMotif.COSMIC_BLOOM, 884310L,
            "Originating in Indiana before migrating through New England to Amsterdam's TH Seeds and Serious Seeds, Bubble Gum captured four High Times Cups for its classic pink-candy aroma."
        ),
        spec(
            "g13", 89, "G13", StrainType.INDICA, "Mississippi Folklore", "1970s",
            "Heirloom Indica Cut (1970s)", "20–25% THC", "0.2% CBD",
            listOf("Myrcene", "Caryophyllene", "Limonene"), listOf("Earthy", "Pine", "Sweet"),
            listOf("Relaxed", "Euphoric", "Uplifted", "Calm"), 86, 85, 86, CardArtMotif.MYSTIC_FERN, 894921L,
            "The subject of cannabis's most enduring urban legend—rumored to have escaped a 1970s research greenhouse in Mississippi—G13 remains a beloved piney, resin-rich classic."
        ),
        spec(
            "death-star", 90, "Death Star", StrainType.INDICA, "Ohio", "2004",
            "Sensi Star × Sour Diesel", "19–25% THC", "0.2% CBD",
            listOf("Caryophyllene", "Myrcene", "Limonene"), listOf("Diesel", "Skunk", "Rubber"),
            listOf("Relaxed", "Sleepy", "Euphoric", "Calm"), 88, 92, 91, CardArtMotif.AURORA_PEAKS, 905532L,
            "Bred in Ohio by Team Deathstar, this pungent Midwestern cult favorite pairs jet-fuel skunk aromas with a slow-building, heavy gravity prized for late-night calm."
        )
    )
}
