package de.webducer.ab06.zeiterfassung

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
import androidx.compose.ui.res.stringResource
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

    val geaendert = eintrag                                                 // <1>
        .mitZeiten(taetigkeit, tag, beginn, ende)
        .copy(foto = foto)
    val folgetag =
        geaendert.bis.toLocalDate() > geaendert.von.toLocalDate()
    val ohneTaetigkeit = taetigkeit.isBlank()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (eintrag.id == 0L) R.string.nachtragen_titel
                            else R.string.bearbeiten_titel
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onAbbrechen) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_close_24),
                            contentDescription = stringResource(R.string.abbrechen)
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onSpeichern(geaendert) },
                        enabled = !ohneTaetigkeit
                    ) {
                        Text(stringResource(R.string.speichern))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = taetigkeit,
                onValueChange = { taetigkeit = it },
                label = { Text(stringResource(R.string.taetigkeit)) },
                singleLine = true,
                isError = ohneTaetigkeit,
                supportingText = {
                    if (ohneTaetigkeit) {
                        Text(stringResource(R.string.taetigkeit_fehlt))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            DatumFeld(
                bezeichnung = stringResource(R.string.datum),
                datum = tag,
                onDatumChange = { tag = it },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ZeitFeld(
                    bezeichnung = stringResource(R.string.beginn),
                    zeit = beginn,
                    onZeitChange = { beginn = it },
                    modifier = Modifier.weight(1f)
                )
                ZeitFeld(
                    bezeichnung = stringResource(R.string.ende),
                    zeit = ende,
                    onZeitChange = { ende = it },
                    modifier = Modifier.weight(1f)
                )
            }
            val dauer = geaendert.dauer.alsText()
            Angabe(
                bezeichnung = stringResource(R.string.dauer),
                wert = if (folgetag) {
                    stringResource(R.string.dauer_folgetag, dauer)
                } else {
                    dauer
                }
            )
            FotoFeld(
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
