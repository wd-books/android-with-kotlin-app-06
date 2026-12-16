package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme

@Composable
fun EinstellungenScreen(
    bundesland: Bundesland?,
    onBundeslandChange: (Bundesland) -> Unit,
    onZurueck: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Einstellungen") },
                navigationIcon = {
                    if (onZurueck != null) {
                        IconButton(onClick = onZurueck) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.baseline_arrow_back_24
                                ),
                                contentDescription = "Zurück"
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
            Text(                                                           // <1>
                text = "Feiertage aus der OpenHolidays API " +
                    "(openholidaysapi.org), Daten unter der " +
                    "Open Database License (ODbL)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

/** Ein Feld, das beim Antippen die Bundesländer aufklappt. */
@Composable
fun BundeslandAuswahl(
    bundesland: Bundesland?,
    onBundeslandChange: (Bundesland) -> Unit
) {
    var offen by remember { mutableStateOf(false) }                         // <2>
    ExposedDropdownMenuBox(
        expanded = offen,
        onExpandedChange = { offen = it },
        modifier = Modifier.padding(16.dp)
    ) {
        OutlinedTextField(
            value = bundesland?.bezeichnung ?: "",
            onValueChange = {},
            readOnly = true,                                                // <3>
            label = { Text("Bundesland für die Feiertage") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = offen)
            },
            modifier = Modifier
                .menuAnchor(                                                // <4>
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable
                )
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = offen,
            onDismissRequest = { offen = false }
        ) {
            Bundesland.entries.forEach { land ->
                DropdownMenuItem(
                    text = { Text(land.bezeichnung) },
                    onClick = {
                        onBundeslandChange(land)
                        offen = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EinstellungenScreenPreview() {
    ZeiterfassungTheme {
        EinstellungenScreen(
            bundesland = Bundesland.BW,
            onBundeslandChange = {},
            onZurueck = {}
        )
    }
}
