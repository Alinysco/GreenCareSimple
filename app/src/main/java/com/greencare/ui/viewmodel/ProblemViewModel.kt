package com.greencare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.room.entity.PlantProblemEntity
import com.greencare.data.local.room.entity.PlantProblemWithPlant
import com.greencare.data.model.DiagnosticAdvisor
import com.greencare.data.model.DiagnosticSuggestion
import com.greencare.data.repository.PersonalPlantRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel du suivi des problèmes et actions correctives. */
class ProblemViewModel(
    private val repository: PersonalPlantRepository
) : ViewModel() {

    val plants: StateFlow<List<PlantEntity>> = repository.allPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val problems: StateFlow<List<PlantProblemWithPlant>> = repository.allProblems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun analyzeSymptoms(category: String, symptoms: String, speciesHint: String = ""): DiagnosticSuggestion =
        DiagnosticAdvisor.analyzeSymptoms(category, symptoms, speciesHint)

    fun saveProblem(
        plantId: Long,
        category: String,
        title: String,
        symptoms: String,
        severity: String,
        correctiveActions: String,
        advice: String,
        onSaved: (Boolean) -> Unit
    ) {
        val status = if (correctiveActions.isNotBlank()) "EN_TRAITEMENT" else "ACTIF"
        val entity = PlantProblemEntity(
            plantId = plantId,
            category = category,
            title = title,
            symptoms = symptoms,
            severity = severity,
            recommendedAdvice = advice.trim(),
            correctiveActions = correctiveActions,
            status = status
        )
        viewModelScope.launch {
            val ok = try {
                repository.saveProblem(entity)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            onSaved(ok)
        }
    }

    fun updateProblemActionsAndStatus(
        problemId: Long,
        correctiveActions: String,
        newStatus: String,
        onSaved: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val ok = try {
                repository.updateProblemActionsAndStatus(problemId, correctiveActions.trim(), newStatus)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            onSaved(ok)
        }
    }

    fun deleteProblem(id: Long) {
        viewModelScope.launch { repository.deleteProblemById(id) }
    }
}
