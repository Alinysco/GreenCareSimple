package com.greencare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.data.local.room.entity.PlantProblemWithPlant
import com.greencare.ui.components.DateFormatters
import com.greencare.ui.components.GreenCareLabeledInput
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantSelectorPill
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.CreamInnerCard
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageCard
import com.greencare.ui.viewmodel.ProblemViewModel
import kotlinx.coroutines.launch

private val commonProblems = listOf(
    "Feuilles jaunes" to "Feuillage",
    "Taches brunes" to "Feuillage",
    "Feuilles molles" to "Arrosage",
    "Parasites / Pucerons" to "Parasites",
    "Moisissure blanche" to "Maladie fongique",
    "Pointes sèches" to "Arrosage",
    "Manque de lumière" to "Lumière"
)

@Composable
fun ProblemManagementScreen(
    initialPlantId: Long,
    problemViewModel: ProblemViewModel,
    onOpenDrawer: () -> Unit
) {
    val plants by problemViewModel.plants.collectAsStateWithLifecycle()
    val problems by problemViewModel.problems.collectAsStateWithLifecycle()

    var selectedPlantId by remember(initialPlantId, plants) {
        mutableLongStateOf(if (initialPlantId > 0L) initialPlantId else plants.firstOrNull()?.id ?: -1L)
    }
    val selectedPlant = plants.firstOrNull { it.id == selectedPlantId }

    var showDropdown by remember { mutableStateOf(false) }
    var problemLabel by remember { mutableStateOf(commonProblems.first().first) }
    var problemCategory by remember { mutableStateOf(commonProblems.first().second) }
    var symptoms by remember { mutableStateOf("") }
    var advice by remember { mutableStateOf("") }
    var adviceEdited by remember { mutableStateOf(false) }
    var actionDone by remember { mutableStateOf("") }
    var problemToUpdate by remember { mutableStateOf<PlantProblemWithPlant?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(msg: String) { scope.launch { snackbar.showSnackbar(msg) } }

    // Calcule automatiquement un conseil adapté à la catégorie et aux symptômes
    LaunchedEffect(problemCategory, problemLabel, symptoms, selectedPlant?.species, adviceEdited) {
        if (!adviceEdited) {
            val suggestion = problemViewModel.analyzeSymptoms(
                category = problemCategory,
                symptoms = "$problemLabel $symptoms",
                speciesHint = selectedPlant?.species.orEmpty()
            )
            advice = suggestion.adviceBullets.firstOrNull() ?: "Vérifier l'humidité du terreau."
        }
    }

    val filtered = if (selectedPlantId <= 0L) problems else problems.filter { it.plantId == selectedPlantId }

    Box(Modifier.fillMaxSize().background(CreamBackground).navigationBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            GreenCareTopBar(showBrand = true, onMenuClick = onOpenDrawer)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, null, tint = ForestGreen, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Problèmes", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                }

                if (plants.isEmpty()) {
                    item { Text("Ajoutez d'abord une plante pour signaler un problème.") }
                } else {
                    item {
                        PlantSelectorPill(
                            plants = plants,
                            selectedPlant = selectedPlant,
                            includeAllOption = false,
                            onSelectPlant = { picked -> picked?.let { selectedPlantId = it.id } }
                        )
                    }
                }

                item {
                    Box(Modifier.fillMaxWidth()) {
                        GreenCareLabeledInput(
                            label = "Problème",
                            value = problemLabel,
                            onValueChange = {},
                            readOnly = true,
                            onClick = { showDropdown = true },
                            trailingIcon = { Icon(Icons.Rounded.KeyboardArrowDown, null, tint = InkPrimary) }
                        )
                        DropdownMenu(showDropdown, { showDropdown = false }, containerColor = CreamInnerCard) {
                            commonProblems.forEach { (label, category) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        problemLabel = label
                                        problemCategory = category
                                        adviceEdited = false
                                        showDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    GreenCareLabeledInput(
                        label = "Symptômes",
                        value = symptoms,
                        onValueChange = { symptoms = it },
                        placeholder = "Ex : Deux feuilles jaunissent.",
                        singleLine = false,
                        minLines = 2
                    )
                }
                item {
                    GreenCareLabeledInput(
                        label = "Conseil indicatif",
                        value = advice,
                        onValueChange = {
                            advice = it
                            adviceEdited = true
                        },
                        singleLine = false,
                        minLines = 2
                    )
                }
                item {
                    GreenCareLabeledInput(
                        label = "Action réalisée",
                        value = actionDone,
                        onValueChange = { actionDone = it },
                        placeholder = "Ex : Vérification du drainage.",
                        singleLine = false,
                        minLines = 2
                    )
                }
                item {
                    GreenCarePrimaryButton(
                        text = "Enregistrer",
                        icon = Icons.Rounded.Save,
                        enabled = selectedPlant != null,
                        onClick = {
                            val plant = selectedPlant ?: return@GreenCarePrimaryButton
                            if (symptoms.isBlank()) { notify("Décrivez les symptômes."); return@GreenCarePrimaryButton }
                            problemViewModel.saveProblem(
                                plantId = plant.id,
                                category = problemCategory,
                                title = problemLabel,
                                symptoms = symptoms.trim(),
                                severity = if (problemCategory == "Parasites") "CRITIQUE" else "MODERE",
                                correctiveActions = actionDone.trim(),
                                advice = advice
                            ) { ok ->
                                if (ok) {
                                    symptoms = ""
                                    actionDone = ""
                                    adviceEdited = false
                                    notify("Problème enregistré pour ${plant.name}.")
                                } else {
                                    notify("Erreur lors de l'enregistrement.")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Historique (${filtered.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                if (filtered.isEmpty()) {
                    item { Text("Aucun problème enregistré.", color = InkSecondary) }
                } else {
                    items(filtered, key = { it.id }) { prob ->
                        ProblemCard(
                            problem = prob,
                            onUpdate = { problemToUpdate = prob },
                            onDelete = { problemViewModel.deleteProblem(prob.id) }
                        )
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp))
    }

    problemToUpdate?.let { target ->
        UpdateActionsDialog(
            problem = target,
            onDismiss = { problemToUpdate = null },
            onSave = { actions, status ->
                problemViewModel.updateProblemActionsAndStatus(target.id, actions, status) { ok ->
                    if (ok) problemToUpdate = null else notify("Mise à jour impossible.")
                }
            }
        )
    }
}

@Composable
private fun ProblemCard(problem: PlantProblemWithPlant, onUpdate: () -> Unit, onDelete: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(problem.title, fontWeight = FontWeight.Bold, color = InkPrimary)
                    Text("${problem.plantName} • ${DateFormatters.formatMedium(problem.reportedDate)}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
                Surface(color = CreamInnerCard, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        when (problem.status) { "RESOLU" -> "Résolu"; "EN_TRAITEMENT" -> "En cours"; else -> "Actif" },
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(problem.symptoms, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
            Text("Conseil : ${problem.recommendedAdvice}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            if (problem.correctiveActions.isNotBlank()) {
                Text("Action : ${problem.correctiveActions}", style = MaterialTheme.typography.bodySmall, color = ForestGreen)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Row(Modifier.clickable(onClick = onUpdate), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Build, null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Mettre à jour", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, "Supprimer", tint = InkSecondary) }
            }
        }
    }
}

@Composable
private fun UpdateActionsDialog(
    problem: PlantProblemWithPlant,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var actionsText by remember { mutableStateOf(problem.correctiveActions) }
    var status by remember { mutableStateOf(problem.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actions correctives") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(problem.title, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(actionsText, { actionsText = it }, label = { Text("Actions effectuées") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("ACTIF" to "Actif", "EN_TRAITEMENT" to "En cours", "RESOLU" to "Résolu")) { (code, label) ->
                        FilterChip(selected = status == code, onClick = { status = code }, label = { Text(label) })
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(actionsText, status) }) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
