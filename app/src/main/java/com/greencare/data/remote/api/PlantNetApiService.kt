package com.greencare.data.remote.api

import com.greencare.data.remote.dto.PlantNetResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface PlantNetApiService {
    @Multipart
    @POST("v2/identify/all")
    suspend fun identifyPlant(
        @Query("api-key") apiKey: String,
        @Query("lang") lang: String = "fr",
        @Part image: MultipartBody.Part,
        @Part("organs") organs: RequestBody
    ): PlantNetResponseDto
}
