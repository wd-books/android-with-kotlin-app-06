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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.temporal.WeekFields

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ZeiterfassungApplication
        val dao = app.datenbank.zeiteintragDao()
        setContent {
            ZeiterfassungTheme {
                ZeiterfassungApp(
                    dao = dao,
                    speicher = app.erfassungsspeicher,
                    feiertage = app.feiertage,
                    einstellungen = app.einstellungen,
                    ablage = app.fotoablage
                )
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

    @Serializable
    data object Einstellungen : Ziel
    data object Statistik : Ziel
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ZeiterfassungApp(
    dao: ZeiteintragDao,
    speicher: Erfassungsspeicher,
    feiertage: FeiertagRepository,
    einstellungen: Einstellungsspeicher,
    ablage: Fotoablage
) {
    var tag by rememberSaveable { mutableStateOf(LocalDate.now()) }
    val abfrage = remember(tag) {
        dao.zwischen(tag.atStartOfDay(), tag.plusDays(1).atStartOfDay())
    }
    val eintraege by abfrage.collectAsStateWithLifecycle(emptyList())
    val laufend by speicher.laufend
        .collectAsStateWithLifecycle(null)
    val bundesland by einstellungen.bundesland
        .collectAsStateWithLifecycle(null)
    val fotogroesse by einstellungen.fotogroesse
        .collectAsStateWithLifecycle(Fotogroesse.MITTEL)
    val sprache =                                                           // <1>
        feiertagssprache(LocalLocale.current.platformLocale)
    val feiertag by remember(tag, bundesland, sprache) {
        bundesland?.let { feiertage.am(tag, it, sprache) } ?: flowOf(null)
    }.collectAsStateWithLifecycle(null)
    var ladeFehler by remember { mutableStateOf(false) }
    var versuch by remember { mutableIntStateOf(0) }
    LaunchedEffect(tag.year, bundesland, sprache, versuch) {
        val land = bundesland ?: return@LaunchedEffect
        ladeFehler = !feiertage.laden(tag.year, land, sprache)
    }
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(Ziel.Uebersicht)
    val context = LocalContext.current
    val erlaubnis = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { erteilt -> if (erteilt) Erinnerung.planen(context) }

    // Beginnt eine Erfassung und plant die Erinnerung.
    fun starten(taetigkeit: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            erlaubnis.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Erinnerung.planen(context)
        }
        val erfassung = LaufendeErfassung(taetigkeit, aktuelleMinute())
        scope.launch { speicher.starten(erfassung) }
    }

    // Macht aus der laufenden Erfassung einen Eintrag.
    fun stoppen() {
        val erfassung = laufend ?: return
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
                                text = stringResource(R.string.detail_platzhalter),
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
                    laufend = laufend,
                    onStart = { taetigkeit -> starten(taetigkeit) },
                    onStopp = { stoppen() },
                    onNachtragen = {
                        while (backStack.size > 1) backStack.removeLastOrNull()
                        backStack += Ziel.Nachtragen
                    },
                    onEintragClick = { id ->
                        while (backStack.size > 1) backStack.removeLastOrNull()
                        backStack += Ziel.Detail(id)
                    },
                    feiertag = feiertag?.name,
                    ladeFehler = ladeFehler,
                    onErneutLaden = {
                        ladeFehler = false
                        versuch++
                    },
                    onEinstellungen = {
                        while (backStack.size > 1) backStack.removeLastOrNull()
                        backStack += Ziel.Einstellungen
                    },
                    onStatistik = {
                        while (backStack.size > 1) backStack.removeLastOrNull()
                        backStack += Ziel.Statistik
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
                    foto = eintrag.foto?.let { ablage.datei(it) },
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
                    ablage = ablage,
                    fotogroesse = fotogroesse,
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
                    ablage = ablage,
                    fotogroesse = fotogroesse,
                    onSpeichern = { neu ->
                        schliesse(ziel)
                        tag = neu.von.toLocalDate()
                        scope.launch { dao.einfuegen(neu) }
                    },
                    onAbbrechen = { schliesse(ziel) }
                )
            }
            entry<Ziel.Einstellungen>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { ziel ->
                val zurueck = { schliesse(ziel) }
                EinstellungenScreen(
                    bundesland = bundesland,
                    onBundeslandChange = { land ->
                        scope.launch { einstellungen.bundeslandWaehlen(land) }
                    },
                    fotogroesse = fotogroesse,
                    onFotogroesseChange = { groesse ->
                        scope.launch {
                            einstellungen.fotogroesseWaehlen(groesse)
                        }
                    },
                    onZurueck = if (nebeneinander) null else zurueck
                )
            }
            entry<Ziel.Statistik>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) {
                val heute = LocalDate.now()
                val woche by remember {
                    dao.seit(heute.minusWeeks(1).atStartOfDay())            // <1>
                }.collectAsStateWithLifecycle(emptyList())
                val wochenbeginn = WeekFields
                    .of(LocalLocale.current.platformLocale)                 // <2>
                    .firstDayOfWeek
                StatistikScreen(
                    statistik = wochenstatistik(                             // <3>
                        heute, woche, wochenbeginn
                    ),
                    onZurueck = if (nebeneinander) null else {
                        { schliesse(Ziel.Statistik) }
                    }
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
