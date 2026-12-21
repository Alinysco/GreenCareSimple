package com.greencare.data.model

import java.util.Locale

data class DiagnosticSuggestion(
    val probableCauses: List<String>,
    val adviceBullets: List<String>,
    val recommendedActions: String,
    val suggestedSeverity: String
) {
    fun formatAdviceText(): String {
        val causesPart = probableCauses.joinToString("\n") { "• Cause probable : $it" }
        val advicePart = adviceBullets.joinToString("\n") { "• $it" }
        return "$causesPart\n\nConseils d'entretien :\n$advicePart"
    }
}

/**
 * Moteur expert local de diagnostic et conseils d'entretien (F6).
 */
object DiagnosticAdvisor {

    val problemCategories = listOf(
        "Feuillage",
        "Arrosage",
        "Parasites",
        "Maladie fongique",
        "Lumière",
        "Substrat & Racines",
        "Autre"
    )

    fun analyzeSymptoms(
        category: String,
        symptomsText: String,
        speciesHint: String = ""
    ): DiagnosticSuggestion {
        val normalized = "${category.lowercase(Locale.FRANCE)} ${symptomsText.lowercase(Locale.FRANCE)} ${speciesHint.lowercase(Locale.FRANCE)}"
        val causes = mutableListOf<String>()
        val advices = mutableListOf<String>()
        var suggestedAction = ""
        var severity = "MODERE"

        when {
            normalized.contains("jaun") || normalized.contains("chlorose") -> {
                causes += "Excès d'humidité au niveau des racines ou carence en azote/fer."
                advices += "Touchez le terreau sur 3 à 4 cm : n'arrosez que lorsqu'il est sec en surface."
                advices += "Videz systématiquement l'eau stagnante de la soucoupe après 15 minutes."
                advices += "Coupez proprement les feuilles entièrement jaunes pour économiser l'énergie de la plante."
                suggestedAction = "Espacement de l'arrosage, vidage de la soucoupe et taille des feuilles jaunies."
            }
            normalized.contains("mou") || normalized.contains("moll") || normalized.contains("pourri") || normalized.contains("noir") -> {
                severity = "CRITIQUE"
                causes += "Asphyxie racinaire et début de pourriture causés par un substrat saturé."
                advices += "Dépotez la plante dès que possible pour inspecter les racines."
                advices += "Coupez au sécateur désinfecté les racines brunes, molles ou malodorantes."
                advices += "Rempotez dans un mélange neuf et très drainant (terreau + perlite + billes d'argile)."
                suggestedAction = "Dépotage d'urgence, taille des racines atteintes et rempotage en substrat drainant."
            }
            normalized.contains("sec") || normalized.contains("marron") || normalized.contains("brun") || normalized.contains("craqu") -> {
                causes += "Air intérieur trop sec, coup de soleil direct ou manque d'arrosage."
                advices += "Éloignez la plante des sources de chaleur directe (radiateur) et du soleil brûlant de midi."
                advices += "Augmentez l'hygrométrie ambiante (plateau de billes d'argile humides)."
                advices += "Vérifiez la régularité des arrosages avec une eau tempérée peu calcaire."
                suggestedAction = "Déplacement hors chaleur directe, ajout d'un lit de billes d'argile humides."
            }
            normalized.contains("cochenil") || normalized.contains("puceron") || normalized.contains("thrips") ||
                normalized.contains("araign") || normalized.contains("toile") || normalized.contains("collant") ||
                normalized.contains("parasit") -> {
                severity = "CRITIQUE"
                causes += "Infestation de ravageurs suceurs de sève (pucerons, cochenilles ou acariens)."
                advices += "Isolez immédiatement la plante du reste de votre collection."
                advices += "Nettoyez tiges et revers des feuilles avec un coton imbibé de savon noir dilué."
                advices += "Répétez le traitement au savon noir + huile végétale douce tous les 5 jours pendant 2 semaines."
                suggestedAction = "Mise en quarantaine, douche du feuillage et pulvérisation de savon noir."
            }
            normalized.contains("blanch") || normalized.contains("moisiss") || normalized.contains("oïdium") ||
                normalized.contains("tache") || normalized.contains("fong") -> {
                causes += "Développement fongique favorisé par l'humidité stagnante sur le feuillage."
                advices += "Supprimez les feuilles fortement tachées et améliorez la ventilation autour du pot."
                advices += "Arrosez uniquement au pied sans mouiller les feuilles, de préférence le matin."
                advices += "Appliquez une décoction douce de bicarbonate ou purin de prêle si l'atteinte persiste."
                suggestedAction = "Suppression des feuilles atteintes, aération renforcée et arrosage au pied."
            }
            normalized.contains("tomb") || normalized.contains("mol") || normalized.contains("flétr") || normalized.contains("soif") -> {
                causes += "Stress hydrique aigu (manque d'eau ou motte devenue hydrophobe)."
                advices += "Effectuez un bassinage de 15 minutes dans une bassine d'eau tiède pour réhydrater la motte."
                advices += "Égouttez soigneusement avant de replacer le pot à la lumière indirecte."
                suggestedAction = "Bassinage complet de 15 minutes puis égouttage."
            }
            normalized.contains("étio") || normalized.contains("allong") || normalized.contains("pâle") || normalized.contains("lumi") -> {
                severity = "FAIBLE"
                causes += "Déficit de luminosité entraînant un étiolement des tiges."
                advices += "Rapprochez progressivement la plante d'une fenêtre lumineuse (Est ou Sud voilé)."
                advices += "Tournez le pot d'un quart de tour chaque semaine pour équilibrer la croissance."
                suggestedAction = "Rapprochement d'une fenêtre lumineuse et rotation hebdomadaire du pot."
            }
        }

        if (causes.isEmpty()) {
            causes += when (category) {
                "Arrosage" -> "Déséquilibre hydrique (fréquence ou quantité d'eau inadaptée)."
                "Parasites" -> "Présence possible d'insectes ravageurs sur le revers des feuilles."
                "Maladie fongique" -> "Exposition prolongée à une humidité confinée."
                "Lumière" -> "Exposition lumineuse insuffisante ou trop intense."
                "Substrat & Racines" -> "Terreau tassé, appauvri ou racines à l'étroit."
                else -> "Stress environnemental passager (température, hygrométrie ou nutrition)."
            }
            advices += "Inspectez le revers des feuilles, l'état du collet et l'humidité du terreau."
            advices += "Adaptez l'emplacement vers une lumière indirecte stable (18–24 °C)."
            advices += "Enregistrez une photo de suivi aujourd'hui pour comparer l'évolution sous 7 jours."
            suggestedAction = "Inspection complète du feuillage/substrat et suivi photographique à 7 jours."
        }

        return DiagnosticSuggestion(
            probableCauses = causes,
            adviceBullets = advices,
            recommendedActions = suggestedAction,
            suggestedSeverity = severity
        )
    }
}
