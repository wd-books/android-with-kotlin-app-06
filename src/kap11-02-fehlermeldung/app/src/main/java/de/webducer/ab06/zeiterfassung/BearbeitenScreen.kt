package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate

@Composable
fun BearbeitenScreen(
    eintrag: Zeiteintrag,                                                   // <1>
    onSpeichern: (Zeiteintrag) -> Unit,
    onAbbrechen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var taetigkeit by rememberSaveable {
        mutableStateOf(eintrag.taetigkeit)
    }
    var tag by rememberSaveable {
        mutableStateOf(eintrag.von.toLocalDate())
    }
    var beginn by rememberSaveable {
        mutableStateOf(eintrag.von.toLocalTime())
    }
    var ende by rememberSaveable {
        mutableStateOf(eintrag.bis.toLocalTime())
    }

    val folgetag = ende < beginn                                            // <2>
    val geaendert = eintrag.copy(                                           // <3>
        taetigkeit = taetigkeit.trim(),
        von = tag.atTime(beginn),
        bis = tag.plusDays(if (folgetag) 1 else 0).atTime(ende)
    )
    val ohneTaetigkeit = taetigkeit.isBlank()                               // <4>

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (eintrag.id == 0L) "Eintrag nachtragen"          // <5>
                        else "Eintrag bearbeiten"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onAbbrechen) {                     // <6>
                        Icon(
                            painter = painterResource(R.drawable.baseline_close_24),
                            contentDescription = "Abbrechen"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onSpeichern(geaendert) },
                        enabled = !ohneTaetigkeit                           // <7>
                    ) {
                        Text("Speichern")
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
            OutlinedTextField(
                value = taetigkeit,
                onValueChange = { taetigkeit = it },
                label = { Text("Tätigkeit") },
                singleLine = true,
                isError = ohneTaetigkeit,                                   // <8>
                supportingText = {
                    if (ohneTaetigkeit) Text("Woran hast du gearbeitet?")
                },
                // Lösung zur Aufgabe: eigene Fehlermeldung statt der
                // allgemeinen von Material 3
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        if (ohneTaetigkeit) error("Die Tätigkeit fehlt")
                    }
            )
            DatumFeld(                                                      // <9>
                bezeichnung = "Datum",
                datum = tag,
                onDatumChange = { tag = it },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ZeitFeld(
                    bezeichnung = "Beginn",
                    zeit = beginn,
                    onZeitChange = { beginn = it },
                    modifier = Modifier.weight(1f)
                )
                ZeitFeld(
                    bezeichnung = "Ende",
                    zeit = ende,
                    onZeitChange = { ende = it },
                    modifier = Modifier.weight(1f)
                )
            }
            val hinweis = if (folgetag) " (bis zum nächsten Tag)" else ""
            Angabe(
                bezeichnung = "Dauer",
                wert = geaendert.dauer.alsText() + hinweis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BearbeitenScreenPreview() {
    val heute = LocalDate.now()
    ZeiterfassungTheme {
        BearbeitenScreen(
            eintrag = Zeiteintrag(
                "Kundengespräch", heute.atTime(9, 0), heute.atTime(10, 30)
            ),
            onSpeichern = {},
            onAbbrechen = {}
        )
    }
}
