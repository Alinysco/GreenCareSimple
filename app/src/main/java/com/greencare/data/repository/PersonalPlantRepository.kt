package com.greencare.data.repository

import android.content.Context
import com.greencare.data.local.room.dao.CareScheduleDao
import com.greencare.data.local.room.dao.ObservationDao
import com.greencare.data.local.room.dao.PlantDao
import com.greencare.data.local.room.dao.PlantProblemDao
import com.greencare.data.local.room.entity.CareScheduleEntity
import com.greencare.data.local.room.entity.CareScheduleWithPlant
import com.greencare.data.local.room.entity.ObservationEntity
import com.greencare.data.local.room.entity.ObservationWithPlant
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.room.entity.PlantProblemEntity
import com.greencare.data.local.room.entity.PlantProblemWithPlant
import com.greencare.data.local.room.entity.PlantWithDetails
import com.greencare.data.local.sqlite.LegacyCsvParser
import com.greencare.data.local.sqlite.LegacyObservationDbHelper
import com.greencare.data.local.sqlite.LegacyObservationRecord
import com.greencare.util.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Fonctions utilitaires simples pour manipuler les dates d'entretien. */
object CareScheduleLogic {
    fun startOfDayMillis(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun isOverdue(scheduleDate: Long, isCompleted: Boolean, now: Long = System.currentTimeMillis()): Boolean =
        !isCompleted && startOfDayMillis(scheduleDate) < startOfDayMillis(now)

    fun isDueToday(scheduleDate: Long, isCompleted: Boolean, now: Long = System.currentTimeMillis()): Boolean =
        !isCompleted && startOfDayMillis(scheduleDate) == startOfDayMillis(now)

    fun computeNextOccurrence(baseDate: Long, frequencyDays: Int): Long {
        val days = frequencyDays.coerceAtLeast(1)
        return Calendar.getInstance().apply {
            timeInMillis = baseDate
            add(Calendar.DAY_OF_MONTH, days)
        }.timeInMillis
    }

    fun formatTime(timestamp: Long): String =
        SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(timestamp))

