package de.webducer.ab06.zeiterfassung

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Die 16 Länder, alphabetisch nach ihrem Namen. */
enum class Bundesland(val bezeichnung: String) {
    BW("Baden-Württemberg"),
    BY("Bayern"),
    BE("Berlin"),
    BB("Brandenburg"),
    HB("Bremen"),
    HH("Hamburg"),
    HE("Hessen"),
    MV("Mecklenburg-Vorpommern"),
    NI("Niedersachsen"),
    NW("Nordrhein-Westfalen"),
    RP("Rheinland-Pfalz"),
    SL("Saarland"),
    SN("Sachsen"),
    ST("Sachsen-Anhalt"),
    SH("Schleswig-Holstein"),
    TH("Thüringen");

    /** Der Code nach ISO 3166-2, wie die Feiertags-API ihn erwartet. */
    val code: String get() = "DE-$name"                                     // <1>
}

/** Eine zweite kleine Datei, getrennt von der laufenden Erfassung. */
private val Context.einstellungsDaten by preferencesDataStore(              // <2>
    name = "einstellungen"
)

private val BUNDESLAND = stringPreferencesKey("bundesland")
private val SCHULFERIEN = booleanPreferencesKey("schulferien")

/** Merkt sich, was in den Einstellungen gewählt ist. */
class Einstellungsspeicher(private val context: Context) {
    val bundesland: Flow<Bundesland?> =
        context.einstellungsDaten.data.map { werte ->
            Bundesland.entries.find { it.name == werte[BUNDESLAND] }        // <3>
        }

    suspend fun bundeslandWaehlen(land: Bundesland) {
        context.einstellungsDaten.edit { werte ->
            werte[BUNDESLAND] = land.name
        }
    }

    /** Ob die Übersicht Schulferien zeigt; zu Beginn aus. */
    val schulferien: Flow<Boolean> =
        context.einstellungsDaten.data.map { werte ->
            werte[SCHULFERIEN] ?: false
        }

    suspend fun schulferienZeigen(an: Boolean) {
        context.einstellungsDaten.edit { werte ->
            werte[SCHULFERIEN] = an
        }
    }
}
