package de.webducer.ab06.zeiterfassung

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate

@Composable
fun BearbeitenScreen(
    eintrag: Zeiteintrag,
    onSpeichern: (Zeiteintrag) -> Unit,
    onAbbrechen: () -> Unit,
    ablage: Fotoablage = Fotoablage(LocalContext.current),
    fotogroesse: Fotogroesse = Fotogroesse.MITTEL,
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
    var foto by rememberSaveable { mutableStateOf(eintrag.foto) }
    var kunde by rememberSaveable { mutableStateOf(eintrag.kunde ?: "") }
    val context = LocalContext.current
    val kontakt = rememberLauncherForActivityResult(
        ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri != null) kunde = context.kontaktName(uri) ?: kunde
    }

    val folgetag = ende < beginn
    val geaendert = eintrag.copy(
        taetigkeit = taetigkeit.trim(),
        von = tag.atTime(beginn),
        bis = tag.plusDays(if (folgetag) 1 else 0).atTime(ende),
        foto = foto,
        kunde = kunde.trim().ifEmpty { null }
    )
    val ohneTaetigkeit = taetigkeit.isBlank()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (eintrag.id == 0L) "Eintrag nachtragen"
                        else "Eintrag bearbeiten"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onAbbrechen) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_close_24),
                            contentDescription = "Abbrechen"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onSpeichern(geaendert) },
                        enabled = !ohneTaetigkeit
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
                .verticalScroll(rememberScrollState())                      // <3>
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = taetigkeit,
                onValueChange = { taetigkeit = it },
                label = { Text("Tätigkeit") },
                singleLine = true,
                isError = ohneTaetigkeit,
                supportingText = {
                    if (ohneTaetigkeit) Text("Woran hast du gearbeitet?")
                },
                modifier = Modifier.fillMaxWidth()
            )
            DatumFeld(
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
            OutlinedTextField(
                value = kunde,
                onValueChange = { kunde = it },
                label = { Text("Für wen") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { kontakt.launch(null) }) {
                        Icon(
                            painter = painterResource(
                                R.drawable.baseline_person_24
                            ),
                            contentDescription = "Kontakt wählen"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            val hinweis = if (folgetag) " (bis zum nächsten Tag)" else ""
            Angabe(
                bezeichnung = "Dauer",
                wert = geaendert.dauer.alsText() + hinweis
            )
            FotoFeld(                                                       // <4>
                foto = foto,
                ablage = ablage,
                kante = fotogroesse.kante,
                onFotoChange = { foto = it },
                modifier = Modifier.fillMaxWidth()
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
