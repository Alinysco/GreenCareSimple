package com.greencare.data.remote

import com.greencare.BuildConfig
import com.greencare.data.remote.api.INaturalistApiService
import com.greencare.data.remote.api.PerenualApiService
import com.greencare.data.remote.api.PlantNetApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface ApiKeyProvider {
    fun getPerenualApiKey(): String
    fun getPlantNetApiKey(): String
}

/** Lit les clés API depuis BuildConfig (définies dans local.properties). */
class ApiConfigManager : ApiKeyProvider {
    override fun getPerenualApiKey(): String = BuildConfig.PERENUAL_API_KEY.trim()
    override fun getPlantNetApiKey(): String = BuildConfig.PLANTNET_API_KEY.trim()
}

/**
 * Client Retrofit centralisé (pattern Singleton `object` vu en cours API REST).
 */
object NetworkClient {
    const val INATURALIST_BASE_URL = "https://api.inaturalist.org/v1/"
    const val PERENUAL_BASE_URL = "https://perenual.com/api/"
    const val PLANTNET_BASE_URL = "https://my-api.plantnet.org/"

    private val defaultClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private fun buildRetrofit(baseUrl: String, client: OkHttpClient = defaultClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val iNaturalistApi: INaturalistApiService by lazy { createINaturalistService() }
    val perenualApi: PerenualApiService by lazy { createPerenualService() }
    val plantNetApi: PlantNetApiService by lazy { createPlantNetService() }

    fun createINaturalistService(
        baseUrl: String = INATURALIST_BASE_URL,
        client: OkHttpClient = defaultClient
    ): INaturalistApiService = buildRetrofit(baseUrl, client).create(INaturalistApiService::class.java)

    fun createPerenualService(
        baseUrl: String = PERENUAL_BASE_URL,
        client: OkHttpClient = defaultClient
    ): PerenualApiService = buildRetrofit(baseUrl, client).create(PerenualApiService::class.java)

    fun createPlantNetService(
        baseUrl: String = PLANTNET_BASE_URL,
        client: OkHttpClient = defaultClient
    ): PlantNetApiService = buildRetrofit(baseUrl, client).create(PlantNetApiService::class.java)
}
