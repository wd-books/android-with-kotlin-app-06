# Was der Kalender weiß — Code-Stand zu Kapitel 13

Baut auf `kap12-01-hintergrund` auf. Die Übersicht nennt unter dem Datum
den Feiertag des gewählten Bundeslands. Die Feiertage kommen aus dem
Netz, einmal pro Jahr und Land, und liegen danach in der Datenbank:
Auch ohne Netz bleiben sie sichtbar.

## Was das Kapitel daran zeigt

- **Ktor Client** (`ktor` 3.6.2, Engine OkHttp): `FeiertagApi` fragt die
  [OpenHolidays API](https://www.openholidaysapi.org/) nach den
  Feiertagen eines Jahres, gefiltert nach Bundesland, und wandelt das
  JSON mit kotlinx.serialization in `FeiertagDto` um.
  `ignoreUnknownKeys` übergeht Felder, die die App nicht braucht;
  `expectSuccess` macht aus einer Fehlerantwort eine Ausnahme
- **Berechtigung** `INTERNET`: eine »normale« Berechtigung, gilt ab der
  Installation ohne Rückfrage
- **Repository**: Die Oberfläche fragt nur `FeiertagRepository` nach
  Feiertagen. Es liest aus Room und holt ein Jahr nur, wenn es noch
  nicht gespeichert ist. Kein Netz, eine Fehlerantwort oder unpassendes
  JSON führen zu `false` statt zu einem Absturz
- **Migration**: neue Entität `Feiertag`, Datenbank-Version 2,
  `AutoMigration(from = 1, to = 2)`. Dafür exportiert Room das Schema
  (Gradle-Plugin `androidx.room3`, Ordner `app/schemas`)
- **Einstellungen**: neuer Bildschirm mit den 16 Ländern als
  Aufklappliste (`ExposedDropdownMenuBox`), gespeichert in einer
  zweiten DataStore-Datei; darunter die Quellenangabe nach ODbL
- **Fehler sichtbar machen**: Snackbar mit »Erneut versuchen«, die
  stehen bleibt, bis sie jemand schließt

## Ausprobieren

- Über das Zahnrad in der Kopfzeile ein Bundesland wählen, dann in der
  Übersicht einen Feiertag ansteuern, etwa den 3. Oktober
- Im Emulator den Flugmodus einschalten
  (`adb shell cmd connectivity airplane-mode enable`) und ein anderes
  Bundesland wählen: Die Snackbar erscheint. Flugmodus aus, »Erneut
  versuchen«: Die Feiertage kommen
- Die App vorher mit `kap12-01-hintergrund` installieren und Einträge
  anlegen: Nach dem Update auf diesen Stand sind sie noch da

## Was sich gegenüber Kapitel 12 geändert hat

- `gradle/libs.versions.toml`, `build.gradle.kts`,
  `app/build.gradle.kts`: Ktor, Room-Gradle-Plugin mit `schemaDirectory`
- `AndroidManifest.xml`: Berechtigung `INTERNET`
- neu: `FeiertagApi.kt`, `Feiertage.kt`, `Einstellungen.kt`,
  `EinstellungenScreen.kt`, Symbol `baseline_settings_24`,
  `app/schemas/…/1.json` und `2.json`
- `ZeiterfassungDatenbank.kt`: `FeiertagDao`, Konverter für `LocalDate`,
  Version 2 mit automatischer Migration
- `ZeiterfassungApplication.kt`: Einstellungsspeicher und Repository
- `MainActivity.kt`: Ziel `Einstellungen`, Feiertag des Tages, Laden mit
  erneutem Versuch
- `UebersichtScreen.kt`: Feiertag unter dem Datum, Zahnrad, Snackbar

## Starten

```bash
./gradlew :app:installDebug
```
