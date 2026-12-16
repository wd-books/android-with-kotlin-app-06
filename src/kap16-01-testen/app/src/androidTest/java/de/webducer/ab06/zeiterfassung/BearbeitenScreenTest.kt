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
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class BearbeitenScreenTest {
    @get:Rule
    val regel = createComposeRule()                                         // <1>

    private val tag = LocalDate.of(2026, 9, 28)
    private val eintrag = Zeiteintrag(
        "Kundengespräch", tag.atTime(9, 0), tag.atTime(10, 30), id = 7
    )

    @Test
    fun `ohne Tätigkeit ist Speichern gesperrt`() {
        regel.setContent {                                                  // <2>
            ZeiterfassungTheme {
                BearbeitenScreen(eintrag, onSpeichern = {}, onAbbrechen = {})
            }
        }

        regel.onNodeWithText("Tätigkeit").performTextClearance()            // <3>

        regel.onNodeWithText("Speichern").assertIsNotEnabled()              // <4>
    }

    @Test
    fun `Speichern liefert den geänderten Eintrag`() {
        var gespeichert: Zeiteintrag? = null                                // <5>
        regel.setContent {
            ZeiterfassungTheme {
                BearbeitenScreen(
                    eintrag,
                    onSpeichern = { gespeichert = it },
                    onAbbrechen = {}
                )
            }
        }

        regel.onNodeWithText("Tätigkeit").performTextReplacement("Angebot")
        regel.onNodeWithText("Speichern").performClick()

        assertEquals("Angebot", gespeichert?.taetigkeit)                    // <6>
        assertEquals(7L, gespeichert?.id)
    }

    @Test
    fun `ohne Tätigkeit meldet das Feld einen Fehler`() {
        regel.setContent {
            ZeiterfassungTheme {
                BearbeitenScreen(eintrag, onSpeichern = {}, onAbbrechen = {})
            }
        }
        val feld = regel.onNodeWithText("Tätigkeit")
        val fehler = SemanticsProperties.Error                              // <7>

        feld.assert(SemanticsMatcher.keyNotDefined(fehler))                 // <8>
        feld.performTextClearance()

        feld.assert(SemanticsMatcher.keyIsDefined(fehler))
    }
}
