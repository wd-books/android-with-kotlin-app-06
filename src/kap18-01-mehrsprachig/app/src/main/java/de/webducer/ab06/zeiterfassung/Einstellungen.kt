package de.webducer.ab06.zeiterfassung

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Die 16 Länder; die Namen stehen als Ressourcen in jeder Sprache. */
enum class Bundesland(@StringRes val bezeichnung: Int) {
    BW(R.string.land_bw),
    BY(R.string.land_by),
    BE(R.string.land_be),
    BB(R.string.land_bb),
    HB(R.string.land_hb),
    HH(R.string.land_hh),
    HE(R.string.land_he),
    MV(R.string.land_mv),
    NI(R.string.land_ni),
    NW(R.string.land_nw),
    RP(R.string.land_rp),
    SL(R.string.land_sl),
    SN(R.string.land_sn),
    ST(R.string.land_st),
    SH(R.string.land_sh),
    TH(R.string.land_th);

    /** Der Code nach ISO 3166-2, wie die Feiertags-API ihn erwartet. */
    val code: String get() = "DE-$name"
}

/** Wie groß die App ein Foto ablegt: die längere Kante in Pixeln. */
enum class Fotogroesse(
    val kante: Int,
    @StringRes val bezeichnung: Int
) {
    KLEIN(1024, R.string.foto_klein),
    MITTEL(1600, R.string.foto_mittel),
    GROSS(2560, R.string.foto_gross)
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
                ?: Fotogroesse.MITTEL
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
