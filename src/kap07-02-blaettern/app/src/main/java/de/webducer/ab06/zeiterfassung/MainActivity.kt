package de.webducer.ab06.zeiterfassung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeiterfassungTheme {
                ZeiterfassungApp()
            }
        }
    }
}

/** Die Bildschirme der App, jedes Ziel ein Schlüssel im Back Stack. */
sealed interface Ziel {                                                     // <1>
    data object Uebersicht : Ziel
    data class Detail(val index: Int) : Ziel                                // <2>
}

@Composable
fun ZeiterfassungApp() {
    val eintraege = remember {                                              // <3>
        beispielEintraege.toMutableStateList()
    }
    val backStack = remember {                                              // <4>
        mutableStateListOf<Ziel>(Ziel.Uebersicht)
    }

    NavDisplay(                                                             // <5>
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },                          // <6>
        entryProvider = entryProvider {                                     // <7>
            entry<Ziel.Uebersicht> {
                UebersichtScreen(
                    eintraege = eintraege,
                    onNeuerEintrag = { eintraege += it },
                    onEintragClick = { index ->
                        if (backStack.last() == Ziel.Uebersicht) {          // <8>
                            backStack += Ziel.Detail(index)
                        }
                    }
                )
            }
            entry<Ziel.Detail> { ziel ->                                    // <9>
                DetailScreen(
                    eintrag = eintraege[ziel.index],
                    onZurueck = {
                        if (backStack.size > 1) {                            // <10>
                            backStack.removeLastOrNull()
                        }
                    },
                    // Lösung zur Aufgabe: Blättern ersetzt das oberste Ziel,
                    // statt ein weiteres daraufzulegen. Zurück führt deshalb
                    // direkt zur Übersicht. Wer jeden besuchten Eintrag auf
                    // dem Rückweg noch einmal sehen will, schreibt stattdessen
                    // backStack += Ziel.Detail(...).
                    onVorheriger = if (ziel.index > 0) {
                        { backStack[backStack.lastIndex] = Ziel.Detail(ziel.index - 1) }
                    } else {
                        null
                    },
                    onNaechster = if (ziel.index < eintraege.lastIndex) {
                        { backStack[backStack.lastIndex] = Ziel.Detail(ziel.index + 1) }
                    } else {
                        null
                    }
                )
            }
        }
    )
}
