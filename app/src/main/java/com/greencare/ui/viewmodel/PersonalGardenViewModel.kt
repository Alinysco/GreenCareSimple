package com.greencare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.greencare.data.local.room.entity.CareScheduleEntity
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.room.entity.PlantWithDetails
import com.greencare.data.model.BotanicalSpecies
import com.greencare.data.repository.CareScheduleLogic
import com.greencare.data.repository.PersonalPlantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardSummary(
    val totalPlants: Int = 0,
    val dueOrOverdueTasks: Int = 0,
    val totalObservations: Int = 0,
    val activeProblems: Int = 0
)

/** ViewModel des données personnelles (collection, tableau de bord, détail plante). */
class PersonalGardenViewModel(
    private val repository: PersonalPlantRepository
) : ViewModel() {

    val plants: StateFlow<List<PlantEntity>> = repository.allPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        repository.allPlants,
        repository.allSchedules,
        repository.allObservations,
        repository.allProblems
    ) { plantList, scheduleList, obsList, problemList ->
        val urgentCount = scheduleList.count {
            CareScheduleLogic.isOverdue(it.scheduledDate, it.isCompleted) ||
                CareScheduleLogic.isDueToday(it.scheduledDate, it.isCompleted)
        }
        DashboardSummary(
            totalPlants = plantList.size,
            dueOrOverdueTasks = urgentCount,
            totalObservations = obsList.size,
            activeProblems = problemList.count { it.status != "RESOLU" }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    // Pré-remplissage vers l'écran d'ajout depuis Recherche ou Identification
    private val _prefilledSpecies = MutableStateFlow<BotanicalSpecies?>(null)
    val prefilledSpecies: StateFlow<BotanicalSpecies?> = _prefilledSpecies.asStateFlow()

    private val _prefilledPhotoUri = MutableStateFlow<String?>(null)
    val prefilledPhotoUri: StateFlow<String?> = _prefilledPhotoUri.asStateFlow()

    fun setPrefillFromSpecies(species: BotanicalSpecies, capturedPhotoUri: String? = null) {
        _prefilledSpecies.value = species
        _prefilledPhotoUri.value = capturedPhotoUri
    }

    fun clearPrefill() {
        _prefilledSpecies.value = null
        _prefilledPhotoUri.value = null
    }

    fun observePlantDetails(plantId: Long): Flow<PlantWithDetails?> =
        repository.observePlantDetails(plantId)

    suspend fun loadPlantById(plantId: Long): PlantEntity? =
        repository.getPlantById(plantId)

    fun savePlant(
        plant: PlantEntity,
        createInitialWateringSchedule: Boolean = true,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val savedId = repository.savePlant(plant)
            if (plant.id == 0L && createInitialWateringSchedule) {
                val nextDate = CareScheduleLogic.computeNextOccurrence(
                    System.currentTimeMillis(),
                    plant.wateringFrequencyDays
                )
                repository.saveSchedule(
                    schedule = CareScheduleEntity(
                        plantId = savedId,
                        taskType = "ARROSAGE",
                        title = "Arrosage ${plant.name}",
                        scheduledDate = nextDate,
                        frequencyDays = plant.wateringFrequencyDays,
                        notes = plant.waterNeed,
                        reminderEnabled = true
                    ),
                    plantName = plant.name
                )
            }
            onSaved(savedId)
        }
    }

    fun deletePlant(plant: PlantEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deletePlant(plant)
            onDeleted()
        }
    }
}
