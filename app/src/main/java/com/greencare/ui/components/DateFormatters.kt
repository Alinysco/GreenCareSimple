package com.greencare.ui.components

import com.greencare.data.repository.CareScheduleLogic
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatters {
    private val shortFmt = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
    private val mediumFmt = SimpleDateFormat("d MMM yyyy", Locale.FRANCE)
    private val fullMonthFmt = SimpleDateFormat("d MMMM yyyy", Locale.FRANCE)
    private val monthYearFmt = SimpleDateFormat("MMMM yyyy", Locale.FRANCE)
    private val dayHeaderFmt = SimpleDateFormat("EEE\ndd", Locale.FRANCE)

    fun formatShort(millis: Long): String = shortFmt.format(Date(millis))
    fun formatMedium(millis: Long): String = mediumFmt.format(Date(millis))
    fun formatFullMonth(millis: Long): String = fullMonthFmt.format(Date(millis))
    fun formatMonthYear(millis: Long): String =
        monthYearFmt.format(Date(millis)).replaceFirstChar { it.uppercase() }

    fun formatCalendarPill(millis: Long): String = dayHeaderFmt.format(Date(millis))

    fun formatRelativeDayLabel(millis: Long, now: Long = System.currentTimeMillis()): String {
        val targetDay = CareScheduleLogic.startOfDayMillis(millis)
        val today = CareScheduleLogic.startOfDayMillis(now)
        val diffDays = ((targetDay - today) / 86_400_000L).toInt()
        return when {
            diffDays < 0 -> "En retard (${formatMedium(millis)})"
            diffDays == 0 -> "Aujourd'hui"
            diffDays == 1 -> "Demain"
            diffDays <= 6 -> "Dans $diffDays jours"
            else -> formatMedium(millis)
        }
    }
}
