package de.webducer.ab06.zeiterfassung

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Duration

/** Die Sprache, in der die App gerade ihre Texte zeigt. */
private val Context.sprache: Locale
    get() = resources.configuration.locales[0]                              // <1>

/**
 * Macht aus einem Rumpf wie "EEEdMMMM" ein Muster. Der Rumpf sagt
 * nur, welche Teile vorkommen; Reihenfolge und Satzzeichen bestimmt
 * die Sprache.
 */
private fun Context.muster(rumpf: String): DateTimeFormatter {
    val muster =                                                            // <2>
        DateFormat.getBestDateTimePattern(sprache, rumpf)
    return DateTimeFormatter.ofPattern(muster, sprache)
}

/** »09:00« oder »9:00 AM«, so wie das Gerät die Uhr anzeigt. */
fun LocalTime.alsUhrzeit(context: Context): String {
    val rumpf =                                                            // <3>
        if (DateFormat.is24HourFormat(context)) "Hm" else "hm"
    return format(context.muster(rumpf))
}

fun LocalDateTime.alsUhrzeit(context: Context): String =
    toLocalTime().alsUhrzeit(context)

/**
 * »Mittwoch, 30. September 2026« oder
 * »Wednesday, September 30, 2026«.
 */
fun LocalDate.alsDatum(context: Context): String = format(
    DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)                     // <4>
        .withLocale(context.sprache)
)

/** Kurz und ohne Jahr, für die Kopfzeile: »Mi., 30. September«. */
fun LocalDate.alsTag(context: Context): String =
    format(context.muster("EEEdMMMM"))

/** Mit ausgeschriebenem Wochentag: »Mittwoch, 30. September«. */
fun LocalDate.alsWochentag(context: Context): String =
    format(context.muster("EEEEdMMMM"))

/** »1 h 45 min«, kurze Dauern nur als Minuten. */
fun Duration.alsText(context: Context): String =
    toComponents { stunden, minuten, _, _ ->
        if (stunden > 0) {
            context.getString(                                              // <5>
                R.string.dauer_stunden, stunden, minuten
            )
        } else {
            context.getString(R.string.dauer_minuten, minuten)
        }
    }

// Dieselben Formate in Composables, mit dem Context der Oberfläche

@Composable
fun LocalTime.alsUhrzeit(): String =                                     // <6>
    alsUhrzeit(LocalContext.current)

@Composable
fun LocalDateTime.alsUhrzeit(): String =
    alsUhrzeit(LocalContext.current)

@Composable
fun LocalDate.alsDatum(): String =
    alsDatum(LocalContext.current)

@Composable
fun LocalDate.alsTag(): String =
    alsTag(LocalContext.current)

@Composable
fun LocalDate.alsWochentag(): String =
    alsWochentag(LocalContext.current)

@Composable
fun Duration.alsText(): String =
    alsText(LocalContext.current)
