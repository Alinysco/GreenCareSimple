package com.greencare.data.local.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "plant_problems",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plant_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["plant_id"]), Index(value = ["reported_date"])]
)
data class PlantProblemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "plant_id")
    val plantId: Long,
    val category: String, // Feuillage, Parasites, Arrosage, Maladie fongique, Lumière, Autre
    val title: String,
    val symptoms: String,
    val severity: String = "MODERE", // FAIBLE, MODERE, CRITIQUE
    @ColumnInfo(name = "recommended_advice")
    val recommendedAdvice: String,
    @ColumnInfo(name = "corrective_actions")
    val correctiveActions: String = "",
    val status: String = "ACTIF", // ACTIF, EN_TRAITEMENT, RESOLU
    @ColumnInfo(name = "reported_date")
    val reportedDate: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "resolved_date")
    val resolvedDate: Long? = null
)

data class PlantProblemWithPlant(
    val id: Long,
    @ColumnInfo(name = "plant_id")
    val plantId: Long,
    @ColumnInfo(name = "plant_name")
    val plantName: String,
    @ColumnInfo(name = "plant_species")
    val plantSpecies: String,
    val category: String,
    val title: String,
    val symptoms: String,
    val severity: String,
    @ColumnInfo(name = "recommended_advice")
    val recommendedAdvice: String,
    @ColumnInfo(name = "corrective_actions")
    val correctiveActions: String,
    val status: String,
    @ColumnInfo(name = "reported_date")
    val reportedDate: Long,
    @ColumnInfo(name = "resolved_date")
    val resolvedDate: Long?
)
