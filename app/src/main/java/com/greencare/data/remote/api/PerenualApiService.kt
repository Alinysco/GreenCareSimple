package com.greencare.data.remote.api

import com.greencare.data.remote.dto.PerenualListResponse
import com.greencare.data.remote.dto.PerenualSpeciesDetailDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PerenualApiService {
    @GET("v2/species-list")
    suspend fun searchSpecies(
        @Query("key") apiKey: String,
        @Query("q") query: String,
        @Query("page") page: Int = 1
    ): PerenualListResponse

    @GET("v2/species/details/{id}")
    suspend fun getSpeciesDetails(
        @Path("id") speciesId: Int,
        @Query("key") apiKey: String
    ): PerenualSpeciesDetailDto
}
