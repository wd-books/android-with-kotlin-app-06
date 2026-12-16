package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalTime

/** Zeigt eine Uhrzeit. Ein Tipp öffnet die Auswahl. */
@Composable
fun ZeitFeld(
    bezeichnung: String,
    zeit: LocalTime,
    onZeitChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    var auswahlOffen by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = bezeichnung,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics { }                    // <1>
        )
        OutlinedButton(
            onClick = { auswahlOffen = true },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = bezeichnung }             // <2>
        ) {
            Text(zeit.alsUhrzeit())
        }
    }

    if (auswahlOffen) {
        val zustand = rememberTimePickerState(
            initialHour = zeit.hour,
            initialMinute = zeit.minute
        )
        TimePickerDialog(
            onDismissRequest = { auswahlOffen = false },
            title = { Text(bezeichnung) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onZeitChange(LocalTime.of(zustand.hour, zustand.minute))
                        auswahlOffen = false
                    }
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { auswahlOffen = false }) {
                    Text(stringResource(R.string.abbrechen))
                }
            }
        ) {
            TimePicker(state = zustand)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ZeitFeldPreview() {
    ZeiterfassungTheme {
        ZeitFeld(
            bezeichnung = stringResource(R.string.beginn),
            zeit = LocalTime.of(9, 0),
            onZeitChange = {}
        )
    }
}
