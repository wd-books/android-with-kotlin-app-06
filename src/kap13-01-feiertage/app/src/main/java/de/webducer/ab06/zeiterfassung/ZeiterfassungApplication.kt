package de.webducer.ab06.zeiterfassung

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * Lebt so lange wie der Prozess der App -- länger als jede Activity.
 * Deshalb hält sie die Datenbank: Beim Drehen entsteht die Activity
 * neu, die Datenbank bleibt dieselbe.
 */
class ZeiterfassungApplication : Application() {
    val datenbank: ZeiterfassungDatenbank by lazy {
        Room.databaseBuilder<ZeiterfassungDatenbank>(
            this,
            "zeiterfassung.db"
        )
            .setDriver(AndroidSQLiteDriver())
            .build()
    }

    val erfassungsspeicher: Erfassungsspeicher by lazy {
        Erfassungsspeicher(this)
    }

    val feiertage: FeiertagRepository by lazy {                             // <1>
        FeiertagRepository(datenbank.feiertagDao(), FeiertagApi())
    }

    val einstellungen: Einstellungsspeicher by lazy {
        Einstellungsspeicher(this)
    }

    override fun onCreate() {
        super.onCreate()
        Erinnerung.kanalAnlegen(this)
    }
}
