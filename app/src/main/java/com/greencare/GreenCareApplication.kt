package com.greencare

import android.app.Application
import com.greencare.data.local.DemoDataSeeder
import com.greencare.data.local.room.GreenCareDatabase
import com.greencare.data.local.sqlite.LegacyObservationDbHelper
import com.greencare.data.remote.ApiConfigManager
import com.greencare.data.remote.NetworkClient
import com.greencare.data.repository.BotanicalRepository
import com.greencare.data.repository.PersonalPlantRepository
import com.greencare.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Point d'entrée de l'application qui centralise l'accès aux bases de données
 * et aux référentiels (injection manuelle avec `by lazy`, comme vu en cours MVVM).
 */
class GreenCareApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val roomDatabase: GreenCareDatabase by lazy {
        GreenCareDatabase.getInstance(this)
    }

    val legacyObservationDbHelper: LegacyObservationDbHelper by lazy {
        LegacyObservationDbHelper(this)
    }

    val personalRepository: PersonalPlantRepository by lazy {
        PersonalPlantRepository(
            context = this,
            plantDao = roomDatabase.plantDao(),
            careScheduleDao = roomDatabase.careScheduleDao(),
            observationDao = roomDatabase.observationDao(),
            plantProblemDao = roomDatabase.plantProblemDao(),
            legacyDbHelper = legacyObservationDbHelper
        )
    }

    val botanicalRepository: BotanicalRepository by lazy {
        BotanicalRepository(
            iNaturalistApi = NetworkClient.iNaturalistApi,
            perenualApi = NetworkClient.perenualApi,
            plantNetApi = NetworkClient.plantNetApi,
            apiConfigManager = ApiConfigManager()
        )
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)

        appScope.launch {
            val prefs = getSharedPreferences("garden_setup", MODE_PRIVATE)
            if (!prefs.getBoolean("initialized", false)) {
                DemoDataSeeder.seedIfEmpty(
                    context = this@GreenCareApplication,
                    roomDb = roomDatabase,
                    legacyDbHelper = legacyObservationDbHelper
                )
                prefs.edit().putBoolean("initialized", true).apply()
            }
            personalRepository.refreshLegacyObservations()
        }
    }
}
