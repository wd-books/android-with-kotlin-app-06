package de.webducer.ab06.zeiterfassung

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

class WochenstatistikTest {
    private val montag = LocalDate.of(2026, 9, 28)
    private val sonntag = montag.plusDays(6)
    private val wochenbeginn = DayOfWeek.MONDAY                             // <1>

    private fun eintrag(
        taetigkeit: String,
        von: LocalDateTime,
        stunden: Long
    ) = Zeiteintrag(taetigkeit, von, von.plusHours(stunden))                // <2>

    @Test
    fun `die Woche kann am Montag beginnen`() {
        val statistik = wochenstatistik(sonntag, emptyList(), wochenbeginn)

        assertEquals(7, statistik.tage.size)
        assertEquals(montag, statistik.tage.first().first)                  // <3>
    }

    @Test
    fun `die Woche kann am Sonntag beginnen`() {
        val statistik =
            wochenstatistik(montag, emptyList(), DayOfWeek.SUNDAY)

        assertEquals(7, statistik.tage.size)
        assertEquals(montag.minusDays(1), statistik.tage.first().first)
    }

    @Test
    fun `eine leere Woche ergibt null`() {
        val statistik = wochenstatistik(montag, emptyList(), wochenbeginn)

        assertEquals(Duration.ZERO, statistik.gesamt)
        assertEquals(
            emptyList<Pair<String, Duration>>(),
            statistik.taetigkeiten
        )
    }

    @Test
    fun `Einträge anderer Wochen zählen nicht`() {
        val eintraege = listOf(
            eintrag("Vorwoche", montag.minusDays(1).atTime(9, 0), 2),
            eintrag("Folgewoche", sonntag.plusDays(1).atTime(9, 0), 2)
        )

        val statistik = wochenstatistik(montag, eintraege, wochenbeginn)

        assertEquals(Duration.ZERO, statistik.gesamt)
    }

    @Test
    fun `ein Eintrag zählt zum Tag seines Beginns`() {
        val nacht = eintrag("Nachtschicht", sonntag.atTime(22, 0), 4)

        val statistik =
            wochenstatistik(montag, listOf(nacht), wochenbeginn)

        assertEquals(sonntag to 4.hours, statistik.tage.last())             // <4>
    }

    @Test
    fun `Tätigkeiten stehen nach Dauer sortiert`() {
        val eintraege = listOf(
            eintrag("Angebot schreiben", montag.atTime(9, 0), 1),
            eintrag("Kundengespräch", montag.atTime(10, 0), 2),
            eintrag("Angebot schreiben", montag.plusDays(1).atTime(9, 0), 2)
        )

        val statistik = wochenstatistik(montag, eintraege, wochenbeginn)

        assertEquals(
            listOf(
                "Angebot schreiben" to 3.hours,
                "Kundengespräch" to 2.hours
            ),
            statistik.taetigkeiten
        )
    }

    @Test
    fun `das Wochenende zählt getrennt`() {
        val eintraege = listOf(
            eintrag("Angebot schreiben", montag.atTime(9, 0), 3),
            eintrag("Buchhaltung", sonntag.minusDays(1).atTime(10, 0), 2)
        )

        val statistik = wochenstatistik(montag, eintraege, wochenbeginn)

        assertEquals(3.hours, statistik.werktage)
        assertEquals(2.hours, statistik.wochenende)
        assertEquals(5.hours, statistik.gesamt)
    }
}
