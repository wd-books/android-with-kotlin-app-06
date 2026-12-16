package de.webducer.ab06.zeiterfassung

import android.content.Context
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
    val code: String get() = "DE-$name"
}

/** Wie groß die App ein Foto ablegt: die längere Kante in Pixeln. */
enum class Fotogroesse(                                                     // <1>
    val kante: Int,
    val bezeichnung: String
) {
    KLEIN(1024, "Klein (1024 Pixel)"),
    MITTEL(1600, "Mittel (1600 Pixel)"),
    GROSS(2560, "Groß (2560 Pixel)")
}

/** Eine zweite kleine Datei, getrennt von der laufenden Erfassung. */
private val Context.einstellungsDaten by preferencesDataStore(
    name = "einstellungen"
)

private val BUNDESLAND = stringPreferencesKey("bundesland")
private val FOTOGROESSE = stringPreferencesKey("fotogroesse")

/** Merkt sich, was in den Einstellungen gewählt ist. */
class Einstellungsspeicher(private val context: Context) {
    val bundesland: Flow<Bundesland?> =
        context.einstellungsDaten.data.map { werte ->
            Bundesland.entries.find { it.name == werte[BUNDESLAND] }
        }

    val fotogroesse: Flow<Fotogroesse> =
        context.einstellungsDaten.data.map { werte ->
            Fotogroesse.entries.find { it.name == werte[FOTOGROESSE] }
                ?: Fotogroesse.MITTEL                                       // <2>
        }

    suspend fun bundeslandWaehlen(land: Bundesland) {
        context.einstellungsDaten.edit { werte ->
            werte[BUNDESLAND] = land.name
        }
    }

    suspend fun fotogroesseWaehlen(groesse: Fotogroesse) {
        context.einstellungsDaten.edit { werte ->
            werte[FOTOGROESSE] = groesse.name
        }
    }
}
