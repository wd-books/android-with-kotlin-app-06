package de.webducer.ab06.zeiterfassung

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
                ZeiterfassungApp(dao, app.erfassungsspeicher)               // <1>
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
    data class Bearbeiten(val id: Long) : Ziel

    @Serializable
    data object Nachtragen : Ziel
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ZeiterfassungApp(
    dao: ZeiteintragDao,
    speicher: Erfassungsspeicher                                            // <2>
) {
    var tag by rememberSaveable { mutableStateOf(LocalDate.now()) }
    val abfrage = remember(tag) {
        dao.zwischen(tag.atStartOfDay(), tag.plusDays(1).atStartOfDay())
    }
    val eintraege by abfrage.collectAsStateWithLifecycle(emptyList())
    val laufend by speicher.laufend                                         // <3>
        .collectAsStateWithLifecycle(null)
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(Ziel.Uebersicht)
    val context = LocalContext.current
    val erlaubnis = rememberLauncherForActivityResult(                      // <4>
        ActivityResultContracts.RequestPermission()
    ) { erteilt -> if (erteilt) Erinnerung.planen(context) }

    // Beginnt eine Erfassung und plant die Erinnerung.
    fun starten(taetigkeit: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {        // <5>
            erlaubnis.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Erinnerung.planen(context)
        }
        val erfassung = LaufendeErfassung(taetigkeit, aktuelleMinute())
        scope.launch { speicher.starten(erfassung) }                        // <6>
    }

    // Macht aus der laufenden Erfassung einen Eintrag.
    fun stoppen() {
        val erfassung = laufend ?: return                                   // <7>
        val eintrag = Zeiteintrag(
            taetigkeit = erfassung.taetigkeit,
            von = erfassung.seit,
            bis = aktuelleMinute()
        )
        scope.launch {
            dao.einfuegen(eintrag)
            speicher.beenden()
        }
        Erinnerung.streichen(context)
    }

    val fenster = currentWindowAdaptiveInfoV2()
    val anordnung = calculatePaneScaffoldDirective(fenster)
        .ohneAutoFokus()
    val nebeneinander = anordnung.maxHorizontalPartitions > 1
    val listeUndDetail = rememberListDetailSceneStrategy<NavKey>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = anordnung
    )

    // Schließt ziel -- aber nur, wenn es gerade oben liegt.
    fun schliesse(ziel: Ziel) {
        if (backStack.last() == ziel) backStack.removeLastOrNull()
    }

    NavDisplay(
        backStack = backStack,
        modifier = Modifier.background(
            MaterialTheme.colorScheme.background
        ),
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(listeUndDetail),
        entryProvider = entryProvider {
            entry<Ziel.Uebersicht>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Wähle links einen Eintrag.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            ) {
                UebersichtScreen(
                    eintraege = eintraege,
                    tag = tag,
                    onTagChange = { tag = it },
                    laufend = laufend,                                      // <8>
                    onStart = { taetigkeit -> starten(taetigkeit) },
                    onStopp = { stoppen() },
                    onNachtragen = {
                        while (backStack.size > 1) backStack.removeLastOrNull()
                        backStack += Ziel.Nachtragen
                    },
                    onEintragClick = { id ->
                        while (backStack.size > 1) backStack.removeLastOrNull()
                        backStack += Ziel.Detail(id)
                    }
                )
            }
            entry<Ziel.Detail>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { ziel ->
                val eintrag = eintraege.find { it.id == ziel.id }
                    ?: return@entry
                val zurueck = { schliesse(ziel) }
                DetailScreen(
                    eintrag = eintrag,
                    onZurueck = if (nebeneinander) null else zurueck,
                    onBearbeiten = {
                        if (backStack.last() == ziel) {
                            backStack += Ziel.Bearbeiten(ziel.id)
                        }
                    },
                    onLoeschen = {
                        schliesse(ziel)
                        scope.launch { dao.loeschen(eintrag) }
                    }
                )
            }
            entry<Ziel.Bearbeiten>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { ziel ->
                val eintrag = eintraege.find { it.id == ziel.id }
                    ?: return@entry
                BearbeitenScreen(
                    eintrag = eintrag,
                    onSpeichern = { geaendert ->
                        schliesse(ziel)
                        tag = geaendert.von.toLocalDate()
                        scope.launch { dao.aendern(geaendert) }
                    },
                    onAbbrechen = { schliesse(ziel) }
                )
            }
            entry<Ziel.Nachtragen>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { ziel ->
                val bis = tag.atTime(aktuelleMinute().toLocalTime())
                BearbeitenScreen(
                    eintrag = Zeiteintrag("", bis.minusHours(1), bis),
                    onSpeichern = { neu ->
                        schliesse(ziel)
                        tag = neu.von.toLocalDate()
                        scope.launch { dao.einfuegen(neu) }
                    },
                    onAbbrechen = { schliesse(ziel) }
                )
            }
        }
    )
}

/**
 * Dieselbe Anordnung, nur ohne automatischen Fokus. Sonst schiebt die
 * Anordnung den Fokus in die Liste, er landet im Eingabefeld, und auf
 * dem Tablet geht die Bildschirmtastatur auf.
 */
private fun PaneScaffoldDirective.ohneAutoFokus() =
    PaneScaffoldDirective(
        maxHorizontalPartitions = maxHorizontalPartitions,
        horizontalPartitionSpacerSize = horizontalPartitionSpacerSize,
        maxVerticalPartitions = maxVerticalPartitions,
        verticalPartitionSpacerSize = verticalPartitionSpacerSize,
        defaultPanePreferredWidth = defaultPanePreferredWidth,
        defaultPanePreferredHeight = defaultPanePreferredHeight,
        excludedBounds = excludedBounds,
        shouldAutoFocusCurrentDestination = false
    )
