package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.io.File
import java.time.LocalDate

@Composable
fun DetailScreen(
    eintrag: Zeiteintrag,
    foto: File?,
    onZurueck: (() -> Unit)?,
    onBearbeiten: () -> Unit,
    onLoeschen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = eintrag.taetigkeit,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (onZurueck != null) {
                        IconButton(onClick = onZurueck) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.baseline_arrow_back_24
                                ),
                                contentDescription = stringResource(R.string.zurueck)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onBearbeiten) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_edit_24),
                            contentDescription = stringResource(R.string.bearbeiten)
                        )
                    }
                    LoeschenKnopf(
                        taetigkeit = eintrag.taetigkeit,
                        onLoeschen = onLoeschen
                    )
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
            Angabe(
                bezeichnung = stringResource(R.string.taetigkeit),      // <1>
                wert = eintrag.taetigkeit
            )
            Angabe(
                bezeichnung = stringResource(R.string.datum),
                wert = eintrag.von.toLocalDate().alsDatum()
            )
            Angabe(
                bezeichnung = stringResource(R.string.beginn),
                wert = eintrag.von.alsUhrzeit()
            )
            Angabe(
                bezeichnung = stringResource(R.string.ende),
                wert = eintrag.bis.alsUhrzeit()
            )
            Angabe(
                bezeichnung = stringResource(R.string.dauer),
                wert = eintrag.dauer.alsText()
            )
            if (foto != null) {
                AsyncImage(
                    model = foto,
                    contentDescription = stringResource(
                        R.string.foto_zu,
                        eintrag.taetigkeit
                    ),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** Das Papierkorb-Symbol -- es löscht erst nach einer Rückfrage. */
@Composable
fun LoeschenKnopf(taetigkeit: String, onLoeschen: () -> Unit) {
    var rueckfrage by rememberSaveable { mutableStateOf(false) }

    IconButton(onClick = { rueckfrage = true }) {
        Icon(
            painter = painterResource(R.drawable.baseline_delete_24),
            contentDescription = stringResource(R.string.loeschen)
        )
    }

    if (rueckfrage) {
        AlertDialog(
            onDismissRequest = { rueckfrage = false },
            title = { Text(stringResource(R.string.loeschen_titel)) },
            text = { Text(stringResource(R.string.loeschen_text, taetigkeit)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        rueckfrage = false
                        onLoeschen()
                    }
                ) {
                    Text(stringResource(R.string.loeschen))
                }
            },
            dismissButton = {
                TextButton(onClick = { rueckfrage = false }) {
                    Text(stringResource(R.string.abbrechen))
                }
            }
        )
    }
}

@Composable
fun Angabe(
    bezeichnung: String,
    wert: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {}
    ) {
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
            foto = null,
            onZurueck = {},
            onBearbeiten = {},
            onLoeschen = {}
        )
    }
}
