package com.greencare.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.greencare.data.local.room.dao.CareScheduleDao
import com.greencare.data.local.room.dao.ObservationDao
import com.greencare.data.local.room.dao.PlantDao
import com.greencare.data.local.room.dao.PlantProblemDao
import com.greencare.data.local.room.entity.CareScheduleEntity
import com.greencare.data.local.room.entity.ObservationEntity
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.room.entity.PlantProblemEntity

/**
 * Base de données Room principale (plantes, entretiens, observations, problèmes).
 * Utilise le pattern Singleton vu en cours.
 */
@Database(
    entities = [
        PlantEntity::class,
        CareScheduleEntity::class,
        ObservationEntity::class,
        PlantProblemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GreenCareDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
    abstract fun careScheduleDao(): CareScheduleDao
    abstract fun observationDao(): ObservationDao
    abstract fun plantProblemDao(): PlantProblemDao

    companion object {
        @Volatile
        private var INSTANCE: GreenCareDatabase? = null

        fun getInstance(context: Context): GreenCareDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GreenCareDatabase::class.java,
                    "greencare_room.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
