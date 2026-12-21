package com.greencare.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.greencare.data.local.room.entity.CareScheduleEntity
import com.greencare.data.local.room.entity.CareScheduleWithPlant
import kotlinx.coroutines.flow.Flow

@Dao
interface CareScheduleDao {
    @Query(
        """
        SELECT cs.id, cs.plant_id, p.name AS plant_name, p.species AS plant_species,
               p.photo_uri AS plant_photo_uri,
               cs.task_type, cs.title, cs.scheduled_date, cs.frequency_days,
               cs.notes, cs.reminder_enabled, cs.is_completed, cs.completed_at
        FROM care_schedules cs
        INNER JOIN plants p ON cs.plant_id = p.id
        ORDER BY cs.is_completed ASC, cs.scheduled_date ASC
        """
    )
    fun observeAllSchedulesWithPlant(): Flow<List<CareScheduleWithPlant>>

    @Query("SELECT * FROM care_schedules WHERE plant_id = :plantId ORDER BY is_completed ASC, scheduled_date ASC")
    fun observeSchedulesForPlant(plantId: Long): Flow<List<CareScheduleEntity>>

    @Query("SELECT * FROM care_schedules WHERE id = :id")
    suspend fun getScheduleById(id: Long): CareScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: CareScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: CareScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: CareScheduleEntity)

    @Query("DELETE FROM care_schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Long)
}
