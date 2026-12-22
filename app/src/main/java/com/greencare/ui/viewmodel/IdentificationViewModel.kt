package com.greencare.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.greencare.service.PhotoTransferProgressBus
import com.greencare.service.PhotoTransferService
import com.greencare.service.PhotoTransferState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** ViewModel de l'écran d'identification par photo (pilote PhotoTransferService). */
class IdentificationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val _selectedPhotoPath = MutableStateFlow<String?>(null)
    val selectedPhotoPath: StateFlow<String?> = _selectedPhotoPath.asStateFlow()

    private val _selectedOrgan = MutableStateFlow("Feuille")
    val selectedOrgan: StateFlow<String> = _selectedOrgan.asStateFlow()

    val transferState: StateFlow<PhotoTransferState> = PhotoTransferProgressBus.state

    fun setPhotoPath(path: String) {
        _selectedPhotoPath.value = path
        PhotoTransferProgressBus.reset()
    }

    fun setOrgan(organ: String) {
        if (_selectedOrgan.value != organ) {
            _selectedOrgan.value = organ
            PhotoTransferProgressBus.reset()
        }
    }

    fun startPhotoTransferAndIdentify() {
        val path = _selectedPhotoPath.value ?: return
        if (transferState.value.isRunning) return
        PhotoTransferProgressBus.onProgress(5, "Démarrage de l'analyse...")
        runCatching {
            PhotoTransferService.startTransfer(getApplication(), path, _selectedOrgan.value)
        }.onFailure {
            PhotoTransferProgressBus.onFailed("Impossible de lancer le transfert de la photo.")
        }
    }
}
