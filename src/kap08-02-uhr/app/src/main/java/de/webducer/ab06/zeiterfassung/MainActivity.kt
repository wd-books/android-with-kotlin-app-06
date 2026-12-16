package de.webducer.ab06.zeiterfassung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
        val app = application as ZeiterfassungApplication                  // <1>
        val dao = app.datenbank.zeiteintragDao()
        setContent {
            ZeiterfassungTheme {
                ZeiterfassungApp(dao)
            }
        }
    }
}

/** Die Bildschirme der App, jedes Ziel ein Schlüssel im Back Stack. */
@Serializable                                                               // <2>
sealed interface Ziel : NavKey {
    @Serializable
    data object Uebersicht : Ziel

    @Serializable
    data class Detail(val id: Long) : Ziel                                  // <3>
}

@Composable
fun ZeiterfassungApp(dao: ZeiteintragDao) {
    val abfrage = remember {                                                // <4>
        dao.seit(LocalDate.now().atStartOfDay())
    }
    val eintraege by abfrage                                                // <5>
        .collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()                                    // <6>
    val backStack = rememberNavBackStack(Ziel.Uebersicht)                   // <7>

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Ziel.Uebersicht> {
                UebersichtScreen(
                    eintraege = eintraege,
                    onNeuerEintrag = { eintrag ->
                        scope.launch { dao.einfuegen(eintrag) }             // <8>
                    },
                    onEintragClick = { id ->
                        if (backStack.last() == Ziel.Uebersicht) {
                            backStack += Ziel.Detail(id)
                        }
                    }
                )
            }
            entry<Ziel.Detail> { ziel ->
                val eintrag = eintraege.find { it.id == ziel.id }           // <9>
                    ?: return@entry
                DetailScreen(
                    eintrag = eintrag,
                    onZurueck = {
                        if (backStack.size > 1) backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}
