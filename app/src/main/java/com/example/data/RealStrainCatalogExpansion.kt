package com.example.data

/**
 * Curated expansion of common, uncommon, classic landrace, Kush/OG, Haze/Diesel,
 * dessert/exotic, and high-CBD strains merged into [RealStrainCatalog].
 */
internal object RealStrainCatalogExpansion {

    private fun strain(
        id: String,
        name: String,
        type: StrainType,
        genetics: String,
        thcMin: Int,
        thcMax: Int,
        cbd: Double,
        terpenes: List<String>,
        aromas: List<String>,
        effects: List<String>,
        sideEffects: List<String>,
        description: String,
        bestTime: String
    ) = RealStrainInfo(
        id = id,
        name = name,
        type = type,
        genetics = genetics,
        thcMin = thcMin,
        thcMax = thcMax,
        cbdPercent = cbd,
        terpenes = terpenes,
        aromas = aromas,
        effects = effects,
        sideEffects = sideEffects,
        description = description,
        bestTime = bestTime
    )

    val strains: List<RealStrainInfo> = listOf(
        // ── Common Everyday Staples & Icons ───────────────────────────────
        strain(
            "ak-47", "AK-47", StrainType.HYBRID, "Colombian × Mexican × Thai × Afghani",
            16, 22, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Earthy", "Floral", "Pine"), listOf("Relaxed", "Uplifted", "Creative", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Despite its fierce name, this four-way landrace hybrid delivers mellow, alert calm and warm conversation.",
            "Afternoon"
        ),
        strain(
            "acapulco-gold", "Acapulco Gold", StrainType.SATIVA, "Mexican Landrace",
            18, 24, 0.1, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Sweet", "Earthy", "Pine"), listOf("Energetic", "Uplifted", "Euphoric", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Rare sun-cured Mexican legend celebrated since the 1960s for burnt-toffee aroma and golden motivation.",
            "Morning"
        ),
        strain(
            "hindu-kush", "Hindu Kush", StrainType.INDICA, "Afghan–Pakistani Landrace",
            15, 20, 0.3, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Relaxed", "Sleepy", "Calm", "Euphoric"),
            listOf("Dry Mouth", "Couch Lock"),
            "Pure mountain landrace indica prized for sandalwood spice and serene, meditative body stillness.",
            "Night"
        ),
        strain(
            "trainwreck", "Trainwreck", StrainType.SATIVA, "Mexican × Thai × Afghani",
            18, 25, 0.2, listOf("Terpinolene", "Myrcene", "Pinene"),
            listOf("Pine", "Citrus", "Diesel"), listOf("Euphoric", "Creative", "Energetic", "Uplifted"),
            listOf("Dry Mouth", "Dizzy"),
            "Northern California powerhouse bringing a fast wave of lemon-pine euphoria and buoyant mental buzz.",
            "Daytime"
        ),
        strain(
            "chemdawg", "Chemdawg", StrainType.HYBRID, "Unknown Heirloom (1991 Cut)",
            19, 26, 0.1, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Diesel", "Earthy", "Pine"), listOf("Euphoric", "Relaxed", "Creative", "Uplifted"),
            listOf("Dry Mouth", "Anxious"),
            "The mythical parent of Sour Diesel and OG Kush, renowned for unmistakable fuel aroma and heavy lift.",
            "Evening"
        ),
        strain(
            "mimosa", "Mimosa", StrainType.SATIVA, "Clementine × Purple Punch",
            19, 27, 0.2, listOf("Myrcene", "Pinene", "Limonene"),
            listOf("Citrus", "Sweet", "Berry"), listOf("Uplifted", "Energetic", "Focused", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Sparkling brunch-time cultivar bursting with bright orange-zest aroma and cheerful daytime clarity.",
            "Morning"
        ),
        strain(
            "gary-payton", "Gary Payton", StrainType.HYBRID, "The Y × Snowman",
            20, 26, 0.1, listOf("Caryophyllene", "Limonene", "Pinene"),
            listOf("Diesel", "Floral", "Earthy"), listOf("Focused", "Euphoric", "Relaxed", "Giggly"),
            listOf("Dry Mouth", "Red Eyes"),
            "Balanced 50/50 Oakland favorite delivering crisp herbal-fuel richness and composed, upbeat equilibrium.",
            "Afternoon"
        ),
        strain(
            "jealousy", "Jealousy", StrainType.HYBRID, "Gelato 41 × Sherbet Bx1",
            22, 30, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Berry", "Sweet", "Diesel"), listOf("Relaxed", "Euphoric", "Creative", "Giggly"),
            listOf("Dry Mouth", "Couch Lock"),
            "Award-winning hybrid pairing dark plum-cream gas flavor with a smooth, buoyant mental glide.",
            "Evening"
        ),
        strain(
            "blue-cheese", "Blue Cheese", StrainType.INDICA, "Blueberry × UK Cheese",
            17, 22, 0.4, listOf("Caryophyllene", "Myrcene", "Linalool"),
            listOf("Berry", "Earthy", "Sweet"), listOf("Relaxed", "Sleepy", "Calm", "Hungry"),
            listOf("Dry Mouth", "Couch Lock"),
            "Savory-sweet UK classic uniting tangy cheese funk with mellow berry notes for cozy evening rest.",
            "Night"
        ),
        strain(
            "blueberry", "Blueberry", StrainType.INDICA, "Afghani × Thai × Purple Thai",
            16, 22, 0.2, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Berry", "Sweet", "Earthy"), listOf("Relaxed", "Sleepy", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "DJ Short's 1970s icon famous for true fresh-blueberry aroma and long-lasting velvet tranquility.",
            "Night"
        ),
        strain(
            "super-silver-haze", "Super Silver Haze", StrainType.SATIVA, "Skunk #1 × Northern Lights × Haze",
            18, 24, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Citrus", "Pine", "Earthy"), listOf("Energetic", "Uplifted", "Creative", "Focused"),
            listOf("Dry Mouth", "Anxious"),
            "Three-time High Times Cup champion offering long-lasting, spicy-citrus daytime momentum.",
            "Morning"
        ),
        strain(
            "amnesia-haze", "Amnesia Haze", StrainType.SATIVA, "South Asian × Jamaican Landrace",
            20, 25, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Citrus", "Earthy", "Sweet"), listOf("Euphoric", "Energetic", "Uplifted", "Creative"),
            listOf("Dry Mouth", "Dizzy"),
            "Amsterdam coffeeshop pillar celebrated for bright lemon-earth zest and soaring cerebral buzz.",
            "Daytime"
        ),
        strain(
            "skunk-1", "Skunk #1", StrainType.HYBRID, "Afghani × Acapulco Gold × Colombian Gold",
            15, 20, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Earthy", "Diesel", "Sweet"), listOf("Uplifted", "Creative", "Relaxed", "Energetic"),
            listOf("Dry Mouth", "Red Eyes"),
            "The blueprint for modern indoor hybrids, blending pungent classic funk with cheerful balance.",
            "Afternoon"
        ),
        strain(
            "super-skunk", "Super Skunk", StrainType.INDICA, "Skunk #1 × Afghani",
            16, 22, 0.3, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Diesel", "Citrus"), listOf("Relaxed", "Calm", "Sleepy", "Hungry"),
            listOf("Dry Mouth", "Couch Lock"),
            "Amped-up 1990s Skunk backcross delivering rich earthy aroma and dependable stress relief.",
            "Evening"
        ),
        strain(
            "purple-punch", "Purple Punch", StrainType.INDICA, "Larry OG × Granddaddy Purple",
            18, 24, 0.2, listOf("Caryophyllene", "Limonene", "Pinene"),
            listOf("Berry", "Sweet", "Floral"), listOf("Sleepy", "Relaxed", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Dessert indica smelling of grape candy and blueberry muffins, built for peaceful nightcaps.",
            "Night"
        ),
        strain(
            "do-si-dos", "Do-Si-Dos", StrainType.INDICA, "Girl Scout Cookies × Face Off OG",
            21, 29, 0.2, listOf("Limonene", "Caryophyllene", "Linalool"),
            listOf("Sweet", "Earthy", "Floral"), listOf("Relaxed", "Sleepy", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Glittering indica-dominant cookie hybrid prized for sweet mint-dough funk and heavy relaxation.",
            "Night"
        ),
        strain(
            "ice-cream-cake", "Ice Cream Cake", StrainType.INDICA, "Wedding Cake × Gelato #33",
            20, 26, 0.1, listOf("Limonene", "Caryophyllene", "Linalool"),
            listOf("Sweet", "Floral", "Earthy"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Dry Mouth", "Couch Lock"),
            "Creamy vanilla-dough indica ideal for completely melting away tension at the end of the day.",
            "Night"
        ),
        strain(
            "apple-fritter", "Apple Fritter", StrainType.HYBRID, "Sour Apple × Animal Cookies",
            22, 28, 0.1, listOf("Caryophyllene", "Limonene", "Pinene"),
            listOf("Sweet", "Earthy", "Floral"), listOf("Relaxed", "Giggly", "Euphoric", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Pastry-sweet powerhouse blending baked apple crust aroma with calm, tingly euphoria.",
            "Evening"
        ),
        strain(
            "lemon-cherry-gelato", "Lemon Cherry Gelato", StrainType.HYBRID, "Sunset Sherbet × Girl Scout Cookies",
            21, 28, 0.2, listOf("Caryophyllene", "Limonene", "Humulene"),
            listOf("Berry", "Citrus", "Sweet"), listOf("Relaxed", "Giggly", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Modern dispensary superstar with tart cherry-lemon sherbet flavor and velvety mood elevation.",
            "Evening"
        ),
        strain(
            "gmo-cookies", "GMO Cookies", StrainType.INDICA, "Chemdawg × Girl Scout Cookies",
            24, 30, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Diesel", "Earthy", "Pine"), listOf("Relaxed", "Euphoric", "Sleepy", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Also known as Garlic Cookies, this pungent savory indica delivers deeply grounding physical relief.",
            "Night"
        ),
        strain(
            "bruce-banner", "Bruce Banner", StrainType.HYBRID, "OG Kush × Strawberry Diesel",
            21, 29, 0.2, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Diesel", "Sweet", "Berry"), listOf("Energetic", "Euphoric", "Creative", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Colorado titan combining bright strawberry-fuel notes with fast, energetic creative punch.",
            "Daytime"
        ),
        strain(
            "headband", "Headband", StrainType.HYBRID, "OG Kush × Sour Diesel",
            19, 25, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Diesel", "Citrus", "Earthy"), listOf("Relaxed", "Euphoric", "Creative", "Uplifted"),
            listOf("Dry Mouth", "Dizzy"),
            "Named for its signature crown-like forehead pressure, balancing lemon-diesel lift with calm ease.",
            "Afternoon"
        ),
        strain(
            "tangie", "Tangie", StrainType.SATIVA, "California Orange × Skunk #1",
            18, 22, 0.2, listOf("Myrcene", "Pinene", "Limonene"),
            listOf("Citrus", "Sweet", "Pine"), listOf("Energetic", "Uplifted", "Creative", "Focused"),
            listOf("Dry Mouth", "Red Eyes"),
            "A tribute to 1990s Tangerine Dream with unmistakable peeled-tangerine aroma and sunny creativity.",
            "Morning"
        ),
        strain(
            "cereal-milk", "Cereal Milk", StrainType.HYBRID, "Y Life × Snowman",
            19, 25, 0.2, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Sweet", "Berry", "Floral"), listOf("Uplifted", "Creative", "Relaxed", "Giggly"),
            listOf("Dry Mouth", "Red Eyes"),
            "Sweet creamy hybrid evoking leftover berry-cereal milk with smooth, versatile daytime warmth.",
            "Afternoon"
        ),
        strain(
            "permanent-marker", "Permanent Marker", StrainType.HYBRID, "Biscotti × Sherb Bx × Jealousy",
            24, 31, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Floral", "Diesel", "Sweet"), listOf("Relaxed", "Creative", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Soapy-floral candy-gas standout crowned Strain of the Year for bold aroma and dreamy relaxation.",
            "Evening"
        ),
        strain(
            "biscotti", "Biscotti", StrainType.INDICA, "Gelato #25 × Sour Florida OG",
            21, 27, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Sweet", "Diesel", "Earthy"), listOf("Relaxed", "Euphoric", "Creative", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Warm spiced-cookie indica delivering nutty sweetness on the inhale and gentle evening haze.",
            "Evening"
        ),
        strain(
            "kush-mints", "Kush Mints", StrainType.HYBRID, "Animal Mints × Bubba Kush",
            22, 28, 0.2, listOf("Limonene", "Caryophyllene", "Pinene"),
            listOf("Pine", "Sweet", "Earthy"), listOf("Relaxed", "Euphoric", "Uplifted", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Cool mint-and-cookie hybrid offering balanced full-body comfort paired with bright social ease.",
            "Evening"
        ),
        strain(
            "animal-mints", "Animal Mints", StrainType.HYBRID, "Animal Cookies × SinMint Cookies",
            21, 27, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Sweet", "Pine", "Diesel"), listOf("Relaxed", "Sleepy", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Frosty mint-cream powerhouse celebrated for rich vanilla-gas flavor and heavy after-hours calm.",
            "Night"
        ),
        strain(
            "peanut-butter-breath", "Peanut Butter Breath", StrainType.HYBRID, "Do-Si-Dos × Mendo Breath",
            20, 28, 0.2, listOf("Caryophyllene", "Limonene", "Pinene"),
            listOf("Earthy", "Sweet", "Pine"), listOf("Relaxed", "Calm", "Sleepy", "Hungry"),
            listOf("Dry Mouth", "Couch Lock"),
            "Nutty, earthy boutique hybrid famous for cozy sedative warmth and toasted-herb aroma.",
            "Night"
        ),
        strain(
            "slurricane", "Slurricane", StrainType.INDICA, "Do-Si-Dos × Purple Punch",
            20, 28, 0.1, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Berry", "Sweet", "Floral"), listOf("Sleepy", "Relaxed", "Calm", "Euphoric"),
            listOf("Couch Lock", "Dry Mouth"),
            "Frost-drenched berry-cream indica delivering slow-creeping waves of tranquil nighttime comfort.",
            "Night"
        ),
        strain(
            "tropicana-cookies", "Tropicana Cookies", StrainType.SATIVA, "GSC × Tangie",
            17, 24, 0.1, listOf("Caryophyllene", "Limonene", "Humulene"),
            listOf("Citrus", "Sweet", "Floral"), listOf("Energetic", "Focused", "Uplifted", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Deep-purple citrus sativa bursting with blood-orange cookie zest and bright social focus.",
            "Morning"
        ),
        strain(
            "forbidden-fruit", "Forbidden Fruit", StrainType.INDICA, "Cherry Pie × Tangie",
            17, 23, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Berry", "Citrus", "Sweet"), listOf("Relaxed", "Sleepy", "Calm", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Lush tropical-cherry and grapefruit indica adored for calming muscle tension and deep aroma.",
            "Evening"
        ),
        strain(
            "sundae-driver", "Sundae Driver", StrainType.HYBRID, "Fruity Pebbles OG × Grape Pie",
            16, 22, 0.2, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Sweet", "Berry", "Earthy"), listOf("Calm", "Relaxed", "Giggly", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Smooth chocolate-berry hybrid tailored for easygoing weekend afternoons without overwhelm.",
            "Afternoon"
        ),
        strain(
            "oreoz", "Oreoz", StrainType.HYBRID, "Cookies and Cream × Secret Weapon",
            23, 30, 0.1, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Sweet", "Diesel", "Earthy"), listOf("Relaxed", "Calm", "Hungry", "Sleepy"),
            listOf("Dry Mouth", "Couch Lock"),
            "Snowy dark-violet hybrid carrying toasted marshmallow and diesel notes with potent body calm.",
            "Night"
        ),
        strain(
            "white-runtz", "White Runtz", StrainType.HYBRID, "Gelato × Zkittlez",
            21, 27, 0.2, listOf("Caryophyllene", "Limonene", "Linalool"),
            listOf("Sweet", "Berry", "Citrus"), listOf("Relaxed", "Euphoric", "Giggly", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Sugar-coated Runtz phenotype prized for silky peach-candy smoke and soothing tingly warmth.",
            "Evening"
        ),
        strain(
            "pink-runtz", "Pink Runtz", StrainType.HYBRID, "Zkittlez × Gelato",
            20, 26, 0.2, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Sweet", "Berry", "Floral"), listOf("Uplifted", "Giggly", "Euphoric", "Energetic"),
            listOf("Dry Mouth", "Red Eyes"),
            "Lively candy-pink phenotype leaning cheerful, talkative, and bright with sweet fruit aromatics.",
            "Afternoon"
        ),
        strain(
            "zoap", "Zoap", StrainType.HYBRID, "Rainbow Sherbet × Pink Guava",
            21, 27, 0.1, listOf("Caryophyllene", "Limonene", "Humulene"),
            listOf("Floral", "Citrus", "Sweet"), listOf("Giggly", "Relaxed", "Euphoric", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Boutique Deep East favorite known for crisp floral-citrus soapiness and balanced upbeat poise.",
            "Afternoon"
        ),
        strain(
            "rs11", "RS11", StrainType.HYBRID, "Pink Guava × OZ Kush",
            22, 29, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Citrus", "Berry", "Sweet"), listOf("Calm", "Relaxed", "Euphoric", "Focused"),
            listOf("Dry Mouth", "Red Eyes"),
            "Rainbow Sherbet #11 blends tart guava-berry sweetness with serene, clear-headed relaxation.",
            "Evening"
        ),
        strain(
            "gelonade", "Gelonade", StrainType.SATIVA, "Lemon Tree × Gelato #41",
            21, 26, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Citrus", "Sweet", "Diesel"), listOf("Energetic", "Uplifted", "Giggly", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Cannabis Cup winner sparkling with tangy lemon-cream zest and crisp, buoyant daytime energy.",
            "Morning"
        ),
        strain(
            "gelato-33", "Gelato #33", StrainType.HYBRID, "Sunset Sherbet × Thin Mint GSC",
            20, 26, 0.2, listOf("Caryophyllene", "Limonene", "Linalool"),
            listOf("Sweet", "Citrus", "Berry"), listOf("Euphoric", "Relaxed", "Creative", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Also nicknamed Larry Bird, this famed cut pairs sweet citrus-lavender cream with steady lift.",
            "Afternoon"
        ),
        strain(
            "gelato-41", "Gelato #41", StrainType.HYBRID, "Sunset Sherbet × Thin Mint GSC",
            21, 28, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Sweet", "Earthy", "Floral"), listOf("Relaxed", "Calm", "Euphoric", "Sleepy"),
            listOf("Dry Mouth", "Couch Lock"),
            "Known as Bacio Gelato, delivering darker chocolate-lavender richness and deeper body calm.",
            "Evening"
        ),
        strain(
            "wedding-crasher", "Wedding Crasher", StrainType.HYBRID, "Wedding Cake × Purple Punch",
            19, 25, 0.2, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Berry", "Sweet", "Floral"), listOf("Uplifted", "Relaxed", "Creative", "Giggly"),
            listOf("Dry Mouth", "Red Eyes"),
            "Vanilla-grape social hybrid offering smooth celebratory energy without heavy sedation.",
            "Afternoon"
        ),
        strain(
            "thin-mint-gsc", "Thin Mint GSC", StrainType.HYBRID, "OG Kush × Durban Poison",
            20, 26, 0.2, listOf("Caryophyllene", "Limonene", "Humulene"),
            listOf("Sweet", "Pine", "Earthy"), listOf("Euphoric", "Relaxed", "Creative", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Iconic minty phenotype of Girl Scout Cookies delivering brisk cerebral lift and full-body ease.",
            "Evening"
        ),
        strain(
            "animal-cookies", "Animal Cookies", StrainType.INDICA, "Girl Scout Cookies × Fire OG",
            20, 27, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Sweet", "Earthy", "Diesel"), listOf("Relaxed", "Sleepy", "Euphoric", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Heavy-hitting cookie cross combining sweet-and-sour dough flavor with deep full-body relief.",
            "Night"
        ),

        // ── Classic OGs & Kush Lineage ────────────────────────────────────
        strain(
            "tahoe-og", "Tahoe OG", StrainType.INDICA, "OG Kush Phenotype",
            19, 25, 0.2, listOf("Limonene", "Myrcene", "Caryophyllene"),
            listOf("Pine", "Citrus", "Earthy"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Lake Tahoe favorite delivering lemon-pine comfort and fast-acting nighttime tranquility.",
            "Night"
        ),
        strain(
            "sfv-og", "SFV OG", StrainType.HYBRID, "OG Kush × Afghani",
            19, 25, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Pine", "Citrus", "Diesel"), listOf("Relaxed", "Uplifted", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "San Fernando Valley staple prized for crisp lemon-pine zest and soothing comfort without sleepiness.",
            "Afternoon"
        ),
        strain(
            "banana-og", "Banana OG", StrainType.INDICA, "OG Kush × Banana",
            20, 27, 0.1, listOf("Limonene", "Myrcene", "Caryophyllene"),
            listOf("Sweet", "Pine", "Earthy"), listOf("Sleepy", "Relaxed", "Hungry", "Euphoric"),
            listOf("Couch Lock", "Dry Mouth"),
            "Warm overripe-banana creeper indica known for gentle waves that settle into deep rest.",
            "Night"
        ),
        strain(
            "ghost-og", "Ghost OG", StrainType.HYBRID, "OG Kush Cut",
            19, 25, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Citrus", "Pine", "Earthy"), listOf("Relaxed", "Euphoric", "Uplifted", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Crystal-frosted OG cut praised for balanced mood brightness and warm herbal citrus finish.",
            "Evening"
        ),
        strain(
            "fire-og", "Fire OG", StrainType.INDICA, "OG Kush × SFV OG Kush",
            20, 26, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Citrus", "Diesel", "Pine"), listOf("Relaxed", "Euphoric", "Sleepy", "Hungry"),
            listOf("Dry Mouth", "Couch Lock"),
            "Blazing red-haired OG considered among the punchiest members of the classic Kush family.",
            "Night"
        ),
        strain(
            "larry-og", "Larry OG", StrainType.HYBRID, "OG Kush × SFV OG",
            18, 24, 0.2, listOf("Limonene", "Myrcene", "Caryophyllene"),
            listOf("Citrus", "Pine", "Sweet"), listOf("Relaxed", "Euphoric", "Uplifted", "Hungry"),
            listOf("Dry Mouth", "Red Eyes"),
            "Orange County classic offering tangy lemon-pine flavor and happy, functional evening ease.",
            "Evening"
        ),
        strain(
            "platinum-og", "Platinum OG", StrainType.INDICA, "Master Kush × OG Kush",
            19, 24, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Pine", "Diesel"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Silver-dusted indica delivering quick mental calm followed by peaceful couch-lock stillness.",
            "Night"
        ),
        strain(
            "godfather-og", "Godfather OG", StrainType.INDICA, "XXX OG × Alpha OG",
            23, 30, 0.2, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Earthy", "Berry", "Pine"), listOf("Sleepy", "Relaxed", "Euphoric", "Calm"),
            listOf("Couch Lock", "Dry Mouth"),
            "Spicy grape-pine indica heavyweight famed for soothing evening stillness and rich resin.",
            "Night"
        ),
        strain(
            "kosher-kush", "Kosher Kush", StrainType.INDICA, "Los Angeles OG Lineage",
            20, 27, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Earthy", "Pine", "Citrus"), listOf("Sleepy", "Relaxed", "Euphoric", "Calm"),
            listOf("Couch Lock", "Dry Mouth"),
            "Multi-cup winning California indica celebrated for rich forest-soil aroma and deep sleep.",
            "Night"
        ),
        strain(
            "master-kush", "Master Kush", StrainType.INDICA, "Hindu Kush × Skunk #1",
            18, 24, 0.3, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Citrus", "Pine"), listOf("Relaxed", "Sleepy", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "1990s Amsterdam favorite delivering vintage hashish warmth without fogging your mind.",
            "Night"
        ),
        strain(
            "afghan-kush", "Afghan Kush", StrainType.INDICA, "Hindu Kush Landrace",
            16, 21, 0.5, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Ancient resin-rich cultivar prized for herbal incense notes and heavy restorative calm.",
            "Night"
        ),
        strain(
            "purple-kush", "Purple Kush", StrainType.INDICA, "Hindu Kush × Purple Afghani",
            17, 23, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Berry", "Earthy", "Sweet"), listOf("Sleepy", "Relaxed", "Calm", "Euphoric"),
            listOf("Couch Lock", "Dry Mouth"),
            "Pure Oakland indica famed for vibrant violet buds, earthy grape smoke, and blissful rest.",
            "Night"
        ),
        strain(
            "pink-kush", "Pink Kush", StrainType.INDICA, "OG Kush Relative",
            19, 26, 0.2, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Sweet", "Floral", "Earthy"), listOf("Sleepy", "Relaxed", "Euphoric", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Canadian favorite sporting rosy pistils, sweet vanilla-candy aroma, and powerful calm.",
            "Night"
        ),
        strain(
            "king-louis-xiii", "King Louis XIII", StrainType.INDICA, "OG Kush × LA Confidential",
            20, 26, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Pine", "Earthy", "Diesel"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Regal dense indica dripping with pine-musk terpenes and heavy, serene late-night weight.",
            "Night"
        ),
        strain(
            "la-confidential", "LA Confidential", StrainType.INDICA, "OG LA Affie × Afghani",
            18, 25, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Pine", "Earthy", "Floral"), listOf("Sleepy", "Relaxed", "Calm", "Euphoric"),
            listOf("Dry Mouth", "Couch Lock"),
            "Smooth, psychedelic-tinged indica offering piney skunk spice and fast full-body tranquility.",
            "Night"
        ),
        strain(
            "blackberry-kush", "Blackberry Kush", StrainType.INDICA, "Afghani × Blackberry",
            16, 22, 0.3, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Berry", "Diesel", "Earthy"), listOf("Sleepy", "Relaxed", "Calm", "Euphoric"),
            listOf("Dry Mouth", "Couch Lock"),
            "Dark-hued hash-berry indica widely loved for soothing body aches and dreamy wind-downs.",
            "Night"
        ),
        strain(
            "mango-kush", "Mango Kush", StrainType.HYBRID, "Mango × Hindu Kush",
            15, 21, 0.3, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Sweet", "Citrus", "Pine"), listOf("Giggly", "Relaxed", "Euphoric", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Tropical mango-banana aroma wrapped in warm Kush comfort for cheerful, relaxed hangs.",
            "Evening"
        ),
        strain(
            "triangle-kush", "Triangle Kush", StrainType.INDICA, "Florida OG Heirloom",
            20, 26, 0.1, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Citrus", "Pine", "Earthy"), listOf("Relaxed", "Euphoric", "Creative", "Sleepy"),
            listOf("Dry Mouth", "Couch Lock"),
            "Legendary 1990s Florida cultivar named for Jacksonville, Miami, and Tampa—pure OG royalty.",
            "Evening"
        ),

        // ── Uncommon & Classic Retro Sativas / Landraces ──────────────────
        strain(
            "panama-red", "Panama Red", StrainType.SATIVA, "Panamanian Landrace",
            15, 20, 0.2, listOf("Myrcene", "Pinene", "Limonene"),
            listOf("Earthy", "Sweet", "Citrus"), listOf("Energetic", "Euphoric", "Creative", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Late-1960s classic landrace prized for copper-red pistils and dreamy, smooth retro lift.",
            "Daytime"
        ),
        strain(
            "lambs-bread", "Lamb's Bread", StrainType.SATIVA, "Jamaican Landrace",
            16, 21, 0.3, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Uplifted", "Energetic", "Creative", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Revered Jamaican island sativa linked to sunny introspection, warmth, and steady positivity.",
            "Morning"
        ),
        strain(
            "colombian-gold", "Colombian Gold", StrainType.SATIVA, "Santa Marta Landrace",
            16, 21, 0.2, listOf("Limonene", "Myrcene", "Caryophyllene"),
            listOf("Citrus", "Sweet", "Earthy"), listOf("Uplifted", "Focused", "Energetic", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Mountain landrace parent of Skunk #1 offering clear, skunky-lime brightness with zero fog.",
            "Morning"
        ),
        strain(
            "alaskan-thunder-fuck", "Alaskan Thunder Fuck", StrainType.SATIVA, "Matanuska Valley Sativa",
            17, 24, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Pine", "Citrus", "Diesel"), listOf("Euphoric", "Energetic", "Uplifted", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Legendary northern sativa with menthol-pine lemon aroma and creeping, crisp euphoria.",
            "Daytime"
        ),
        strain(
            "chocolope", "Chocolope", StrainType.SATIVA, "Chocolate Thai × Cannalope Haze",
            18, 23, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Sweet", "Earthy", "Floral"), listOf("Energetic", "Uplifted", "Creative", "Focused"),
            listOf("Dry Mouth", "Red Eyes"),
            "Roasted-cocoa and coffee scented sativa tailored for inspired mornings and warm motivation.",
            "Morning"
        ),
        strain(
            "golden-goat", "Golden Goat", StrainType.SATIVA, "Hawaiian × Romulan × Island Sweet Skunk",
            17, 23, 0.3, listOf("Terpinolene", "Caryophyllene", "Myrcene"),
            listOf("Citrus", "Sweet", "Floral"), listOf("Creative", "Euphoric", "Uplifted", "Energetic"),
            listOf("Dry Mouth", "Red Eyes"),
            "Born by chance in Topeka, Kansas, delivering tropical sweet-sour sparkle and joyful focus.",
            "Daytime"
        ),
        strain(
            "cinderella-99", "Cinderella 99", StrainType.SATIVA, "Jack Herer × Shiva Skunk",
            18, 23, 0.2, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Citrus", "Sweet", "Floral"), listOf("Energetic", "Creative", "Uplifted", "Focused"),
            listOf("Dry Mouth", "Anxious"),
            "Fast-flowering fairytale sativa nicknamed Cindy, glowing with bright pineapple-grapefruit aroma.",
            "Morning"
        ),
        strain(
            "agent-orange", "Agent Orange", StrainType.HYBRID, "Orange Velvet × Jack the Ripper",
            15, 21, 0.2, listOf("Myrcene", "Terpinolene", "Pinene"),
            listOf("Citrus", "Sweet", "Pine"), listOf("Uplifted", "Energetic", "Euphoric", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Fresh-cut orange aroma paired with sunny, easygoing elevation that lifts gray afternoons.",
            "Daytime"
        ),
        strain(
            "clementine", "Clementine", StrainType.SATIVA, "Tangie × Lemon Skunk",
            17, 23, 0.2, listOf("Terpinolene", "Myrcene", "Pinene"),
            listOf("Citrus", "Sweet", "Pine"), listOf("Energetic", "Focused", "Uplifted", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Morning wake-and-bake staple offering crisp sweet-citrus flavor and clear-eyed drive.",
            "Morning"
        ),
        strain(
            "lemon-haze", "Lemon Haze", StrainType.SATIVA, "Lemon Skunk × Silver Haze",
            17, 23, 0.2, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Citrus", "Sweet", "Earthy"), listOf("Uplifted", "Energetic", "Creative", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Zesty yellow-tinted classic tasting of freshly peeled lemon slices with lively social lift.",
            "Daytime"
        ),
        strain(
            "lemon-skunk", "Lemon Skunk", StrainType.HYBRID, "Double Skunk Phenotypes",
            16, 22, 0.2, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Citrus", "Diesel", "Earthy"), listOf("Uplifted", "Energetic", "Giggly", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Tangy citrus-skunk crowd-pleaser offering bright daytime vibes without edgy intensity.",
            "Daytime"
        ),
        strain(
            "nyc-diesel", "NYC Diesel", StrainType.HYBRID, "Sour Diesel × Afghani × Hawaiian",
            18, 23, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Diesel", "Citrus", "Berry"), listOf("Uplifted", "Euphoric", "Relaxed", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Pink-grapefruit and fuel hybrid famed for talkative, social energy that settles calmly.",
            "Afternoon"
        ),
        strain(
            "kali-mist", "Kali Mist", StrainType.SATIVA, "Cambodian × Colombian Sativa",
            17, 22, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Pine", "Earthy", "Floral"), listOf("Energetic", "Focused", "Creative", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Often dubbed the 'Queen of Sativas,' prized for airy spicy-pine clarity and endurance.",
            "Morning"
        ),
        strain(
            "thai-stick", "Thai", StrainType.SATIVA, "Thailand Landrace",
            18, 24, 0.1, listOf("Terpinolene", "Myrcene", "Caryophyllene"),
            listOf("Citrus", "Earthy", "Floral"), listOf("Focused", "Energetic", "Creative", "Euphoric"),
            listOf("Dry Mouth", "Anxious"),
            "Foundational 1970s Southeast Asian landrace ancestor behind countless modern hybrids.",
            "Morning"
        ),
        strain(
            "malawi", "Malawi Gold", StrainType.SATIVA, "Malawian Landrace",
            16, 22, 0.1, listOf("Myrcene", "Pinene", "Limonene"),
            listOf("Citrus", "Floral", "Pine"), listOf("Energetic", "Focused", "Uplifted", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Rare golden East African landrace known for sweet pineapple-floral spice and lucid focus.",
            "Morning"
        ),
        strain(
            "power-plant", "Power Plant", StrainType.SATIVA, "South African Landrace",
            16, 21, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Earthy", "Pine", "Floral"), listOf("Uplifted", "Creative", "Energetic", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Dutch Passion 1997 staple yielding crisp woody-pepper smoke and cheerful creative buzz.",
            "Daytime"
        ),
        strain(
            "dutch-treat", "Dutch Treat", StrainType.HYBRID, "Northern Lights × Haze",
            18, 25, 0.2, listOf("Terpinolene", "Myrcene", "Ocimene"),
            listOf("Pine", "Sweet", "Earthy"), listOf("Euphoric", "Uplifted", "Relaxed", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Pacific Northwest and Amsterdam favorite scented with eucalyptus, pine, and sweet fruit.",
            "Afternoon"
        ),
        strain(
            "candyland", "Candyland", StrainType.SATIVA, "Granddaddy Purple × Bay Platinum Cookies",
            18, 24, 0.2, listOf("Caryophyllene", "Limonene", "Humulene"),
            listOf("Sweet", "Earthy", "Berry"), listOf("Uplifted", "Energetic", "Creative", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Sugar-dusted sativa hybrid pairing warm spicy-sweet notes with upbeat, social momentum.",
            "Daytime"
        ),

        // ── Uncommon Dispensary Gems, Fuel, Cheese & Fruit ────────────────
        strain(
            "uk-cheese", "UK Cheese", StrainType.HYBRID, "Skunk #1 Phenotype",
            16, 22, 0.2, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Earthy", "Diesel", "Floral"), listOf("Euphoric", "Relaxed", "Uplifted", "Giggly"),
            listOf("Dry Mouth", "Red Eyes"),
            "Iconic late-1980s British clone famous for unmistakable aged-cheddar tang and happy calm.",
            "Afternoon"
        ),
        strain(
            "bubble-gum", "Bubble Gum", StrainType.HYBRID, "Indiana Heirloom Hybrid",
            16, 21, 0.2, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Sweet", "Berry", "Floral"), listOf("Euphoric", "Relaxed", "Uplifted", "Creative"),
            listOf("Dry Mouth", "Red Eyes"),
            "Nostalgic Indiana-to-Amsterdam classic tasting unmistakably of pink sweet bubblegum.",
            "Afternoon"
        ),
        strain(
            "white-rhino", "White Rhino", StrainType.INDICA, "White Widow × North American Indica",
            18, 24, 0.3, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Sleepy", "Relaxed", "Euphoric", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Heavy cousin of White Widow delivering snowy trichomes, woody sweetness, and deep calm.",
            "Night"
        ),
        strain(
            "critical-mass", "Critical Mass", StrainType.INDICA, "Afghani × Skunk #1",
            16, 22, 0.5, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Sweet", "Earthy", "Citrus"), listOf("Relaxed", "Sleepy", "Calm", "Euphoric"),
            listOf("Dry Mouth", "Couch Lock"),
            "Generous old-school indica balancing gentle creative serenity with full-body relaxation.",
            "Evening"
        ),
        strain(
            "critical-kush", "Critical Kush", StrainType.INDICA, "Critical Mass × OG Kush",
            19, 25, 0.5, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Pine", "Citrus"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Pungent aromatic indica built for quiet nights, sore muscles, and deep uninterrupted sleep.",
            "Night"
        ),
        strain(
            "big-bud", "Big Bud", StrainType.INDICA, "Afghani × Skunk #1",
            15, 20, 0.3, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Sweet", "Berry", "Earthy"), listOf("Sleepy", "Relaxed", "Hungry", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "Classic 1980s heavyweight known for massive grape-spice colas and mellow evening ease.",
            "Night"
        ),
        strain(
            "death-star", "Death Star", StrainType.INDICA, "Sensi Star × Sour Diesel",
            19, 25, 0.2, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Diesel", "Earthy", "Pine"), listOf("Relaxed", "Sleepy", "Euphoric", "Calm"),
            listOf("Couch Lock", "Dry Mouth"),
            "Ohio cult classic with bold jet-fuel skunk aroma and slow, deeply relaxing gravity.",
            "Night"
        ),
        strain(
            "g13", "G13", StrainType.INDICA, "Heirloom Indica Cut (1970s)",
            20, 25, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Relaxed", "Euphoric", "Uplifted", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Steeped in 1970s folklore, this piney classic delivers heavy euphoria and warm serenity.",
            "Evening"
        ),
        strain(
            "romulan", "Romulan", StrainType.INDICA, "White Rhino × North American Indica",
            18, 24, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Pine", "Earthy", "Sweet"), listOf("Sleepy", "Relaxed", "Euphoric", "Calm"),
            listOf("Couch Lock", "Dry Mouth"),
            "Pacific Northwest heirloom with deep evergreen-pine scent and grounding full-body calm.",
            "Night"
        ),
        strain(
            "gods-gift", "God's Gift", StrainType.INDICA, "Granddaddy Purple × OG Kush",
            18, 24, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Berry", "Citrus", "Earthy"), listOf("Sleepy", "Relaxed", "Euphoric", "Calm"),
            listOf("Dry Mouth", "Couch Lock"),
            "2005 California gem mixing grape-citrus hash notes with blissful, dreamy stillness.",
            "Night"
        ),
        strain(
            "mk-ultra", "MK Ultra", StrainType.INDICA, "OG Kush × G13",
            18, 24, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Sleepy", "Relaxed", "Euphoric", "Calm"),
            listOf("Couch Lock", "Dry Mouth"),
            "High Times Cup indica pairing pungent woody spice with hypnotic nighttime tranquility.",
            "Night"
        ),
        strain(
            "hash-plant", "Hash Plant", StrainType.INDICA, "Hash Plant × Northern Lights #1",
            15, 21, 0.3, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Sleepy", "Relaxed", "Calm", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Crisp, sticky 1980s Pacific Northwest indica famed for classic spicy hash aroma.",
            "Night"
        ),
        strain(
            "grape-ape", "Grape Ape", StrainType.INDICA, "Mendocino Purps × Skunk × Afghani",
            16, 22, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Berry", "Sweet", "Earthy"), listOf("Relaxed", "Sleepy", "Calm", "Hungry"),
            listOf("Dry Mouth", "Couch Lock"),
            "Distinctive concord-grape indica bringing carefree calm and gentle evening drowsiness.",
            "Night"
        ),
        strain(
            "grape-pie", "Grape Pie", StrainType.HYBRID, "Cherry Pie × Grape Stomper",
            18, 24, 0.2, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Berry", "Sweet", "Earthy"), listOf("Relaxed", "Euphoric", "Uplifted", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Sugary sour-grape hybrid balancing bright initial euphoria with warm mellow comfort.",
            "Evening"
        ),
        strain(
            "papaya", "Papaya", StrainType.INDICA, "Citral #13 × Ice #2",
            18, 25, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Sweet", "Citrus", "Floral"), listOf("Relaxed", "Calm", "Sleepy", "Euphoric"),
            listOf("Dry Mouth", "Red Eyes"),
            "Tropical nectar-scented cultivar cherished by rosin makers and evening unwinders alike.",
            "Evening"
        ),
        strain(
            "watermelon-zkittlez", "Watermelon Zkittlez", StrainType.INDICA, "Watermelon Zum Zum × OG Eddy",
            19, 25, 0.2, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Sweet", "Berry", "Citrus"), listOf("Relaxed", "Sleepy", "Euphoric", "Hungry"),
            listOf("Dry Mouth", "Red Eyes"),
            "Juicy summer-melon fruit profile paired with lighthearted, deeply soothing body calm.",
            "Evening"
        ),
        strain(
            "strawberry-banana", "Strawberry Banana", StrainType.INDICA, "Crockett's Banana Kush × Bubble Gum",
            20, 26, 0.2, listOf("Limonene", "Myrcene", "Caryophyllene"),
            listOf("Berry", "Sweet", "Floral"), listOf("Relaxed", "Euphoric", "Creative", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Smoothie-sweet resin champion dubbed Strawnana, sparking peaceful creativity and warmth.",
            "Evening"
        ),
        strain(
            "mendo-breath", "Mendo Breath", StrainType.INDICA, "OGKB × Mendo Montage",
            18, 24, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Sweet", "Earthy", "Floral"), listOf("Relaxed", "Sleepy", "Calm", "Euphoric"),
            listOf("Dry Mouth", "Couch Lock"),
            "Mendocino-bred caramel-vanilla indica offering rich flavor and tranquil evening recovery.",
            "Night"
        ),
        strain(
            "grease-monkey", "Grease Monkey", StrainType.HYBRID, "GG4 × Cookies and Cream",
            21, 27, 0.2, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Sweet", "Diesel", "Earthy"), listOf("Relaxed", "Sleepy", "Euphoric", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Sweet vanilla-skunk diesel hybrid delivering cozy, heavy-lidded relaxation after long days.",
            "Night"
        ),
        strain(
            "motorbreath", "Motorbreath", StrainType.INDICA, "Chemdawg × SFV OG Kush",
            22, 28, 0.1, listOf("Limonene", "Caryophyllene", "Myrcene"),
            listOf("Diesel", "Citrus", "Earthy"), listOf("Relaxed", "Euphoric", "Sleepy", "Hungry"),
            listOf("Couch Lock", "Dry Mouth"),
            "Pure automotive-grade fuel and sharp lemon gas for experienced evening connoisseurs.",
            "Night"
        ),
        strain(
            "jet-fuel", "Jet Fuel", StrainType.HYBRID, "Aspen OG × High Country Diesel",
            19, 26, 0.2, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Diesel", "Pine", "Citrus"), listOf("Energetic", "Uplifted", "Euphoric", "Focused"),
            listOf("Dry Mouth", "Anxious"),
            "High-altitude hybrid nicknamed G6, giving crisp sweet-fuel lift before a smooth landing.",
            "Daytime"
        ),
        strain(
            "donny-burger", "Donny Burger", StrainType.INDICA, "GMO Cookies × Han Solo Burger",
            23, 30, 0.1, listOf("Caryophyllene", "Myrcene", "Limonene"),
            listOf("Diesel", "Earthy", "Citrus"), listOf("Relaxed", "Euphoric", "Giggly", "Sleepy"),
            listOf("Couch Lock", "Dry Mouth"),
            "Bold savory-pepper and lemon-funk indica beloved for melting stress and sparking chuckles.",
            "Night"
        ),
        strain(
            "snoops-dream", "Snoop's Dream", StrainType.HYBRID, "Blue Dream × Master Kush",
            17, 23, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Berry", "Pine", "Sweet"), listOf("Relaxed", "Euphoric", "Uplifted", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Mellow blueberry-vanilla hybrid balancing dreamy lift with easy, grounded Kush warmth.",
            "Evening"
        ),
        strain(
            "black-cherry-soda", "Black Cherry Soda", StrainType.HYBRID, "Pacific NW Purple Heirloom",
            17, 22, 0.2, listOf("Caryophyllene", "Myrcene", "Terpinolene"),
            listOf("Berry", "Sweet", "Floral"), listOf("Uplifted", "Creative", "Focused", "Calm"),
            listOf("Dry Mouth", "Red Eyes"),
            "Deep burgundy buds bursting with crisp fruity-soda aroma and mellow daytime poise.",
            "Afternoon"
        ),
        strain(
            "peach-rings", "Peach Rings", StrainType.HYBRID, "Marionberry × Eddy Lepp OG",
            19, 25, 0.2, listOf("Myrcene", "Limonene", "Caryophyllene"),
            listOf("Sweet", "Citrus", "Berry"), listOf("Uplifted", "Relaxed", "Euphoric", "Giggly"),
            listOf("Dry Mouth", "Red Eyes"),
            "Candy-peach aroma with joyful, balanced calm that works well from late afternoon onward.",
            "Afternoon"
        ),
        strain(
            "lemonatti", "Lemonatti", StrainType.HYBRID, "Gelonade × Biscotti",
            22, 28, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Citrus", "Sweet", "Diesel"), listOf("Euphoric", "Creative", "Relaxed", "Uplifted"),
            listOf("Dry Mouth", "Red Eyes"),
            "Zesty lemon-cookie boutique hybrid blending bright sparkle with rich creamy smoothness.",
            "Afternoon"
        ),
        strain(
            "velvet-glove", "Velvet Glove", StrainType.INDICA, "GMO × Nookies",
            22, 29, 0.1, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Diesel", "Earthy", "Floral"), listOf("Relaxed", "Sleepy", "Calm", "Euphoric"),
            listOf("Couch Lock", "Dry Mouth"),
            "Dense purple-green indica carrying cool eucalyptus-fuel spice and heavy calm relief.",
            "Night"
        ),
        strain(
            "strawberry-diesel", "Strawberry Diesel", StrainType.HYBRID, "NYC Diesel × Strawberry Cough",
            17, 23, 0.2, listOf("Myrcene", "Caryophyllene", "Limonene"),
            listOf("Berry", "Diesel", "Sweet"), listOf("Uplifted", "Creative", "Focused", "Relaxed"),
            listOf("Dry Mouth", "Red Eyes"),
            "Balanced berry-fuel classic known for keeping conversations lively and spirits bright.",
            "Daytime"
        ),
        strain(
            "chronic", "Chronic", StrainType.HYBRID, "Northern Lights × Skunk #1 × AK-47",
            16, 22, 0.2, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Sweet", "Earthy", "Floral"), listOf("Relaxed", "Uplifted", "Euphoric", "Giggly"),
            listOf("Dry Mouth", "Red Eyes"),
            "Classic 1994 Dutch cup winner blending honey-floral warmth with upbeat, balanced ease.",
            "Afternoon"
        ),
        strain(
            "pre-98-bubba-kush", "Pre-98 Bubba Kush", StrainType.INDICA, "Heirloom Bubba Cut",
            17, 23, 0.2, listOf("Caryophyllene", "Limonene", "Myrcene"),
            listOf("Earthy", "Sweet", "Pine"), listOf("Sleepy", "Relaxed", "Calm", "Euphoric"),
            listOf("Couch Lock", "Dry Mouth"),
            "Cherished original cut celebrated for rich mocha-coffee spice and gentle, tranquil sleep.",
            "Night"
        ),

        // ── High-CBD & Balanced Botanical Cultivars ───────────────────────
        strain(
            "charlottes-web", "Charlotte's Web", StrainType.CBD, "High-CBD Hemp Cultivar",
            1, 2, 16.0, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Pine", "Citrus", "Earthy"), listOf("Calm", "Focused", "Relaxed", "Uplifted"),
            listOf("Dry Mouth"),
            "World-famous non-intoxicating CBD cultivar delivering calm, grounded clarity all day.",
            "Anytime"
        ),
        strain(
            "pennywise", "Pennywise", StrainType.CBD, "Harlequin × Jack the Ripper",
            8, 12, 11.0, listOf("Myrcene", "Terpinolene", "Pinene"),
            listOf("Sweet", "Earthy", "Citrus"), listOf("Calm", "Relaxed", "Focused", "Uplifted"),
            listOf("Dry Mouth"),
            "Gentle 1:1 balanced indica offering coffee-pepper sweetness and cozy, lucid serenity.",
            "Anytime"
        ),
        strain(
            "ringos-gift", "Ringo's Gift", StrainType.CBD, "Harle-Tsu × ACDC",
            1, 3, 15.0, listOf("Myrcene", "Caryophyllene", "Pinene"),
            listOf("Earthy", "Pine", "Floral"), listOf("Calm", "Focused", "Relaxed", "Uplifted"),
            listOf("Dry Mouth"),
            "Honoring CBD pioneer Lawrence Ringo, bringing soothing poise and clear mental presence.",
            "Anytime"
        ),
        strain(
            "sour-tsunami", "Sour Tsunami", StrainType.CBD, "Sour Diesel × NYC Diesel",
            6, 10, 11.0, listOf("Myrcene", "Terpinolene", "Pinene"),
            listOf("Diesel", "Sweet", "Pine"), listOf("Calm", "Focused", "Relaxed", "Uplifted"),
            listOf("Dry Mouth"),
            "One of the first strains deliberately bred for high CBD—musky diesel aroma with steady ease.",
            "Daytime"
        ),
        strain(
            "remedy", "Remedy", StrainType.CBD, "Cannatonic × Afghan Skunk",
            1, 2, 14.0, listOf("Myrcene", "Pinene", "Caryophyllene"),
            listOf("Floral", "Citrus", "Pine"), listOf("Calm", "Relaxed", "Sleepy", "Focused"),
            listOf("Dry Mouth"),
            "Soft lemon-floral indica-leaning CBD cultivar tailored for peaceful, clear-headed rest.",
            "Evening"
        ),
        strain(
            "harle-tsu", "Harle-Tsu", StrainType.CBD, "Harlequin × Sour Tsunami",
            1, 2, 16.0, listOf("Myrcene", "Terpinolene", "Pinene"),
            listOf("Earthy", "Pine", "Sweet"), listOf("Calm", "Focused", "Relaxed", "Uplifted"),
            listOf("Dry Mouth"),
            "Ultra-calm high-CBD cross delivering earthy pine notes and centered focus without haze.",
            "Anytime"
        )
    )
}
