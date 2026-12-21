package com.greencare.data.remote.catalog

import com.greencare.data.model.BotanicalSpecies
import java.util.Locale

/**
 * Encyclopédie botanique locale en français utilisée pour l'enrichissement et le repli hors-ligne (F2 & F5).
 */
object LocalBotanicalCatalog {

    val allSpecies: List<BotanicalSpecies> = listOf(
        BotanicalSpecies(
            id = "monstera-deliciosa",
            commonName = "Monstera deliciosa",
            scientificName = "Monstera deliciosa Liebm.",
            family = "Araceae",
            category = "Intérieur",
            description = "Plante tropicale grimpante célèbre pour ses grandes feuilles découpées (fenestrées) qui laissent passer la lumière sous la canopée.",
            characteristics = listOf("Feuillage persistant découpé", "Hauteur intérieure : 1 à 2,5 m", "Racines aériennes", "Croissance rapide au printemps"),
            lightNeed = "Lumière indirecte vive (éviter le soleil brûlant direct)",
            waterNeed = "Arrosage modéré : laisser sécher 3 cm en surface",
            wateringFrequencyDays = 7,
            temperatureRange = "18 °C – 27 °C",
            humidityLevel = "Élevée (55–75 %)",
            soilType = "Substrat aéré (terreau plantes vertes + écorces + perlite)",
            maintenanceGuide = "Installez un tuteur en fibre de coco pour soutenir la tige. Essuyez les feuilles chaque mois pour optimiser la photosynthèse et fertilisez tous les 15 jours d'avril à septembre.",
            toxicityInfo = "Toxique en cas d'ingestion (cristaux d'oxalate de calcium)."
        ),
        BotanicalSpecies(
            id = "ficus-lyrata",
            commonName = "Figuier lyre (Ficus lyrata)",
            scientificName = "Ficus lyrata Warb.",
            family = "Moraceae",
            category = "Intérieur",
            description = "Arbuste d'intérieur sculptural originaire d'Afrique de l'Ouest, reconnaissable à ses grandes feuilles coriaces en forme de violon.",
            characteristics = listOf("Grandes feuilles nervurées", "Port arborescent", "Hauteur : 1,2 à 3 m", "Sensible aux déplacements"),
            lightNeed = "Pleine lumière indirecte très lumineuse",
            waterNeed = "Arrosage modéré, pot impérativement drainé",
            wateringFrequencyDays = 8,
            temperatureRange = "18 °C – 25 °C",
            humidityLevel = "Moyenne à élevée (50–65 %)",
            soilType = "Terreau universel léger + 20 % de perlite",
            maintenanceGuide = "Évitez les courants d'air froid et les rotations brusques. Videz toujours la soucoupe 15 min après arrosage.",
            toxicityInfo = "Sève laiteuse irritante et légèrement toxique."
        ),
        BotanicalSpecies(
            id = "lavandula-angustifolia",
            commonName = "Lavande vraie",
            scientificName = "Lavandula angustifolia Mill.",
            family = "Lamiaceae",
            category = "Fleurie",
            description = "Sous-arbrisseau méditerranéen très aromatique à épis violets mellifères, résistant au sec et apprécié au balcon comme au jardin.",
            characteristics = listOf("Épis floraux parfumés", "Feuillage gris-vert argenté", "Mellifère", "Rustique jusqu'à -15 °C"),
            lightNeed = "Plein soleil (minimum 6 heures par jour)",
            waterNeed = "Arrosage léger uniquement lorsque la terre est sèche",
            wateringFrequencyDays = 10,
            temperatureRange = "-10 °C – 34 °C",
            humidityLevel = "Faible à modérée, air bien ventilé",
            soilType = "Sol sec, caillouteux ou sablonneux très drainant",
            maintenanceGuide = "Taillez les tiges défleuries en fin d'été au-dessus des jeunes pousses vertes sans entamer le vieux bois. Ne jamais laisser les racines tremper.",
            toxicityInfo = "Non toxique, huile essentielle à utiliser avec précaution."
        ),
        BotanicalSpecies(
            id = "ocimum-basilicum",
            commonName = "Basilic grand vert",
            scientificName = "Ocimum basilicum L.",
            family = "Lamiaceae",
            category = "Aromatique",
            description = "Plante aromatique annuelle emblématique de la cuisine méditerranéenne, au feuillage tendre vert franc très parfumé.",
            characteristics = listOf("Feuilles tendres parfumées", "Cycle annuel", "Hauteur : 30 à 50 cm", "Croissance rapide"),
            lightNeed = "Plein soleil doux ou rebord de fenêtre très lumineux",
            waterNeed = "Arrosage régulier au pied pour garder le terreau frais",
            wateringFrequencyDays = 2,
            temperatureRange = "16 °C – 30 °C",
            humidityLevel = "Modérée (45–60 %)",
            soilType = "Terreau potager riche, meuble et drainant",
            maintenanceGuide = "Pincez régulièrement les sommités et supprimez les débuts de fleurs pour stimuler le développement des feuilles.",
            toxicityInfo = "Comestible sans toxicité."
        ),
        BotanicalSpecies(
            id = "aloe-vera",
            commonName = "Aloe vera",
            scientificName = "Aloe vera",
            family = "Asphodelaceae",
            category = "Succulente",
            description = "Plante succulente aux feuilles épaisses et charnues remplies d'un gel apaisant.",
            characteristics = listOf("Feuilles succulentes dentées", "Réserve d'eau foliaire", "Produit des rejets", "Très facile d'entretien"),
            lightNeed = "Lumineuse, sans soleil direct",
            waterNeed = "Modérée, espacée — laisser sécher le terreau",
            wateringFrequencyDays = 14,
            temperatureRange = "12 °C – 32 °C",
            humidityLevel = "Faible (30–45 %)",
            soilType = "Mélange spécial cactées et plantes grasses très drainant",
            maintenanceGuide = "Laisser sécher le terreau entre deux arrosages. En hiver, réduisez l'apport à une fois par mois dans un pot percé.",
            toxicityInfo = "Le latex jaune sous l'écorce est irritant pour les animaux ; seul le gel interne purifié est utilisé en externe."
        ),
        BotanicalSpecies(
            id = "aloe-ferox",
            commonName = "Aloe ferox",
            scientificName = "Aloe ferox Mill.",
            family = "Asphodelaceae",
            category = "Succulente",
            description = "Aloès arborescent spectaculaire à feuilles épineuses vert bleuté et grands épis floraux orange vif.",
            characteristics = listOf("Rosette robuste épineuse", "Floraison en épis orange", "Très résistant à la chaleur", "Croissance en hauteur"),
            lightNeed = "Plein soleil à lumière très vive",
            waterNeed = "Arrosage rare, sol complètement sec entre deux apports",
            wateringFrequencyDays = 16,
            temperatureRange = "10 °C – 35 °C",
            humidityLevel = "Faible (25–40 %)",
            soilType = "Substrat minéral très drainant (pouzzolane + sable + terreau cactées)",
            maintenanceGuide = "Exposez-le à une forte luminosité et évitez absolument l'eau stagnante en hiver.",
            toxicityInfo = "Sève amère irritante si ingérée."
        ),
        BotanicalSpecies(
            id = "sansevieria-trifasciata",
            commonName = "Sansevieria (Langue de belle-mère)",
            scientificName = "Dracaena trifasciata (Prain) Mabb.",
            family = "Asparagaceae",
            category = "Succulente",
            description = "Plante graphique ultra-résistante à feuilles dressées rubanées et marbrées, idéale pour les débutants et pièces moins lumineuses.",
            characteristics = listOf("Feuillage dressé graphique", "Tolère la mi-ombre", "Très économe en eau", "Croissance lente"),
            lightNeed = "Lumière indirecte à mi-ombre lumineuse",
            waterNeed = "Arrosage très espacé (sol totalement sec)",
            wateringFrequencyDays = 15,
            temperatureRange = "14 °C – 30 °C",
            humidityLevel = "Faible à normale",
            soilType = "Terreau cactées + sable grossier",
            maintenanceGuide = "L'excès d'eau est le seul vrai danger : arrosez modérément une fois toutes les 2 à 3 semaines en été, encore moins en hiver.",
            toxicityInfo = "Légèrement toxique pour chiens et chats."
        ),
        BotanicalSpecies(
            id = "epipremnum-aureum",
            commonName = "Pothos doré",
            scientificName = "Epipremnum aureum (Linden & André) G.S.Bunting",
            family = "Araceae",
            category = "Intérieur",
            description = "Liane robuste et retombante aux feuilles en cœur panachées de jaune crème, parfaite en suspension ou sur une étagère.",
            characteristics = listOf("Liane retombante ou grimpante", "Feuilles panachées", "Bouturage facile dans l'eau", "Très tolérante"),
            lightNeed = "Lumière indirecte moyenne à vive (panachures plus marquées à la lumière)",
            waterNeed = "Arrosage modéré dès que le dessus sèche",
            wateringFrequencyDays = 7,
            temperatureRange = "16 °C – 28 °C",
            humidityLevel = "Normale (40–60 %)",
            soilType = "Terreau plantes vertes universel",
            maintenanceGuide = "Taillez les tiges trop longues au-dessus d'un nœud pour densifier le pied et bouturez les pointes dans un verre d'eau.",
            toxicityInfo = "Toxique si ingéré par les animaux ou jeunes enfants."
        ),
        BotanicalSpecies(
            id = "calathea-orbifolia",
            commonName = "Calathea orbifolia",
            scientificName = "Goeppertia orbifolia (Linden) Borchs. & S.Suárez",
            family = "Marantaceae",
            category = "Intérieur",
            description = "Plante spectaculaire aux larges feuilles rondes striées d'argent dont le feuillage se redresse le soir (nyctinastie).",
            characteristics = listOf("Feuillage argenté strié", "Mouvement quotidien des feuilles", "Sans danger pour animaux", "Aime l'humidité"),
            lightNeed = "Mi-ombre lumineuse, sans soleil direct",
            waterNeed = "Arrosage régulier à l'eau non calcaire, terreau toujours frais",
            wateringFrequencyDays = 5,
            temperatureRange = "18 °C – 25 °C",
            humidityLevel = "Élevée (> 60 %)",
            soilType = "Terreau humifère léger retenant une douce fraîcheur",
            maintenanceGuide = "Arrosez à l'eau filtrée ou de pluie pour éviter les pointes brunes. Placez près d'un humidificateur ou sur billes d'argile humides.",
            toxicityInfo = "Non toxique (Pet-friendly)."
        ),
        BotanicalSpecies(
            id = "spathiphyllum-wallisii",
            commonName = "Fleur de lune (Spathiphyllum)",
            scientificName = "Spathiphyllum wallisii Regel",
            family = "Araceae",
            category = "Fleurie",
            description = "Plante d'intérieur élégante produisant de longues bractées blanches autour d'un spadice crème, capable de signaler sa soif.",
            characteristics = listOf("Floraison blanche élégante", "Feuillage vert brillant", "Indique le manque d'eau", "Tolère la mi-ombre"),
            lightNeed = "Lumière indirecte douce",
            waterNeed = "Arrosage régulier dès que le terreau sèche en surface",
            wateringFrequencyDays = 5,
            temperatureRange = "17 °C – 26 °C",
            humidityLevel = "Modérée à élevée",
            soilType = "Terreau plantes fleuries ou plantes vertes",
            maintenanceGuide = "Coupez les fleurs fanées lorsqu'elles verdissent à la base de la tige. Un peu d'engrais plantes fleuries au printemps relance la floraison.",
            toxicityInfo = "Toxique en cas d'ingestion."
        ),
        BotanicalSpecies(
            id = "mentha-spicata",
            commonName = "Menthe verte",
            scientificName = "Mentha spicata L.",
            family = "Lamiaceae",
            category = "Aromatique",
            description = "Vivace vigoureuse au parfum frais incomparable, facile à cultiver en pot séparé au jardin ou sur balcon.",
            characteristics = listOf("Feuilles gaufrées parfumées", "Vivace rustique", "Croissance traçante vigoureuse", "Récolte continue"),
            lightNeed = "Soleil doux ou mi-ombre fraîche",
            waterNeed = "Arrosage fréquent : aime les sols frais",
            wateringFrequencyDays = 3,
            temperatureRange = "-12 °C – 30 °C",
            humidityLevel = "Normale à fraîche",
            soilType = "Terreau riche et humifère",
            maintenanceGuide = "Cultivez-la seule en jardinière car ses rhizomes envahissent les autres plantes. Rabattez-la en fin d'automne.",
            toxicityInfo = "Comestible sans toxicité."
        ),
        BotanicalSpecies(
            id = "rosmarinus-officinalis",
            commonName = "Romarin officinal",
            scientificName = "Salvia rosmarinus Spenn.",
            family = "Lamiaceae",
            category = "Aromatique",
            description = "Arbrisseau méditerranéen persistant aux feuilles en aiguilles résineuses et petites fleurs bleu pâle.",
            characteristics = listOf("Feuillage persistant en aiguilles", "Très résistant à la sécheresse", "Aromatique & médicinal", "Floraison hivernale/printanière"),
            lightNeed = "Plein soleil et chaleur",
            waterNeed = "Arrosage faible, sol sec entre deux arrosages",
            wateringFrequencyDays = 9,
            temperatureRange = "-10 °C – 36 °C",
            humidityLevel = "Faible",
            soilType = "Terre légère, sableuse ou calcaire très drainante",
            maintenanceGuide = "N'utilisez pas de terreau trop riche ni d'excès d'eau. Taillez légèrement après floraison pour garder une forme compacte.",
            toxicityInfo = "Comestible en cuisine."
        ),
        BotanicalSpecies(
            id = "crassula-ovata",
            commonName = "Arbre de jade (Crassula ovata)",
            scientificName = "Crassula ovata (Mill.) Druce",
            family = "Crassulaceae",
            category = "Succulente",
            description = "Succulente arbustive à tronc épais et petites feuilles charnues ovales parfois bordées de rouge au soleil.",
            characteristics = listOf("Port en petit bonsaï", "Feuilles charnues lustrées", "Grande longévité", "Croissance modérée"),
            lightNeed = "Lumière très vive à plein soleil doux",
            waterNeed = "Arrosage modéré après séchage complet du substrat",
            wateringFrequencyDays = 12,
            temperatureRange = "10 °C – 28 °C",
            humidityLevel = "Faible à normale",
            soilType = "Terreau cactées + pouzzolane",
            maintenanceGuide = "Si les feuilles deviennent légèrement molles et ridées, il est temps d'arroser abondamment puis de laisser sécher.",
            toxicityInfo = "Légèrement toxique pour les animaux."
        ),
        BotanicalSpecies(
            id = "pilea-peperomioides",
            commonName = "Plante à monnaie chinoise (Pilea)",
            scientificName = "Pilea peperomioides Diels",
            family = "Urticaceae",
            category = "Intérieur",
            description = "Petite plante contemporaine aux feuilles parfaitement rondes portées par de longs pétioles élancés.",
            characteristics = listOf("Feuilles rondes en ombrelle", "Produit de nombreux rejets", "Non toxique", "Compacte (30 cm)"),
            lightNeed = "Lumière vive sans soleil direct brûlant",
            waterNeed = "Arrosage modéré lorsque le terreau sèche sur 2-3 cm",
            wateringFrequencyDays = 6,
            temperatureRange = "15 °C – 26 °C",
            humidityLevel = "Normale (45–60 %)",
            soilType = "Terreau léger bien drainé",
            maintenanceGuide = "Tournez le pot d'un quart de tour tous les 4 jours pour garder un port droit et symétrique.",
            toxicityInfo = "Non toxique (Pet-friendly)."
        ),
        BotanicalSpecies(
            id = "solanum-lycopersicum",
            commonName = "Tomate cerise (Balcon/Potager)",
            scientificName = "Solanum lycopersicum L.",
            family = "Solanaceae",
            category = "Extérieur",
            description = "Plante potagère productive cultivable en grand bac sur terrasse ensoleillée, donnant des grappes de fruits sucrés tout l'été.",
            characteristics = listOf("Culture potagère productive", "Exigeante en soleil et nutriments", "Nécessite un tuteur", "Annuelle"),
            lightNeed = "Plein soleil (6 à 8 heures par jour)",
            waterNeed = "Arrosage abondant et régulier au pied sans mouiller les feuilles",
            wateringFrequencyDays = 2,
            temperatureRange = "15 °C – 32 °C",
            humidityLevel = "Modérée, feuillage au sec",
            soilType = "Terreau potager très riche amendé en compost",
            maintenanceGuide = "Arrosez tôt le matin, paillez la surface du pot pour conserver la fraîcheur et apportez un engrais potager organique tous les 10 jours dès la floraison.",
            toxicityInfo = "Fruits comestibles mûrs ; feuilles et tiges non comestibles."
        ),
        BotanicalSpecies(
            id = "rosa-chinensis",
            commonName = "Rosier nain en pot",
            scientificName = "Rosa chinensis Jacq.",
            family = "Rosaceae",
            category = "Fleurie",
            description = "Rosier compact à floraison remontante du printemps à l'automne, adapté aux balcons lumineux et jardinières profondes.",
            characteristics = listOf("Floraison remontante", "Fleurs colorées parfumées", "Feuillage caduc à semi-persistant", "Rustique"),
            lightNeed = "Plein soleil à lumière vive extérieure",
            waterNeed = "Arrosage régulier au pied, éviter d'asperger les feuilles",
            wateringFrequencyDays = 4,
            temperatureRange = "-8 °C – 30 °C",
            humidityLevel = "Normale, air circulant (prévention oïdium)",
            soilType = "Terre franche + terreau rosiers drainant",
            maintenanceGuide = "Supprimez les roses fanées pour stimuler de nouveaux boutons et taillez d'un tiers à la fin de l'hiver.",
            toxicityInfo = "Non toxique (attention aux épines)."
        ),
        BotanicalSpecies(
            id = "zamioculcas-zamiifolia",
            commonName = "Plante ZZ (Zamioculcas)",
            scientificName = "Zamioculcas zamiifolia (Lodd.) Engl.",
            family = "Araceae",
            category = "Intérieur",
            description = "Plante indestructible aux tiges épaisses stockant l'eau dans des rhizomes souterrains, au feuillage vernissé vert foncé.",
            characteristics = listOf("Feuillage brillant cireux", "Rhizomes réservoirs d'eau", "Tolère faible luminosité", "Entretien minimal"),
            lightNeed = "Mi-ombre à lumière indirecte",
            waterNeed = "Arrosage très espacé : sol sec en profondeur",
            wateringFrequencyDays = 14,
            temperatureRange = "16 °C – 29 °C",
            humidityLevel = "Normale ou sèche",
            soilType = "Terreau très drainant additionné de perlite",
            maintenanceGuide = "N'arrosez jamais sur terreau encore humide : ses rhizomes pourrissent vite en cas d'excès d'eau.",
            toxicityInfo = "Toxique en cas d'ingestion."
        )
    )

