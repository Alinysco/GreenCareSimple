package com.greencare.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlantNetResponseDto(
    val query: PlantNetQueryDto? = null,
    val results: List<PlantNetResultDto?>? = null
)

data class PlantNetQueryDto(
    val organs: List<String?>? = null
)

data class PlantNetResultDto(
    val score: Double? = null,
    val species: PlantNetSpeciesDto? = null
)

data class PlantNetSpeciesDto(
    @SerializedName("scientificNameWithoutAuthor")
    val scientificNameWithoutAuthor: String? = null,
    @SerializedName("scientificName")
    val scientificName: String? = null,
    val family: PlantNetNameDto? = null,
    val genus: PlantNetNameDto? = null,
    val commonNames: List<String?>? = null
)

data class PlantNetNameDto(
    val scientificNameWithoutAuthor: String? = null
)
