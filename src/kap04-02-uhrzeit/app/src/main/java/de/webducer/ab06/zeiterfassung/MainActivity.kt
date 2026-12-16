package de.webducer.ab06.zeiterfassung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeiterfassungTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Begruessung(
                        name = "Welt",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

private val UHRZEIT_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun Begruessung(name: String, modifier: Modifier = Modifier) {
    // LocalTime.now() wird beim Zusammensetzen der Oberfläche einmal
    // ausgewertet. Die Anzeige bleibt deshalb stehen, solange die App
    // läuft -- eine mitlaufende Uhr braucht Zustand, siehe State-Kapitel.
    val uhrzeit = LocalTime.now().format(UHRZEIT_FORMAT)

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Hallo, $name!",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Willkommen bei deiner Zeiterfassungs-App.",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Es ist $uhrzeit Uhr.",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BegruessungPreview() {
    ZeiterfassungTheme {
        Begruessung(name = "Ada")
    }
}
