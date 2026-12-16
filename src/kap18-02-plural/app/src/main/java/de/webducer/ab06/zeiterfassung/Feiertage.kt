package de.webducer.ab06.zeiterfassung

import android.util.Log
import androidx.room3.ColumnInfo
import androidx.room3.Entity
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.JsonConvertException
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.time.LocalDate
import java.util.Locale

/** Ein Feiertag in einem Bundesland, mit Namen in einer Sprache. */
@Entity(primaryKeys = ["land", "datum", "sprache"])                        // <1>
data class Feiertag(
    val land: String,
    val datum: LocalDate,
    val name: String,
    @ColumnInfo(defaultValue = "DE") val sprache: String = "DE"             // <2>
)

/** Die Namen der Feiertage gibt es auf Deutsch und Englisch. */
fun feiertagssprache(locale: Locale): String =                             // <3>
    if (locale.language == "de") "DE" else "EN"

/**
 * Die Oberfläche fragt nur das Repository nach Feiertagen. Es
 * liest aus der Datenbank und holt fehlende Jahre aus dem Netz.
 */
class FeiertagRepository(
    private val dao: FeiertagDao,
    private val api: FeiertagApi
) {
    fun am(
        tag: LocalDate,
        land: Bundesland,
        sprache: String
    ): Flow<Feiertag?> = dao.am(land.code, tag, sprache)

    /** true, wenn das Jahr gespeichert ist, schon vorher oder jetzt. */
    suspend fun laden(
        jahr: Int,
        land: Bundesland,
        sprache: String
    ): Boolean {
        if (dao.anzahl(land.code, jahr, sprache) > 0) return true           // <4>
        return try {
            val feiertage = api.feiertage(jahr, land, sprache).map { dto ->
                Feiertag(
                    land = land.code,
                    datum = LocalDate.parse(dto.startDate),
                    name = dto.name.first().text,
                    sprache = sprache
                )
            }
            dao.speichern(feiertage)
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
