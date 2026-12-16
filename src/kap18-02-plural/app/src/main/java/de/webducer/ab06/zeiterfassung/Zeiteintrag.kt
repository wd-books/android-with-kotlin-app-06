package de.webducer.ab06.zeiterfassung

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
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

/** Die aktuelle Uhrzeit ohne Sekunden, so wie die Uhr sie anzeigt. */
fun aktuelleMinute(): LocalDateTime =
    LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)
