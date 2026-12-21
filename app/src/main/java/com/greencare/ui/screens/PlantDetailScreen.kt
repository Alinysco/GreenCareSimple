package com.greencare.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.compose.AndroidFragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.ui.components.DateFormatters
import com.greencare.ui.components.GreenCareOutlinedButton
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.fragment.PlantGalleryFragment
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageCard
import com.greencare.ui.viewmodel.PersonalGardenViewModel

@Composable
fun PlantDetailScreen(
    plantId: Long,
    gardenViewModel: PersonalGardenViewModel,
    onBack: () -> Unit,
    onEditPlant: (Long) -> Unit,
    onOpenObservationsForPlant: (Long) -> Unit,
    onOpenProblemsForPlant: (Long) -> Unit,
    onOpenCalendar: () -> Unit
) {
    val details by gardenViewModel.observePlantDetails(plantId)
        .collectAsStateWithLifecycle(initialValue = null)
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showGalleryFragment by remember { mutableStateOf(false) }

    val plant = details?.plant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .navigationBarsPadding()
    ) {
        GreenCareTopBar(
            showBrand = true,
            onBackClick = onBack,
            actions = {
                IconButton(enabled = plant != null, onClick = { if (plant != null) onEditPlant(plant.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Modifier",
                        tint = Color.White
                    )
                }
            }
        )

        if (details == null || plant == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Chargement des informations de la plante...")
            }
            return
        }

        val currentDetails = details!!

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = plant.name,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Spacer(Modifier.height(10.dp))
                PlantPhotoView(
                    photoUri = plant.photoUri,
                    contentDescription = plant.name,
                    speciesHint = plant.species,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp),
                    shape = RoundedCornerShape(18.dp)
                )
            }

            // Carte d'information sauge (Espèce + Acquis le) fidèle à l'image 2 (gauche)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SageCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Espèce", fontWeight = FontWeight.Bold, color = InkPrimary)
                                Text(
                                    text = plant.species,
                                    fontStyle = FontStyle.Italic,
                                    color = InkSecondary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Acquis le", fontWeight = FontWeight.Bold, color = InkPrimary)
                                Text(
                                    text = DateFormatters.formatFullMonth(plant.acquisitionDate),
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column {
                    Text("Repères personnels", fontWeight = FontWeight.Bold, color = InkPrimary)
                    Text("Lumière • " + plant.lightNeed.ifBlank { "Non renseigné" }, color = InkSecondary)
                    Text("Eau • " + plant.waterNeed.ifBlank { "Non renseigné" }, color = InkSecondary)
                }
            }

            // Boutons Modifier / Supprimer côte à côte
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GreenCarePrimaryButton(
                        text = "Modifier",
                        icon = Icons.Rounded.Edit,
                        onClick = { onEditPlant(plant.id) },
                        modifier = Modifier.weight(1f)
                    )
                    GreenCareOutlinedButton(
                        text = "Supprimer",
                        icon = Icons.Outlined.Delete,
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Lignes de navigation sauge : Entretien, Observations, Problèmes (+ Galerie photos)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlantDetailNavRow(
                        label = "Entretien",
                        trailingBadge = if (currentDetails.schedules.isNotEmpty()) "${currentDetails.schedules.size}" else null,
                        icon = Icons.Outlined.Spa,
                        onClick = onOpenCalendar
                    )
                    PlantDetailNavRow(
                        label = "Observations",
                        trailingBadge = if (currentDetails.observations.isNotEmpty()) "${currentDetails.observations.size}" else null,
                        icon = Icons.AutoMirrored.Outlined.Assignment,
                        onClick = { onOpenObservationsForPlant(plant.id) }
                    )
                    PlantDetailNavRow(
                        label = "Problèmes",
                        trailingBadge = if (currentDetails.problems.isNotEmpty()) "${currentDetails.problems.size}" else null,
                        icon = Icons.Outlined.WarningAmber,
                        onClick = { onOpenProblemsForPlant(plant.id) }
                    )
                    PlantDetailNavRow(
                        label = if (showGalleryFragment) "Masquer la galerie" else "Galerie photos",
                        trailingBadge = null,
                        icon = Icons.Outlined.PhotoLibrary,
                        onClick = { showGalleryFragment = !showGalleryFragment }
                    )
                }
            }

            if (showGalleryFragment) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SageCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        key(plantId) {
                            AndroidFragment<PlantGalleryFragment>(
                                arguments = PlantGalleryFragment.newArgs(plantId),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(430.dp),
                                onUpdate = { fragment ->
                                    fragment.openComparison = { onOpenObservationsForPlant(plantId) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && plant != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer ${plant.name} ?") },
            text = { Text("Cette action supprimera définitivement la plante et tout son historique.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        gardenViewModel.deletePlant(plant) { onBack() }
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Supprimer") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun PlantDetailNavRow(
    label: String,
    trailingBadge: String?,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SageCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
            if (trailingBadge != null) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = InkPrimary
            )
        }
    }
}
