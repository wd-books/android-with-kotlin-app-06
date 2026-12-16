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
        "SELECT * FROM zeiteintrag " +
            "WHERE von >= :ab AND von < :bis ORDER BY von"
    )
    fun zwischen(
        ab: LocalDateTime,
        bis: LocalDateTime
    ): Flow<List<Zeiteintrag>>

    @Insert
    suspend fun einfuegen(eintrag: Zeiteintrag)

    @Update
    suspend fun aendern(eintrag: Zeiteintrag)

    @Delete
    suspend fun loeschen(eintrag: Zeiteintrag)

    @Query(
        "SELECT foto FROM zeiteintrag WHERE foto IS NOT NULL"
    )
    suspend fun fotos(): List<String>
}

@Dao
interface FeiertagDao {
    @Query(
        "SELECT * FROM feiertag WHERE land = :land " +
            "AND datum = :tag AND sprache = :sprache"
    )
    fun am(
        land: String,
        tag: LocalDate,
        sprache: String
    ): Flow<Feiertag?>

    @Query(
        "SELECT COUNT(*) FROM feiertag WHERE land = :land " +
            "AND datum LIKE :jahr || '-%' AND sprache = :sprache"
    )
    suspend fun anzahl(land: String, jahr: Int, sprache: String): Int

    @Upsert
    suspend fun speichern(feiertage: List<Feiertag>)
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
    entities = [Zeiteintrag::class, Feiertag::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4)                                     // <1>
    ]
)
@ColumnTypeConverters(Konverter::class)
abstract class ZeiterfassungDatenbank : RoomDatabase() {
    abstract fun zeiteintragDao(): ZeiteintragDao
    abstract fun feiertagDao(): FeiertagDao
}
