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
 * Schulferien sind ein Zeitraum. jahr sagt, für welches Jahr sie
 * geladen wurden: Die Weihnachtsferien gehören zu zwei Jahren.
 */
@Entity(primaryKeys = ["land", "jahr", "von"])                              // <2>
data class Ferien(
    val land: String,
    val jahr: Int,
    val von: LocalDate,
    val bis: LocalDate,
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
    fun am(tag: LocalDate, land: Bundesland): Flow<Feiertag?> =
        dao.am(land.code, tag)

    fun ferienAm(tag: LocalDate, land: Bundesland): Flow<Ferien?> =
        dao.ferienAm(land.code, tag)

    /**
     * true, wenn das Jahr gespeichert ist, schon vorher oder jetzt.
     * Schulferien holt es nur, wenn sie in den Einstellungen an sind.
     */
    suspend fun laden(
        jahr: Int,
        land: Bundesland,
        mitFerien: Boolean
    ): Boolean {
        return try {
            if (dao.anzahl(land.code, jahr) == 0) {
                dao.speichern(
                    api.feiertage(jahr, land).map { dto ->
                        Feiertag(
                            land = land.code,
                            datum = LocalDate.parse(dto.startDate),
                            name = dto.name.first().text
                        )
                    }
                )
            }
            if (mitFerien && dao.ferienAnzahl(land.code, jahr) == 0) {      // <4>
                dao.speichernFerien(
                    api.schulferien(jahr, land).map { dto ->
                        Ferien(
                            land = land.code,
                            jahr = jahr,
                            von = LocalDate.parse(dto.startDate),
                            bis = LocalDate.parse(dto.endDate),
                            name = dto.name.first().text
                        )
                    }
                )
            }
            true
        } catch (e: IOException) {
            Log.w("Feiertage", "Kein Netz oder keine Antwort", e)
            false
        } catch (e: ResponseException) {
            Log.w("Feiertage", "Fehler vom Server", e)
            false
        } catch (e: JsonConvertException) {
            Log.w("Feiertage", "Antwort passt nicht", e)
            false
        }
    }
}
