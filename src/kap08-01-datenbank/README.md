# Einträge in der Datenbank — Code-Stand zu Kapitel 8

Baut auf `kap07-01-detail` auf. Die Einträge liegen jetzt in einer
Datenbank und überstehen Drehen, Beenden und Neustart. Die App startet
deshalb leer; die Beispieldaten gibt es nur noch in der Preview.

## Was das Kapitel daran zeigt

- **Room 3** (`androidx.room3`) mit **KSP**: `Zeiteintrag` wird zur
  Tabelle (`@Entity`), `ZeiteintragDao` beschreibt die Zugriffe, und
  `ZeiterfassungDatenbank` hält beides zusammen
- **Coroutines:** Schreiben ist eine `suspend`-Funktion und läuft über
  `scope.launch` im Hintergrund. Room 3 lässt gar nichts anderes zu —
  jede DAO-Funktion ist `suspend` oder liefert einen `Flow`
- **Flow:** `seit(...)` liefert nach jeder Änderung die neue Liste.
  `collectAsStateWithLifecycle` macht daraus Compose-Zustand; die
  Oberfläche folgt der Datenbank von selbst
- **Feste Kennung:** `id` vergibt die Datenbank. Das Detail-Ziel trägt
  jetzt die `id` statt eines Index
- **Gespeicherter Back Stack:** `rememberNavBackStack` mit
  `@Serializable`-Zielen, die `NavKey` erfüllen. Nach dem Drehen steht
  das Detail noch da
- **`LazyColumn`** statt `Column`: Die Liste scrollt, und `key = { it.id }`
  hält jede Karte ihrem Eintrag zu

## Was sich gegenüber Kapitel 7 geändert hat

- `gradle/libs.versions.toml`, `build.gradle.kts` (Projekt und `app`):
  Plugins für KSP und Kotlin-Serialisierung, Room 3 und
  `lifecycle-runtime-compose`
- `AndroidManifest.xml`: `android:name=".ZeiterfassungApplication"`
- `Zeiteintrag.kt`: `@Entity`, `id` als Primärschlüssel, `dauer` als
  Getter ohne eigenes Feld
- `ZeiterfassungDatenbank.kt` (neu): DAO, Konverter für
  `LocalDateTime`, Datenbank
- `ZeiterfassungApplication.kt` (neu): hält die Datenbank für den ganzen
  Prozess
- `MainActivity.kt`: Einträge aus der Datenbank, gespeicherter Back Stack
- `UebersichtScreen.kt`: `LazyColumn`, Hinweis bei leerer Liste,
  Klick liefert die `id`

## Bekannte Grenzen

- **Die Übersicht zeigt nur heute.** Einträge früherer Tage bleiben in
  der Datenbank, die Abfrage beginnt aber um Mitternacht des aktuellen
  Tags. Bleibt die App über Mitternacht offen, gilt bis zum nächsten
  Start noch der alte Tag
- **Die laufende Erfassung ist flüchtig.** Nur fertige Einträge stehen
  in der Datenbank. Der Start einer laufenden Erfassung steckt im
  Zustand der Übersicht (`rememberSaveable`): Er übersteht das Drehen,
  aber nicht das Wegwischen der App oder einen Neustart. Einen festen
  Platz bekommt er in Kapitel 12 mit DataStore
- **Keine Migrationen.** Ändert sich `Zeiteintrag`, verlangt Room eine
  neue Version samt Migration. Während der Entwicklung reicht es, die
  App zu deinstallieren; für veröffentlichte Apps braucht es eine
  Migration, sonst gehen Daten verloren
- **Noch kein ViewModel.** Die Daten werden direkt in `ZeiterfassungApp`
  gesammelt. Für eine App dieser Größe genügt das; sobald Logik
  dazukommt, bekommt sie einen eigenen Ort

## Starten

```bash
./gradlew :app:installDebug
```
