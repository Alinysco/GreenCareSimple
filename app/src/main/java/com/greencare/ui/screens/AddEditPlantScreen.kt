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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.remote.catalog.LocalBotanicalCatalog
import com.greencare.data.repository.CareScheduleLogic
import com.greencare.ui.components.DateFormatters
import com.greencare.ui.components.GreenCareLabeledInput
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.components.rememberPlantMediaController
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.CreamInnerCard
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageHighlight
import com.greencare.ui.viewmodel.PersonalGardenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlantScreen(
    plantId: Long,
    gardenViewModel: PersonalGardenViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val isEdit = plantId > 0L
    val prefilledSpecies by gardenViewModel.prefilledSpecies.collectAsStateWithLifecycle()
    val prefilledPhoto by gardenViewModel.prefilledPhotoUri.collectAsStateWithLifecycle()

    var name by rememberSaveable { mutableStateOf("") }
    var species by rememberSaveable { mutableStateOf("") }
    var scientificName by rememberSaveable { mutableStateOf("") }
    var acquisitionDate by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var location by rememberSaveable { mutableStateOf("Salon") }
    var lightNeed by rememberSaveable { mutableStateOf("") }
    var waterNeed by rememberSaveable { mutableStateOf("") }
    var wateringFreqText by rememberSaveable { mutableStateOf("7") }
    var healthStatus by rememberSaveable { mutableStateOf("Bonne santé") }
    var notes by rememberSaveable { mutableStateOf("") }
    var createdAt by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var showSpeciesMenu by remember { mutableStateOf(false) }
    var showOptions by remember { mutableStateOf(false) }
    var cameraDenied by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(plantId) {
        if (isEdit) {
            gardenViewModel.loadPlantById(plantId)?.let { existing ->
                name = existing.name
                species = existing.species
                scientificName = existing.scientificName
                acquisitionDate = existing.acquisitionDate
                photoUri = existing.photoUri
                location = existing.location
                lightNeed = existing.lightNeed
                waterNeed = existing.waterNeed
                wateringFreqText = existing.wateringFrequencyDays.toString()
                healthStatus = existing.healthStatus
                notes = existing.notes
                createdAt = existing.createdAt
            }
        } else if (prefilledSpecies != null) {
            val sp = prefilledSpecies!!
            name = sp.commonName
            species = sp.commonName
            scientificName = sp.scientificName
            lightNeed = sp.lightNeed
            waterNeed = sp.waterNeed
            wateringFreqText = (sp.wateringFrequencyDays ?: 7).toString()
            notes = sp.maintenanceGuide
            photoUri = prefilledPhoto ?: sp.imageUrl
            gardenViewModel.clearPrefill()
        }
    }

    val mediaController = rememberPlantMediaController(
        filePrefix = "plant",
        onPhotoReady = { uri, _ -> photoUri = uri; cameraDenied = false },
        onCameraPermissionDenied = { cameraDenied = true }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .navigationBarsPadding()
            .imePadding()
    ) {
        GreenCareTopBar(
            title = if (isEdit) "Modifier la plante" else "Ajouter une plante",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    PlantPhotoView(
                        photoUri = photoUri,
                        contentDescription = "Photo de la plante",
                        speciesHint = species.ifBlank { name },
                        modifier = Modifier.width(210.dp).height(145.dp),
                        shape = RoundedCornerShape(18.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        onClick = { showPhotoDialog = true },
                        shape = RoundedCornerShape(24.dp),
                        color = SageHighlight
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CameraAlt, null, tint = InkPrimary, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ajouter une photo", fontWeight = FontWeight.SemiBold, color = InkPrimary)
                        }
                    }
                    if (cameraDenied) {
                        Text(
                            "Accès caméra refusé : utilisez la galerie.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            item {
                GreenCareLabeledInput(
                    label = "Nom personnel *",
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    placeholder = "Ex : Mon aloe"
                )
            }

            item {
                Box(Modifier.fillMaxWidth()) {
                    GreenCareLabeledInput(
                        label = "Espèce *",
                        value = species,
                        onValueChange = { species = it; errorMessage = null },
                        placeholder = "Ex : Aloe vera",
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Choisir une espèce",
                                tint = InkSecondary,
                                modifier = Modifier.clickable { showSpeciesMenu = true }
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = showSpeciesMenu,
                        onDismissRequest = { showSpeciesMenu = false },
                        containerColor = CreamInnerCard
                    ) {
                        LocalBotanicalCatalog.allSpecies.forEach { sp ->
                            DropdownMenuItem(
                                text = { Text(sp.commonName) },
                                onClick = {
                                    species = sp.commonName
                                    scientificName = sp.scientificName
                                    lightNeed = sp.lightNeed
                                    waterNeed = sp.waterNeed
                                    wateringFreqText = (sp.wateringFrequencyDays ?: 7).toString()
                                    showSpeciesMenu = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                GreenCareLabeledInput(
                    label = "Date d'acquisition *",
                    value = DateFormatters.formatShort(acquisitionDate),
                    onValueChange = {},
                    readOnly = true,
                    onClick = { showDatePicker = true },
                    trailingIcon = { Icon(Icons.Rounded.CalendarMonth, null, tint = ForestGreen) }
                )
            }

            item {
                Text(
                    text = if (showOptions) "Masquer les options ▲" else "Plus d'options (emplacement, lumière, eau) ▼",
                    color = ForestGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { showOptions = !showOptions }.padding(vertical = 4.dp)
                )
            }

            if (showOptions) {
                item { GreenCareLabeledInput("Emplacement", location, { location = it }) }
                item { GreenCareLabeledInput("Besoin en lumière", lightNeed, { lightNeed = it }) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GreenCareLabeledInput("Arrosage", waterNeed, { waterNeed = it }, Modifier.weight(2f))
                        GreenCareLabeledInput("Fréq. (j)", wateringFreqText, { wateringFreqText = it }, Modifier.weight(1f))
                    }
                }
                item {
                    GreenCareLabeledInput("Notes", notes, { notes = it }, singleLine = false, minLines = 3)
                }
            }

            errorMessage?.let { msg ->
                item { Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }

        GreenCarePrimaryButton(
            text = "Enregistrer",
            onClick = {
                val freq = wateringFreqText.trim().toIntOrNull()
                when {
                    name.isBlank() || species.isBlank() ->
                        errorMessage = "Veuillez renseigner le nom personnel et l'espèce."
                    freq == null || freq !in 1..90 ->
                        errorMessage = "La fréquence d'arrosage doit être entre 1 et 90 jours."
                    else -> {
                        val entity = PlantEntity(
                            id = if (isEdit) plantId else 0L,
                            name = name.trim(),
                            species = species.trim(),
                            scientificName = scientificName.trim(),
                            acquisitionDate = acquisitionDate,
                            photoUri = photoUri,
                            location = location.trim().ifBlank { "Intérieur" },
                            lightNeed = lightNeed.trim().ifBlank { "Non renseigné" },
                            waterNeed = waterNeed.trim().ifBlank { "Non renseigné" },
                            wateringFrequencyDays = freq,
                            healthStatus = healthStatus,
                            notes = notes.trim(),
                            createdAt = createdAt
                        )
                        gardenViewModel.savePlant(entity, createInitialWateringSchedule = !isEdit, onSaved = onSaved)
                    }
                }
            },
            cornerRadius = 26.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
        )
    }

    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Choisir une photo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showPhotoDialog = false; mediaController.captureWithCamera() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CameraAlt, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Prendre une photo (Caméra)")
                    }
                    OutlinedButton(
                        onClick = { showPhotoDialog = false; mediaController.pickFromGallery() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Choisir depuis la galerie")
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showPhotoDialog = false }) { Text("Annuler") } }
        )
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = acquisitionDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { acquisitionDate = CareScheduleLogic.fromUtcDatePicker(it) }
                    showDatePicker = false
                }) { Text("Valider") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Annuler") } }
        ) {
            DatePicker(state = state)
        }
    }
}
