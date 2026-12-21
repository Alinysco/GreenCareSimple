package com.greencare.data.remote.dto

import com.google.gson.annotations.SerializedName

data class INaturalistTaxaResponse(
    val results: List<INaturalistTaxonDto>? = emptyList()
)

data class INaturalistTaxonDto(
    val id: Int,
    val name: String? = null,
    @SerializedName("preferred_common_name")
    val preferredCommonName: String? = null,
    @SerializedName("wikipedia_summary")
    val wikipediaSummary: String? = null,
    @SerializedName("iconic_taxon_name")
    val iconicTaxonName: String? = null,
    @SerializedName("default_photo")
    val defaultPhoto: INaturalistPhotoDto? = null
)

data class INaturalistPhotoDto(
    @SerializedName("medium_url")
    val mediumUrl: String? = null,
    @SerializedName("square_url")
    val squareUrl: String? = null
)
