package com.greencare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.greencare.data.local.room.entity.ObservationEntity
import com.greencare.data.local.room.entity.ObservationWithPlant
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.sqlite.LegacyObservationRecord
import com.greencare.data.model.GalleryPhotoItem
import com.greencare.data.repository.PersonalPlantRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ComparisonSelection(
    val first: GalleryPhotoItem? = null,
    val second: GalleryPhotoItem? = null
)

/** ViewModel du suivi de croissance (Room + archives CSV SQLite + galerie photo). */
class ObservationViewModel(
    private val repository: PersonalPlantRepository
) : ViewModel() {

    val plants: StateFlow<List<PlantEntity>> = repository.allPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val observations: StateFlow<List<ObservationWithPlant>> = repository.allObservations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val legacyRecords: StateFlow<List<LegacyObservationRecord>> = repository.legacyRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _comparison = MutableStateFlow(ComparisonSelection())
    val comparison: StateFlow<ComparisonSelection> = _comparison.asStateFlow()

    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    init {
        viewModelScope.launch { repository.refreshLegacyObservations() }
    }

    fun selectTab(index: Int) {
        _selectedTabIndex.value = index
    }

    /** Rassemble les photos d'une plante (observations + photo principale + archives). */
    fun observeGalleryPhotos(plantId: Long): Flow<List<GalleryPhotoItem>> {
        return combine(
            repository.allPlants,
            repository.allObservations,
            repository.legacyRecords
        ) { plantList, obsList, legacyList ->
            val items = mutableListOf<GalleryPhotoItem>()

            val filteredObs = if (plantId <= 0L) obsList else obsList.filter { it.plantId == plantId }
            filteredObs.filter { !it.photoUri.isNullOrBlank() }.forEach { obs ->
                items += GalleryPhotoItem(
                    key = "obs_${obs.id}",
                    plantId = obs.plantId,
                    plantName = obs.plantName,
                    species = obs.plantSpecies,
                    photoUri = obs.photoUri!!,
                    dateMillis = obs.observationDate,
                    heightCm = obs.heightCm,
                    healthLabel = obs.healthState,
                    caption = obs.note,
                    sourceBadge = if (obs.source == "IMPORTE_SQLITE") "Archive importée" else "Suivi photo"
                )
            }

            val targetPlants = if (plantId <= 0L) plantList else plantList.filter { it.id == plantId }
            targetPlants.filter { !it.photoUri.isNullOrBlank() }.forEach { plant ->
                val alreadyListed = items.any { it.plantId == plant.id && it.photoUri == plant.photoUri }
                if (!alreadyListed) {
                    items += GalleryPhotoItem(
                        key = "plant_${plant.id}",
                        plantId = plant.id,
                        plantName = plant.name,
                        species = plant.species,
                        photoUri = plant.photoUri!!,
                        dateMillis = plant.acquisitionDate,
                        heightCm = null,
                        healthLabel = plant.healthStatus,
                        caption = "Photo de référence (${plant.species})",
                        sourceBadge = "Photo principale"
                    )
                }
            }

            if (plantId <= 0L) {
                legacyList.filter { !it.photoUri.isNullOrBlank() }.forEach { leg ->
                    if (items.none { it.photoUri == leg.photoUri }) {
                        items += GalleryPhotoItem(
                            key = "legacy_${leg.id}",
                            plantId = -1L,
                            plantName = leg.legacyPlantName,
                            species = leg.speciesHint,
                            photoUri = leg.photoUri!!,
                            dateMillis = leg.obsTimestamp,
                            heightCm = leg.heightCm,
                            healthLabel = leg.healthLabel,
                            caption = leg.notes,
                            sourceBadge = "Archive historique"
                        )
                    }
                }
            }

            items.sortedByDescending { it.dateMillis }
        }
    }

    fun setComparisonPair(first: GalleryPhotoItem?, second: GalleryPhotoItem?) {
        if (first != null && second != null) {
            val ordered = listOf(first, second).sortedBy { it.dateMillis }
            _comparison.value = ComparisonSelection(ordered[0], ordered[1])
        } else {
            _comparison.value = ComparisonSelection(first, second)
        }
    }

    fun addObservation(
        plantId: Long,
        note: String,
        heightCm: Float?,
        healthState: String,
        photoUri: String?
    ) {
        viewModelScope.launch {
            repository.addObservation(
                ObservationEntity(
                    plantId = plantId,
                    observationDate = System.currentTimeMillis(),
                    note = note,
                    heightCm = heightCm,
                    healthState = healthState,
                    photoUri = photoUri,
                    source = "MANUEL"
                )
            )
        }
    }

    fun deleteObservation(id: Long) {
        viewModelScope.launch { repository.deleteObservationById(id) }
    }

    fun importCsvBatch(csvText: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                onComplete(repository.addCsvImportToSQLite(csvText))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onComplete(-1)
            }
        }
    }

    fun migrateLegacyRecordToRoom(
        record: LegacyObservationRecord,
        targetPlantId: Long,
        onDone: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                onDone(repository.importLegacyRecordToRoom(record, targetPlantId))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onDone(false)
            }
        }
    }

    fun deleteLegacyRecord(id: Long) {
        viewModelScope.launch { repository.deleteLegacyObservation(id) }
    }
}
