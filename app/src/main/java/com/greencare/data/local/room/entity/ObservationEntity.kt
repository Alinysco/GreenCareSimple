package com.greencare.data.local.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "observations",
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
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "plant_id")
    val plantId: Long,
    @ColumnInfo(name = "observation_date")
    val observationDate: Long,
    val note: String,
    @ColumnInfo(name = "height_cm")
    val heightCm: Float? = null,
    @ColumnInfo(name = "health_state")
    val healthState: String = "BON", // EXCELLENT, BON, MOYEN, FRAGILE
    @ColumnInfo(name = "photo_uri")
    val photoUri: String? = null,
    val source: String = "MANUEL" // MANUEL ou IMPORTE_SQLITE
)

/** Résultat d'une jointure entre une observation et sa plante. */
data class ObservationWithPlant(
    val id: Long,
    @ColumnInfo(name = "plant_id")
    val plantId: Long,
    @ColumnInfo(name = "plant_name")
    val plantName: String,
    @ColumnInfo(name = "plant_species")
    val plantSpecies: String,
    @ColumnInfo(name = "plant_photo_uri")
    val plantPhotoUri: String?,
    @ColumnInfo(name = "observation_date")
    val observationDate: Long,
    val note: String,
    @ColumnInfo(name = "height_cm")
    val heightCm: Float?,
    @ColumnInfo(name = "health_state")
    val healthState: String,
    @ColumnInfo(name = "photo_uri")
    val photoUri: String?,
    val source: String
)
