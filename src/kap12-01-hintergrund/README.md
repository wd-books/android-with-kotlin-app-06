# Über die App hinaus — Code-Stand zu Kapitel 12

Baut auf `kap11-01-barrierefrei` auf. Drei Dinge reichen jetzt über die
geöffnete App hinaus: Eine laufende Erfassung übersteht das Wegwischen,
nach vier Stunden erinnert eine Benachrichtigung ans Stoppen, und der Tag
lässt sich als Text an andere Apps weitergeben.

## Was das Kapitel daran zeigt

- **DataStore** (`datastore-preferences` 1.2.1): `Erfassungsspeicher`
  legt Tätigkeit und Startzeit in einer kleinen Datei ab und liefert sie
  als `Flow` zurück. Ersetzt das `rememberSaveable` aus der Übersicht,
  das beim Wegwischen verloren ging
- **WorkManager** (`work-runtime` 2.12.0): `Erinnerung.planen` legt einen
  einmaligen Auftrag mit vier Stunden Wartezeit an, eindeutig benannt
  und beim Stoppen gestrichen. `ErinnerungsWorker` fragt den Speicher,
  ob noch etwas läuft
- **Benachrichtigung**: Kanal beim Start der App, Erlaubnis
  `POST_NOTIFICATIONS` im Manifest und ab Android 13 zur Laufzeit,
  beim ersten Starten einer Erfassung
- **Teilen**: `Intent.ACTION_SEND` mit `createChooser`, Knopf in der
  Kopfzeile neben dem Kalender, nur wenn es Einträge gibt.
  `tagesbericht(tag, eintraege)` bekommt den Tag, den die Übersicht
  zeigt, denn geteilt wird auch ein vergangener Tag

## Ausprobieren

- Erfassung starten, die App in der Übersicht der letzten Apps
  wegwischen, neu öffnen: Die Erfassung läuft weiter
- Für die Erinnerung in `Erinnerung.kt` vorübergehend
  `setInitialDelay(15, TimeUnit.SECONDS)` eintragen. Die Benachrichtigung
  kommt auch, wenn die App weggewischt ist. Nach _Beenden erzwingen_
  kommt sie erst, wenn die App wieder gestartet wurde

## Was sich gegenüber Kapitel 11 geändert hat

- `gradle/libs.versions.toml`, `app/build.gradle.kts`: DataStore und
  WorkManager
- `AndroidManifest.xml`: Erlaubnis `POST_NOTIFICATIONS`
- neu: `LaufendeErfassung.kt`, `Erinnerung.kt`, `Tagesbericht.kt`,
  Symbole `baseline_timer_24`, `baseline_share_24`
- `ZeiterfassungApplication.kt`: Speicher, Kanal in `onCreate`
- `MainActivity.kt`: `starten` und `stoppen`, Frage nach der Erlaubnis
- `UebersichtScreen.kt`: laufende Erfassung von außen, Teilen-Knopf

## Starten

```bash
./gradlew :app:installDebug
```
