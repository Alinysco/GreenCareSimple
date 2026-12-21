package com.greencare.data.local.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "care_schedules",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plant_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["plant_id"])]
)
data class CareScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "plant_id")
    val plantId: Long,
    @ColumnInfo(name = "task_type")
    val taskType: String, // ARROSAGE, FERTILISATION, TAILLE, REMPOTAGE, PERSONNALISE
    val title: String,
    @ColumnInfo(name = "scheduled_date")
    val scheduledDate: Long,
    @ColumnInfo(name = "frequency_days")
    val frequencyDays: Int = 0, // 0 = tâche ponctuelle, >0 = récurrente
    val notes: String = "",
    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean = true,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null
)

/** Résultat d'une jointure entre un soin et sa plante. */
data class CareScheduleWithPlant(
    val id: Long,
    @ColumnInfo(name = "plant_id")
    val plantId: Long,
    @ColumnInfo(name = "plant_name")
    val plantName: String,
    @ColumnInfo(name = "plant_species")
    val plantSpecies: String,
    @ColumnInfo(name = "plant_photo_uri")
    val plantPhotoUri: String?,
    @ColumnInfo(name = "task_type")
    val taskType: String,
    val title: String,
    @ColumnInfo(name = "scheduled_date")
    val scheduledDate: Long,
    @ColumnInfo(name = "frequency_days")
    val frequencyDays: Int,
    val notes: String,
    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long?
)
