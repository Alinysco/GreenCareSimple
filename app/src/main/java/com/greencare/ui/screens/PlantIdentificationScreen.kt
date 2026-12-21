package com.greencare.ui.screens

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.R
import com.greencare.data.model.BotanicalSpecies
import com.greencare.ui.components.GreenCareOutlinedButton
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.components.rememberPlantMediaController
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageCard
import com.greencare.ui.theme.SageHighlight
import com.greencare.ui.viewmodel.IdentificationViewModel
import com.greencare.util.NotificationHelper
import java.io.File

private val samplePlants = listOf(
    Triple("Aloe vera", "aloe_vera.webp", R.drawable.photo_aloe_vera),
    Triple("Monstera", "monstera.webp", R.drawable.photo_monstera_deliciosa),
    Triple("Lavande", "lavande.webp", R.drawable.photo_lavandula_angustifolia)
)

/** Copie un exemple embarqué vers le cache local pour l'envoyer au service d'identification. */
private fun copySampleToCache(context: Context, fileName: String, resId: Int): String {
    val file = File(context.cacheDir, fileName)
    context.resources.openRawResource(resId).use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    }
    return file.absolutePath
}

@Composable
fun PlantIdentificationScreen(
    identificationViewModel: IdentificationViewModel,
    onBack: () -> Unit,
    onAddIdentifiedPlant: (BotanicalSpecies, String?) -> Unit
) {
    val context = LocalContext.current
    val selectedPhotoPath by identificationViewModel.selectedPhotoPath.collectAsStateWithLifecycle()
    val selectedOrgan by identificationViewModel.selectedOrgan.collectAsStateWithLifecycle()
    val transferState by identificationViewModel.transferState.collectAsStateWithLifecycle()

    var cameraDenied by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var inspectedSpecies by remember { mutableStateOf<BotanicalSpecies?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { identificationViewModel.startPhotoTransferAndIdentify() }

    val mediaController = rememberPlantMediaController(
        filePrefix = "identify",
        onPhotoReady = { _, filePath ->
            identificationViewModel.setPhotoPath(filePath)
            cameraDenied = false
        },
        onCameraPermissionDenied = { cameraDenied = true }
    )

    val previewUri = selectedPhotoPath?.let { File(it).toURI().toString() }

    inspectedSpecies?.let { species ->
        SpeciesDetailFullScreen(
            species = species,
            onBack = { inspectedSpecies = null },
            onAddToCollection = {
                inspectedSpecies = null
                onAddIdentifiedPlant(species, previewUri)
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .navigationBarsPadding()
    ) {
        GreenCareTopBar(showBrand = true, onBackClick = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Identifier une plante", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (selectedPhotoPath == null) "Choisissez une photo de plante ou un exemple rapide."
                    else "Organe sélectionné : $selectedOrgan • Appuyez sur « Identifier ».",
                    color = InkSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (selectedPhotoPath != null) {
                item {
                    PlantPhotoView(
                        photoUri = previewUri,
                        contentDescription = "Photo à identifier",
                        modifier = Modifier.fillMaxWidth().height(240.dp),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GreenCareOutlinedButton(
                        text = if (selectedPhotoPath == null) "Choisir photo" else "Changer",
                        icon = Icons.Rounded.CameraAlt,
                        onClick = { showPhotoDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    GreenCarePrimaryButton(
                        text = if (transferState.isRunning) "Analyse..." else "Identifier",
                        icon = Icons.Rounded.AutoAwesome,
                        enabled = selectedPhotoPath != null && !transferState.isRunning,
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                identificationViewModel.startPhotoTransferAndIdentify()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (cameraDenied) {
                    Text(
                        "Accès caméra refusé : utilisez la galerie ou un exemple rapide.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            if (transferState.isRunning) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${transferState.stageLabel} (${transferState.progress} %)", color = ForestGreen)
                        LinearProgressIndicator(
                            progress = { transferState.progress / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = ForestGreen
                        )
                    }
                }
            }

            transferState.errorMessage?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }

            val result = transferState.result
            if (result != null) {
                item {
                    Text("Résultats proposés", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    result.diagnosticNote?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                }

                items(result.candidates, key = { it.scientificName }) { candidate ->
                    Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlantPhotoView(
                                photoUri = candidate.speciesProfile.imageUrl,
                                contentDescription = candidate.commonName,
                                speciesHint = candidate.scientificName,
                                modifier = Modifier.size(56.dp),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(candidate.commonName, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${candidate.scoreLabel} • ${candidate.scientificName}", style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { inspectedSpecies = candidate.speciesProfile },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("Voir la fiche", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Source de la photo & organe") },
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
                    Text("Exemples rapides :", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(samplePlants) { (label, fileName, resId) ->
                            FilterChip(
                                selected = selectedPhotoPath?.endsWith(fileName) == true,
                                onClick = {
                                    identificationViewModel.setPhotoPath(copySampleToCache(context, fileName, resId))
                                    showPhotoDialog = false
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SageHighlight)
                            )
                        }
                    }
                    Text("Organe analysé :", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Feuille", "Fleur", "Plante entière", "Fruit")) { organ ->
                            FilterChip(
                                selected = selectedOrgan == organ,
                                onClick = { identificationViewModel.setOrgan(organ) },
                                label = { Text(organ) }
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPhotoDialog = false }) { Text("Fermer") } }
        )
    }
}
