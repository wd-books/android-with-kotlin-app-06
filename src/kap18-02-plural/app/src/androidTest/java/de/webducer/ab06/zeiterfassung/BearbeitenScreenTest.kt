package de.webducer.ab06.zeiterfassung

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class BearbeitenScreenTest {
    @get:Rule
    val regel = createComposeRule()

    private val context = InstrumentationRegistry                          // <1>
        .getInstrumentation().targetContext
    private val taetigkeit =                                                // <2>
        context.getString(R.string.taetigkeit)
    private val speichern =
        context.getString(R.string.speichern)

    private val tag = LocalDate.of(2026, 9, 28)
    private val eintrag = Zeiteintrag(
        "Kundengespräch", tag.atTime(9, 0), tag.atTime(10, 30), id = 7
    )

    @Test
    fun `ohne Tätigkeit ist Speichern gesperrt`() {
        regel.setContent {
            ZeiterfassungTheme {
                BearbeitenScreen(eintrag, onSpeichern = {}, onAbbrechen = {})
            }
        }

        regel.onNodeWithText(taetigkeit).performTextClearance()

        regel.onNodeWithText(speichern).assertIsNotEnabled()
    }

    @Test
    fun `Speichern liefert den geänderten Eintrag`() {
        var gespeichert: Zeiteintrag? = null
        regel.setContent {
            ZeiterfassungTheme {
                BearbeitenScreen(
                    eintrag,
                    onSpeichern = { gespeichert = it },
                    onAbbrechen = {}
                )
            }
        }

        regel.onNodeWithText(taetigkeit).performTextReplacement("Angebot")
        regel.onNodeWithText(speichern).performClick()

        assertEquals("Angebot", gespeichert?.taetigkeit)
        assertEquals(7L, gespeichert?.id)
    }

    @Test
    fun `ohne Tätigkeit meldet das Feld einen Fehler`() {
        regel.setContent {
            ZeiterfassungTheme {
                BearbeitenScreen(eintrag, onSpeichern = {}, onAbbrechen = {})
            }
        }
        val feld = regel.onNodeWithText(taetigkeit)
        val fehler = SemanticsProperties.Error

        feld.assert(SemanticsMatcher.keyNotDefined(fehler))
        feld.performTextClearance()

        feld.assert(SemanticsMatcher.keyIsDefined(fehler))
    }
}
