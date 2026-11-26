package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

object GoPrimeCatalogSeed {

    val defaultCategories: List<Category> = listOf(
        Category(
            id = "cat_alimentation",
            name = "Alimentation & Vivres",
            description = "Plats cuisinés, courses de supermarché, fruits, légumes, produits frais, boissons et produits alimentaires.",
            slug = "alimentation",
            tagline = "Plats, supermarché, fruits & boissons",
            iconKey = "restaurant",
            sortOrder = 1L,
            active = true
        ),
        Category(
            id = "cat_mode",
            name = "Mode & Habillement",
            description = "Vêtements pour hommes, femmes et enfants, chaussures, sacs, montres et accessoires.",
            slug = "mode",
            tagline = "Vêtements, chaussures, sacs & montres",
            iconKey = "checkroom",
            sortOrder = 2L,
            active = true
        ),
        Category(
            id = "cat_beaute",
            name = "Beauté & Cosmétiques",
            description = "Parfums, maquillage, soins du visage, soins corporels, produits capillaires et accessoires de beauté.",
            slug = "beaute",
            tagline = "Parfums, maquillage & soins capillaires",
            iconKey = "spa",
            sortOrder = 3L,
            active = true
        ),
        Category(
            id = "cat_hightech",
            name = "High-Tech & Électronique",
            description = "Smartphones, ordinateurs, tablettes, écouteurs, téléviseurs et accessoires informatiques.",
            slug = "hightech",
            tagline = "Smartphones, PC, TV & audio",
            iconKey = "devices",
            sortOrder = 4L,
            active = true
        ),
        Category(
            id = "cat_maison",
            name = "Maison & Bureau",
            description = "Meubles, décoration, ustensiles de cuisine, électroménagers, fournitures scolaires et matériels de bureau.",
            slug = "maison",
            tagline = "Meubles, cuisine, électroménager & bureau",
            iconKey = "chair",
            sortOrder = 5L,
            active = true
        ),
        Category(
            id = "cat_sport",
            name = "Sport & Loisirs",
            description = "Équipements sportifs, vêtements de sport, chaussures, accessoires de fitness, jeux et articles de loisirs.",
            slug = "sport",
            tagline = "Fitness, équipements, tenues & loisirs",
            iconKey = "fitness_center",
            sortOrder = 6L,
            active = true
        ),
        Category(
            id = "cat_sante",
            name = "Santé & Parapharmacie",
            description = "Produits d'hygiène, soins corporels, matériel de premiers secours et produits de parapharmacie de première nécessité.",
            slug = "sante",
            tagline = "Hygiène, premiers secours & bien-être",
            iconKey = "medical_services",
            sortOrder = 7L,
            active = true
        )
    )

