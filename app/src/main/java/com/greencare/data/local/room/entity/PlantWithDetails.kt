package com.greencare.data.local.room.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PlantWithDetails(
    @Embedded
    val plant: PlantEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "plant_id"
    )
    val schedules: List<CareScheduleEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "plant_id"
    )
    val observations: List<ObservationEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "plant_id"
    )
    val problems: List<PlantProblemEntity>
)
