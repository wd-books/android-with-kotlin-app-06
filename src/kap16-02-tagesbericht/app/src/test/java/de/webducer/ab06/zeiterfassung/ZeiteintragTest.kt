package de.webducer.ab06.zeiterfassung

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class ZeiteintragTest {
    private val tag = LocalDate.of(2026, 9, 28)                             // <1>

    @Test                                                                   // <2>
    fun `Dauer innerhalb eines Tages`() {
        val eintrag = Zeiteintrag(                                          // <3>
            "Kundengespräch", tag.atTime(9, 0), tag.atTime(10, 30)
        )

        val dauer = eintrag.dauer                                           // <4>

        assertEquals(90.minutes, dauer)                                     // <5>
    }

    @Test
    fun `Dauer über Mitternacht`() {
        val eintrag = Zeiteintrag(
            "Nachtschicht", tag.atTime(22, 0), tag.plusDays(1).atTime(2, 0)
        )

        assertEquals(4.hours, eintrag.dauer)
    }

    @Test
    fun `kurze Dauer nur in Minuten`() {
        assertEquals("45 min", 45.minutes.alsText())
    }

    @Test
    fun `lange Dauer mit Stunden und Minuten`() {
        assertEquals("1 h 30 min", 90.minutes.alsText())
        assertEquals("4 h 0 min", 4.hours.alsText())
    }
}
