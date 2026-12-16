package de.webducer.ab06.zeiterfassung

import android.content.Context
import android.content.res.Configuration
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.Locale
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class FormateTest {
    private val context = InstrumentationRegistry
        .getInstrumentation().targetContext

    /** Derselbe Context, nur in einer festen Sprache. */
    private fun inSprache(sprache: Locale): Context {
        val konfiguration = Configuration(context.resources.configuration)
        konfiguration.setLocale(sprache)                                    // <1>
        return context.createConfigurationContext(konfiguration)
    }

    private val deutsch = inSprache(Locale.GERMANY)
    private val englisch = inSprache(Locale.US)
    private val tag = LocalDate.of(2026, 9, 30)

    @Test
    fun `kurze Dauer nur in Minuten`() {
        assertEquals("45 min", 45.minutes.alsText(deutsch))
    }

    @Test
    fun `lange Dauer mit Stunden und Minuten`() {
        assertEquals("1 h 30 min", 90.minutes.alsText(deutsch))
        assertEquals("4 h 0 min", 4.hours.alsText(deutsch))
    }

    @Test
    fun `Datum auf Deutsch und auf Englisch`() {
        assertEquals(                                                        // <2>
            "Mittwoch, 30. September 2026", tag.alsDatum(deutsch)
        )
        assertEquals(
            "Wednesday, September 30, 2026", tag.alsDatum(englisch)
        )
    }

    @Test
    fun `kurzes Datum in der Reihenfolge der Sprache`() {
        assertEquals("Mi., 30. September", tag.alsTag(deutsch))
        assertEquals("Wed, September 30", tag.alsTag(englisch))
    }
}
