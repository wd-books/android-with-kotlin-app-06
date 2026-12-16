package de.webducer.ab06.zeiterfassung

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.previousOrSame
import kotlin.time.Duration

/** Die sieben Tage einer Woche, zusammengefasst. */
data class Wochenstatistik(
    val tage: List<Pair<LocalDate, Duration>>,
    val taetigkeiten: List<Pair<String, Duration>>,
    val werktage: Duration,
    val wochenende: Duration
) {
    val gesamt: Duration
        get() = werktage + wochenende
}

private val WOCHENENDE = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

/**
 * Die Statistik der Woche, in der tag liegt. Die Woche beginnt am
 * Wochentag wochenbeginn. Ein Eintrag zählt zu dem Tag, an dem er
 * beginnt, auch wenn er über Mitternacht reicht.
 */
fun wochenstatistik(
    tag: LocalDate,
    eintraege: List<Zeiteintrag>,
    wochenbeginn: DayOfWeek
): Wochenstatistik {
    val ersterTag = tag.with(previousOrSame(wochenbeginn))                  // <1>
    val woche = (0L..6L).map { ersterTag.plusDays(it) }                     // <2>
    val inWoche =                                                           // <3>
        eintraege.filter { it.von.toLocalDate() in woche }
    val jeTag = inWoche.groupBy { it.von.toLocalDate() }                    // <4>
    val (wochenende, werktage) = inWoche.partition {                        // <5>
        it.von.dayOfWeek in WOCHENENDE
    }
    return Wochenstatistik(
        tage = woche.map { datum ->                                         // <6>
            datum to jeTag[datum].orEmpty().summe()
        },
        taetigkeiten = inWoche
            .groupBy { it.taetigkeit }
            .map { (taetigkeit, gruppe) -> taetigkeit to gruppe.summe() }
            .sortedByDescending { it.second },
        werktage = werktage.summe(),
        wochenende = wochenende.summe()
    )
}

/** Die Dauer aller Einträge zusammen, für eine leere Liste null. */
private fun List<Zeiteintrag>.summe(): Duration =
    map { it.dauer }
        .fold(Duration.ZERO) { summe, dauer -> summe + dauer }              // <7>
