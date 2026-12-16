package de.webducer.ab06.zeiterfassung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ZeiterfassungApplication
        val dao = app.datenbank.zeiteintragDao()
        setContent {
            ZeiterfassungTheme {
                ZeiterfassungApp(dao)
            }
        }
    }
}

/** Die Bildschirme der App, jedes Ziel ein Schlüssel im Back Stack. */
@Serializable
sealed interface Ziel : NavKey {
    @Serializable
    data object Uebersicht : Ziel

    @Serializable
    data class Detail(val id: Long) : Ziel

    @Serializable
    data class Bearbeiten(val id: Long) : Ziel                              // <1>

    @Serializable
    data object Nachtragen : Ziel
}

@Composable
fun ZeiterfassungApp(dao: ZeiteintragDao) {
    var tag by rememberSaveable {                                           // <2>
        mutableStateOf(LocalDate.now())
    }
    val abfrage = remember(tag) {                                           // <3>
        dao.zwischen(tag.atStartOfDay(), tag.plusDays(1).atStartOfDay())
    }
    val eintraege by abfrage.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(Ziel.Uebersicht)

    // Schließt ziel -- aber nur, wenn es gerade oben liegt.
    fun schliesse(ziel: Ziel) {                                             // <4>
        if (backStack.last() == ziel) backStack.removeLastOrNull()
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Ziel.Uebersicht> {
                UebersichtScreen(
                    eintraege = eintraege,
                    tag = tag,
                    onTagChange = { tag = it },
                    onNeuerEintrag = { eintrag ->
                        scope.launch { dao.einfuegen(eintrag) }
                    },
                    onNachtragen = {
                        if (backStack.last() == Ziel.Uebersicht) {
                            backStack += Ziel.Nachtragen
                        }
                    },
                    onEintragClick = { id ->
                        if (backStack.last() == Ziel.Uebersicht) {
                            backStack += Ziel.Detail(id)
                        }
                    }
                )
            }
            entry<Ziel.Detail> { ziel ->
                val eintrag = eintraege.find { it.id == ziel.id }
                    ?: return@entry
                DetailScreen(
                    eintrag = eintrag,
                    onZurueck = { schliesse(ziel) },
                    onBearbeiten = {
                        if (backStack.last() == ziel) {                     // <5>
                            backStack += Ziel.Bearbeiten(ziel.id)
                        }
                    },
                    onLoeschen = {
                        schliesse(ziel)                                     // <6>
                        scope.launch { dao.loeschen(eintrag) }
                    }
                )
            }
            entry<Ziel.Bearbeiten> { ziel ->
                val eintrag = eintraege.find { it.id == ziel.id }
                    ?: return@entry
                BearbeitenScreen(
                    eintrag = eintrag,
                    onSpeichern = { geaendert ->
                        schliesse(ziel)
                        tag = geaendert.von.toLocalDate()                   // <7>
                        scope.launch { dao.aendern(geaendert) }
                    },
                    onAbbrechen = { schliesse(ziel) }
                )
            }
            entry<Ziel.Nachtragen> { ziel ->
                val bis = tag.atTime(aktuelleMinute().toLocalTime())        // <8>
                BearbeitenScreen(
                    eintrag = Zeiteintrag("", bis.minusHours(1), bis),
                    onSpeichern = { neu ->
                        schliesse(ziel)
                        tag = neu.von.toLocalDate()
                        scope.launch { dao.einfuegen(neu) }                 // <9>
                    },
                    onAbbrechen = { schliesse(ziel) }
                )
            }
        }
    )
}
