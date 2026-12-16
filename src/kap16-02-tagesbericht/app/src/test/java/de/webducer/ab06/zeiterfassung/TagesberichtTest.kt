package de.webducer.ab06.zeiterfassung

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Lösung zur Aufgabe: der Tagesbericht mit festem Tag. */
class TagesberichtTest {
    private val tag = LocalDate.of(2026, 9, 28)

    @Test
    fun `Bericht mit zwei Einträgen`() {
        val eintraege = listOf(
            Zeiteintrag(
                "Kundengespräch", tag.atTime(9, 0), tag.atTime(10, 30)
            ),
            Zeiteintrag(
                "Angebot schreiben", tag.atTime(10, 45), tag.atTime(12, 0)
            )
        )

        val bericht = tagesbericht(tag, eintraege)

        assertEquals(
            "Zeiterfassung, Montag, 28. September 2026\n\n" +
                "09:00 bis 10:30  Kundengespräch (1 h 30 min)\n" +
                "10:45 bis 12:00  Angebot schreiben (1 h 15 min)\n\n" +
                "Gesamt: 2 h 45 min",
            bericht
        )
    }
}