    val defaultProducts: List<Product> = listOf(
        // 1. Alimentation & Vivres
        seedProduct(
            id = "prod_alim_riz_basmati",
            name = "Riz Basmati Royal 5 kg",
            shortDescription = "Riz long grain parfumé de qualité supérieure, idéal pour vos repas quotidiens.",
            description = "Sac de 5 kg de riz Basmati extra-long, soigneusement sélectionné pour sa texture légère, son arôme délicat et sa cuisson homogène.",
            categoryId = "cat_alimentation",
            categoryName = "Alimentation & Vivres",
            priceUsdCents = 1450L,
            compareAtPriceUsdCents = 1700L,
            stock = 42L,
            featured = true,
            popular = true,
            onSale = true,
            popularityScore = 96L
        ),
        seedProduct(
            id = "prod_alim_panier_frais",
            name = "Panier Fruits & Légumes Bio (6 kg)",
            shortDescription = "Assortiment frais du marché : mangues, avocats, tomates, bananes et légumes verts.",
            description = "Récolte matinale livrée en caisse fraîcheur GoPrime : 6 kg de fruits et légumes de saison triés à la main pour toute la famille.",
            categoryId = "cat_alimentation",
            categoryName = "Alimentation & Vivres",
            priceUsdCents = 1800L,
            stock = 25L,
            featured = true,
            newArrival = true,
            popular = true,
            popularityScore = 91L
        ),
        seedProduct(
            id = "prod_alim_plat_grille",
            name = "Menu Poulet Braisé & Alloco",
            shortDescription = "Plat cuisiné chaud avec demi-poulet mariné, bananes plantains et sauce maison.",
            description = "Préparé à la commande par nos chefs partenaires, emballé dans un coffret isotherme pour conserver toute la saveur à la livraison.",
            categoryId = "cat_alimentation",
            categoryName = "Alimentation & Vivres",
            priceUsdCents = 1150L,
            stock = 30L,
            popular = true,
            popularityScore = 89L
        ),
        seedProduct(
            id = "prod_alim_pack_jus",
            name = "Coffret 6 Jus Pressés Naturels",
            shortDescription = "Ananas, gingembre, bissap et mangue 100 % pur fruit sans sucre ajouté.",
            description = "Pack découverte de 6 bouteilles de 500 ml pressées à froid le matin même, riches en vitamines et sans conservateurs.",
            categoryId = "cat_alimentation",
            categoryName = "Alimentation & Vivres",
            priceUsdCents = 990L,
            stock = 36L,
            newArrival = true,
            popularityScore = 82L
        ),
        seedProduct(
            id = "prod_alim_huile_olive",
            name = "Huile d'Olive Vierge Extra 1 L",
            shortDescription = "Première pression à froid en bouteille verre teinté pour cuisine et salades.",
            description = "Huile d'olive méditerranéenne certifiée vierge extra, riche en antioxydants naturels avec une note fruitée équilibrée.",
            categoryId = "cat_alimentation",
            categoryName = "Alimentation & Vivres",
            priceUsdCents = 1290L,
            compareAtPriceUsdCents = 1550L,
            stock = 28L,
            onSale = true,
            popularityScore = 78L
        ),

        // 2. Mode & Habillement
        seedProduct(
            id = "prod_mode_blazer_prime",
            name = "Blazer Tailored GoPrime Homme",
            shortDescription = "Coupe cintrée bleu nuit en laine froide respirante, finitions haute couture.",
            description = "Veste élégante polyvalente adaptée aux rendez-vous d'affaires comme aux soirées habillées, doublure satinée et poches intérieures.",
            categoryId = "cat_mode",
            categoryName = "Mode & Habillement",
            priceUsdCents = 8900L,
            compareAtPriceUsdCents = 11000L,
            stock = 14L,
            featured = true,
            popular = true,
            onSale = true,
            popularityScore = 94L
        ),
        seedProduct(
            id = "prod_mode_sac_cuir",
            name = "Sac à Main Cuir Véritable Femme",
            shortDescription = "Sac structuré avec bandoulière amovible, fermoir doré et compartiment tablette.",
            description = "Confectionné en cuir pleine fleur grainé résistant aux rayures, doublure velours et triple compartiment zippé.",
            categoryId = "cat_mode",
            categoryName = "Mode & Habillement",
            priceUsdCents = 7400L,
            stock = 18L,
            featured = true,
            newArrival = true,
            popularityScore = 90L
        ),
        seedProduct(
            id = "prod_mode_montre_chrono",
            name = "Montre Chronographe Acier Argent",
            shortDescription = "Cadran bleu saphir, boîtier acier inoxydable 42 mm et verre minéral résistant.",
            description = "Mouvement quartz de précision, étanchéité 5 ATM et bracelet réglable en acier brossé livré dans son écrin GoPrime.",
            categoryId = "cat_mode",
            categoryName = "Mode & Habillement",
            priceUsdCents = 12500L,
            stock = 11L,
            popular = true,
            popularityScore = 92L
        ),
        seedProduct(
            id = "prod_mode_sneakers_urban",
            name = "Baskets Urban Comfort Mixte",
            shortDescription = "Semelle à amorti léger et tige cuir/mesh respirant pour un style quotidien.",
            description = "Sneakers urbaines disponibles du 38 au 45, conçues pour allier maintien de la voûte plantaire et allure minimaliste.",
            categoryId = "cat_mode",
            categoryName = "Mode & Habillement",
            priceUsdCents = 5800L,
            compareAtPriceUsdCents = 6900L,
            stock = 24L,
            onSale = true,
            popularityScore = 86L
        ),
        seedProduct(
            id = "prod_mode_ensemble_enfant",
            name = "Ensemble Coton Bio Enfant (2–10 ans)",
            shortDescription = "T-shirt et pantalon jogger en coton peigné doux, confortable et résistant.",
            description = "Tenue deux pièces respirante 100 % coton biologique, coupe confortable pour l'école, le jeu et les sorties en famille.",
            categoryId = "cat_mode",
            categoryName = "Mode & Habillement",
            priceUsdCents = 2450L,
            stock = 32L,
            newArrival = true,
            popularityScore = 76L
        ),

        // 3. Beauté & Cosmétiques
        seedProduct(
            id = "prod_beaute_parfum_oud",
            name = "Eau de Parfum Midnight Prime 100 ml",
            shortDescription = "Sillage boisé ambré aux notes de bergamote, bois de cèdre et musc blanc.",
            description = "Fragrance longue tenue fabriquée avec des essences concentrées à 20 %, flacon en verre épais avec vaporisateur haute précision.",
            categoryId = "cat_beaute",
            categoryName = "Beauté & Cosmétiques",
            priceUsdCents = 6800L,
            stock = 20L,
            featured = true,
            popular = true,
            popularityScore = 95L
        ),
        seedProduct(
            id = "prod_beaute_serum_eclat",
            name = "Sérum Visage Vitamine C + Acide Hyaluronique",
            shortDescription = "Illumine le teint, hydrate intensément et réduit les marques de fatigue.",
            description = "Formule dermatologique concentrée à 15 % de Vitamine C stabilisée et acide hyaluronique pur, flacon compte-gouttes 30 ml.",
            categoryId = "cat_beaute",
            categoryName = "Beauté & Cosmétiques",
            priceUsdCents = 2750L,
            compareAtPriceUsdCents = 3400L,
            stock = 26L,
            newArrival = true,
            onSale = true,
            popularityScore = 88L
        ),
        seedProduct(
            id = "prod_beaute_kit_maquillage",
            name = "Coffret Maquillage Velvet Prestige",
            shortDescription = "Palette 12 fards pigmentés, rouge à lèvres mat longue tenue et pinceaux doux.",
            description = "Coffret complet adapté à toutes les carnations, texture soyeuse sans transfert et trousse de transport élégante incluse.",
            categoryId = "cat_beaute",
            categoryName = "Beauté & Cosmétiques",
            priceUsdCents = 4200L,
            stock = 15L,
            popular = true,
            popularityScore = 85L
        ),
        seedProduct(
            id = "prod_beaute_huile_capillaire",
            name = "Élixir Capillaire Karité & Ricin 200 ml",
            shortDescription = "Nourrit, fortifie la fibre capillaire et favorise la brillance naturelle.",
            description = "Mélange d'huiles pressées à froid (ricin noir, beurre de karité, avocat et jojoba) pour cheveux bouclés, crépus et lissés.",
            categoryId = "cat_beaute",
            categoryName = "Beauté & Cosmétiques",
            priceUsdCents = 1950L,
            stock = 40L,
            popularityScore = 81L
        ),
        seedProduct(
            id = "prod_beaute_lait_corps",
            name = "Lait Corporel Soyeux Argan & Vanille 400 ml",
            shortDescription = "Hydratation 48h à absorption rapide sans fini gras pour peau douce.",
            description = "Enrichi en huile d'argan pure et glycérine végétale pour nourrir intensément l'épiderme au quotidien.",
            categoryId = "cat_beaute",
            categoryName = "Beauté & Cosmétiques",
            priceUsdCents = 1650L,
            stock = 35L,
            newArrival = true,
            popularityScore = 79L
        ),

        // 4. High-Tech & Électronique
        seedProduct(
            id = "prod_tech_smartphone_pro",
            name = "Smartphone Prime Pro 5G • 256 Go",
            shortDescription = "Écran AMOLED 6,7\" 120 Hz, triple caméra 50 MP, charge rapide 65 W.",
            description = "Téléphone débloqué tous opérateurs, 12 Go RAM, 256 Go de stockage, batterie 5000 mAh et garantie officielle 12 mois.",
            categoryId = "cat_hightech",
            categoryName = "High-Tech & Électronique",
            priceUsdCents = 54900L,
            compareAtPriceUsdCents = 61900L,
            stock = 12L,
            featured = true,
            newArrival = true,
            popular = true,
            onSale = true,
            popularityScore = 99L
        ),
        seedProduct(
            id = "prod_tech_ultrabook_14",
            name = "Ordinateur Portable UltraSlim 14\" • 16 Go / 512 Go SSD",
            shortDescription = "Châssis aluminium, processeur rapide et autonomie 12h pour travail et études.",
            description = "Écran Full HD antireflet, clavier rétroéclairé, Wi-Fi 6 et double port USB-C Power Delivery.",
            categoryId = "cat_hightech",
            categoryName = "High-Tech & Électronique",
            priceUsdCents = 78900L,
            stock = 8L,
            featured = true,
            popular = true,
            popularityScore = 93L
        ),
        seedProduct(
            id = "prod_tech_ecouteurs_anc",
            name = "Écouteurs Sans Fil Studio ANC",
            shortDescription = "Réduction active du bruit, 32h d'autonomie totale et boîtier USB-C.",
            description = "Son haute définition avec basses profondes, 4 micros pour appels cristallins et résistance aux éclaboussures IPX5.",
            categoryId = "cat_hightech",
            categoryName = "High-Tech & Électronique",
            priceUsdCents = 6900L,
            compareAtPriceUsdCents = 8500L,
            stock = 29L,
            onSale = true,
            popular = true,
            popularityScore = 92L
        ),
        seedProduct(
            id = "prod_tech_tablette_11",
            name = "Tablette HD 11\" • 128 Go + Stylet",
            shortDescription = "Idéale pour prise de notes, streaming 2K et travail nomade.",
            description = "Dalle IPS lumineuse, 4 haut-parleurs stéréo, batterie longue durée 8000 mAh et stylet magnétique inclus.",
            categoryId = "cat_hightech",
            categoryName = "High-Tech & Électronique",
            priceUsdCents = 28900L,
            stock = 14L,
            newArrival = true,
            popularityScore = 84L
        ),
        seedProduct(
            id = "prod_tech_tv_4k_55",
            name = "Smart TV 4K UHD 55\" HDR10+",
            shortDescription = "Image ultra-nette sans bordures avec applications streaming intégrées.",
            description = "Téléviseur LED 55 pouces 4K avec Wi-Fi dual-band, 3 ports HDMI, Dolby Audio et télécommande vocale.",
            categoryId = "cat_hightech",
            categoryName = "High-Tech & Électronique",
            priceUsdCents = 46900L,
            stock = 6L,
            popularityScore = 87L
        ),

        // 5. Maison & Bureau
        seedProduct(
            id = "prod_maison_chaise_ergo",
            name = "Fauteuil de Bureau Ergonomique Pro",
            shortDescription = "Support lombaire réglable, dossier maille respirante et accoudoirs 3D.",
            description = "Conçu pour de longues journées de télétravail sans fatigue dorsale, inclinaison verrouillable et roulettes silencieuses.",
            categoryId = "cat_maison",
            categoryName = "Maison & Bureau",
            priceUsdCents = 14900L,
            compareAtPriceUsdCents = 17900L,
            stock = 11L,
            featured = true,
            popular = true,
            onSale = true,
            popularityScore = 90L
        ),
        seedProduct(
            id = "prod_maison_batterie_cuisine",
            name = "Batterie de Cuisine Inox 10 Pièces",
            shortDescription = "Casseroles, poêles antiadhésives et couvercles en verre trempé tous feux.",
            description = "Fond diffuseur thermique triple couche pour une cuisson uniforme et poignées ergonomiques rivetées.",
            categoryId = "cat_maison",
            categoryName = "Maison & Bureau",
            priceUsdCents = 8900L,
            stock = 16L,
            popular = true,
            popularityScore = 86L
        ),
        seedProduct(
            id = "prod_maison_expresso",
            name = "Machine à Café Expresso 15 Bars",
            shortDescription = "Buse vapeur cappuccino, réservoir 1,5 L et chauffe rapide en acier brossé.",
            description = "Préparez des expressos crémeux et lattes maison en quelques secondes avec plateau chauffe-tasses intégré.",
            categoryId = "cat_maison",
            categoryName = "Maison & Bureau",
            priceUsdCents = 11900L,
            stock = 9L,
            newArrival = true,
            popularityScore = 83L
        ),
        seedProduct(
            id = "prod_maison_lampe_led",
            name = "Lampe de Bureau LED Architecte + Chargeur",
            shortDescription = "3 températures de lumière, variateur tactile et port USB de recharge.",
            description = "Éclairage anti-scintillement pour protéger la vue lors de la lecture ou des études, bras articulé en aluminium.",
            categoryId = "cat_maison",
            categoryName = "Maison & Bureau",
            priceUsdCents = 3400L,
            stock = 27L,
            newArrival = true,
            popularityScore = 79L
        ),
        seedProduct(
            id = "prod_maison_pack_bureau",
            name = "Pack Fournitures Bureau & Scolaire Premium",
            shortDescription = "3 cahiers rigides A4, stylos gel, organiseur de bureau et agenda 2026.",
            description = "Assortiment complet de papeterie professionnelle et scolaire présenté dans une boîte de rangement pratique.",
            categoryId = "cat_maison",
            categoryName = "Maison & Bureau",
            priceUsdCents = 2200L,
            stock = 45L,
            popularityScore = 75L
        ),

        // 6. Sport & Loisirs
        seedProduct(
            id = "prod_sport_running_pro",
            name = "Chaussures Running AirStride",
            shortDescription = "Amorti dynamique haute réactivité et maille ultra-respirante.",
            description = "Conçues pour la course sur route et l'entraînement en salle, semelle adhérente anti-dérapante et poids plume.",
            categoryId = "cat_sport",
            categoryName = "Sport & Loisirs",
            priceUsdCents = 7900L,
            compareAtPriceUsdCents = 9500L,
            stock = 19L,
            featured = true,
            popular = true,
            onSale = true,
            popularityScore = 91L
        ),
        seedProduct(
            id = "prod_sport_halteres",
            name = "Kit Haltères Réglables 20 kg + Tapis",
            shortDescription = "Disques caoutchouc antidérapants, barre de jonction et tapis de sol 10 mm.",
            description = "Ensemble complet de musculation et fitness à domicile avec serrage sécurisé et revêtement silencieux pour le sol.",
            categoryId = "cat_sport",
            categoryName = "Sport & Loisirs",
            priceUsdCents = 6400L,
            stock = 15L,
            popular = true,
            popularityScore = 88L
        ),
        seedProduct(
            id = "prod_sport_montre_gps",
            name = "Montre Connectée Sport & Cardio GPS",
            shortDescription = "Suivi rythme cardiaque, sommeil, +30 sports et autonomie 10 jours.",
            description = "Étanche 5 ATM, écran AMOLED lumineux en plein soleil et synchronisation instantanée avec votre smartphone.",
            categoryId = "cat_sport",
            categoryName = "Sport & Loisirs",
            priceUsdCents = 9400L,
            stock = 13L,
            newArrival = true,
            popularityScore = 87L
        ),
        seedProduct(
            id = "prod_sport_tenue_fit",
            name = "Ensemble Training Technique (Haut + Short)",
            shortDescription = "Tissu Dry-Fit évacuant rapidement la transpiration pour sport intensif.",
            description = "Coupe athlétique stretch 4 sens offrant une liberté de mouvement totale pour le fitness, la course ou le football.",
            categoryId = "cat_sport",
            categoryName = "Sport & Loisirs",
            priceUsdCents = 3600L,
            stock = 28L,
            popularityScore = 80L
        ),
        seedProduct(
            id = "prod_sport_ballon_match",
            name = "Ballon Football Pro Match Taille 5",
            shortDescription = "Panneaux thermocollés haute précision pour trajectoire stable et durabilité.",
            description = "Livré avec pompe manuelle et aiguille de gonflage, adapté aux terrains synthétiques et gazon.",
            categoryId = "cat_sport",
            categoryName = "Sport & Loisirs",
            priceUsdCents = 2900L,
            stock = 22L,
            newArrival = true,
            popularityScore = 77L
        ),

        // 7. Santé & Parapharmacie
        seedProduct(
            id = "prod_sante_trousse_secours",
            name = "Trousse Complète Premiers Secours (65 pièces)",
            shortDescription = "Pansements stériles, compresses, antiseptique, ciseaux et bande de maintien.",
            description = "Mallette rigide compacte conforme aux essentiels d'urgence pour la maison, la voiture ou le bureau.",
            categoryId = "cat_sante",
            categoryName = "Santé & Parapharmacie",
            priceUsdCents = 2850L,
            compareAtPriceUsdCents = 3500L,
            stock = 33L,
            featured = true,
            popular = true,
            onSale = true,
            popularityScore = 93L
        ),
        seedProduct(
            id = "prod_sante_tensiometre",
            name = "Tensiomètre Automatique Brassard Digital",
            shortDescription = "Mesure précise tension artérielle & pouls avec grand écran LCD lisible.",
            description = "Mémoire 2×90 mesures, indicateur OMS et détection d'arythmie, livré avec brassard universel et étui.",
            categoryId = "cat_sante",
            categoryName = "Santé & Parapharmacie",
            priceUsdCents = 4500L,
            stock = 17L,
            featured = true,
            popular = true,
            popularityScore = 91L
        ),
        seedProduct(
            id = "prod_sante_thermometre_ir",
            name = "Thermomètre Infrarouge Sans Contact",
            shortDescription = "Lecture instantanée en 1 seconde avec alerte fièvre rétroéclairée.",
            description = "Précision clinique pour adultes, bébés et surfaces, écran LED 3 couleurs et arrêt automatique.",
            categoryId = "cat_sante",
            categoryName = "Santé & Parapharmacie",
            priceUsdCents = 2400L,
            stock = 24L,
            newArrival = true,
            popularityScore = 85L
        ),
        seedProduct(
            id = "prod_sante_pack_hygiene",
            name = "Pack Hygiène Quotidienne Famille",
            shortDescription = "Gel lavant doux pH neutre, gel hydroalcoolique 500 ml et brosse bambou.",
            description = "Assortiment essentiel hypoallergénique testé dermatologiquement pour l'hygiène quotidienne de toute la famille.",
            categoryId = "cat_sante",
            categoryName = "Santé & Parapharmacie",
            priceUsdCents = 1750L,
            stock = 44L,
            popularityScore = 82L
        ),
        seedProduct(
            id = "prod_sante_vitamines",
            name = "Complexe Multivitamines & Immunité (60 gélules)",
            shortDescription = "Vitamines C, D3, Zinc et B12 pour énergie, tonus et défenses naturelles.",
            description = "Cure complète de 2 mois formulée sans OGM ni colorants artificiels pour soutenir la vitalité quotidienne.",
            categoryId = "cat_sante",
            categoryName = "Santé & Parapharmacie",
            priceUsdCents = 2100L,
            stock = 31L,
            newArrival = true,
            popularityScore = 84L
        )
    )

