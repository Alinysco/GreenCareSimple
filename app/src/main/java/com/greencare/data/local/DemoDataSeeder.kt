package com.greencare.data.local

import android.content.Context
import com.greencare.data.local.room.GreenCareDatabase
import com.greencare.data.local.room.entity.CareScheduleEntity
import com.greencare.data.local.room.entity.ObservationEntity
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.room.entity.PlantProblemEntity
import com.greencare.data.local.sqlite.LegacyObservationDbHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pré-remplit le jardin initial avec les photographies de référence embarquées.
 */
object DemoDataSeeder {

    suspend fun seedIfEmpty(
        context: Context,
        roomDb: GreenCareDatabase,
        legacyDbHelper: LegacyObservationDbHelper
    ) = withContext(Dispatchers.IO) {
        legacyDbHelper.seedInitialLegacyRecordsIfEmpty()

        val plantDao = roomDb.plantDao()
        if (plantDao.getPlantCount() > 0) return@withContext

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        val aloeImg = "android.resource://${context.packageName}/drawable/photo_aloe_vera"
        val basilicImg = "android.resource://${context.packageName}/drawable/photo_ocimum_basilicum"
        val monsteraImg = "android.resource://${context.packageName}/drawable/photo_monstera_deliciosa"
        val lavandeImg = "android.resource://${context.packageName}/drawable/photo_lavandula_angustifolia"

        val aloeId = plantDao.insertPlant(
            PlantEntity(
                name = "Mon aloe",
                species = "Aloe vera",
                scientificName = "Aloe vera",
                acquisitionDate = now - 15L * dayMs,
                photoUri = aloeImg,
                location = "Salon lumineux",
                lightNeed = "Lumineuse, sans soleil direct",
                waterNeed = "Modérée, espacée — laisser sécher le terreau",
                wateringFrequencyDays = 14,
                healthStatus = "Bonne santé",
                notes = "Substrat bien drainé avec billes d'argile au fond du pot."
            )
        )

        val basilicId = plantDao.insertPlant(
            PlantEntity(
                name = "Mon basilic",
                species = "Ocimum basilicum",
                scientificName = "Ocimum basilicum L.",
                acquisitionDate = now - 30L * dayMs,
                photoUri = basilicImg,
                location = "Rebord fenêtre Cuisine",
                lightNeed = "Plein soleil doux (5-6h/jour)",
                waterNeed = "Sol légèrement humide en continu",
                wateringFrequencyDays = 2,
                healthStatus = "Excellente santé",
                notes = "Pincement hebdomadaire des tiges pour stimuler le feuillage."
            )
        )

        val monsteraId = plantDao.insertPlant(
            PlantEntity(
                name = "Mon monstera",
                species = "Monstera deliciosa",
                scientificName = "Monstera deliciosa Liebm.",
                acquisitionDate = now - 70L * dayMs,
                photoUri = monsteraImg,
                location = "Séjour fenêtre Est",
                lightNeed = "Lumière indirecte vive",
                waterNeed = "Arrosage modéré (laisser sécher 3 cm)",
                wateringFrequencyDays = 7,
                healthStatus = "Bonne santé",
                notes = "Tuteur en fibre de coco installé, nouvelles feuilles découpées."
            )
        )

        val lavandeId = plantDao.insertPlant(
            PlantEntity(
                name = "Ma lavande",
                species = "Lavande vraie",
                scientificName = "Lavandula angustifolia Mill.",
                acquisitionDate = now - 95L * dayMs,
                photoUri = lavandeImg,
                location = "Balcon Sud",
                lightNeed = "Plein soleil",
                waterNeed = "Arrosage léger, tolère la sécheresse",
                wateringFrequencyDays = 10,
                healthStatus = "Bonne santé",
                notes = "Taillée après floraison estivale."
            )
        )

        val scheduleDao = roomDb.careScheduleDao()
        scheduleDao.insertSchedule(
            CareScheduleEntity(
                plantId = aloeId,
                taskType = "ARROSAGE",
                title = "Arroser Mon aloe",
                scheduledDate = now + dayMs,
                frequencyDays = 14,
                notes = "Laisser sécher complètement le terreau avant d'arroser.",
                reminderEnabled = true,
                isCompleted = false
            )
        )
        scheduleDao.insertSchedule(
            CareScheduleEntity(
                plantId = basilicId,
                taskType = "FERTILISATION",
                title = "Fertilisation – Mon basilic",
                scheduledDate = now + 2L * dayMs,
                frequencyDays = 14,
                notes = "Apport nutritif doux pour aromatiques après arrosage.",
                reminderEnabled = true,
                isCompleted = false
            )
        )
        scheduleDao.insertSchedule(
            CareScheduleEntity(
                plantId = monsteraId,
                taskType = "ARROSAGE",
                title = "Arrosage – Mon monstera",
                scheduledDate = now,
                frequencyDays = 7,
                notes = "Arroser à l'eau tempérée si le dessus est sec.",
                reminderEnabled = true,
                isCompleted = false
            )
        )
        scheduleDao.insertSchedule(
            CareScheduleEntity(
                plantId = lavandeId,
                taskType = "TAILLE",
                title = "Taille légère – Ma lavande",
                scheduledDate = now + 5L * dayMs,
                frequencyDays = 0,
                notes = "Nettoyer les tiges sèches au-dessus des jeunes pousses.",
                reminderEnabled = false,
                isCompleted = false
            )
        )

        val obsDao = roomDb.observationDao()
        obsDao.insertObservation(
            ObservationEntity(
                plantId = aloeId,
                observationDate = now - 2L * dayMs,
                note = "Feuilles en bon état, verte et ferme.",
                heightCm = 28.5f,
                healthState = "EXCELLENT",
                photoUri = aloeImg,
                source = "MANUEL"
            )
        )
        obsDao.insertObservation(
            ObservationEntity(
                plantId = aloeId,
                observationDate = now - 15L * dayMs,
                note = "Deux feuilles commencent à jaunir.",
                heightCm = 26.0f,
                healthState = "MOYEN",
                photoUri = aloeImg,
                source = "MANUEL"
            )
        )
        obsDao.insertObservation(
            ObservationEntity(
                plantId = basilicId,
                observationDate = now - 4L * dayMs,
                note = "Feuillage très dense et aromatique après pincement.",
                heightCm = 24.0f,
                healthState = "EXCELLENT",
                photoUri = basilicImg,
                source = "MANUEL"
            )
        )
        obsDao.insertObservation(
            ObservationEntity(
                plantId = monsteraId,
                observationDate = now - 6L * dayMs,
                note = "Nouvelle feuille ouverte avec belles découpures.",
                heightCm = 46.0f,
                healthState = "BON",
                photoUri = monsteraImg,
                source = "MANUEL"
            )
        )

        val problemDao = roomDb.plantProblemDao()
        problemDao.insertProblem(
            PlantProblemEntity(
                plantId = aloeId,
                category = "Feuilles jaunes",
                title = "Feuilles jaunes",
                symptoms = "Deux feuilles jaunissent.",
                severity = "MODERE",
                recommendedAdvice = "Vérifier l'humidité du terreau.",
                correctiveActions = "Vérification du drainage.",
                status = "EN_TRAITEMENT",
                reportedDate = now - 7L * dayMs
            )
        )
        problemDao.insertProblem(
            PlantProblemEntity(
                plantId = lavandeId,
                category = "Parasites",
                title = "Pucerons sur jeunes tiges",
                symptoms = "Petits amas collants sous les boutons floraux.",
                severity = "FAIBLE",
                recommendedAdvice = "Pulvériser de l'eau avec savon noir doux le soir.",
                correctiveActions = "Pulvérisation réalisée à deux reprises ; plante rétablie.",
                status = "RESOLU",
                reportedDate = now - 20L * dayMs,
                resolvedDate = now - 12L * dayMs
            )
        )
    }
}
