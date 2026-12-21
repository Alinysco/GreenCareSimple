package com.greencare.service

import com.greencare.data.model.IdentificationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PhotoTransferState(
    val isRunning: Boolean = false,
    val progress: Int = 0,
    val stageLabel: String = "",
    val result: IdentificationResult? = null,
    val errorMessage: String? = null
)

/**
 * Bus d'état réactif exposant la progression du Service Android vers l'interface MVVM.
 */
object PhotoTransferProgressBus {
    private val _state = MutableStateFlow(PhotoTransferState())
    val state: StateFlow<PhotoTransferState> = _state.asStateFlow()

    fun onProgress(progress: Int, stageLabel: String) {
        _state.value = PhotoTransferState(
            isRunning = true,
            progress = progress.coerceIn(0, 100),
            stageLabel = stageLabel,
            errorMessage = null
        )
    }

    fun onCompleted(result: IdentificationResult) {
        _state.value = PhotoTransferState(
            isRunning = false,
            progress = 100,
            stageLabel = "Identification terminée",
            result = result,
            errorMessage = null
        )
    }

    fun onFailed(message: String) {
        _state.value = PhotoTransferState(
            isRunning = false,
            progress = 0,
            stageLabel = "Échec du transfert",
            result = null,
            errorMessage = message
        )
    }

    fun onCancelled() {
        _state.value = PhotoTransferState(stageLabel = "Transfert annulé.")
    }

    fun reset() {
        _state.value = PhotoTransferState()
    }
}
