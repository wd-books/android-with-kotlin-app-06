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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Composable
fun UebersichtScreen(
    eintraege: List<Zeiteintrag>,
    tag: LocalDate,                                                         // <1>
    onTagChange: (LocalDate) -> Unit,
    onNeuerEintrag: (Zeiteintrag) -> Unit,
    onNachtragen: () -> Unit,
    onEintragClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var taetigkeit by rememberSaveable { mutableStateOf("") }
    var laufendSeit by rememberSaveable {
        mutableStateOf<LocalDateTime?>(null)
    }

    Scaffold(modifier = modifier) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Kopfzeile(
                    tag = tag,
                    gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }.minutes,
                    onTagChange = onTagChange
                )
            }
            item {
                Erfassung(
                    taetigkeit = taetigkeit,
                    laeuft = laufendSeit != null,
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
            item {
                TextButton(                                                 // <2>
                    onClick = onNachtragen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Vergessen zu starten? Nachtragen")
                }
            }
            item { HorizontalDivider() }
            if (eintraege.isEmpty()) {
                item {
                    Text(
                        text = if (tag == LocalDate.now()) {                // <3>
                            "Noch nichts erfasst. Starte oben deine erste Tätigkeit."
                        } else {
                            "An diesem Tag ist nichts erfasst."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(eintraege, key = { it.id }) { eintrag ->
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
    laeuft: Boolean,
    onTaetigkeitChange: (String) -> Unit,
    onStart: () -> Unit,
    onStopp: () -> Unit,
    modifier: Modifier = Modifier
) {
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
    }
}

@Composable
fun Kopfzeile(
    tag: LocalDate,
    gesamt: Duration,
    onTagChange: (LocalDate) -> Unit
) {
    var auswahlOffen by rememberSaveable { mutableStateOf(false) }
    val datum =                                                            // <4>
        if (tag == LocalDate.now()) "Heute" else tag.alsTag()

    Row(
        modifier = Modifier.padding(top = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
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
        // Lösung zur Aufgabe: einen Tag zurück und einen vor, aber nicht
        // über heute hinaus
        IconButton(onClick = { onTagChange(tag.minusDays(1)) }) {
            Icon(
                painter = painterResource(R.drawable.baseline_chevron_left_24),
                contentDescription = "Vorheriger Tag"
            )
        }
        IconButton(
            onClick = { onTagChange(tag.plusDays(1)) },
            enabled = tag < LocalDate.now()
        ) {
            Icon(
                painter = painterResource(R.drawable.baseline_chevron_right_24),
                contentDescription = "Nächster Tag"
            )
        }
        IconButton(onClick = { auswahlOffen = true }) {                     // <5>
            Icon(
                painter = painterResource(
                    R.drawable.baseline_calendar_today_24
                ),
                contentDescription = "Tag wählen"
            )
        }
    }

    if (auswahlOffen) {                                                     // <6>
        DatumAuswahl(
            datum = tag,
            onDatumChange = {
                onTagChange(it)
                auswahlOffen = false
            },
            onAbbrechen = { auswahlOffen = false }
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
private val beispielEintraege = listOf(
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
            tag = heute,
            onTagChange = {},
            onNeuerEintrag = {},
            onNachtragen = {},
            onEintragClick = {}
        )
    }
}
