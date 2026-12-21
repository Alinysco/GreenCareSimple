package com.greencare.data.remote.catalog

import com.greencare.R

/** Associe les espèces du catalogue local aux 17 photos embarquées dans drawable-nodpi. */
object BotanicalPhotos {
    private val resources = mapOf(
        "monstera-deliciosa" to R.drawable.photo_monstera_deliciosa,
        "ficus-lyrata" to R.drawable.photo_ficus_lyrata,
        "lavandula-angustifolia" to R.drawable.photo_lavandula_angustifolia,
        "ocimum-basilicum" to R.drawable.photo_ocimum_basilicum,
        "aloe-vera" to R.drawable.photo_aloe_vera,
        "aloe-ferox" to R.drawable.photo_aloe_ferox,
        "sansevieria-trifasciata" to R.drawable.photo_sansevieria_trifasciata,
        "epipremnum-aureum" to R.drawable.photo_epipremnum_aureum,
        "calathea-orbifolia" to R.drawable.photo_calathea_orbifolia,
        "spathiphyllum-wallisii" to R.drawable.photo_spathiphyllum_wallisii,
        "mentha-spicata" to R.drawable.photo_mentha_spicata,
        "rosmarinus-officinalis" to R.drawable.photo_rosmarinus_officinalis,
        "crassula-ovata" to R.drawable.photo_crassula_ovata,
        "pilea-peperomioides" to R.drawable.photo_pilea_peperomioides,
        "solanum-lycopersicum" to R.drawable.photo_solanum_lycopersicum,
        "rosa-chinensis" to R.drawable.photo_rosa_chinensis,
        "zamioculcas-zamiifolia" to R.drawable.photo_zamioculcas_zamiifolia
    )

    fun forSpecies(name: String): Int? {
        val key = name.trim()
        val species = LocalBotanicalCatalog.allSpecies.firstOrNull {
            it.id.equals(key, true) ||
                it.commonName.equals(key, true) ||
                it.id.replace('-', ' ').equals(key, true) ||
                it.scientificName.equals(key, true) ||
                it.scientificName.split(' ').take(2).joinToString(" ").equals(key, true)
        }
        return resources[species?.id]
    }

    /** Retourne l'image à afficher avec Coil (URI locale, URL web ou photo embarquée). */
    fun model(photoUri: String?, species: String): Any {
        val reference = forSpecies(species)
        val uri = photoUri?.takeIf { it.isNotBlank() } ?: return reference ?: R.drawable.photo_unavailable
        if (uri.startsWith("https://") || uri.startsWith("http://")) return reference ?: uri
        return uri
    }
}
