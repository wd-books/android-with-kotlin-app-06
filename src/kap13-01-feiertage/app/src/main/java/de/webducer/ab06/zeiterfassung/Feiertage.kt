package de.webducer.ab06.zeiterfassung

import android.util.Log
import androidx.room3.Entity
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.JsonConvertException
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.time.LocalDate

/** Ein Feiertag in einem Bundesland, gespeichert in der Datenbank. */
@Entity(primaryKeys = ["land", "datum"])                                    // <1>
data class Feiertag(
    val land: String,
    val datum: LocalDate,
    val name: String
)

/**
 * Die Oberfläche fragt nur das Repository nach Feiertagen. Es
 * liest aus der Datenbank und holt fehlende Jahre aus dem Netz.
 */
class FeiertagRepository(
    private val dao: FeiertagDao,
    private val api: FeiertagApi
) {
    fun am(tag: LocalDate, land: Bundesland): Flow<Feiertag?> =             // <2>
        dao.am(land.code, tag)

    /** true, wenn das Jahr gespeichert ist, schon vorher oder jetzt. */
    suspend fun laden(jahr: Int, land: Bundesland): Boolean {
        if (dao.anzahl(land.code, jahr) > 0) return true                    // <3>
        return try {
            val feiertage = api.feiertage(jahr, land).map { dto ->
                Feiertag(                                                   // <4>
                    land = land.code,
                    datum = LocalDate.parse(dto.startDate),
                    name = dto.name.first().text
                )
            }
            dao.speichern(feiertage)
            true
        } catch (e: IOException) {                                          // <5>
            Log.w("Feiertage", "Kein Netz oder keine Antwort", e)
            false
        } catch (e: ResponseException) {                                    // <6>
            Log.w("Feiertage", "Fehler vom Server", e)
            false
        } catch (e: JsonConvertException) {                                 // <7>
            Log.w("Feiertage", "Antwort passt nicht", e)
            false
        }
    }
}
