package com.greencare.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.greencare.data.local.room.entity.CareScheduleEntity
import com.greencare.data.local.room.entity.CareScheduleWithPlant
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.repository.PersonalPlantRepository
import com.greencare.util.ReminderScheduler
import com.greencare.util.VibrationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel du calendrier d'entretien et des rappels. */
class CareScheduleViewModel(
    application: Application,
    private val repository: PersonalPlantRepository
) : AndroidViewModel(application) {

    val plants: StateFlow<List<PlantEntity>> = repository.allPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<CareScheduleWithPlant>> = repository.allSchedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveSchedule(
        id: Long = 0L,
        plantId: Long,
        plantName: String,
        taskType: String,
        title: String,
        scheduledDate: Long,
        frequencyDays: Int,
        notes: String,
        reminderEnabled: Boolean,
        onSaved: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val task = CareScheduleEntity(
                id = id,
                plantId = plantId,
                taskType = taskType,
                title = title,
                scheduledDate = scheduledDate,
                frequencyDays = frequencyDays,
                notes = notes,
                reminderEnabled = reminderEnabled
            )
            val success = try {
                repository.saveSchedule(task, plantName)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            onSaved(success)
        }
    }

    fun toggleComplete(item: CareScheduleWithPlant) {
        viewModelScope.launch {
            repository.toggleScheduleCompletion(item)
            VibrationHelper.triggerLightConfirmVibration(getApplication())
        }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            repository.deleteScheduleById(id)
        }
    }

    fun triggerImmediateReminderTest(plantName: String, taskTitle: String): Boolean =
        ReminderScheduler.triggerImmediateTestReminder(getApplication(), plantName, taskTitle)
}
