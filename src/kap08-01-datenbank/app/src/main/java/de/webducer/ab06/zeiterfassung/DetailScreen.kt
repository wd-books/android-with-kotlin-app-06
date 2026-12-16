package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate

@Composable
fun DetailScreen(
    eintrag: Zeiteintrag,                                                  // <1>
    onZurueck: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {                                                         // <2>
            TopAppBar(
                title = {
                    Text(
                        text = eintrag.taetigkeit,
                        maxLines = 1,                                      // <3>
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onZurueck) {                      // <4>
                        Icon(
                            painter = painterResource(
                                R.drawable.baseline_arrow_back_24
                            ),
                            contentDescription = "Zurück"                  // <5>
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Angabe(                                                         // <6>
                bezeichnung = "Datum",
                wert = eintrag.von.alsDatum()
            )
            Angabe(bezeichnung = "Beginn", wert = eintrag.von.alsUhrzeit())
            Angabe(bezeichnung = "Ende", wert = eintrag.bis.alsUhrzeit())
            Angabe(bezeichnung = "Dauer", wert = eintrag.dauer.alsText())
        }
    }
}

@Composable
fun Angabe(
    bezeichnung: String,
    wert: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = bezeichnung,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = wert,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview() {
    val heute = LocalDate.now()
    ZeiterfassungTheme {
        DetailScreen(
            eintrag = Zeiteintrag(
                "Kundengespräch", heute.atTime(9, 0), heute.atTime(10, 30)
            ),
            onZurueck = {}
        )
    }
}
