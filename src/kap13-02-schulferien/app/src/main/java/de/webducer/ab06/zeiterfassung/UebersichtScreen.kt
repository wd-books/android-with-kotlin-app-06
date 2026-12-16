package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.LocalDate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Composable
fun UebersichtScreen(
    eintraege: List<Zeiteintrag>,
    tag: LocalDate,
    onTagChange: (LocalDate) -> Unit,
    laufend: LaufendeErfassung?,
    onStart: (String) -> Unit,
    onStopp: () -> Unit,
    onNachtragen: () -> Unit,
    onEintragClick: (Long) -> Unit,
    feiertag: String?,
    ferien: String?,
    ladeFehler: Boolean,
    onErneutLaden: () -> Unit,
    onEinstellungen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var taetigkeit by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val meldungen = remember { SnackbarHostState() }

    if (ladeFehler) {
        LaunchedEffect(Unit) {
            val antwort = meldungen.showSnackbar(
                message = "Feiertage konnten nicht geladen werden.",
                actionLabel = "Erneut versuchen",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )
            if (antwort == SnackbarResult.ActionPerformed) onErneutLaden()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(meldungen) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Kopfzeile(
                    tag = tag,
                    feiertag = feiertag,
                    ferien = ferien,
                    gesamt = eintraege.sumOf { it.dauer.inWholeMinutes }.minutes,
                    onTagChange = onTagChange,
                    onTeilen = if (eintraege.isEmpty()) null else {
                        { context.teilen(tagesbericht(tag, eintraege)) }
                    },
                    onEinstellungen = onEinstellungen
                )
            }
            item {
                Erfassung(
                    taetigkeit = laufend?.taetigkeit ?: taetigkeit,
                    laeuft = laufend != null,
                    onTaetigkeitChange = { taetigkeit = it },
                    onStart = {
                        onStart(taetigkeit.ifBlank { "Ohne Titel" })
                    },
                    onStopp = {
                        onStopp()
                        taetigkeit = ""
                    }
                )
            }
            item {
                TextButton(
                    onClick = onNachtragen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Vergessen zu starten? Nachtragen")
                }
            }
            item { HorizontalDivider() }
            if (eintraege.isEmpty()) {
                item {
                    Text(
                        text = if (tag == LocalDate.now()) {
                            "Noch nichts erfasst. Starte oben deine erste Tätigkeit."
                        } else {
                            "An diesem Tag ist nichts erfasst."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(eintraege, key = { it.id }) { eintrag ->
                EintragKarte(
                    eintrag = eintrag,
                    onClick = { onEintragClick(eintrag.id) }
                )
            }
        }
    }
}

@Composable
fun Erfassung(
    taetigkeit: String,
    laeuft: Boolean,
    onTaetigkeitChange: (String) -> Unit,
    onStart: () -> Unit,
    onStopp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = taetigkeit,
            onValueChange = onTaetigkeitChange,
            label = { Text("Woran arbeitest du?") },
            singleLine = true,
            enabled = !laeuft,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = if (laeuft) onStopp else onStart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (laeuft) "Stoppen" else "Starten")
        }
    }
}

@Composable
fun Kopfzeile(
    tag: LocalDate,
    feiertag: String?,
    ferien: String?,
    gesamt: Duration,
    onTagChange: (LocalDate) -> Unit,
    onTeilen: (() -> Unit)?,
    onEinstellungen: () -> Unit
) {
    var auswahlOffen by rememberSaveable { mutableStateOf(false) }
    val datum = if (tag == LocalDate.now()) "Heute" else tag.alsTag()

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = datum,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            if (feiertag != null) {
                Text(
                    text = feiertag,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (ferien != null) {
                Text(                                                       // <1>
                    text = ferien,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = "${gesamt.alsText()} erfasst",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row {
            IconButton(onClick = { auswahlOffen = true }) {
                Icon(
                    painter = painterResource(
                        R.drawable.baseline_calendar_today_24
                    ),
                    contentDescription = "Tag wählen"
                )
            }
            if (onTeilen != null) {
                IconButton(onClick = onTeilen) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_share_24),
                        contentDescription = "Teilen"
                    )
                }
            }
            IconButton(onClick = onEinstellungen) {
                Icon(
                    painter = painterResource(R.drawable.baseline_settings_24),
                    contentDescription = "Einstellungen"
                )
            }
        }
    }

    if (auswahlOffen) {
        DatumAuswahl(
            datum = tag,
            onDatumChange = {
                onTagChange(it)
                auswahlOffen = false
            },
            onAbbrechen = { auswahlOffen = false }
        )
    }
}

@Composable
fun EintragKarte(
    eintrag: Zeiteintrag,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = eintrag.taetigkeit,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${eintrag.von.alsUhrzeit()} bis " +
                        "${eintrag.bis.alsUhrzeit()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = eintrag.dauer.alsText(),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private val heute: LocalDate = LocalDate.now()

/** Nur für die Preview -- die App liest aus der Datenbank. */
private val beispielEintraege = listOf(
    Zeiteintrag(
        "Kundengespräch", heute.atTime(9, 0), heute.atTime(10, 30), id = 1
    ),
    Zeiteintrag(
        "Angebot schreiben", heute.atTime(10, 45), heute.atTime(12, 0),
        id = 2
    )
)

@Preview(showBackground = true)
@Composable
private fun UebersichtScreenPreview() {
    ZeiterfassungTheme {
        UebersichtScreen(
            eintraege = beispielEintraege,
            tag = heute,
            onTagChange = {},
            laufend = null,
            onStart = {},
            onStopp = {},
            onNachtragen = {},
            onEintragClick = {},
            feiertag = null,
            ferien = null,
            ladeFehler = false,
            onErneutLaden = {},
            onEinstellungen = {}
        )
    }
}
