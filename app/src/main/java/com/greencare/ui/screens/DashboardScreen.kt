package com.greencare.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.R
import com.greencare.data.local.room.entity.CareScheduleWithPlant
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.repository.CareScheduleLogic
import com.greencare.ui.components.DateFormatters
import com.greencare.ui.components.GreenCareLogo
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.PureWhite
import com.greencare.ui.theme.SageCard
import com.greencare.ui.viewmodel.CareScheduleViewModel
import com.greencare.ui.viewmodel.PersonalGardenViewModel

@Composable
fun DashboardScreen(
    gardenViewModel: PersonalGardenViewModel,
    careViewModel: CareScheduleViewModel,
    onOpenDrawer: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    onOpenIdentify: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenProblems: () -> Unit
) {
    val plants by gardenViewModel.plants.collectAsStateWithLifecycle()
    val summary by gardenViewModel.dashboardSummary.collectAsStateWithLifecycle()
    val schedules by careViewModel.schedules.collectAsStateWithLifecycle()
    var showReminders by rememberSaveable { mutableStateOf(false) }

    val today = CareScheduleLogic.startOfDayMillis(System.currentTimeMillis())
    val pending = schedules.filterNot { it.isCompleted }
    val due = pending.filter { CareScheduleLogic.isDueToday(it.scheduledDate, false, today) }
    val later = pending.filter { CareScheduleLogic.startOfDayMillis(it.scheduledDate) > today }
    val overdue = pending.count { CareScheduleLogic.isOverdue(it.scheduledDate, false, today) }
    val reminders = pending.filter { it.reminderEnabled }

    val portraits = plants.sortedBy { plant ->
        pending.firstOrNull { it.plantId == plant.id }?.scheduledDate ?: Long.MAX_VALUE
    }.take(2)

    if (showReminders) {
        AlertDialog(
            onDismissRequest = { showReminders = false },
            title = { Text("Rappels d'entretien") },
            text = {
                if (reminders.isEmpty()) {
                    Text("Aucun rappel activé pour les soins en attente.")
                } else {
                    LazyColumn(Modifier.heightIn(max = 320.dp)) {
                        items(reminders, key = { it.id }) { task ->
                            CareLine(task) {
                                showReminders = false
                                onOpenCalendar()
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReminders = false; onOpenCalendar() }) {
                    Text("Ouvrir l'agenda")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReminders = false }) { Text("Fermer") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Rounded.Menu, "Menu", tint = ForestGreen)
                }
                GreenCareLogo(Modifier.weight(1f).height(42.dp).padding(horizontal = 6.dp))
                IconButton(onClick = { showReminders = true }) {
                    Icon(Icons.Outlined.Notifications, "Rappels d'entretien", tint = ForestGreen)
                }
            }

            Text(
                "MON PETIT COIN DE NATURE",
                modifier = Modifier.padding(top = 18.dp),
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                color = InkSecondary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                buildAnnotatedString {
                    append("Cultivez votre ")
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = InkSecondary)) { append("bonheur.") }
                },
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
                fontFamily = FontFamily.Serif,
                fontSize = 34.sp,
                lineHeight = 39.sp,
                color = ForestGreen
            )

            Surface(onClick = onOpenCollection, color = SageCard, shape = RoundedCornerShape(24.dp)) {
                Column {
                    Image(
                        painterResource(R.drawable.garden_cover),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1.55f)
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            EditorialTitle("Mon jardin")
                            Text(
                                when (plants.size) {
                                    0 -> "Votre collection est vide"
                                    1 -> "1 plante dans votre collection"
                                    else -> "${plants.size} plantes dans votre collection"
                                },
                                color = ForestGreen,
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            Modifier.size(44.dp).background(ForestGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Ouvrir la collection", tint = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                EditorialTitle("Mes plantes")
                TextButton(onClick = onOpenCollection) {
                    Text("Tout voir", color = ForestGreen)
                    Icon(Icons.Rounded.ArrowOutward, null, Modifier.size(17.dp), tint = ForestGreen)
                }
            }
            if (plants.isEmpty()) {
                Text("Ajoutez une plante depuis votre collection.", color = InkSecondary)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    portraits.forEach { plant ->
                        val next = pending.firstOrNull { it.plantId == plant.id }
                        PlantPortrait(plant, next, today, Modifier.weight(1f)) { onOpenDetail(plant.id) }
                    }
                    if (plants.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item {
            Surface(
                onClick = onOpenIdentify,
                color = ForestGreen,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp)
            ) {
                Row(
                    Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.CenterFocusStrong, null, Modifier.size(34.dp), tint = SageCard)
                    Column(Modifier.weight(1f)) {
                        Text("Une plante inconnue ?", color = Color.White, fontFamily = FontFamily.Serif, fontSize = 21.sp)
                        Text("Photographiez et identifiez-la.", color = SageCard, fontSize = 14.sp)
                    }
                    Icon(Icons.Rounded.ArrowOutward, null, tint = Color.White)
                }
            }

            EditorialTitle("Les soins du jour")
            if (due.isEmpty()) {
                Text("Aucun soin en attente aujourd'hui.", Modifier.padding(top = 8.dp), color = InkSecondary)
            }
        }

        items(due, key = { it.id }) { CareLine(it, onOpenCalendar) }

        if (overdue > 0) {
            item {
                TextButton(onClick = onOpenCalendar) {
                    Text(if (overdue == 1) "1 soin en retard" else "$overdue soins en retard", color = ForestGreen)
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            EditorialTitle("Prochains entretiens")
            if (later.isEmpty()) {
                Text("Aucun entretien à venir.", Modifier.padding(top = 8.dp), color = InkSecondary)
            }
        }

        items(later.take(3), key = { it.id }) { CareLine(it, onOpenCalendar) }

        item {
            TextButton(onClick = onOpenProblems, modifier = Modifier.padding(vertical = 12.dp)) {
                Text("Problèmes des plantes (${summary.activeProblems} en cours)", color = ForestGreen)
                Icon(Icons.Rounded.ArrowOutward, null, Modifier.size(18.dp), tint = ForestGreen)
            }
        }
    }
}

@Composable
private fun EditorialTitle(label: String) {
    Text(label, color = ForestGreen, fontFamily = FontFamily.Serif, fontSize = 26.sp)
}

@Composable
private fun PlantPortrait(
    plant: PlantEntity,
    next: CareScheduleWithPlant?,
    today: Long,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(19.dp), color = PureWhite) {
        Column {
            PlantPhotoView(
                photoUri = plant.photoUri,
                contentDescription = plant.name,
                modifier = Modifier.fillMaxWidth().aspectRatio(0.83f),
                shape = RoundedCornerShape(18.dp),
                speciesHint = plant.scientificName.ifBlank { plant.species }
            )
            Column(Modifier.padding(12.dp)) {
                Text(plant.name, color = ForestGreen, fontFamily = FontFamily.Serif, fontSize = 20.sp)
                if (next != null && CareScheduleLogic.isOverdue(next.scheduledDate, next.isCompleted, today)) {
                    Text(
                        text = stringResource(R.string.dashboard_overdue),
                        color = Color(0xFF89381D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .background(Color(0xFFFBE9DC), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                val subtitle = when {
                    next == null -> "Aucun soin prévu"
                    CareScheduleLogic.isDueToday(next.scheduledDate, next.isCompleted, today) -> "Aujourd'hui"
                    else -> DateFormatters.formatMedium(next.scheduledDate)
                }
                Text(subtitle, color = InkSecondary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun CareLine(task: CareScheduleWithPlant, onOpenCalendar: () -> Unit) {
    Surface(onClick = onOpenCalendar, color = Color.Transparent) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PlantPhotoView(
                photoUri = task.plantPhotoUri,
                contentDescription = task.plantName,
                modifier = Modifier.size(54.dp),
                shape = RoundedCornerShape(14.dp),
                speciesHint = task.plantSpecies
            )
            Column(Modifier.weight(1f)) {
                Text(task.title, color = ForestGreen, fontWeight = FontWeight.Medium)
                Text(
                    "${task.plantName} · ${DateFormatters.formatMedium(task.scheduledDate)}",
                    color = InkSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Icon(Icons.Rounded.ArrowOutward, null, Modifier.size(18.dp), tint = InkSecondary)
        }
    }
}
