package com.greencare.data.repository

import com.greencare.data.model.BotanicalSpecies
import com.greencare.data.model.IdentificationCandidate
import com.greencare.data.model.IdentificationResult
import com.greencare.data.model.SpeciesSearchResult
import com.greencare.data.remote.ApiKeyProvider
import com.greencare.data.remote.api.INaturalistApiService
import com.greencare.data.remote.api.PerenualApiService
import com.greencare.data.remote.api.PlantNetApiService
import com.greencare.data.remote.catalog.LocalBotanicalCatalog
import com.greencare.data.remote.catalog.LocalPlantIdentifier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * Référentiel des données botaniques distantes (API REST Retrofit + catalogue local de secours).
 * Séparé du PersonalPlantRepository selon le modèle MVVM du projet.
 */
class BotanicalRepository(
    private val iNaturalistApi: INaturalistApiService,
    private val perenualApi: PerenualApiService,
    private val plantNetApi: PlantNetApiService,
    private val apiConfigManager: ApiKeyProvider
) {
    private val unavailable = "Non renseigné"

    suspend fun searchSpecies(query: String, category: String = "Toutes"): SpeciesSearchResult =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            val localMatches = LocalBotanicalCatalog.searchLocal(trimmed, category)
            if (trimmed.isBlank()) {
                return@withContext SpeciesSearchResult(
                    items = localMatches,
                    dataSource = "Encyclopédie botanique"
                )
            }

            // 1. Si une clé Perenual est renseignée dans local.properties, on l'utilise en priorité
            val perenualKey = apiConfigManager.getPerenualApiKey()
            if (perenualKey.isNotBlank()) {
                try {
                    val response = perenualApi.searchSpecies(apiKey = perenualKey, query = trimmed)
                    val remoteList = response.data.orEmpty().map { dto ->
                        val sci = dto.scientificName?.firstOrNull().orEmpty()
                            .ifBlank { dto.commonName ?: "Espèce botanique" }
                        val local = LocalPlantIdentifier.profile(sci)
                        BotanicalSpecies(
                            id = "perenual-${dto.id}",
                            commonName = local?.commonName ?: dto.commonName?.replaceFirstChar { it.uppercase() } ?: sci,
                            scientificName = sci,
                            family = local?.family ?: unavailable,
                            category = local?.category ?: "Botanique",
                            description = local?.description ?: dto.cycle?.let { "Cycle : $it" } ?: unavailable,
                            characteristics = local?.characteristics ?: listOfNotNull(dto.cycle?.let { "Cycle : $it" }),
                            lightNeed = mapLight(dto.sunlight) ?: local?.lightNeed ?: unavailable,
                            waterNeed = mapPerenualWatering(dto.watering) ?: local?.waterNeed ?: unavailable,
                            wateringFrequencyDays = local?.wateringFrequencyDays,
                            temperatureRange = local?.temperatureRange ?: unavailable,
                            humidityLevel = local?.humidityLevel ?: unavailable,
                            soilType = local?.soilType ?: unavailable,
                            maintenanceGuide = local?.maintenanceGuide ?: unavailable,
                            toxicityInfo = local?.toxicityInfo ?: unavailable,
                            imageUrl = dto.defaultImage?.mediumUrl ?: dto.defaultImage?.thumbnail,
                            sourceLabel = if (local == null) "Perenual" else "Perenual et catalogue local"
                        )
                    }
                    val merged = (remoteList + localMatches).distinctBy { it.scientificName.lowercase() }
                    return@withContext SpeciesSearchResult(merged, "Base botanique en ligne")
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // On bascule vers iNaturalist (sans clé)
                }
            }

            // 2. Recherche automatique sur iNaturalist (API publique gratuite sans clé)
            try {
                val response = iNaturalistApi.searchPlants(query = trimmed)
                val remoteList = response.results.orEmpty()
                    .filter { !it.name.isNullOrBlank() }
                    .map { taxon ->
                        val sci = taxon.name!!.trim()
                        val common = taxon.preferredCommonName?.trim()
                            ?.takeIf { it.isNotBlank() }
                            ?.replaceFirstChar { it.uppercase() }
                            ?: sci
                        val local = LocalPlantIdentifier.profile(sci)
                        val summary = taxon.wikipediaSummary?.replace(Regex("<[^>]*>"), "")?.trim()

                        BotanicalSpecies(
                            id = "inat-${taxon.id}",
                            commonName = local?.commonName ?: common,
                            scientificName = sci,
                            family = local?.family ?: unavailable,
                            category = local?.category ?: "Botanique",
                            description = local?.description ?: summary?.ifBlank { null } ?: unavailable,
                            characteristics = local?.characteristics ?: listOf("Nom scientifique : $sci"),
                            lightNeed = local?.lightNeed ?: unavailable,
                            waterNeed = local?.waterNeed ?: unavailable,
                            wateringFrequencyDays = local?.wateringFrequencyDays,
                            temperatureRange = local?.temperatureRange ?: unavailable,
                            humidityLevel = local?.humidityLevel ?: unavailable,
                            soilType = local?.soilType ?: unavailable,
                            maintenanceGuide = local?.maintenanceGuide ?: unavailable,
                            toxicityInfo = local?.toxicityInfo ?: unavailable,
                            imageUrl = taxon.defaultPhoto?.mediumUrl ?: taxon.defaultPhoto?.squareUrl ?: local?.imageUrl,
                            sourceLabel = if (local == null) "iNaturalist" else "iNaturalist et catalogue local"
                        )
                    }
                val merged = (remoteList + localMatches).distinctBy { it.scientificName.lowercase() }
                SpeciesSearchResult(merged, "Base botanique en ligne")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 3. Secours hors-ligne avec le catalogue local
                SpeciesSearchResult(localMatches, "Encyclopédie hors-ligne")
            }
        }

    suspend fun enrichSpeciesDetails(species: BotanicalSpecies): BotanicalSpecies =
        withContext(Dispatchers.IO) {
            if (!species.id.startsWith("perenual-")) return@withContext species
            val id = species.id.removePrefix("perenual-").toIntOrNull() ?: return@withContext species
            val key = apiConfigManager.getPerenualApiKey()
            if (key.isBlank()) return@withContext species

            try {
                val detail = perenualApi.getSpeciesDetails(speciesId = id, apiKey = key)
                species.copy(
                    family = detail.family?.takeIf { it.isNotBlank() } ?: species.family,
                    description = detail.description?.takeIf { it.isNotBlank() } ?: species.description,
                    lightNeed = mapLight(detail.sunlight) ?: species.lightNeed,
                    waterNeed = mapPerenualWatering(detail.watering) ?: species.waterNeed,
                    imageUrl = detail.defaultImage?.originalUrl ?: detail.defaultImage?.mediumUrl ?: species.imageUrl
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                species
            }
        }

    /**
     * Identifie une plante via Pl@ntNet si la clé est renseignée dans local.properties,
     * sinon propose des résultats depuis le catalogue local en mode hors-ligne.
     */
    suspend fun identifyPlantFromPhoto(photoFile: File, organ: String): IdentificationResult =
        withContext(Dispatchers.IO) {
            val key = apiConfigManager.getPlantNetApiKey().trim()
            if (key.isEmpty()) {
                return@withContext offlineResult(photoFile, organ, "Propositions issues du catalogue local (mode hors-ligne).")
            }

            try {
                val mimeType = if (photoFile.extension.equals("png", ignoreCase = true)) "image/png" else "image/jpeg"
                val imageBody = photoFile.asRequestBody(mimeType.toMediaType())
                val imagePart = MultipartBody.Part.createFormData("images", photoFile.name, imageBody)
                val organPart = mapOrganToApiCode(organ).toRequestBody("text/plain".toMediaType())

                val response = plantNetApi.identifyPlant(
                    apiKey = key,
                    image = imagePart,
                    organs = organPart
                )

                val candidates = response.results.orEmpty().mapNotNull { item ->
                    val score = item?.score ?: return@mapNotNull null
                    val species = item.species ?: return@mapNotNull null
                    val sci = species.scientificNameWithoutAuthor?.trim()?.takeIf { it.isNotBlank() }
                        ?: species.scientificName?.trim()?.takeIf { it.isNotBlank() }
                        ?: return@mapNotNull null
                    val common = species.commonNames.orEmpty().filterNotNull()
                        .firstOrNull { it.isNotBlank() }?.trim() ?: sci
                    val local = LocalPlantIdentifier.profile(sci)
                    val family = species.family?.scientificNameWithoutAuthor?.takeIf { it.isNotBlank() }
                        ?: local?.family ?: unavailable

                    val profile = local?.copy(
                        commonName = common,
                        scientificName = sci,
                        family = family,
                        sourceLabel = "Pl@ntNet et catalogue local"
                    ) ?: BotanicalSpecies(
                        id = "plantnet-$sci",
                        commonName = common,
                        scientificName = sci,
                        family = family,
                        category = unavailable,
                        description = unavailable,
                        characteristics = emptyList(),
                        lightNeed = unavailable,
                        waterNeed = unavailable,
                        wateringFrequencyDays = null,
                        temperatureRange = unavailable,
                        humidityLevel = unavailable,
                        soilType = unavailable,
                        maintenanceGuide = unavailable,
                        toxicityInfo = unavailable,
                        sourceLabel = "Pl@ntNet"
                    )
                    IdentificationCandidate(common, sci, family, score, organ, profile)
                }.take(5)

                if (candidates.isEmpty()) {
                    offlineResult(photoFile, organ, "Aucune correspondance en ligne : suggestions locales affichées.")
                } else {
                    IdentificationResult(photoFile.absolutePath, organ, candidates, "Pl@ntNet")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                offlineResult(photoFile, organ, "Service en ligne indisponible : suggestions locales affichées.")
            }
        }

    private fun offlineResult(photoFile: File, organ: String, note: String) = IdentificationResult(
        photoPath = photoFile.absolutePath,
        organ = organ,
        candidates = LocalPlantIdentifier.identifyOffline(photoFile.name, organ),
        dataSource = "Catalogue botanique (mode hors-ligne)",
        diagnosticNote = note
    )

    private fun mapOrganToApiCode(frenchOrgan: String): String = when (frenchOrgan) {
        "Feuille" -> "leaf"
        "Fleur" -> "flower"
        "Fruit" -> "fruit"
        else -> "auto"
    }

    private fun mapLight(values: List<String>?): String? = values.orEmpty().mapNotNull {
        when (it.trim().lowercase()) {
            "full sun" -> "Plein soleil"
            "part shade", "partial shade", "part sun/part shade" -> "Mi-ombre"
            "full shade" -> "Ombre"
            "sun-part shade" -> "Soleil à mi-ombre"
            "", "unknown", "n/a", "null", "none" -> null
            else -> it.trim()
        }
    }.distinct().joinToString(", ").ifBlank { null }

    private fun mapPerenualWatering(raw: String?): String? = when (raw?.trim()?.lowercase()) {
        "frequent" -> "Arrosage fréquent"
        "average" -> "Arrosage modéré"
        "minimum" -> "Arrosage faible"
        "none" -> "Aucun arrosage indiqué"
        else -> null
    }
}
