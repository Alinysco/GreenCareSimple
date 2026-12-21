package com.greencare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.data.model.BotanicalSpecies
import com.greencare.data.remote.catalog.LocalBotanicalCatalog
import com.greencare.ui.components.GreenCareLabeledInput
import com.greencare.ui.components.GreenCareOutlinedButton
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.CreamInnerCard
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageBorder
import com.greencare.ui.theme.SageCard
import com.greencare.ui.theme.SageHighlight
import com.greencare.ui.viewmodel.BotanicalSearchViewModel
import com.greencare.ui.viewmodel.UiState

@Composable
fun SpeciesSearchScreen(
    searchViewModel: BotanicalSearchViewModel,
    onBack: () -> Unit,
    onAddSpeciesToCollection: (BotanicalSpecies) -> Unit
) {
    val state by searchViewModel.uiState.collectAsStateWithLifecycle()
    val resultsList = (state.resultsState as? UiState.Succes)?.donnees.orEmpty()
    var previewSpecies by remember(resultsList) { mutableStateOf(resultsList.firstOrNull()) }

    val detail = state.selectedSpecies
    if (detail != null) {
        SpeciesDetailFullScreen(
            species = detail,
            onBack = { searchViewModel.dismissSpeciesDetail() },
            onAddToCollection = {
                searchViewModel.dismissSpeciesDetail()
                onAddSpeciesToCollection(detail)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Rechercher une espèce", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
            }

            item {
                GreenCareLabeledInput(
                    label = "",
                    value = state.query,
                    onValueChange = { searchViewModel.updateQuery(it) },
                    placeholder = "Ex : Aloe, Basilic, Monstera...",
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = InkSecondary) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Effacer",
                                tint = InkSecondary,
                                modifier = Modifier.clickable {
                                    searchViewModel.updateQuery("")
                                    searchViewModel.searchNow()
                                }
                            )
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                GreenCarePrimaryButton(
                    text = "Rechercher",
                    onClick = { searchViewModel.searchNow() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LocalBotanicalCatalog.categories) { cat ->
                        FilterChip(
                            selected = state.selectedCategory == cat,
                            onClick = { searchViewModel.selectCategory(cat) },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SageHighlight,
                                selectedLabelColor = InkPrimary
                            )
                        )
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Résultats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(state.dataSource, style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                }
            }

            // Gestion claire des 4 états UiState (comme vu en cours MVVM)
            when (val uiState = state.resultsState) {
                UiState.Chargement -> item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ForestGreen)
                    }
                }
                UiState.Vide -> item {
                    Text("Aucune espèce trouvée pour cette recherche.", color = InkSecondary)
                }
                is UiState.Erreur -> item {
                    Text(uiState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Succes -> {
                    items(uiState.donnees.take(10), key = { it.id }) { species ->
                        val isSelected = previewSpecies?.id == species.id
                        Surface(
                            onClick = {
                                if (isSelected) searchViewModel.openSpeciesDetail(species)
                                else previewSpecies = species
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) SageHighlight else CreamInnerCard,
                            border = if (isSelected) null else BorderStroke(1.dp, SageBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlantPhotoView(
                                    photoUri = species.imageUrl,
                                    contentDescription = species.commonName,
                                    speciesHint = species.scientificName,
                                    modifier = Modifier.size(54.dp),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(species.commonName, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(species.scientificName, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(
                                    if (isSelected) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = ForestGreen
                                )
                            }
                        }
                    }

                    previewSpecies?.let { sp ->
                        item {
                            SpeciesPreviewCard(
                                species = sp,
                                onOpenDetail = { searchViewModel.openSpeciesDetail(sp) },
                                onAdd = { onAddSpeciesToCollection(sp) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeciesPreviewCard(
    species: BotanicalSpecies,
    onOpenDetail: () -> Unit,
    onAdd: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamInnerCard,
        border = BorderStroke(1.dp, SageBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(species.commonName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
            Text(species.description, style = MaterialTheme.typography.bodyMedium, color = InkSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            CareTipTile(Icons.Outlined.WbSunny, "Lumière", species.lightNeed, Color(0xFFF3F2EB))
            CareTipTile(Icons.Outlined.WaterDrop, "Eau", species.waterNeed, Color(0xFFF3F2EB))
            CareTipTile(Icons.Outlined.Lightbulb, "Conseil", species.maintenanceGuide, SageHighlight)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GreenCareOutlinedButton("Voir la fiche", onOpenDetail, Modifier.weight(1f))
                GreenCarePrimaryButton("Ajouter", onAdd, Modifier.weight(1f), icon = Icons.Rounded.Add)
            }
        }
    }
}

@Composable
private fun CareTipTile(icon: ImageVector, title: String, body: String, bgColor: Color) {
    Surface(shape = RoundedCornerShape(14.dp), color = bgColor, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = ForestGreen, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = InkPrimary)
                Text(body, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
        }
    }
}

@Composable
fun SpeciesDetailFullScreen(
    species: BotanicalSpecies,
    onBack: () -> Unit,
    onAddToCollection: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .navigationBarsPadding()
    ) {
        GreenCareTopBar(title = "Fiche de l'espèce", onBackClick = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PlantPhotoView(
                photoUri = species.imageUrl,
                contentDescription = species.commonName,
                speciesHint = species.scientificName,
                modifier = Modifier.fillMaxWidth().height(210.dp),
                shape = RoundedCornerShape(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(species.commonName, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                Text("${species.scientificName} • ${species.family}", style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                Text(species.sourceLabel, style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                Spacer(Modifier.height(4.dp))
                Text(species.description, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageBorder, RoundedCornerShape(16.dp))
                    .background(CreamInnerCard, RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SageCard, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("Entretien", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                }
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.WbSunny, null, tint = ForestGreen, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Lumière", fontWeight = FontWeight.Bold, color = InkPrimary)
                        Text(species.lightNeed, style = MaterialTheme.typography.bodySmall)
                    }
                }
                HorizontalDivider(color = SageBorder.copy(alpha = 0.6f))
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.WaterDrop, null, tint = ForestGreen, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Arrosage", fontWeight = FontWeight.Bold, color = InkPrimary)
                        Text(species.waterNeed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            CareTipTile(Icons.Outlined.Lightbulb, "Conseil d'entretien", species.maintenanceGuide, SageHighlight)

            Surface(shape = RoundedCornerShape(14.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Informations complémentaires", fontWeight = FontWeight.Bold, color = InkPrimary)
                    Text("Température : ${species.temperatureRange}", style = MaterialTheme.typography.bodySmall)
                    Text("Hygrométrie : ${species.humidityLevel}", style = MaterialTheme.typography.bodySmall)
                    Text("Substrat : ${species.soilType}", style = MaterialTheme.typography.bodySmall)
                    Text("Toxicité : ${species.toxicityInfo}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        GreenCarePrimaryButton(
            text = "Ajouter à ma collection",
            icon = Icons.Rounded.Add,
            onClick = onAddToCollection,
            cornerRadius = 26.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
        )
    }
}
