# Android-Apps selbst entwickeln — Quellcode zum Buch

Begleitcode zur Ausgabe 2026 von **»Android-Apps selbst entwickeln —
Mit Kotlin, Jetpack Compose und KI-gestützter Entwicklung«** von
Eugen Richter.

Durch das ganze Buch entsteht **eine** App: eine schlichte
Zeiterfassung. Zu jedem Kapitel liegen hier zwei fertig lauffähige
Code-Stände, der Stand am Kapitelende und die Lösung der Aufgabe — du
kannst an jeder Stelle einsteigen, vergleichen oder weiterbauen, ohne
vorherige Kapitel nachzuarbeiten.

## Wichtig: Öffne einen Unterordner, nicht dieses Repository

Jeder Ordner unter `src/` ist ein **vollständiges, eigenständiges
Android-Projekt** mit eigenem Gradle-Wrapper. Es gibt bewusst kein
Dach-Projekt, das alle zusammenfasst.

Öffnest du die Repository-Wurzel in »Android Studio«, siehst du deshalb
nur Ordner und kannst nichts starten. Öffne stattdessen genau einen
Code-Stand:

_File > Open_ → `src/kap18-01-mehrsprachig` → _Open_

Oder auf der Kommandozeile:

```bash
cd src/kap18-01-mehrsprachig
./gradlew :app:installDebug
```

Dafür muss Gradle das Android-SDK finden: Entweder hast du den Ordner
schon einmal in »Android Studio« geöffnet, dann steht der Pfad in
`local.properties`, oder die Umgebungsvariable `ANDROID_HOME` zeigt
darauf.

## Die Code-Stände

| Ordner | Kapitel | Worum es geht |
|--------|---------|---------------|
| `kap04-01-hallo-compose` | 4 — Hallo Compose | Kleinstes lauffähiges Compose-Projekt: `setContent`, eine eigene Composable, `@Preview` |
| `kap04-02-uhrzeit` | 4 — Aufgabe | Die Begrüßung zeigt zusätzlich die aktuelle Uhrzeit |
| `kap05-01-uebersicht` | 5 — Vom Text zur Übersicht | Tagesübersicht aus Kopfzeile und Karten: `Column`, `Row`, `Modifier`, `weight`, Material-3-Rollen |
| `kap05-02-kuerzel` | 5 — Aufgabe | Jede Karte bekommt ein Kürzel im farbigen Kreis |
| `kap06-01-erfassung` | 6 — Wenn die App sich etwas merkt | Einträge selbst aufnehmen: `remember`, `mutableStateOf`, `toMutableStateList`, State Hoisting |
| `kap06-02-seit-wann` | 6 — Aufgabe | Während einer laufenden Erfassung anzeigen, seit wann sie läuft |
| `kap07-01-detail` | 7 — Mehr als ein Bildschirm | Übersicht und Detail mit Navigation 3: Back Stack als Liste, `NavDisplay`, Ziele als `sealed interface`, `rememberSaveable` pro Bildschirm |
| `kap07-02-blaettern` | 7 — Aufgabe | Im Detail zum vorherigen und nächsten Eintrag blättern; oberstes Ziel ersetzen statt stapeln |
| `kap08-01-datenbank` | 8 — Einträge, die bleiben | Room 3 mit KSP, Coroutines und Flow, `LazyColumn`, gespeicherter Back Stack mit `@Serializable`-Zielen |
| `kap08-02-uhr` | 8 — Aufgabe | Die laufende Erfassung zählt jede Sekunde weiter: `LaunchedEffect` und `delay` |
| `kap09-01-bearbeiten` | 9 — Korrigieren erlaubt | Einträge bearbeiten, nachtragen und löschen: `AlertDialog` als Rückfrage, `TimePicker` und `DatePicker` als Auswahl, Formular mit Prüfung, Übersicht für einen wählbaren Tag |
| `kap09-02-tage` | 9 — Aufgabe | In der Übersicht zum Vortag und zum Folgetag blättern, aber nicht über heute hinaus |
| `kap10-01-adaptiv` | 10 — Platz für beides | Übersicht und Detail nebeneinander auf breiten Fenstern: Fensterklassen, Navigation 3 mit `ListDetailSceneStrategy`, Platzhalter, Zurück nur wo nötig |
| `kap10-02-hochformat` | 10 — Aufgabe | Zwei Spalten schon ab mittlerer Breite, etwa auf dem Tablet im Hochformat |
| `kap11-01-barrierefrei` | 11 — Für alle bedienbar | Semantik-Baum und TalkBack: Überschrift, zusammengefasste Angaben, Knöpfe mit Beschreibung; `FlowRow` für große Schrift |
| `kap11-02-fehlermeldung` | 11 — Aufgabe | Eigene Fehlermeldung für den Screenreader statt der allgemeinen |
| `kap12-01-hintergrund` | 12 — Über die App hinaus | Laufende Erfassung in DataStore, Erinnerung per WorkManager und Benachrichtigung, Tagesbericht über das Teilen-Menü |
| `kap12-02-antippen` | 12 — Aufgabe | Ein Tipp auf die Erinnerung öffnet die App |
| `kap13-01-feiertage` | 13 — Was der Kalender weiß | Feiertage aus dem Netz mit Ktor und kotlinx.serialization, Berechtigung `INTERNET`, Repository mit Room als Zwischenspeicher, automatische Migration, Einstellungen mit Bundesland, Snackbar bei Netzfehlern |
| `kap13-02-schulferien` | 13 — Aufgabe | Schulferien des Bundeslands als Zeitraum, zweite Migration, Schalter in den Einstellungen |
| `kap14-01-fotos` | 14 — Mit Bild belegt | Foto zum Eintrag über die Kamera-App und die Fotoauswahl, `FileProvider`, Verkleinern mit `ImageDecoder`, Fotogröße in den Einstellungen, Coil, Aufräumen beim Start |
| `kap14-02-kontakt` | 14 — Aufgabe | »Für wen?« über die Kontaktauswahl, ohne Berechtigung |
| `kap15-01-optimierung` | 15 — Schlank und schnell | Release-Variante mit Debug-Schlüssel, R8 über `optimization`, Modul `baselineprofile` mit Profil-Generator und Startmessung |
| `kap15-02-vollstaendig` | 15 — Aufgabe | Die App meldet mit `ReportDrawnAfter`, wann die Einträge geladen sind; die Messung wartet darauf |
| `kap16-01-testen` | 16 — Sicher ändern | Unit-Tests mit JUnit, `mitZeiten` aus `BearbeitenScreen` herausgelöst, Compose-Test für den Bearbeiten-Bildschirm |
| `kap16-02-tagesbericht` | 16 — Aufgabe | Ein Unit-Test für den Tagesbericht mit festem Tag |
| `kap17-01-statistik` | 17 — KI-gestützte Entwicklung | Wochenstatistik mit dem Agenten in »Android Studio«: `AGENTS.md`, Entscheidungen als Tests, `filter`/`groupBy`/`partition`/`fold`, eigener Bildschirm mit Balken |
| `kap17-02-blaettern` | 17 — Aufgabe | In der Statistik zur Vorwoche und zurück blättern; die Abfrage wandert mit |
| `kap18-01-mehrsprachig` | 18 — Mehr als eine Sprache | Alle Texte als Ressourcen mit Platzhaltern, englische Übersetzung, Datum und Uhrzeit nach Sprache und Gerät, App-Sprache, Pseudosprachen, Feiertagsnamen in der Sprache der App, Tests unabhängig von der Sprache |
| `kap18-02-plural` | 18 — Aufgabe | Die Kopfzeile zählt die Einträge, mit Einzahl und Mehrzahl über `<plurals>` |

