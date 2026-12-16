package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

@Composable
fun UebersichtScreen(
    eintraege: List<Zeiteintrag>,
    onNeuerEintrag: (Zeiteintrag) -> Unit,
    onEintragClick: (Long) -> Unit,                                         // <1>
    modifier: Modifier = Modifier
) {
    var taetigkeit by rememberSaveable { mutableStateOf("") }
    var laufendSeit by rememberSaveable {
        mutableStateOf<LocalDateTime?>(null)
    }

    Scaffold(modifier = modifier) { innerPadding ->
        LazyColumn(                                                         // <2>
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {                                                          // <3>
                Kopfzeile(
                    datum = "Heute",
                    gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }.minutes
                )
            }
            item {
                Erfassung(
                    taetigkeit = taetigkeit,
                    laufendSeit = laufendSeit,
                    onTaetigkeitChange = { taetigkeit = it },
                    onStart = { laufendSeit = aktuelleMinute() },
                    onStopp = {
                        val start = laufendSeit ?: return@Erfassung
                        onNeuerEintrag(
                            Zeiteintrag(
                                taetigkeit = taetigkeit.ifBlank { "Ohne Titel" },
                                von = start,
                                bis = aktuelleMinute()
                            )
                        )
                        laufendSeit = null
                        taetigkeit = ""
                    }
                )
            }
            item { HorizontalDivider() }
            if (eintraege.isEmpty()) {                                      // <4>
                item {
                    Text(
                        text = "Noch nichts erfasst. " +
                            "Starte oben deine erste Tätigkeit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(eintraege, key = { it.id }) { eintrag ->                  // <5>
                EintragKarte(
                    eintrag = eintrag,
                    onClick = { onEintragClick(eintrag.id) }
                )
            }
        }
    }
}

@Composable
fun Erfassung(
    taetigkeit: String,
    laufendSeit: LocalDateTime?,
    onTaetigkeitChange: (String) -> Unit,
    onStart: () -> Unit,
    onStopp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val laeuft = laufendSeit != null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = taetigkeit,
            onValueChange = onTaetigkeitChange,
            label = { Text("Woran arbeitest du?") },
            singleLine = true,
            enabled = !laeuft,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = if (laeuft) onStopp else onStart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (laeuft) "Stoppen" else "Starten")
        }
        // Lösung zur Aufgabe: nur zeigen, solange etwas läuft. Verlässt
        // Laufzeit die Composition, endet auch ihre Coroutine.
        if (laufendSeit != null) {
            Laufzeit(seit = laufendSeit)
        }
    }
}

/** Zählt jede Sekunde weiter, solange sie angezeigt wird. */
@Composable
fun Laufzeit(seit: LocalDateTime, modifier: Modifier = Modifier) {
    var jetzt by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(seit) {
        while (true) {
            jetzt = LocalDateTime.now()
            delay(1.seconds)
        }
    }
    val vergangen = ChronoUnit.SECONDS.between(seit, jetzt).seconds
    Text(
        text = "läuft seit ${seit.alsUhrzeit()} · ${vergangen.alsStoppuhr()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/** Formatiert eine Dauer als »12:05« (Minuten:Sekunden), ab einer Stunde »1:12:05«. */
private fun Duration.alsStoppuhr(): String = toComponents { stunden, minuten, sekunden, _ ->
    if (stunden > 0) "%d:%02d:%02d".format(stunden, minuten, sekunden)
    else "%d:%02d".format(minuten, sekunden)
}

@Composable
fun Kopfzeile(datum: String, gesamt: Duration) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text(
            text = datum,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "${gesamt.alsText()} erfasst",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EintragKarte(
    eintrag: Zeiteintrag,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = eintrag.taetigkeit,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${eintrag.von.alsUhrzeit()} bis " +
                        "${eintrag.bis.alsUhrzeit()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = eintrag.dauer.alsText(),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private val heute: LocalDate = LocalDate.now()

/** Nur für die Preview -- die App liest aus der Datenbank. */
private val beispielEintraege = listOf(                                     // <6>
    Zeiteintrag(
        "Kundengespräch", heute.atTime(9, 0), heute.atTime(10, 30), id = 1
    ),
    Zeiteintrag(
        "Angebot schreiben", heute.atTime(10, 45), heute.atTime(12, 0),
        id = 2
    )
)

@Preview(showBackground = true)
@Composable
private fun UebersichtScreenPreview() {
    ZeiterfassungTheme {
        UebersichtScreen(
            eintraege = beispielEintraege,
            onNeuerEintrag = {},
            onEintragClick = {}
        )
    }
}
