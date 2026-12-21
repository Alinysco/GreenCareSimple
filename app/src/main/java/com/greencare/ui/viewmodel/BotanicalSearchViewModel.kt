package com.greencare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.greencare.data.model.BotanicalSpecies
import com.greencare.data.repository.BotanicalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BotanicalSearchUiState(
    val query: String = "",
    val selectedCategory: String = "Toutes",
    val resultsState: UiState<List<BotanicalSpecies>> = UiState.Chargement,
    val dataSource: String = "Encyclopédie botanique",
    val selectedSpecies: BotanicalSpecies? = null
)

/** ViewModel dédié à la recherche d'espèces botaniques (API REST + catalogue local). */
class BotanicalSearchViewModel(
    private val botanicalRepository: BotanicalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BotanicalSearchUiState())
    val uiState: StateFlow<BotanicalSearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        searchNow()
    }

    fun updateQuery(newQuery: String) {
        _uiState.value = _uiState.value.copy(query = newQuery)
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        searchNow()
    }

    fun searchNow() {
        searchJob?.cancel()
        val query = _uiState.value.query
        val category = _uiState.value.selectedCategory

        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(resultsState = UiState.Chargement)
            try {
                val res = botanicalRepository.searchSpecies(query, category)
                val nextState = if (res.items.isEmpty()) {
                    UiState.Vide
                } else {
                    UiState.Succes(res.items)
                }
                _uiState.value = _uiState.value.copy(
                    resultsState = nextState,
                    dataSource = res.dataSource
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    resultsState = UiState.Erreur("Impossible de charger les espèces pour le moment.")
                )
            }
        }
    }

    fun openSpeciesDetail(species: BotanicalSpecies) {
        _uiState.value = _uiState.value.copy(selectedSpecies = species)
        viewModelScope.launch {
            val enriched = botanicalRepository.enrichSpeciesDetails(species)
            if (_uiState.value.selectedSpecies?.id == species.id) {
                _uiState.value = _uiState.value.copy(selectedSpecies = enriched)
            }
        }
    }

    fun dismissSpeciesDetail() {
        _uiState.value = _uiState.value.copy(selectedSpecies = null)
    }
}