    val categories: List<String> = listOf("Toutes", "Intérieur", "Fleurie", "Aromatique", "Succulente", "Extérieur")

    fun searchLocal(query: String, category: String = "Toutes"): List<BotanicalSpecies> {
        val cleanQuery = query.trim().lowercase(Locale.FRANCE)
        return allSpecies.filter { species ->
            val matchesCategory = category == "Toutes" || species.category.equals(category, ignoreCase = true)
            val matchesText = cleanQuery.isEmpty() ||
                species.commonName.lowercase(Locale.FRANCE).contains(cleanQuery) ||
                species.scientificName.lowercase(Locale.FRANCE).contains(cleanQuery) ||
                species.family.lowercase(Locale.FRANCE).contains(cleanQuery) ||
                species.description.lowercase(Locale.FRANCE).contains(cleanQuery) ||
                species.category.lowercase(Locale.FRANCE).contains(cleanQuery)
            matchesCategory && matchesText
        }
    }

    fun findBestMatchByName(nameOrScientific: String): BotanicalSpecies? {
        val q = nameOrScientific.trim().lowercase(Locale.FRANCE)
        if (q.isEmpty()) return null
        return allSpecies.firstOrNull {
            it.scientificName.lowercase(Locale.FRANCE).contains(q) ||
                it.commonName.lowercase(Locale.FRANCE).contains(q) ||
                q.contains(it.commonName.lowercase(Locale.FRANCE).substringBefore(" "))
        }
    }
}
