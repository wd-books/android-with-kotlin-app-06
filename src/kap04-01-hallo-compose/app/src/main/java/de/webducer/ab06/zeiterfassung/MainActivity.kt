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

class MainActivity : ComponentActivity() {                              // <1>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()                                              // <2>
        setContent {                                                    // <3>
            ZeiterfassungTheme {                                        // <4>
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

@Composable                                                             // <5>
fun Begruessung(name: String, modifier: Modifier = Modifier) {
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
    }
}

@Preview(showBackground = true)                                         // <6>
@Composable
private fun BegruessungPreview() {
    ZeiterfassungTheme {
        Begruessung(name = "Ada")
    }
}
