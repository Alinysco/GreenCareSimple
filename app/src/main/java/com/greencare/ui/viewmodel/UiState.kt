package com.greencare.ui.viewmodel

/**
 * Représentation générique de l'état d'un écran (modèle vu en cours MVVM).
 */
sealed interface UiState<out T> {
    data object Chargement : UiState<Nothing>
    data object Vide : UiState<Nothing>
    data class Succes<T>(val donnees: T) : UiState<T>
    data class Erreur(val message: String) : UiState<Nothing>
}
