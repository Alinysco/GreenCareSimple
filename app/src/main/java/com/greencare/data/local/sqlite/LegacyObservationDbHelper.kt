package com.greencare.data.local.sqlite

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Locale

data class LegacyObservationRecord(
    val id: Long,
    val legacyPlantName: String,
    val speciesHint: String,
    val obsDateIso: String,
    val obsTimestamp: Long,
    val heightCm: Float?,
    val healthLabel: String,
    val notes: String,
    val photoUri: String?,
    val importedToRoom: Boolean
)

/**
 * Assistant SQLiteOpenHelper complémentaire à Room pour gérer
 * les observations importées depuis un ancien carnet ou un fichier CSV.
 */
class LegacyObservationDbHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_IMPORTED_OBSERVATIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PLANT_NAME TEXT NOT NULL,
                $COL_SPECIES_HINT TEXT NOT NULL,
                $COL_DATE_ISO TEXT NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL,
                $COL_HEIGHT_CM REAL,
                $COL_HEALTH_LABEL TEXT NOT NULL,
                $COL_NOTES TEXT NOT NULL,
                $COL_PHOTO_URI TEXT,
                $COL_IMPORTED_TO_ROOM INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_IMPORTED_OBSERVATIONS")
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }

    fun insertLegacyObservation(
        legacyPlantName: String,
        speciesHint: String,
        obsDateIso: String,
        obsTimestamp: Long,
        heightCm: Float?,
        healthLabel: String,
        notes: String,
        photoUri: String? = null,
        importedToRoom: Boolean = false
    ): Long {
        val values = ContentValues().apply {
            put(COL_PLANT_NAME, legacyPlantName)
            put(COL_SPECIES_HINT, speciesHint)
            put(COL_DATE_ISO, obsDateIso)
            put(COL_TIMESTAMP, obsTimestamp)
            if (heightCm != null) put(COL_HEIGHT_CM, heightCm) else putNull(COL_HEIGHT_CM)
            put(COL_HEALTH_LABEL, healthLabel)
            put(COL_NOTES, notes)
            if (photoUri != null) put(COL_PHOTO_URI, photoUri) else putNull(COL_PHOTO_URI)
            put(COL_IMPORTED_TO_ROOM, if (importedToRoom) 1 else 0)
        }
        return writableDatabase.insert(TABLE_IMPORTED_OBSERVATIONS, null, values)
    }

    fun getAllLegacyObservations(): List<LegacyObservationRecord> {
        val result = mutableListOf<LegacyObservationRecord>()
        readableDatabase.query(
            TABLE_IMPORTED_OBSERVATIONS,
            null, null, null, null, null,
            "$COL_TIMESTAMP DESC"
        ).use { c ->
            while (c.moveToNext()) {
                val heightIndex = c.getColumnIndexOrThrow(COL_HEIGHT_CM)
                val photoIndex = c.getColumnIndexOrThrow(COL_PHOTO_URI)
                result.add(
                    LegacyObservationRecord(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        legacyPlantName = c.getString(c.getColumnIndexOrThrow(COL_PLANT_NAME)),
                        speciesHint = c.getString(c.getColumnIndexOrThrow(COL_SPECIES_HINT)),
                        obsDateIso = c.getString(c.getColumnIndexOrThrow(COL_DATE_ISO)),
                        obsTimestamp = c.getLong(c.getColumnIndexOrThrow(COL_TIMESTAMP)),
                        heightCm = if (c.isNull(heightIndex)) null else c.getFloat(heightIndex),
                        healthLabel = c.getString(c.getColumnIndexOrThrow(COL_HEALTH_LABEL)),
                        notes = c.getString(c.getColumnIndexOrThrow(COL_NOTES)),
                        photoUri = if (c.isNull(photoIndex)) null else c.getString(photoIndex),
                        importedToRoom = c.getInt(c.getColumnIndexOrThrow(COL_IMPORTED_TO_ROOM)) == 1
                    )
                )
            }
        }
        return result
    }

    fun markAsImported(id: Long) {
        val values = ContentValues().apply { put(COL_IMPORTED_TO_ROOM, 1) }
        writableDatabase.update(TABLE_IMPORTED_OBSERVATIONS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun deleteLegacyObservation(id: Long) {
        writableDatabase.delete(TABLE_IMPORTED_OBSERVATIONS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun getCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_IMPORTED_OBSERVATIONS", null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    /** Importe des lignes CSV simples au format : plante;espece;YYYY-MM-DD;hauteurCm;etat;notes */
    fun importCsvLines(csvText: String): Int {
        val rows = LegacyCsvParser.parseLines(csvText)
        var inserted = 0
        for (row in rows) {
            val id = insertLegacyObservation(
                legacyPlantName = row.plantName,
                speciesHint = row.speciesHint,
                obsDateIso = row.dateIso,
                obsTimestamp = row.timestamp,
                heightCm = row.heightCm,
                healthLabel = row.healthLabel,
                notes = row.notes
            )
            if (id > 0L) inserted++
        }
        return inserted
    }

    fun seedInitialLegacyRecordsIfEmpty() {
        if (getCount() > 0) return
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE)

        insertLegacyObservation(
            "Monstera du Salon", "Monstera deliciosa",
            fmt.format(now - 75L * dayMs), now - 75L * dayMs,
            27.5f, "BON",
            "Relevé importé depuis ancien carnet : 2 nouvelles feuilles non fenestrées."
        )
        insertLegacyObservation(
            "Ficus Lyrata Bureau", "Ficus lyrata",
            fmt.format(now - 52L * dayMs), now - 52L * dayMs,
            54.0f, "MOYEN",
            "Relevé précédent : légère poussière sur le feuillage, nettoyage humide effectué.",
            photoUri = "android.resource://com.greencare/drawable/photo_ficus_lyrata"
        )
        insertLegacyObservation(
            "Basilic Cuisine", "Ocimum basilicum",
            fmt.format(now - 20L * dayMs), now - 20L * dayMs,
            19.0f, "EXCELLENT",
            "Pincement des sommités avant floraison pour densifier les tiges."
        )
    }

    companion object {
        const val DATABASE_NAME = "greencare_legacy.db"
        const val DATABASE_VERSION = 1
        const val TABLE_IMPORTED_OBSERVATIONS = "imported_observations"

        const val COL_ID = "id"
        const val COL_PLANT_NAME = "legacy_plant_name"
        const val COL_SPECIES_HINT = "species_hint"
        const val COL_DATE_ISO = "obs_date_iso"
        const val COL_TIMESTAMP = "obs_timestamp"
        const val COL_HEIGHT_CM = "height_cm"
        const val COL_HEALTH_LABEL = "health_label"
        const val COL_NOTES = "notes"
        const val COL_PHOTO_URI = "photo_uri"
        const val COL_IMPORTED_TO_ROOM = "imported_to_room"
    }
}

data class ParsedLegacyCsvRow(
    val plantName: String,
    val speciesHint: String,
    val dateIso: String,
    val timestamp: Long,
    val heightCm: Float?,
    val healthLabel: String,
    val notes: String
)

object LegacyCsvParser {
    fun parseLines(csvText: String): List<ParsedLegacyCsvRow> {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val rows = mutableListOf<ParsedLegacyCsvRow>()

        for (rawLine in csvText.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue

            val separator = if (line.contains(';')) ';' else ','
            val parts = line.split(separator).map { it.trim() }
            if (parts[0].equals("plante", ignoreCase = true)) continue

            val plantName = parts.getOrNull(0)?.takeIf { it.isNotBlank() } ?: continue
            val speciesHint = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "Espèce inconnue"
            val dateStr = parts.getOrNull(2) ?: continue
            if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(dateStr)) continue
            val timestamp = runCatching { isoFormat.parse(dateStr)?.time }.getOrNull() ?: continue

            val rawHeight = parts.getOrNull(3).orEmpty()
            val heightCm = parseHeight(rawHeight)
            if (rawHeight.isNotBlank() && heightCm == null) continue

            val health = normalizeHealthLabel(parts.getOrNull(4).orEmpty())
            val notes = parts.getOrNull(5)?.takeIf { it.isNotBlank() }
                ?: "Observation importée depuis archive CSV."

            rows.add(
                ParsedLegacyCsvRow(
                    plantName = plantName,
                    speciesHint = speciesHint,
                    dateIso = dateStr,
                    timestamp = timestamp,
                    heightCm = heightCm,
                    healthLabel = health,
                    notes = notes
                )
            )
        }
        return rows
    }

    fun parseHeight(value: String): Float? =
        value.trim().replace(',', '.').toFloatOrNull()?.takeIf { it.isFinite() && it > 0f }

    fun normalizeHealthLabel(raw: String): String {
        val upper = raw.trim().uppercase(Locale.ROOT)
        return when {
            upper.contains("EXC") -> "EXCELLENT"
            upper.contains("FRAG") || upper.contains("FAIB") || upper.contains("MAL") -> "FRAGILE"
            upper.contains("MOY") -> "MOYEN"
            else -> "BON"
        }
    }
}
