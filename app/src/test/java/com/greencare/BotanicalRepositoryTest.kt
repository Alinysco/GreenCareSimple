package com.greencare

import com.greencare.data.remote.ApiKeyProvider
import com.greencare.data.remote.NetworkClient
import com.greencare.data.repository.BotanicalRepository
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class BotanicalRepositoryTest {

    private lateinit var mockServer: MockWebServer

    @Before
    fun setUp() {
        mockServer = MockWebServer()
        mockServer.start()
    }

    @After
    fun tearDown() {
        mockServer.shutdown()
    }

    @Test
    fun searchSpeciesUsesINaturalistWithoutApiKey() = runTest {
        mockServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "results": [
                    {
                      "id": 122521,
                      "name": "Monstera deliciosa",
                      "preferred_common_name": "Faux philodendron",
                      "wikipedia_summary": "<p>Plante tropicale grimpante.</p>"
                    }
                  ]
                }
                """.trimIndent()
            )
        )

        val result = createRepo(perenual = "", plantNet = "").searchSpecies("Monstera")
        assertEquals("Base botanique en ligne", result.dataSource)
        assertTrue(result.items.any { it.scientificName.contains("Monstera deliciosa") })
    }

    @Test
    fun searchSpeciesFallsBackToLocalCatalogWhenApiFails() = runTest {
        mockServer.enqueue(MockResponse().setResponseCode(500).setBody("Server error"))

        val result = createRepo(perenual = "", plantNet = "").searchSpecies("Lavande")
        assertEquals("Encyclopédie hors-ligne", result.dataSource)
        assertTrue(result.items.any { it.commonName.contains("Lavande", ignoreCase = true) })
    }

    @Test
    fun identifyPlantUsesPlantNetWhenKeyConfigured() = runTest {
        mockServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "results": [
                    {
                      "score": 0.91,
                      "species": {
                        "scientificNameWithoutAuthor": "Lavandula angustifolia",
                        "commonNames": ["Lavande vraie"],
                        "family": { "scientificNameWithoutAuthor": "Lamiaceae" }
                      }
                    }
                  ]
                }
                """.trimIndent()
            )
        )

        val tempFile = File.createTempFile("sample_plant", ".jpg").apply {
            writeBytes(byteArrayOf(1, 2, 3, 4))
            deleteOnExit()
        }

        val result = createRepo(perenual = "", plantNet = "pn-key").identifyPlantFromPhoto(tempFile, "Fleur")
        val request = mockServer.takeRequest()
        assertTrue(request.body.readUtf8().contains("Content-Type: image/jpeg"))
        assertEquals("Pl@ntNet", result.dataSource)
        assertEquals(1, result.candidates.size)
        assertEquals("Lavandula angustifolia", result.candidates.first().scientificName)
    }

    @Test
    fun identifyPlantUsesPngMimeTypeForPngFiles() = runTest {
        mockServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"results":[{"score":0.85,"species":{"scientificNameWithoutAuthor":"Aloe vera"}}]}"""
            )
        )
        val tempPng = File.createTempFile("sample_aloe", ".png").apply {
            writeBytes(byteArrayOf(1, 2, 3, 4))
            deleteOnExit()
        }

        val result = createRepo(perenual = "", plantNet = "pn-key").identifyPlantFromPhoto(tempPng, "Feuille")
        val request = mockServer.takeRequest()
        assertTrue(request.body.readUtf8().contains("Content-Type: image/png"))
        assertEquals("Pl@ntNet", result.dataSource)
    }

    @Test
    fun identifyPlantFallsBackToLocalCatalogWithoutKey() = runTest {
        val tempFile = File.createTempFile("monstera_leaf", ".jpg").apply {
            writeBytes(byteArrayOf(1, 2, 3))
            deleteOnExit()
        }

        val result = createRepo(perenual = "", plantNet = "").identifyPlantFromPhoto(tempFile, "Feuille")
        assertEquals("Catalogue botanique (mode hors-ligne)", result.dataSource)
        assertTrue(result.candidates.isNotEmpty())
        assertEquals("Monstera deliciosa", result.candidates.first().scientificName.split(" ").take(2).joinToString(" "))
    }

    private fun createRepo(perenual: String, plantNet: String): BotanicalRepository {
        val baseUrl = mockServer.url("/").toString()
        val client = OkHttpClient.Builder().build()
        return BotanicalRepository(
            iNaturalistApi = NetworkClient.createINaturalistService(baseUrl, client),
            perenualApi = NetworkClient.createPerenualService(baseUrl, client),
            plantNetApi = NetworkClient.createPlantNetService(baseUrl, client),
            apiConfigManager = object : ApiKeyProvider {
                override fun getPerenualApiKey(): String = perenual
                override fun getPlantNetApiKey(): String = plantNet
            }
        )
    }
}
