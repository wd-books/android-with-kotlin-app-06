package de.webducer.ab06.zeiterfassung

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import kotlin.time.Duration.Companion.hours

class MitZeitenTest {
    private val tag = LocalDate.of(2026, 9, 28)
    private val eintrag = Zeiteintrag(
        "Kundengespräch", tag.atTime(9, 0), tag.atTime(10, 30), id = 7
    )

    @Test
    fun `Ende nach Beginn bleibt am selben Tag`() {
        val neu = eintrag.mitZeiten(
            "Kundengespräch", tag, LocalTime.of(9, 15), LocalTime.of(11, 0)
        )

        assertEquals(tag.atTime(9, 15), neu.von)
        assertEquals(tag.atTime(11, 0), neu.bis)
    }

    @Test
    fun `ein anderer Tag verschiebt Beginn und Ende`() {
        val gestern = tag.minusDays(1)
        val neu = eintrag.mitZeiten(
            "Kundengespräch", gestern,
            LocalTime.of(9, 0), LocalTime.of(10, 30)
        )

        assertEquals(gestern.atTime(9, 0), neu.von)
        assertEquals(gestern.atTime(10, 30), neu.bis)
    }

    @Test
    fun `Ende vor Beginn endet am nächsten Tag`() {
        val neu = eintrag.mitZeiten(
            "Nachtschicht", tag, LocalTime.of(22, 0), LocalTime.of(2, 0)
        )

        assertEquals(tag.plusDays(1).atTime(2, 0), neu.bis)
        assertEquals(4.hours, neu.dauer)
    }

    @Test
    fun `Leerzeichen um die Tätigkeit fallen weg`() {
        val neu = eintrag.mitZeiten(
            "  Angebot  ", tag, LocalTime.of(9, 0), LocalTime.of(10, 30)
        )

        assertEquals("Angebot", neu.taetigkeit)
    }

    @Test
    fun `die Kennung bleibt erhalten`() {
        val neu = eintrag.mitZeiten(
            "Angebot", tag, LocalTime.of(9, 0), LocalTime.of(10, 30)
        )

        assertEquals(7L, neu.id)
    }
}
