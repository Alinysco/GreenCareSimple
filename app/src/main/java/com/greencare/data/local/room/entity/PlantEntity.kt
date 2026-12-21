package com.greencare.data.local.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val species: String,
    @ColumnInfo(name = "scientific_name")
    val scientificName: String = "",
    @ColumnInfo(name = "acquisition_date")
    val acquisitionDate: Long,
    @ColumnInfo(name = "photo_uri")
    val photoUri: String? = null,
    val location: String = "Salon",
    @ColumnInfo(name = "light_need")
    val lightNeed: String = "Non renseigné",
    @ColumnInfo(name = "water_need")
    val waterNeed: String = "Non renseigné",
    @ColumnInfo(name = "watering_frequency_days")
    val wateringFrequencyDays: Int = 7,
    @ColumnInfo(name = "health_status")
    val healthStatus: String = "Bonne santé",
    val notes: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
