package com.greencare.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.room.entity.PlantWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY created_at DESC")
    fun observeAllPlants(): Flow<List<PlantEntity>>

    @Transaction
    @Query("SELECT * FROM plants WHERE id = :plantId")
    fun observePlantWithDetails(plantId: Long): Flow<PlantWithDetails?>

    @Query("SELECT * FROM plants WHERE id = :plantId")
    suspend fun getPlantById(plantId: Long): PlantEntity?

    @Query("SELECT COUNT(*) FROM plants")
    suspend fun getPlantCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: PlantEntity): Long

    @Update
    suspend fun updatePlant(plant: PlantEntity)

    @Delete
    suspend fun deletePlant(plant: PlantEntity)

    @Query("DELETE FROM plants WHERE id = :plantId")
    suspend fun deletePlantById(plantId: Long)
}
