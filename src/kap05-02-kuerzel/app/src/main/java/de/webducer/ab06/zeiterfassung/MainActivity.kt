package de.webducer.ab06.zeiterfassung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeiterfassungTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    UebersichtScreen(
                        eintraege = beispielEintraege,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun UebersichtScreen(
    eintraege: List<Zeiteintrag>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),                               // <1>
        verticalArrangement = Arrangement.spacedBy(12.dp)                // <2>
    ) {
        Kopfzeile(
            datum = "Heute",
            gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }.minutes
        )
        HorizontalDivider()
        for (eintrag in eintraege) {                                    // <3>
            EintragKarte(eintrag)
        }
    }
}

@Composable
fun Kopfzeile(datum: String, gesamt: Duration) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text(
            text = datum,
            style = MaterialTheme.typography.headlineMedium              // <4>
        )
        Text(
            text = "${gesamt.alsText()} erfasst",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant           // <5>
        )
    }
}

@Composable
fun EintragKarte(eintrag: Zeiteintrag, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant    // <6>
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Kuerzel(eintrag.taetigkeit)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {                     // <7>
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

private val beispielEintraege = listOf(                                 // <8>
    Zeiteintrag(
        "Kundengespräch", heute.atTime(9, 0), heute.atTime(10, 30)
    ),
    Zeiteintrag(
        "Angebot schreiben", heute.atTime(10, 45), heute.atTime(12, 0)
    ),
    Zeiteintrag(
        "Rechnungen prüfen", heute.atTime(13, 30), heute.atTime(14, 5)
    )
)

@Preview(showBackground = true)
@Composable
private fun UebersichtScreenPreview() {
    ZeiterfassungTheme {
        UebersichtScreen(eintraege = beispielEintraege)
    }
}

/**
 * Lösung zur Aufgabe aus Kapitel 5: die ersten beiden Buchstaben der
 * Tätigkeit in einem farbigen Kreis.
 */
@Composable
fun Kuerzel(taetigkeit: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = taetigkeit.take(2).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
