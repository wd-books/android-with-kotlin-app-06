package de.webducer.ab06.zeiterfassung

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * Ein abgeschlossener Zeiteintrag -- zugleich eine Zeile der Tabelle
 * zeiteintrag in der Datenbank.
 *
 * von und bis tragen Datum *und* Uhrzeit. Nur mit dem Datum lässt sich
 * eine Dauer über Mitternacht hinweg richtig rechnen: 22:00 bis 02:00
 * sind vier Stunden, nicht minus zwanzig.
 */
@Entity(tableName = "zeiteintrag")
data class Zeiteintrag(
    val taetigkeit: String,
    val von: LocalDateTime,
    val bis: LocalDateTime,
    val foto: String? = null,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
) {
    /** Ergibt sich aus von und bis -- deshalb weder Feld noch Spalte. */
    val dauer: Duration
        get() = ChronoUnit.MINUTES.between(von, bis).minutes

    /**
     * Derselbe Eintrag mit neuer Tätigkeit, neuem Tag, neuen Uhrzeiten.
     * Liegt das Ende vor dem Beginn, endet er erst am nächsten Tag.
     */
    fun mitZeiten(                                                          // <1>
        taetigkeit: String,
        tag: LocalDate,                                                     // <2>
        beginn: LocalTime,
        ende: LocalTime
    ): Zeiteintrag {
        val folgetag = ende < beginn
        return copy(                                                        // <3>
            taetigkeit = taetigkeit.trim(),
            von = tag.atTime(beginn),
            bis = tag.plusDays(if (folgetag) 1 else 0).atTime(ende)
        )
    }
}

private val UHRZEIT_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm")

/** Formatiert den Uhrzeit-Anteil als »09:00«. */
fun LocalDateTime.alsUhrzeit(): String = format(UHRZEIT_FORMAT)

/** Die aktuelle Uhrzeit ohne Sekunden, so wie die Uhr sie anzeigt. */
fun aktuelleMinute(): LocalDateTime =
    LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)

/** Dasselbe für eine Uhrzeit ohne Datum. */
fun LocalTime.alsUhrzeit(): String = format(UHRZEIT_FORMAT)

private val DATUM_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d. MMMM yyyy", Locale.GERMAN)

/** Formatiert den Datums-Anteil als »Mittwoch, 23. September 2026«. */
fun LocalDateTime.alsDatum(): String = format(DATUM_FORMAT)

/** Dasselbe für ein Datum ohne Uhrzeit. */
fun LocalDate.alsDatum(): String = format(DATUM_FORMAT)

private val TAG_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE, d. MMMM", Locale.GERMAN)

/** Ein Datum kurz als »Di., 29. September«, für die Kopfzeile. */
fun LocalDate.alsTag(): String = format(TAG_FORMAT)

/** Eine Dauer als »1 h 45 min«, kurze Dauern nur als Minuten. */
fun Duration.alsText(): String =
    toComponents { stunden, minuten, _, _ ->
        if (stunden > 0) "$stunden h $minuten min" else "$minuten min"
    }
