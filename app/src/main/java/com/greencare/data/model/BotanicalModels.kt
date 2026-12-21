package com.greencare.data.model

data class BotanicalSpecies(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val family: String,
    val category: String, // Intérieur, Aromatique, Succulente, Fleurie, Extérieur
    val description: String,
    val characteristics: List<String>,
    val lightNeed: String,
    val waterNeed: String,
    val wateringFrequencyDays: Int?,
    val temperatureRange: String,
    val humidityLevel: String,
    val soilType: String,
    val maintenanceGuide: String,
    val toxicityInfo: String,
    val imageUrl: String? = null,
    val sourceLabel: String = "Catalogue botanique local"
)

data class SpeciesSearchResult(
    val items: List<BotanicalSpecies>,
    val dataSource: String,
    val apiNote: String? = null
)

data class IdentificationCandidate(
    val commonName: String,
    val scientificName: String,
    val family: String,
    val score: Double,
    val matchedOrgan: String,
    val speciesProfile: BotanicalSpecies
) {
    val scoreLabel: String
        get() = java.math.BigDecimal.valueOf(score).movePointRight(2)
            .stripTrailingZeros().toPlainString().replace('.', ',') + " %"
}

data class IdentificationResult(
    val photoPath: String,
    val organ: String,
    val candidates: List<IdentificationCandidate>,
    val dataSource: String,
    val analyzedAt: Long = System.currentTimeMillis(),
    val diagnosticNote: String? = null
)
