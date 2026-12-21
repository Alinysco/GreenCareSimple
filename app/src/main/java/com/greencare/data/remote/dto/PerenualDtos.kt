package com.greencare.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PerenualListResponse(
    val data: List<PerenualSpeciesSummaryDto>? = emptyList(),
    val total: Int? = 0
)

data class PerenualSpeciesSummaryDto(
    val id: Int,
    @SerializedName("common_name")
    val commonName: String? = null,
    @SerializedName("scientific_name")
    val scientificName: List<String>? = null,
    val cycle: String? = null,
    val watering: String? = null,
    val sunlight: List<String>? = null,
    @SerializedName("default_image")
    val defaultImage: PerenualImageDto? = null
)

data class PerenualImageDto(
    @SerializedName("original_url")
    val originalUrl: String? = null,
    @SerializedName("medium_url")
    val mediumUrl: String? = null,
    @SerializedName("thumbnail")
    val thumbnail: String? = null
)

data class PerenualSpeciesDetailDto(
    val id: Int,
    @SerializedName("common_name")
    val commonName: String? = null,
    @SerializedName("scientific_name")
    val scientificName: List<String>? = null,
    val family: String? = null,
    val type: String? = null,
    val cycle: String? = null,
    val watering: String? = null,
    val sunlight: List<String>? = null,
    val indoor: Boolean? = null,
    @SerializedName("care_level")
    val careLevel: String? = null,
    val description: String? = null,
    @SerializedName("poisonous_to_humans")
    val poisonousToHumans: Int? = null,
    @SerializedName("poisonous_to_pets")
    val poisonousToPets: Int? = null,
    @SerializedName("default_image")
    val defaultImage: PerenualImageDto? = null
)
