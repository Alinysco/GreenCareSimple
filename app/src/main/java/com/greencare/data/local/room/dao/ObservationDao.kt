package com.greencare.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.greencare.data.local.room.entity.ObservationEntity
import com.greencare.data.local.room.entity.ObservationWithPlant
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {
    @Query(
        """
        SELECT o.id, o.plant_id, p.name AS plant_name, p.species AS plant_species,
               p.photo_uri AS plant_photo_uri,
               o.observation_date, o.note, o.height_cm, o.health_state, o.photo_uri, o.source
        FROM observations o
        INNER JOIN plants p ON o.plant_id = p.id
        ORDER BY o.observation_date DESC
        """
    )
    fun observeAllObservationsWithPlant(): Flow<List<ObservationWithPlant>>

    @Query(
        """
        SELECT o.id, o.plant_id, p.name AS plant_name, p.species AS plant_species,
               p.photo_uri AS plant_photo_uri,
               o.observation_date, o.note, o.height_cm, o.health_state, o.photo_uri, o.source
        FROM observations o
        INNER JOIN plants p ON o.plant_id = p.id
        WHERE o.plant_id = :plantId
        ORDER BY o.observation_date DESC
        """
    )
    fun observeObservationsWithPlantByPlantId(plantId: Long): Flow<List<ObservationWithPlant>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObservation(observation: ObservationEntity): Long

    @Delete
    suspend fun deleteObservation(observation: ObservationEntity)

    @Query("DELETE FROM observations WHERE id = :id")
    suspend fun deleteObservationById(id: Long)
}
