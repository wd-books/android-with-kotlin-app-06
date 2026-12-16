package de.webducer.ab06.zeiterfassung

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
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

@Dao
interface FeiertagDao {
    @Query(
        "SELECT * FROM feiertag WHERE land = :land AND datum = :tag"
    )
    fun am(land: String, tag: LocalDate): Flow<Feiertag?>

    @Query(
        "SELECT COUNT(*) FROM feiertag " +
            "WHERE land = :land AND datum LIKE :jahr || '-%'"
    )
    suspend fun anzahl(land: String, jahr: Int): Int

    @Upsert
    suspend fun speichern(feiertage: List<Feiertag>)

    @Query(
        "SELECT * FROM ferien WHERE land = :land " +                        // <5>
            "AND von <= :tag AND bis >= :tag LIMIT 1"
    )
    fun ferienAm(land: String, tag: LocalDate): Flow<Ferien?>

    @Query(
        "SELECT COUNT(*) FROM ferien WHERE land = :land AND jahr = :jahr"
    )
    suspend fun ferienAnzahl(land: String, jahr: Int): Int

    @Upsert
    suspend fun speichernFerien(ferien: List<Ferien>)
}

/**
 * SQLite kennt weder LocalDateTime noch LocalDate, Room speichert
 * beides als Text.
 */
object Konverter {
    @ColumnTypeConverter
    fun zuText(zeitpunkt: LocalDateTime): String = zeitpunkt.toString()

    @ColumnTypeConverter
    fun ausText(text: String): LocalDateTime = LocalDateTime.parse(text)

    @ColumnTypeConverter
    fun datumZuText(datum: LocalDate): String = datum.toString()

    @ColumnTypeConverter
    fun textZuDatum(text: String): LocalDate = LocalDate.parse(text)
}

@Database(
    entities = [Zeiteintrag::class, Feiertag::class, Ferien::class],
    version = 3,                                                            // <6>
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3)
    ]
)
@ColumnTypeConverters(Konverter::class)
abstract class ZeiterfassungDatenbank : RoomDatabase() {
    abstract fun zeiteintragDao(): ZeiteintragDao
    abstract fun feiertagDao(): FeiertagDao
}
