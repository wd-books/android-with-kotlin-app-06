# KI-gestützte Entwicklung — Code-Stand zu Kapitel 17

Baut auf `kap16-01-testen` auf. Die App zeigt eine Statistik der
laufenden Woche: Stunden je Tag, Stunden je Tätigkeit, die Summe und
den Anteil am Wochenende. Im Kapitel entsteht sie mit dem Agenten in
»Android Studio«. Dieser Stand ist eine Fassung, die alle Tests
besteht. Deine eigene sieht anders aus, denn die KI antwortet nicht
zweimal gleich.

## Was das Kapitel daran zeigt

- **`AGENTS.md`** im Projektordner: Regeln, die »Android Studio« jeder
  Anfrage an den Agenten voranstellt (deutsche Namen, `Duration`, keine
  neuen Bibliotheken, Tests nie ändern, Semantik für TalkBack)
- **Entscheidungen als Tests:** `WochenstatistikTest` hält fest, dass
  die Woche am übergebenen Wochentag beginnt (Montag oder Sonntag), ein
  Eintrag über Mitternacht zum Tag seines Beginns zählt und Tage ohne
  Eintrag mit null erscheinen
- **Die Rechnung** `wochenstatistik` in `Statistik.kt`, ohne
  Android-Bezug: `filter`, `groupBy`, `map`, `partition` und `fold`.
  Mit `reduce` statt `fold` scheitert jede Woche mit einem freien Tag
  an `Empty collection can't be reduced.`
- **Der Bildschirm** `StatistikScreen` mit Balken je Tag und je
  Tätigkeit, Überschriften mit `heading()` und je Zeile einem
  TalkBack-Stopp. Erreichbar über das Symbol in der Kopfzeile der
  Übersicht, auf breiten Bildschirmen rechts neben der Liste
- **Eigene Abfrage:** Die Statistik liest die Einträge ab einer Woche
  vor heute selbst. Die Liste der Übersicht umfasst nur den Tag, den sie
  gerade zeigt
- **Wochenbeginn nach den Ländereinstellungen:** `MainActivity` liest
  ihn mit `WeekFields.of(Locale.getDefault()).firstDayOfWeek` und gibt
  ihn an `wochenstatistik` weiter. Die Rechnung selbst liest keine
  Einstellung. Der Emulator läuft ab Werk auf Englisch (USA), dort
  beginnt die Woche am Sonntag; mit Deutsch unter _Settings > System >
  Language & region_ am Montag

## Ausprobieren

- Unit-Tests: `./gradlew :app:testDebugUnitTest`
- Einträge an anderen Tagen trägst du nach: in der Übersicht einen Tag
  dieser Woche wählen, dann »Vergessen zu starten? Nachtragen«. Danach
  die Statistik neu öffnen

## Was sich gegenüber Kapitel 16 geändert hat

- neu: `AGENTS.md`
- neu: `Statistik.kt`, `StatistikScreen.kt`,
  `res/drawable/baseline_bar_chart_24.xml`
- neu: `app/src/test/.../WochenstatistikTest.kt`
- `MainActivity.kt`: Ziel `Statistik` als Detail-Bereich
- `UebersichtScreen.kt`: Symbol »Statistik« in der Kopfzeile

## Starten

```bash
./gradlew :app:installDebug
```
