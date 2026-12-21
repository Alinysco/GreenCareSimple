package com.greencare.data.remote.api

import com.greencare.data.remote.dto.INaturalistTaxaResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface INaturalistApiService {
    @GET("taxa")
    suspend fun searchPlants(
        @Query("q") query: String,
        @Query("taxon_id") taxonId: Int = 47126, // Plantae
        @Query("rank") rank: String = "species",
        @Query("locale") locale: String = "fr",
        @Query("per_page") perPage: Int = 15
    ): INaturalistTaxaResponse
}