    private fun seedProduct(
        id: String,
        name: String,
        shortDescription: String,
        description: String,
        categoryId: String,
        categoryName: String,
        priceUsdCents: Long,
        compareAtPriceUsdCents: Long = 0L,
        stock: Long,
        featured: Boolean = false,
        newArrival: Boolean = false,
        popular: Boolean = false,
        onSale: Boolean = false,
        popularityScore: Long = 70L
    ): Product = Product(
        id = id,
        name = name,
        shortDescription = shortDescription,
        description = description,
        categoryId = categoryId,
        categoryName = categoryName,
        priceCdf = usdCentsToCdf(priceUsdCents),
        priceUsdCents = priceUsdCents,
        compareAtPriceUsdCents = compareAtPriceUsdCents,
        stock = stock,
        featured = featured,
        newArrival = newArrival,
        popular = popular,
        onSale = onSale,
        popularityScore = popularityScore,
        active = true
    )

    @DrawableRes
    fun resolveCategoryDrawableRes(category: Category): Int =
        resolveCategoryDrawableRes(
            categoryId = category.id,
            categoryName = category.name,
            slug = category.slug
        )

    @DrawableRes
    fun resolveCategoryDrawableRes(
        categoryId: String,
        categoryName: String = "",
        slug: String = ""
    ): Int {
        val key = "${slug.lowercase()} ${categoryId.lowercase()} ${categoryName.lowercase()}"
        return when {
            "alimentation" in key || "vivres" in key || "food" in key -> R.drawable.img_cat_alimentation
            "mode" in key || "habillement" in key || "fashion" in key -> R.drawable.img_cat_mode
            "beaut" in key || "cosm" in key || "parfum" in key -> R.drawable.img_cat_beaute
            "tech" in key || "électron" in key || "electron" in key -> R.drawable.img_cat_hightech
            "maison" in key || "bureau" in key || "meuble" in key -> R.drawable.img_cat_maison
            "sport" in key || "loisir" in key || "fitness" in key -> R.drawable.img_cat_sport
            "sant" in key || "parapharm" in key || "hygi" in key -> R.drawable.img_cat_sante
            else -> R.drawable.img_hero_banner
        }
    }
}