    /** Convertit le minuit UTC renvoyé par DatePicker Material3 en date locale à 12:00. */
    fun fromUtcDatePicker(utcMillis: Long): Long {
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, utc.get(Calendar.YEAR))
            set(Calendar.MONTH, utc.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utc.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Associe une date (en millisecondes) et une heure au format "HH:mm". */
    fun combineDateAndTime(dayMillis: Long, timeText: String): Long? {
        if (!Regex("([01][0-9]|2[0-3]):[0-5][0-9]").matches(timeText.trim())) return null
        val hour = timeText.trim().substring(0, 2).toInt()
        val minute = timeText.trim().substring(3, 5).toInt()
        return Calendar.getInstance().apply {
            timeInMillis = dayMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

/**
 * Référentiel unique pour les données personnelles stockées localement
 * (Room + SQLiteOpenHelper), séparé des données botaniques distantes (MVVM).
 */
class PersonalPlantRepository(
    private val context: Context,
    private val plantDao: PlantDao,
    private val careScheduleDao: CareScheduleDao,
    private val observationDao: ObservationDao,
    private val plantProblemDao: PlantProblemDao,
    private val legacyDbHelper: LegacyObservationDbHelper
) {
    private val _legacyRecords = MutableStateFlow<List<LegacyObservationRecord>>(emptyList())
    val legacyRecords: Flow<List<LegacyObservationRecord>> = _legacyRecords.asStateFlow()

    val allPlants: Flow<List<PlantEntity>> = plantDao.observeAllPlants()
    val allSchedules: Flow<List<CareScheduleWithPlant>> = careScheduleDao.observeAllSchedulesWithPlant()
    val allObservations: Flow<List<ObservationWithPlant>> = observationDao.observeAllObservationsWithPlant()
    val allProblems: Flow<List<PlantProblemWithPlant>> = plantProblemDao.observeAllProblemsWithPlant()

    // --- Plantes ---
    fun observePlantDetails(plantId: Long): Flow<PlantWithDetails?> =
        plantDao.observePlantWithDetails(plantId)

    suspend fun getPlantById(id: Long): PlantEntity? = plantDao.getPlantById(id)

    suspend fun savePlant(plant: PlantEntity): Long {
        return if (plant.id == 0L) {
            plantDao.insertPlant(plant)
        } else {
            plantDao.updatePlant(plant)
            plant.id
        }
    }

    suspend fun deletePlant(plant: PlantEntity) {
        plantDao.deletePlantById(plant.id)
    }

    // --- Calendrier d'entretien & rappels ---
    suspend fun saveSchedule(schedule: CareScheduleEntity, plantName: String): Long {
        val target = if (schedule.id == 0L) {
            schedule
        } else {
            val existing = careScheduleDao.getScheduleById(schedule.id)
            if (existing != null) {
                schedule.copy(isCompleted = existing.isCompleted, completedAt = existing.completedAt)
            } else {
                schedule
            }
        }
        val savedId = if (target.id == 0L) {
            careScheduleDao.insertSchedule(target)
        } else {
            careScheduleDao.updateSchedule(target)
            target.id
        }
        ReminderScheduler.schedule(
            context = context,
            scheduleId = savedId,
            plantName = plantName,
            taskTitle = target.title,
            scheduledDate = target.scheduledDate,
            enabled = target.reminderEnabled && !target.isCompleted
        )
        return savedId
    }

    suspend fun deleteScheduleById(id: Long) {
        careScheduleDao.deleteScheduleById(id)
        ReminderScheduler.cancelReminder(context, id)
    }

    suspend fun toggleScheduleCompletion(item: CareScheduleWithPlant) {
        val current = careScheduleDao.getScheduleById(item.id) ?: return
        val newCompleted = !current.isCompleted
        val updated = current.copy(
            isCompleted = newCompleted,
            completedAt = if (newCompleted) System.currentTimeMillis() else null
        )
        careScheduleDao.updateSchedule(updated)

        if (newCompleted) {
            ReminderScheduler.cancelReminder(context, current.id)
            // Si la tâche est récurrente, on crée automatiquement la prochaine occurrence
            if (current.frequencyDays > 0) {
                val baseDate = maxOf(current.scheduledDate, System.currentTimeMillis())
                val nextDate = CareScheduleLogic.computeNextOccurrence(baseDate, current.frequencyDays)
                val nextSchedule = current.copy(
                    id = 0L,
                    scheduledDate = nextDate,
                    isCompleted = false,
                    completedAt = null
                )
                saveSchedule(nextSchedule, item.plantName)
            }
        } else {
            ReminderScheduler.schedule(
                context = context,
                scheduleId = updated.id,
                plantName = item.plantName,
                taskTitle = updated.title,
                scheduledDate = updated.scheduledDate,
                enabled = updated.reminderEnabled
            )
        }
    }

    // --- Observations (Room) ---
    suspend fun addObservation(observation: ObservationEntity): Long =
        observationDao.insertObservation(observation)

    suspend fun deleteObservationById(id: Long) {
        observationDao.deleteObservationById(id)
    }

    // --- Archives CSV (SQLiteOpenHelper complémentaire à Room) ---
    suspend fun refreshLegacyObservations() = withContext(Dispatchers.IO) {
        _legacyRecords.value = legacyDbHelper.getAllLegacyObservations()
    }

    suspend fun addCsvImportToSQLite(csvText: String): Int = withContext(Dispatchers.IO) {
        val count = legacyDbHelper.importCsvLines(csvText)
        _legacyRecords.value = legacyDbHelper.getAllLegacyObservations()
        count
    }

    suspend fun deleteLegacyObservation(id: Long) = withContext(Dispatchers.IO) {
        legacyDbHelper.deleteLegacyObservation(id)
        _legacyRecords.value = legacyDbHelper.getAllLegacyObservations()
    }

    suspend fun importLegacyRecordToRoom(record: LegacyObservationRecord, targetPlantId: Long): Boolean =
        withContext(Dispatchers.IO) {
            if (record.importedToRoom || plantDao.getPlantById(targetPlantId) == null) return@withContext false
            observationDao.insertObservation(
                ObservationEntity(
                    plantId = targetPlantId,
                    observationDate = record.obsTimestamp,
                    note = "[Archive - ${record.legacyPlantName}] ${record.notes}",
                    heightCm = record.heightCm,
                    healthState = LegacyCsvParser.normalizeHealthLabel(record.healthLabel),
                    photoUri = record.photoUri,
                    source = "IMPORTE_SQLITE"
                )
            )
            legacyDbHelper.markAsImported(record.id)
            _legacyRecords.value = legacyDbHelper.getAllLegacyObservations()
            true
        }

    // --- Problèmes & Actions correctives ---
    suspend fun saveProblem(problem: PlantProblemEntity): Long {
        return if (problem.id == 0L) {
            plantProblemDao.insertProblem(problem)
        } else {
            plantProblemDao.updateProblem(problem)
            problem.id
        }
    }

    suspend fun updateProblemActionsAndStatus(
        problemId: Long,
        correctiveActions: String,
        newStatus: String
    ) {
        val existing = plantProblemDao.getProblemById(problemId) ?: return
        plantProblemDao.updateProblem(
            existing.copy(
                correctiveActions = correctiveActions,
                status = newStatus,
                resolvedDate = if (newStatus == "RESOLU") System.currentTimeMillis() else null
            )
        )
    }

    suspend fun deleteProblemById(id: Long) {
        plantProblemDao.deleteProblemById(id)
    }
}
