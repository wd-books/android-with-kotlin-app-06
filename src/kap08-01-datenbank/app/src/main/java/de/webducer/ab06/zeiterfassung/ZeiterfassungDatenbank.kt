package de.webducer.ab06.zeiterfassung

import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.RoomDatabase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface ZeiteintragDao {                                                  // <1>
    @Query(                                                                 // <2>
        "SELECT * FROM zeiteintrag WHERE von >= :ab ORDER BY von"
    )
    fun seit(ab: LocalDateTime): Flow<List<Zeiteintrag>>                    // <3>

    @Insert
    suspend fun einfuegen(eintrag: Zeiteintrag)                             // <4>
}

/** SQLite kennt kein LocalDateTime, Room speichert es als Text. */
object Konverter {                                                          // <5>
    @ColumnTypeConverter
    fun zuText(zeitpunkt: LocalDateTime): String = zeitpunkt.toString()

    @ColumnTypeConverter
    fun ausText(text: String): LocalDateTime = LocalDateTime.parse(text)
}

@Database(
    entities = [Zeiteintrag::class],
    version = 1,
    exportSchema = false                                                    // <6>
)
@ColumnTypeConverters(Konverter::class)
abstract class ZeiterfassungDatenbank : RoomDatabase() {
    abstract fun zeiteintragDao(): ZeiteintragDao                            // <7>
}
