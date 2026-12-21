package com.greencare.data.model

data class GalleryPhotoItem(
    val key: String,
    val plantId: Long,
    val plantName: String,
    val photoUri: String,
    val dateMillis: Long,
    val heightCm: Float?,
    val healthLabel: String,
    val caption: String,
    val species: String = "",
    val sourceBadge: String // "Photo principale", "Observation Room", "Import SQLite"
)
