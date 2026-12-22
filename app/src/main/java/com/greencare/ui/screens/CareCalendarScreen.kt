package com.greencare.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.greencare.data.local.room.entity.CareScheduleWithPlant
import com.greencare.data.local.room.entity.PlantEntity
import com.greencare.data.repository.CareScheduleLogic
import com.greencare.ui.components.DateFormatters
import com.greencare.ui.components.GreenCarePrimaryButton
import com.greencare.ui.components.GreenCareTopBar
import com.greencare.ui.components.PlantPhotoView
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.CreamInnerCard
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.SageCard
import com.greencare.ui.viewmodel.CareScheduleViewModel
import com.greencare.util.NotificationHelper
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun CareCalendarScreen(
    careViewModel: CareScheduleViewModel,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    val plants by careViewModel.plants.collectAsStateWithLifecycle()
    val schedules by careViewModel.schedules.collectAsStateWithLifecycle()

    val todayCal = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDayMillis by remember { mutableStateOf<Long?>(null) }
    var showCompleted by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CareScheduleWithPlant?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(msg: String) { scope.launch { snackbar.showSnackbar(msg) } }

    fun sendTestReminder() {
        val next = schedules.firstOrNull { !it.isCompleted }
        if (next == null) notify("Aucun entretien en attente.")
        else if (careViewModel.triggerImmediateReminderTest(next.plantName, next.title)) notify("Rappel envoyé.")
        else notify("Notifications désactivées.")
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) sendTestReminder() else notify("Permission notifications refusée.")
    }

    val filtered = schedules.filter { item ->
        (showCompleted || !item.isCompleted) &&
            (selectedDayMillis == null || CareScheduleLogic.startOfDayMillis(item.scheduledDate) == selectedDayMillis)
    }
    val scheduledDays = schedules.filterNot { it.isCompleted }
        .map { CareScheduleLogic.startOfDayMillis(it.scheduledDate) }.toSet()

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
                                text = { Text("Envoyer un rappel maintenant") },
                                onClick = {
                                    showMenu = false
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !NotificationHelper.hasNotificationPermission(context)
                                    ) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    else sendTestReminder()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (showCompleted) "Masquer terminés" else "Afficher terminés") },
                                onClick = { showCompleted = !showCompleted; showMenu = false }
                            )
                            if (selectedDayMillis != null) {
                                DropdownMenuItem(
                                    text = { Text("Afficher tout le mois") },
                                    onClick = { selectedDayMillis = null; showMenu = false }
                                )
                            }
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
                        Icon(Icons.Outlined.CalendarMonth, null, tint = ForestGreen, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Calendrier d'entretien", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                }

                item {
                    MonthlyCalendarCard(
                        year = displayedYear,
                        month = displayedMonth,
                        selectedDayMillis = selectedDayMillis,
                        scheduledDays = scheduledDays,
                        onPrevMonth = {
                            if (displayedMonth == 0) { displayedMonth = 11; displayedYear-- } else displayedMonth--
                        },
                        onNextMonth = {
                            if (displayedMonth == 11) { displayedMonth = 0; displayedYear++ } else displayedMonth++
                        },
                        onDayClick = { day -> selectedDayMillis = if (selectedDayMillis == day) null else day }
                    )
                }

                if (filtered.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    if (selectedDayMillis != null) "Aucun entretien prévu ce jour."
                                    else "Aucun entretien à afficher.",
                                    color = InkSecondary
                                )
                                if (selectedDayMillis != null) {
                                    TextButton(onClick = { selectedDayMillis = null }) {
                                        Text("Voir toutes les tâches", color = ForestGreen)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        CareTaskCard(
                            item = item,
                            onToggle = { careViewModel.toggleComplete(item) },
                            onEdit = { editingItem = item; showEditor = true },
                            onDelete = { careViewModel.deleteSchedule(item.id) }
                        )
                    }
                }
            }

            GreenCarePrimaryButton(
                text = "Programmer",
                icon = Icons.Rounded.Add,
                onClick = {
                    if (plants.isEmpty()) notify("Ajoutez d'abord une plante.")
                    else { editingItem = null; showEditor = true }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 78.dp))
    }

    if (showEditor && plants.isNotEmpty()) {
        ScheduleEditorDialog(
            plants = plants,
            existing = editingItem,
            initialDateMillis = selectedDayMillis ?: System.currentTimeMillis(),
            onDismiss = { showEditor = false },
            onSave = { id, plant, type, title, date, freq, notes, reminder ->
                careViewModel.saveSchedule(
                    id = id,
                    plantId = plant.id,
                    plantName = plant.name,
                    taskType = type,
                    title = title,
                    scheduledDate = date,
                    frequencyDays = freq,
                    notes = notes,
                    reminderEnabled = reminder
                ) { ok ->
                    showEditor = false
                    notify(if (ok) "Entretien enregistré." else "Erreur lors de l'enregistrement.")
                }
            }
        )
    }
}