In jedem Ordner liegt eine eigene `README.md`. Sie erklärt, worauf der
Stand aufbaut, was sich gegenüber dem vorigen geändert hat und welche
Grenzen er bewusst noch hat.

### Wie die Namen zu lesen sind

```
kap06-01-erfassung
   │  │  └── kurze Kennung des Themas
   │  └───── 01 = Stand am Kapitelende, 02 = Lösung zur Kapitelaufgabe
   └──────── Kapitelnummer im Buch
```

Jedes Kapitel baut auf dem `01`-Stand des vorigen auf, nicht auf der
Lösung zur Aufgabe. Die `02`-Stände sind Abstecher: Was du dort
einbaust, fehlt im nächsten Kapitel wieder.

## Was du brauchst

- **»Android Studio« Rabbit 2 (2026.2.2) oder neuer.** Damit sind alle
  Code-Stände getestet. Ältere Versionen kennen das verwendete
  Android-Gradle-Plugin womöglich noch nicht und brechen dann mit einer
  Versionsmeldung ab
- **Kein separates JDK.** »Android Studio« bringt seine eigene
  Java-Laufzeitumgebung mit
- **Ein Gerät zum Ausprobieren:** Emulator oder ein echtes Telefon ab
  **Android 11** (API 30). Die Abbildungen im Buch entstehen auf einem
  emulierten _Pixel 9a_

Beim ersten Öffnen lädt Gradle Abhängigkeiten herunter — das dauert
einige Minuten und braucht eine Internetverbindung. Danach läuft es aus
dem lokalen Zwischenspeicher.

Ohne Git kommst du auch an den Code: _Code > Download ZIP_ oben auf der
GitHub-Seite.

## Zu den Versionsnummern

Die Projekte entstehen mit dem Projekt-Assistenten von »Android Studio«
und behalten dessen Versionsstand. Bei dir werden dort andere Zahlen
stehen, und »Android Studio« markiert einige davon vermutlich als
veraltet — das ist normal und im Buch erklärt.

Maßgeblich ist immer die Datei `gradle/libs.versions.toml` im jeweiligen
Projekt, nicht diese README.

## Fehler gefunden?

Melde ihn als [Issue](../../issues) — gern mit Kapitelnummer und
Ordnername. Korrekturen und Aktualisierungen erscheinen zusätzlich auf
der Projektseite zum Buch.

## Lizenz

Der Code in diesem Repository steht unter der
[MIT-Lizenz](LICENSE). Du darfst ihn benutzen, verändern und in eigene
Projekte übernehmen — auch in kommerzielle. Behalte dabei den
Copyright-Hinweis aus der Lizenzdatei bei.

Das gilt für den **Code**. Der Text des Buchs, seine Abbildungen und
Diagramme sind davon nicht erfasst und bleiben urheberrechtlich
geschützt.
