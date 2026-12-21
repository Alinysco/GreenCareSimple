package com.greencare.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.greencare.GreenCareApplication

/** Fabrique unique permettant de passer les référentiels aux ViewModels. */
class GreenCareViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val app = application as GreenCareApplication
        return when {
            modelClass.isAssignableFrom(PersonalGardenViewModel::class.java) ->
                PersonalGardenViewModel(app.personalRepository) as T
            modelClass.isAssignableFrom(BotanicalSearchViewModel::class.java) ->
                BotanicalSearchViewModel(app.botanicalRepository) as T
            modelClass.isAssignableFrom(IdentificationViewModel::class.java) ->
                IdentificationViewModel(app) as T
            modelClass.isAssignableFrom(CareScheduleViewModel::class.java) ->
                CareScheduleViewModel(app, app.personalRepository) as T
            modelClass.isAssignableFrom(ObservationViewModel::class.java) ->
                ObservationViewModel(app.personalRepository) as T
            modelClass.isAssignableFrom(ProblemViewModel::class.java) ->
                ProblemViewModel(app.personalRepository) as T
            else -> throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
        }
    }
}
