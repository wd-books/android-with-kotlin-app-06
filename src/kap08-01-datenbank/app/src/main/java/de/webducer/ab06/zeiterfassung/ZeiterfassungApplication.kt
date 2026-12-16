package de.webducer.ab06.zeiterfassung

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * Lebt so lange wie der Prozess der App -- länger als jede Activity.
 * Deshalb hält sie die Datenbank: Beim Drehen entsteht die Activity
 * neu, die Datenbank bleibt dieselbe.
 */
class ZeiterfassungApplication : Application() {                            // <1>
    val datenbank: ZeiterfassungDatenbank by lazy {                          // <2>
        Room.databaseBuilder<ZeiterfassungDatenbank>(
            this,
            "zeiterfassung.db"
        )
            .setDriver(AndroidSQLiteDriver())                                // <3>
            .build()
    }
}
