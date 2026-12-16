package de.webducer.ab06.zeiterfassung

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * Ein abgeschlossener Zeiteintrag.
 *
 * von und bis tragen Datum *und* Uhrzeit. Nur mit dem Datum lässt sich
 * eine Dauer über Mitternacht hinweg richtig rechnen: 22:00 bis 02:00
 * sind vier Stunden, nicht minus zwanzig.
 *
 * Die Werte sind in diesem Kapitel noch fest verdrahtet -- eingeben
 * lassen wir sie erst, wenn die App Zustand halten kann.
 */
data class Zeiteintrag(
    val taetigkeit: String,
    val von: LocalDateTime,
    val bis: LocalDateTime
) {
    /** Ergibt sich aus von und bis -- deshalb kein eigenes Feld. */
    val dauer: Duration
        get() = ChronoUnit.MINUTES.between(von, bis).minutes
}

private val UHRZEIT_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm")

/** Formatiert den Uhrzeit-Anteil als »09:00«. */
fun LocalDateTime.alsUhrzeit(): String = format(UHRZEIT_FORMAT)

/** Die aktuelle Uhrzeit ohne Sekunden, so wie die Uhr sie anzeigt. */
fun aktuelleMinute(): LocalDateTime =
    LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)

private val DATUM_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d. MMMM yyyy", Locale.GERMAN)

/** Formatiert den Datums-Anteil als »Mittwoch, 23. September 2026«. */
fun LocalDateTime.alsDatum(): String = format(DATUM_FORMAT)

/** Eine Dauer als »1 h 45 min«, kurze Dauern nur als Minuten. */
fun Duration.alsText(): String =
    toComponents { stunden, minuten, _, _ ->
        if (stunden > 0) "$stunden h $minuten min" else "$minuten min"
    }
