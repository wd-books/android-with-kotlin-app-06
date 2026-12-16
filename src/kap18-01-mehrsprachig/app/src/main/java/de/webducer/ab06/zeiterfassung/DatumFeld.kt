package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import java.time.LocalDate
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

/** Zeigt ein Datum. Ein Tipp öffnet die Auswahl. */
@Composable
fun DatumFeld(
    bezeichnung: String,
    datum: LocalDate,
    onDatumChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var auswahlOffen by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = bezeichnung,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics { }
        )
        OutlinedButton(
            onClick = { auswahlOffen = true },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = bezeichnung }
        ) {
            Text(datum.alsDatum())
        }
    }

    if (auswahlOffen) {
        DatumAuswahl(
            datum = datum,
            onDatumChange = {
                onDatumChange(it)
                auswahlOffen = false
            },
            onAbbrechen = { auswahlOffen = false }
        )
    }
}

/** Der Kalender als Dialog, für das Formular und für die Übersicht. */
@Composable
fun DatumAuswahl(
    datum: LocalDate,
    onDatumChange: (LocalDate) -> Unit,
    onAbbrechen: () -> Unit
) {
    val zustand = rememberDatePickerState(
        initialSelectedDateMillis = datum.alsPickerMillis()
    )
    DatePickerDialog(
        onDismissRequest = onAbbrechen,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = zustand.selectedDateMillis
                    if (millis != null) onDatumChange(millis.alsPickerDatum())
                }
            ) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onAbbrechen) {
                Text(stringResource(R.string.abbrechen))
            }
        }
    ) {
        DatePicker(state = zustand)
    }
}

/** Der DatePicker zählt Millisekunden seit 1.1.1970, 0 Uhr UTC. */
private fun LocalDate.alsPickerMillis(): Long =
    toEpochDay().days.inWholeMilliseconds

private fun Long.alsPickerDatum(): LocalDate =
    LocalDate.ofEpochDay(milliseconds.inWholeDays)

@Preview(showBackground = true)
@Composable
private fun DatumFeldPreview() {
    ZeiterfassungTheme {
        DatumFeld(
            bezeichnung = stringResource(R.string.datum),
            datum = LocalDate.of(2026, 9, 29),
            onDatumChange = {}
        )
    }
}
