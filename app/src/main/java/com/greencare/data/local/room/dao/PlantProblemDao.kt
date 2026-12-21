package com.greencare.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.greencare.data.local.room.entity.PlantProblemEntity
import com.greencare.data.local.room.entity.PlantProblemWithPlant
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantProblemDao {
    @Query(
        """
        SELECT pr.id, pr.plant_id, p.name AS plant_name, p.species AS plant_species,
               pr.category, pr.title, pr.symptoms, pr.severity,
               pr.recommended_advice, pr.corrective_actions, pr.status,
               pr.reported_date, pr.resolved_date
        FROM plant_problems pr
        INNER JOIN plants p ON pr.plant_id = p.id
        ORDER BY CASE pr.status WHEN 'ACTIF' THEN 0 WHEN 'EN_TRAITEMENT' THEN 1 ELSE 2 END, pr.reported_date DESC
        """
    )
    fun observeAllProblemsWithPlant(): Flow<List<PlantProblemWithPlant>>

    @Query("SELECT * FROM plant_problems WHERE id = :id")
    suspend fun getProblemById(id: Long): PlantProblemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProblem(problem: PlantProblemEntity): Long

    @Update
    suspend fun updateProblem(problem: PlantProblemEntity)

    @Delete
    suspend fun deleteProblem(problem: PlantProblemEntity)

    @Query("DELETE FROM plant_problems WHERE id = :id")
    suspend fun deleteProblemById(id: Long)
}
