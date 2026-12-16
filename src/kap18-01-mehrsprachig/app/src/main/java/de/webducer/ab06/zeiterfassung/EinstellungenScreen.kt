package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme

@Composable
fun EinstellungenScreen(
    bundesland: Bundesland?,
    onBundeslandChange: (Bundesland) -> Unit,
    fotogroesse: Fotogroesse,
    onFotogroesseChange: (Fotogroesse) -> Unit,
    onZurueck: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.einstellungen)) },
                navigationIcon = {
                    if (onZurueck != null) {
                        IconButton(onClick = onZurueck) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.baseline_arrow_back_24
                                ),
                                contentDescription = stringResource(
                                    R.string.zurueck
                                )
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            BundeslandAuswahl(
                bundesland = bundesland,
                onBundeslandChange = onBundeslandChange
            )
            Text(
                text = stringResource(R.string.feiertage_quelle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Abschnittstitel(stringResource(R.string.fotogroesse_titel))
            Column(Modifier.selectableGroup()) {
                Fotogroesse.entries.forEach { groesse ->
                    AuswahlZeile(
                        text = stringResource(
                            groesse.bezeichnung,
                            groesse.kante
                        ),
                        gewaehlt = groesse == fotogroesse,
                        onClick = { onFotogroesseChange(groesse) }
                    )
                }
            }
        }
    }
}

/** Ein Feld, das beim Antippen die Bundesländer aufklappt. */
@Composable
fun BundeslandAuswahl(
    bundesland: Bundesland?,
    onBundeslandChange: (Bundesland) -> Unit
) {
    var offen by remember { mutableStateOf(false) }
    val laender = Bundesland.entries                                        // <1>
        .map { it to stringResource(it.bezeichnung) }
        .sortedBy { (_, name) -> name }
    ExposedDropdownMenuBox(
        expanded = offen,
        onExpandedChange = { offen = it },
        modifier = Modifier.padding(16.dp)
    ) {
        OutlinedTextField(
            value = bundesland?.let { stringResource(it.bezeichnung) } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.bundesland_titel)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = offen)
            },
            modifier = Modifier
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable
                )
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = offen,
            onDismissRequest = { offen = false }
        ) {
            laender.forEach { (land, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onBundeslandChange(land)
                        offen = false
                    }
                )
            }
        }
    }
}

/** Überschrift eines Abschnitts, für TalkBack als solche markiert. */
@Composable
fun Abschnittstitel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .padding(16.dp)
            .semantics { heading() }
    )
}

/** Eine Zeile zum Antippen, als Ganzes eine Auswahl. */
@Composable
fun AuswahlZeile(
    text: String,
    gewaehlt: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = gewaehlt,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = gewaehlt, onClick = null)
        Text(
            text = text,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EinstellungenScreenPreview() {
    ZeiterfassungTheme {
        EinstellungenScreen(
            bundesland = Bundesland.BW,
            onBundeslandChange = {},
            fotogroesse = Fotogroesse.MITTEL,
            onFotogroesseChange = {},
            onZurueck = {}
        )
    }
}
