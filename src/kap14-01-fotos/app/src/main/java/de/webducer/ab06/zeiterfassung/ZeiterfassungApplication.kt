package de.webducer.ab06.zeiterfassung

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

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

    val feiertage: FeiertagRepository by lazy {
        FeiertagRepository(datenbank.feiertagDao(), FeiertagApi())
    }

    val einstellungen: Einstellungsspeicher by lazy {
        Einstellungsspeicher(this)
    }

    val fotoablage: Fotoablage by lazy { Fotoablage(this) }

    override fun onCreate() {
        super.onCreate()
        Erinnerung.kanalAnlegen(this)
        MainScope().launch {                                                // <1>
            val benutzt = datenbank.zeiteintragDao().fotos()
            fotoablage.aufraeumen(benutzt)
        }
    }
}
