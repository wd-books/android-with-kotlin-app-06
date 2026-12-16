package de.webducer.ab06.zeiterfassung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeiterfassungTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ZeiterfassungApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ZeiterfassungApp(modifier: Modifier = Modifier) {
    val eintraege = remember {                                           // <1>
        beispielEintraege.toMutableStateList()
    }
    var taetigkeit by remember { mutableStateOf("") }                    // <2>
    var laufendSeit by remember {                                        // <3>
        mutableStateOf<LocalDateTime?>(null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Kopfzeile(
            datum = "Heute",
            gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }          // <4>
                .minutes
        )
        Erfassung(
            taetigkeit = taetigkeit,
            laufendSeit = laufendSeit,
            onTaetigkeitChange = { taetigkeit = it },                     // <5>
            onStart = { laufendSeit = aktuelleMinute() },
            onStopp = {
                val start = laufendSeit ?: return@Erfassung               // <6>
                eintraege += Zeiteintrag(
                    taetigkeit = taetigkeit.ifBlank { "Ohne Titel" },
                    von = start,
                    bis = aktuelleMinute()
                )
                laufendSeit = null
                taetigkeit = ""
            }
        )
        HorizontalDivider()
        for (eintrag in eintraege) {
            EintragKarte(eintrag)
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
        // Lösung zur Aufgabe: nur anzeigen, solange etwas läuft.
        if (laufendSeit != null) {
            Text(
                text = "läuft seit ${laufendSeit.alsUhrzeit()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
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
fun EintragKarte(eintrag: Zeiteintrag, modifier: Modifier = Modifier) {
    Card(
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

private val beispielEintraege = listOf(
    Zeiteintrag(
        "Kundengespräch", heute.atTime(9, 0), heute.atTime(10, 30)
    ),
    Zeiteintrag(
        "Angebot schreiben", heute.atTime(10, 45), heute.atTime(12, 0)
    )
)

@Preview(showBackground = true)
@Composable
private fun ZeiterfassungAppPreview() {
    ZeiterfassungTheme {
        ZeiterfassungApp()
    }
}
