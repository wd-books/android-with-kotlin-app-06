package de.webducer.ab06.zeiterfassung

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.webducer.ab06.zeiterfassung.ui.theme.ZeiterfassungTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration

private val TAG_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d. MMMM", Locale.GERMAN)

private val KURZ_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d.M.", Locale.GERMAN)

@Composable
fun StatistikScreen(
    statistik: Wochenstatistik,
    aktuelleWoche: Boolean,
    onVorwoche: () -> Unit,
    onFolgewoche: () -> Unit,
    onZurueck: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(titel(statistik, aktuelleWoche)) },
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
                },
                actions = {
                    IconButton(onClick = onVorwoche) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_chevron_left_24),
                            contentDescription = "Vorige Woche"
                        )
                    }
                    IconButton(
                        onClick = onFolgewoche,
                        enabled = !aktuelleWoche                            // <1>
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_chevron_right_24),
                            contentDescription = "Nächste Woche"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val laengsterTag = statistik.tage.maxOf { it.second }
        val laengsteTaetigkeit =
            statistik.taetigkeiten.firstOrNull()?.second
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Summe(statistik)
            }
            item {
                Ueberschrift("Je Tag")
            }
            items(statistik.tage) { (datum, dauer) ->
                Balken(
                    beschriftung = datum.format(TAG_FORMAT),
                    dauer = dauer,
                    anteil = anteil(dauer, laengsterTag)
                )
            }
            item {
                Ueberschrift("Je Tätigkeit")
            }
            if (laengsteTaetigkeit == null) {
                item {
                    Text(
                        text = "In dieser Woche ist nichts erfasst.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(statistik.taetigkeiten) { (taetigkeit, dauer) ->
                Balken(
                    beschriftung = taetigkeit,
                    dauer = dauer,
                    anteil = anteil(dauer, laengsteTaetigkeit ?: dauer)
                )
            }
        }
    }
}

@Composable
private fun Summe(statistik: Wochenstatistik) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = "${statistik.gesamt.alsText()} erfasst",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "davon ${statistik.wochenende.alsText()} am Wochenende",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Ueberschrift(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() }
    )
}

/** Beschriftung und Dauer eines Balkens, für TalkBack ein Stopp. */
@Composable
private fun Balken(
    beschriftung: String,
    dauer: Duration,
    anteil: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = beschriftung,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = dauer.alsText(),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        val form = RoundedCornerShape(4.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, form)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(anteil)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary, form)
            )
        }
    }
}

/** »Diese Woche« oder der Zeitraum, etwa »21.9. bis 27.9.«. */
private fun titel(statistik: Wochenstatistik, aktuelleWoche: Boolean) =
    if (aktuelleWoche) {
        "Diese Woche"
    } else {
        val montag = statistik.tage.first().first
        val sonntag = statistik.tage.last().first
        "${montag.format(KURZ_FORMAT)} bis ${sonntag.format(KURZ_FORMAT)}"
    }

/** Wie lang der Balken im Vergleich zum längsten ist, von 0 bis 1. */
private fun anteil(dauer: Duration, laengste: Duration): Float =
    if (laengste == Duration.ZERO) 0f else (dauer / laengste).toFloat()

/** Nur für die Preview -- die App rechnet mit ihren Einträgen. */
private val beispielMontag = LocalDate.of(2026, 9, 28)

@Preview(showBackground = true)
@Composable
private fun StatistikScreenPreview() {
    val eintraege = listOf(
        Zeiteintrag(
            "Kundengespräch",
            beispielMontag.atTime(9, 0),
            beispielMontag.atTime(10, 30)
        ),
        Zeiteintrag(
            "Angebot schreiben",
            beispielMontag.plusDays(1).atTime(8, 0),
            beispielMontag.plusDays(1).atTime(12, 0)
        ),
        Zeiteintrag(
            "Buchhaltung",
            beispielMontag.plusDays(5).atTime(10, 0),
            beispielMontag.plusDays(5).atTime(11, 15)
        )
    )
    ZeiterfassungTheme {
        StatistikScreen(
            statistik = wochenstatistik(
                beispielMontag, eintraege, DayOfWeek.MONDAY
            ),
            aktuelleWoche = false,
            onVorwoche = {},
            onFolgewoche = {},
            onZurueck = {}
        )
    }
}
