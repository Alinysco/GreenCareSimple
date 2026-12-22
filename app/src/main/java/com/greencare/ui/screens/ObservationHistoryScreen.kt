package com.greencare.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.compose.AndroidFragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.data.local.room.entity.ObservationWithPlant
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.local.sqlite.LegacyCsvParser
import com.greencare.data.local.sqlite.LegacyObservationRecord
import com.greencare.data.model.GalleryPhotoItem
import com.greencare.ui.components.DateFormatters
import com.greencare.ui.components.GreenCareOutlinedButton
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.components.PlantSelectorPill
import com.greencare.ui.components.rememberPlantMediaController
import com.greencare.ui.fragment.PlantGalleryFragment
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.CreamInnerCard
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageCard
import com.greencare.ui.theme.SageHighlight
import com.greencare.ui.viewmodel.ObservationViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun ObservationHistoryScreen(
    initialPlantId: Long,
    observationViewModel: ObservationViewModel,
    onOpenDrawer: () -> Unit
) {
    val plants by observationViewModel.plants.collectAsStateWithLifecycle()
    val observations by observationViewModel.observations.collectAsStateWithLifecycle()
    val legacyRecords by observationViewModel.legacyRecords.collectAsStateWithLifecycle()
    val comparison by observationViewModel.comparison.collectAsStateWithLifecycle()

    var selectedPlantId by remember(initialPlantId, plants) {
        mutableLongStateOf(if (initialPlantId > 0L) initialPlantId else plants.firstOrNull()?.id ?: -1L)
    }
    val selectedPlant = plants.firstOrNull { it.id == selectedPlantId }
    val galleryPhotos by remember(selectedPlantId) {
        observationViewModel.observeGalleryPhotos(selectedPlantId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val comparisonRequest by observationViewModel.selectedTabIndex.collectAsStateWithLifecycle()
    var showCompareMode by remember { mutableStateOf(comparisonRequest == 1) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showArchivesDialog by remember { mutableStateOf(false) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var legacyToMigrate by remember { mutableStateOf<LegacyObservationRecord?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(msg: String) { scope.launch { snackbar.showSnackbar(msg) } }

    // Ouvre la vue Comparaison sans écraser la paire sélectionnée dans PlantGalleryFragment
    LaunchedEffect(comparisonRequest) {
        if (comparisonRequest == 1) {
            showCompareMode = true
            observationViewModel.selectTab(0)
        }
    }

    LaunchedEffect(selectedPlantId, galleryPhotos) {
        val sorted = galleryPhotos.sortedBy { it.dateMillis }
        val currentA = comparison.first
        val currentB = comparison.second
        val validPair = currentA != null && currentB != null &&
            galleryPhotos.any { it.key == currentA.key } &&
            galleryPhotos.any { it.key == currentB.key }
        if (comparisonRequest == 0 && !validPair) {
            if (sorted.size >= 2) observationViewModel.setComparisonPair(sorted.first(), sorted.last())
            else observationViewModel.setComparisonPair(null, null)
        }
    }

    if (showCompareMode) {
        BackHandler { showCompareMode = false }
        Column(Modifier.fillMaxSize().background(CreamBackground).navigationBarsPadding()) {
            GreenCareTopBar(title = "Comparer les photos", onBackClick = { showCompareMode = false })
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    PhotoComparisonCard(comparison.first, comparison.second, galleryPhotos) { a, b ->
                        observationViewModel.setComparisonPair(a, b)
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
                        key(selectedPlantId) {
                            AndroidFragment<PlantGalleryFragment>(
                                arguments = PlantGalleryFragment.newArgs(selectedPlantId),
                                modifier = Modifier.fillMaxWidth().height(440.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val filteredObs = if (selectedPlantId <= 0L) observations else observations.filter { it.plantId == selectedPlantId }

    Box(Modifier.fillMaxSize().background(CreamBackground).navigationBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            GreenCareTopBar(
                showBrand = true,
                onMenuClick = onOpenDrawer,
                actions = {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Rounded.MoreVert, "Options", tint = Color.White)
                        }
                        DropdownMenu(showMenu, { showMenu = false }, containerColor = CreamInnerCard) {
                            DropdownMenuItem(
                                text = { Text("Archives & Import CSV (${legacyRecords.size})") },
                                onClick = { showMenu = false; showArchivesDialog = true }
                            )
                        }
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CameraAlt, null, tint = ForestGreen, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Observations", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                }
                if (plants.isNotEmpty()) {
                    item {
                        PlantSelectorPill(
                            plants = plants,
                            selectedPlant = selectedPlant,
                            includeAllOption = true,
                            onSelectPlant = { selectedPlantId = it?.id ?: -1L }
                        )
                    }
                }
                item { Text("Historique", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkPrimary) }

                if (filteredObs.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
                            Text("Aucune observation enregistrée.", color = InkSecondary, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(filteredObs, key = { it.id }) { obs ->
                        ObservationCard(obs) { observationViewModel.deleteObservation(obs.id) }
                    }
                }
            }

            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), Arrangement.spacedBy(10.dp)) {
                GreenCarePrimaryButton(
                    text = "Ajouter une observation",
                    icon = Icons.Rounded.Add,
                    enabled = plants.isNotEmpty(),
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
                GreenCareOutlinedButton(
                    text = "Comparer les photos",
                    icon = Icons.Outlined.PhotoLibrary,
                    onClick = {
                        when {
                            selectedPlant == null -> notify("Sélectionnez une plante.")
                            galleryPhotos.size < 2 -> notify("Ajoutez au moins 2 photos pour cette plante.")
                            else -> showCompareMode = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 128.dp))
    }

    if (showAddDialog && plants.isNotEmpty()) {
        AddObservationDialog(
            plants = plants,
            defaultPlantId = selectedPlantId,
            onDismiss = { showAddDialog = false },
            onSave = { plantId, note, height, health, photo ->
                selectedPlantId = plantId
                observationViewModel.addObservation(plantId, note, height, health, photo)
                showAddDialog = false
            }
        )
    }

    if (showArchivesDialog) {
        AlertDialog(
            onDismissRequest = { showArchivesDialog = false },
            title = { Text("Archives & Import CSV") },
            text = {
                LazyColumn(Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Button(onClick = { showCsvDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Importer un historique CSV")
                        }
                    }
                    items(legacyRecords, key = { it.id }) { rec ->
                        Surface(shape = RoundedCornerShape(12.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${rec.legacyPlantName} (${rec.obsDateIso})", fontWeight = FontWeight.Bold)
                                Text(rec.notes, style = MaterialTheme.typography.bodySmall)
                                if (rec.importedToRoom) {
                                    Text("✓ Ajouté au suivi", color = ForestGreen, style = MaterialTheme.typography.labelMedium)
                                } else if (plants.isNotEmpty()) {
                                    TextButton(onClick = { legacyToMigrate = rec }) { Text("Associer à une plante") }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showArchivesDialog = false }) { Text("Fermer") } }
        )
    }

    if (showCsvDialog) {
        CsvImportDialog(
            onDismiss = { showCsvDialog = false },
            onImport = { csv ->
                observationViewModel.importCsvBatch(csv) { count ->
                    notify(if (count > 0) "$count observation(s) ajoutée(s)." else "Aucune ligne valide détectée.")
                }
                showCsvDialog = false
                showArchivesDialog = false
            }
        )
    }

    legacyToMigrate?.let { record ->
        AlertDialog(
            onDismissRequest = { legacyToMigrate = null },
            title = { Text("Associer à quelle plante ?") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    plants.forEach { plant ->
                        OutlinedButton(
                            onClick = {
                                observationViewModel.migrateLegacyRecordToRoom(record, plant.id) { ok ->
                                    notify(if (ok) "Ajouté au suivi de ${plant.name}." else "Association impossible.")
                                }
                                legacyToMigrate = null
                                showArchivesDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("${plant.name} (${plant.species})") }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { legacyToMigrate = null }) { Text("Fermer") } }
        )
    }
}

@Composable
private fun ObservationCard(obs: ObservationWithPlant, onDelete: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            PlantPhotoView(
                obs.photoUri ?: obs.plantPhotoUri, obs.plantName,
                Modifier.width(110.dp).height(88.dp), RoundedCornerShape(12.dp), obs.plantSpecies
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarMonth, null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(DateFormatters.formatMedium(obs.observationDate), fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.Delete, "Supprimer", tint = InkSecondary, modifier = Modifier.size(17.dp))
                    }
                }
                Text(obs.note, style = MaterialTheme.typography.bodySmall, color = InkPrimary, maxLines = 3)
            }
        }
    }
}

@Composable
private fun PhotoComparisonCard(
    photoA: GalleryPhotoItem?,
    photoB: GalleryPhotoItem?,
    allPhotos: List<GalleryPhotoItem>,
    onSelectPair: (GalleryPhotoItem?, GalleryPhotoItem?) -> Unit
) {
    Surface(shape = RoundedCornerShape(18.dp), color = SageHighlight, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Compare, null, tint = ForestGreen)
                Text("Comparaison Avant / Après", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (photoA != null && photoB != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        PlantPhotoView(photoA.photoUri, "Avant", Modifier.fillMaxWidth().height(130.dp), RoundedCornerShape(12.dp), photoA.species)
                        Text("Avant : ${DateFormatters.formatMedium(photoA.dateMillis)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        PlantPhotoView(photoB.photoUri, "Après", Modifier.fillMaxWidth().height(130.dp), RoundedCornerShape(12.dp), photoB.species)
                        Text("Après : ${DateFormatters.formatMedium(photoB.dateMillis)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                    }
                }
                val daysDiff = abs(photoB.dateMillis - photoA.dateMillis) / 86_400_000L
                val heightText = if (photoA.heightCm != null && photoB.heightCm != null) {
                    " • Croissance : ${String.format(java.util.Locale.FRANCE, "%+.1f cm", photoB.heightCm - photoA.heightCm)}"
                } else ""
                Surface(color = CreamInnerCard, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        "Écart : $daysDiff jour(s)$heightText • État : ${photoA.healthLabel} → ${photoB.healthLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                    )
                }
            }
            if (allPhotos.size >= 2) {
                TextButton(
                    onClick = {
                        val sorted = allPhotos.sortedBy { it.dateMillis }
                        onSelectPair(sorted.first(), sorted.last())
                    }
                ) { Text("Comparer plus ancienne ↔ plus récente", color = ForestGreen) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddObservationDialog(
    plants: List<PlantEntity>,
    defaultPlantId: Long,
    onDismiss: () -> Unit,
    onSave: (Long, String, Float?, String, String?) -> Unit
) {
    var selectedPlant by remember { mutableStateOf(plants.firstOrNull { it.id == defaultPlantId } ?: plants.first()) }
    var expanded by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var healthState by remember { mutableStateOf("BON") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val mediaController = rememberPlantMediaController(
        filePrefix = "obs",
        onPhotoReady = { uri, _ -> photoUri = uri; error = null },
        onCameraPermissionDenied = { error = "Caméra refusée : utilisez la galerie." }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter une observation") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded, { expanded = it }) {
                    OutlinedTextField(
                        selectedPlant.name, {}, readOnly = true, label = { Text("Plante") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded, { expanded = false }) {
                        plants.forEach { plant ->
                            DropdownMenuItem({ Text(plant.name) }, { selectedPlant = plant; expanded = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ mediaController.captureWithCamera() }, Modifier.weight(1f)) {
                        Icon(Icons.Rounded.CameraAlt, null); Spacer(Modifier.width(4.dp)); Text("Caméra")
                    }
                    OutlinedButton({ mediaController.pickFromGallery() }, Modifier.weight(1f)) {
                        Icon(Icons.Rounded.PhotoLibrary, null); Spacer(Modifier.width(4.dp)); Text("Galerie")
                    }
                }
                OutlinedTextField(
                    heightText, { heightText = it }, label = { Text("Hauteur (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("EXCELLENT", "BON", "MOYEN", "FRAGILE")) { st ->
                        FilterChip(selected = healthState == st, onClick = { healthState = st }, label = { Text(st) })
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val h = LegacyCsvParser.parseHeight(heightText)
                if (note.isBlank() && h == null && photoUri == null) {
                    error = "Ajoutez une note, une hauteur ou une photo."
                } else {
                    onSave(selectedPlant.id, note.trim(), h, healthState, photoUri)
                }
            }) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@Composable
private fun CsvImportDialog(onDismiss: () -> Unit, onImport: (String) -> Unit) {
    var csvText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Importer un historique CSV") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Format : plante;espece;YYYY-MM-DD;hauteurCm;etat;notes", style = MaterialTheme.typography.labelSmall)
                OutlinedTextField(csvText, { csvText = it }, minLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onImport(csvText) }, enabled = csvText.isNotBlank()) { Text("Importer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
