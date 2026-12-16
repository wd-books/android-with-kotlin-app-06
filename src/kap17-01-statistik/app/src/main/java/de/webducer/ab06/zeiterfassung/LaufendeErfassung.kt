package de.webducer.ab06.zeiterfassung

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

/** Die Erfassung, die gerade läuft: was und seit wann. */
data class LaufendeErfassung(
    val taetigkeit: String,
    val seit: LocalDateTime
)

/** Eine kleine Datei auf dem Gerät, genau eine für die ganze App. */
private val Context.erfassungsDaten by preferencesDataStore(                // <1>
    name = "erfassung"
)

private val TAETIGKEIT = stringPreferencesKey("taetigkeit")                 // <2>
private val SEIT = stringPreferencesKey("seit")

/** Merkt sich die laufende Erfassung über das Ende der App hinaus. */
class Erfassungsspeicher(private val context: Context) {
    val laufend: Flow<LaufendeErfassung?> =
        context.erfassungsDaten.data.map { werte ->                         // <3>
            val taetigkeit = werte[TAETIGKEIT]
            val seit = werte[SEIT]
            if (taetigkeit == null || seit == null) {                       // <4>
                null
            } else {
                LaufendeErfassung(taetigkeit, LocalDateTime.parse(seit))
            }
        }

    suspend fun starten(erfassung: LaufendeErfassung) {
        context.erfassungsDaten.edit { werte ->                             // <5>
            werte[TAETIGKEIT] = erfassung.taetigkeit
            werte[SEIT] = erfassung.seit.toString()
        }
    }

    suspend fun beenden() {
        context.erfassungsDaten.edit { werte -> werte.clear() }             // <6>
    }
}
