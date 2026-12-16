package de.webducer.ab06.zeiterfassung

import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface ZeiteintragDao {
    @Query("SELECT * FROM zeiteintrag WHERE von >= :ab ORDER BY von")
    fun seit(ab: LocalDateTime): Flow<List<Zeiteintrag>>

    @Query(
        "SELECT * FROM zeiteintrag " +                                      // <1>
            "WHERE von >= :ab AND von < :bis ORDER BY von"
    )
    fun zwischen(
        ab: LocalDateTime,
        bis: LocalDateTime
    ): Flow<List<Zeiteintrag>>

    @Insert
    suspend fun einfuegen(eintrag: Zeiteintrag)

    @Update
    suspend fun aendern(eintrag: Zeiteintrag)                               // <2>

    @Delete
    suspend fun loeschen(eintrag: Zeiteintrag)                              // <3>
}

/** SQLite kennt kein LocalDateTime, Room speichert es als Text. */
object Konverter {
    @ColumnTypeConverter
    fun zuText(zeitpunkt: LocalDateTime): String = zeitpunkt.toString()

    @ColumnTypeConverter
    fun ausText(text: String): LocalDateTime = LocalDateTime.parse(text)
}

@Database(
    entities = [Zeiteintrag::class],
    version = 1,
    exportSchema = false
)
@ColumnTypeConverters(Konverter::class)
abstract class ZeiterfassungDatenbank : RoomDatabase() {
    abstract fun zeiteintragDao(): ZeiteintragDao
}
