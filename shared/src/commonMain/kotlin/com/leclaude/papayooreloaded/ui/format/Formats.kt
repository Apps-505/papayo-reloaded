package com.leclaude.papayooreloaded.ui.format

import androidx.compose.runtime.Composable
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.decimal_separator
import com.leclaude.papayooreloaded.resources.months_short
import com.leclaude.papayooreloaded.resources.weekdays_short
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** Noms abrégés des mois (janvier en premier) et des jours (lundi en premier), dans la langue de l'appli. */
data class DateNames(val monthsShort: List<String>, val weekdaysShort: List<String>)

/** Fournit les noms des mois et des jours hors d'un écran (ViewModels) ; remplaçable dans les tests. */
fun interface DateNamesProvider {
    suspend fun load(): DateNames
}

/** Noms tirés des ressources de l'appli. */
class ResourceDateNames : DateNamesProvider {
    override suspend fun load(): DateNames =
        DateNames(getStringArray(Res.array.months_short), getStringArray(Res.array.weekdays_short))
}

@Composable
fun rememberDateNames(): DateNames =
    DateNames(stringArrayResource(Res.array.months_short), stringArrayResource(Res.array.weekdays_short))

/** Dates affichées : « 6 déc. », « 6 déc. 2025 », « sam. 6 déc. 2025 ». */
object Dates {
    @OptIn(ExperimentalTime::class)
    fun localDate(millis: Long, zone: TimeZone = TimeZoneContext.System.currentTimeZone()): LocalDate =
        Instant.fromEpochMilliseconds(millis).toLocalDateTime(zone).date

    fun dayMonth(millis: Long, names: DateNames, zone: TimeZone = TimeZoneContext.System.currentTimeZone()): String {
        val date = localDate(millis, zone)
        return "${date.day} ${names.monthsShort[date.month.ordinal]}"
    }

    fun dayMonthYear(
        millis: Long,
        names: DateNames,
        zone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    ): String = "${dayMonth(millis, names, zone)} ${localDate(millis, zone).year}"

    fun weekdayDayMonthYear(
        millis: Long,
        names: DateNames,
        zone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    ): String {
        val date = localDate(millis, zone)
        return "${names.weekdaysShort[date.dayOfWeek.ordinal]} ${dayMonthYear(millis, names, zone)}"
    }
}

/** Nombre à une décimale, avec le séparateur de la langue : « 31,4 » ou « 31.4 ». */
fun decimal(value: Double, separator: String): String {
    val tenths = (value * TEN).roundToLong()
    val sign = if (tenths < 0) "-" else ""
    return "$sign${abs(tenths) / TEN.toLong()}$separator${abs(tenths) % TEN.toLong()}"
}

@Composable
fun decimalSeparator(): String = stringResource(Res.string.decimal_separator)

private const val TEN = 10.0
