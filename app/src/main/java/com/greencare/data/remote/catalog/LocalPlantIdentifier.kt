package com.greencare.data.remote.catalog

import com.greencare.data.model.BotanicalSpecies
import com.greencare.data.model.IdentificationCandidate

/** Aide à la recherche et à l'identification hors-ligne à partir du catalogue local. */
object LocalPlantIdentifier {
    fun suggestions(query: String): List<BotanicalSpecies> {
        if (query.isBlank()) return emptyList()
        return LocalBotanicalCatalog.searchLocal(query).take(5)
    }

    fun profile(scientificName: String): BotanicalSpecies? {
        val name = scientificName.trim()
        return LocalBotanicalCatalog.allSpecies.firstOrNull {
            it.scientificName.equals(name, true) ||
                it.scientificName.split(' ').take(2).joinToString(" ").equals(name, true)
        }
    }

    /**
     * Propose des espèces du catalogue local lorsqu'aucune clé Pl@ntNet n'est configurée
     * ou en l'absence de connexion Internet.
     */
    fun identifyOffline(fileName: String, organ: String): List<IdentificationCandidate> {
        val lower = fileName.lowercase()
        val matched = LocalBotanicalCatalog.allSpecies.filter { species ->
            val keywords = listOf(
                species.id.substringBefore('-'),
                species.commonName.lowercase().substringBefore(' ')
            )
            keywords.any { it.length >= 4 && lower.contains(it) }
        }
        val selection = (matched + LocalBotanicalCatalog.allSpecies)
            .distinctBy { it.id }
            .take(3)

        val scores = listOf(0.86, 0.54, 0.31)
        return selection.mapIndexed { index, species ->
            IdentificationCandidate(
                commonName = species.commonName,
                scientificName = species.scientificName,
                family = species.family,
                score = scores.getOrElse(index) { 0.25 },
                matchedOrgan = organ,
                speciesProfile = species.copy(sourceLabel = "Catalogue local (mode hors-ligne)")
            )
        }
    }
}