@Composable
private fun MonthlyCalendarCard(
    year: Int,
    month: Int,
    selectedDayMillis: Long?,
    scheduledDays: Set<Long>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (Long) -> Unit
) {
    val monthCal = remember(year, month) {
        Calendar.getInstance().apply { set(year, month, 1, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
    }
    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val leadingBlanks = (monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    val todayMillis = remember { CareScheduleLogic.startOfDayMillis(System.currentTimeMillis()) }

    val cells = buildList {
        repeat(leadingBlanks) { add(null) }
        for (d in 1..daysInMonth) add(d)
        while (size % 7 != 0) add(null)
    }.chunked(7)

    Surface(shape = RoundedCornerShape(18.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                IconButton(onClick = onPrevMonth, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Mois précédent", tint = InkPrimary)
                }
                Text(DateFormatters.formatMonthYear(monthCal.timeInMillis), fontWeight = FontWeight.Bold, color = InkPrimary)
                IconButton(onClick = onNextMonth, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Mois suivant", tint = InkPrimary)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                }
            }
            cells.forEach { week ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    week.forEach { day ->
                        if (day == null) {
                            Spacer(Modifier.weight(1f).height(34.dp))
                        } else {
                            val dayMillis = Calendar.getInstance().apply {
                                set(year, month, day, 0, 0, 0); set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                            val selected = selectedDayMillis == dayMillis || (selectedDayMillis == null && todayMillis == dayMillis)
                            val hasTask = scheduledDays.contains(dayMillis)
                            Box(
                                Modifier.weight(1f).height(34.dp).clickable { onDayClick(dayMillis) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier.size(28.dp).clip(CircleShape)
                                            .background(if (selected) ForestGreen else Color.Transparent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            day.toString(),
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else InkPrimary
                                        )
                                    }
                                    if (hasTask && !selected) {
                                        Box(Modifier.size(4.dp).clip(CircleShape).background(ForestGreen))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareTaskCard(
    item: CareScheduleWithPlant,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(shape = RoundedCornerShape(16.dp), color = SageCard, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PlantPhotoView(item.plantPhotoUri, item.plantName, Modifier.size(68.dp), RoundedCornerShape(12.dp), item.plantSpecies)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(
                        item.title,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Terminer",
                        tint = ForestGreen,
                        modifier = Modifier.size(22.dp).clickable(onClick = onToggle)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                    Icon(Icons.Outlined.Notifications, null, tint = InkSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${CareScheduleLogic.formatTime(item.scheduledDate)} • ${DateFormatters.formatRelativeDayLabel(item.scheduledDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Row(Modifier.clickable(onClick = onEdit), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Edit, null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Modifier", style = MaterialTheme.typography.labelMedium)
                    }
                    Row(Modifier.clickable(onClick = onDelete), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Delete, null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Supprimer", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleEditorDialog(
    plants: List<PlantEntity>,
    existing: CareScheduleWithPlant?,
    initialDateMillis: Long,
    onDismiss: () -> Unit,
    onSave: (Long, PlantEntity, String, String, Long, Int, String, Boolean) -> Unit
) {
    var selectedPlant by remember { mutableStateOf(plants.firstOrNull { it.id == existing?.plantId } ?: plants.first()) }
    var expanded by remember { mutableStateOf(false) }
    var taskType by remember { mutableStateOf(existing?.taskType ?: "ARROSAGE") }
    var title by remember { mutableStateOf(existing?.title ?: "Arrosage – ${selectedPlant.name}") }
    var scheduledDate by remember { mutableLongStateOf(existing?.scheduledDate ?: initialDateMillis) }
    var timeText by remember { mutableStateOf(existing?.let { CareScheduleLogic.formatTime(it.scheduledDate) } ?: "09:00") }
    var freqText by remember { mutableStateOf((existing?.frequencyDays ?: 7).toString()) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var reminder by remember { mutableStateOf(existing?.reminderEnabled ?: true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Programmer un entretien" else "Modifier l'entretien") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded, { expanded = it }) {
                    OutlinedTextField(
                        value = selectedPlant.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Plante") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded, { expanded = false }) {
                        plants.forEach { plant ->
                            DropdownMenuItem(
                                text = { Text(plant.name) },
                                onClick = { selectedPlant = plant; expanded = false }
                            )
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("ARROSAGE", "FERTILISATION", "TAILLE", "REMPOTAGE", "PERSONNALISE")) { type ->
                        FilterChip(
                            selected = taskType == type,
                            onClick = {
                                taskType = type
                                if (existing == null) title = "$type – ${selectedPlant.name}"
                            },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text("Intitulé") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.weight(1.3f)) {
                        Icon(Icons.Rounded.CalendarMonth, null)
                        Spacer(Modifier.width(4.dp))
                        Text(DateFormatters.formatShort(scheduledDate))
                    }
                    OutlinedTextField(timeText, { timeText = it }, label = { Text("HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    freqText, { freqText = it },
                    label = { Text("Récurrence (jours, 0 = une fois)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Rappel avec notification")
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val freq = freqText.toIntOrNull()
                val fullDate = CareScheduleLogic.combineDateAndTime(scheduledDate, timeText)
                error = when {
                    title.isBlank() -> "Saisissez un intitulé."
                    freq == null || freq !in 0..365 -> "Fréquence entre 0 et 365 jours."
                    fullDate == null -> "Heure invalide (ex : 09:30)."
                    else -> null
                }
                if (error == null && freq != null && fullDate != null) {
                    onSave(existing?.id ?: 0L, selectedPlant, taskType, title.trim(), fullDate, freq, notes, reminder)
                }
            }) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = scheduledDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { scheduledDate = CareScheduleLogic.fromUtcDatePicker(it) }
                    showDatePicker = false
                }) { Text("Valider") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Annuler") } }
        ) { DatePicker(state = state) }
    }
}
