# Übersicht und Detail — Code-Stand zu Kapitel 7

Baut auf `kap06-01-erfassung` auf. Ein Tipp auf eine Karte öffnet einen
eigenen Bildschirm mit den Angaben zum Eintrag. Zurück führt wieder zur
Übersicht — über den Pfeil oben links ebenso wie über die Zurück-Geste
des Systems.

## Was das Kapitel daran zeigt

- **Navigation 3** als neue Abhängigkeit: zwei Einträge im
  Versionskatalog, zwei Zeilen in `app/build.gradle.kts`
- **Der Back Stack ist eine gewöhnliche Liste.** `mutableStateListOf<Ziel>`
  hält die Ziele, `+=` navigiert vorwärts, `removeLastOrNull()` zurück.
  `NavDisplay` zeigt das oberste Ziel und leitet die Zurück-Geste an
  `onBack` weiter
- **Ziele als `sealed interface`:** `Ziel.Uebersicht` und
  `Ziel.Detail(index)`. Der Schlüssel sagt, *welcher* Eintrag gemeint
  ist, nicht *wie er aussieht*
- **Zustand nach oben, zum zweiten Mal:** Die Liste liegt über
  `NavDisplay`, weil beide Bildschirme sie brauchen. Text und
  Startzeitpunkt der Erfassung braucht nur die Übersicht, sie bleiben
  dort — mit `rememberSaveable`, damit sie den Abstecher ins Detail
  überleben
- **Ein Bildschirm, eine Datei:** `UebersichtScreen.kt` und
  `DetailScreen.kt`, jeder mit eigenem `Scaffold` und eigener Preview

## Was sich gegenüber Kapitel 6 geändert hat

- `gradle/libs.versions.toml`, `app/build.gradle.kts`: Navigation 3
- `MainActivity.kt`: nur noch Activity, Ziele und `NavDisplay`
- `UebersichtScreen.kt` (neu): der Bildschirm aus Kapitel 6, jetzt mit
  antippbaren Karten
- `DetailScreen.kt` (neu): App-Leiste mit Zurück-Pfeil, darunter Datum,
  Beginn, Ende und Dauer
- `Zeiteintrag.kt`: `alsDatum()` für »Mittwoch, 23. September 2026«
- `res/drawable/baseline_arrow_back_24.xml` (neu): der Pfeil, angelegt
  über _New > Vector Asset_. Die Zeile `android:tint` ist entfernt — sie
  verweist auf eine Farbe aus AppCompat, die ein reines Compose-Projekt
  nicht kennt

## Zwei Prüfungen, die nach Vorsicht aussehen

```kotlin
if (backStack.last() == Ziel.Uebersicht) backStack += Ziel.Detail(index)
if (backStack.size > 1) backStack.removeLastOrNull()
```

Beide beheben Fehler, die im Emulator nachgestellt sind, keine
ausgedachten. Tippt man schnell zweimal,
kann der zweite Tipp noch den Bildschirm treffen, der gerade
ausgeblendet wird: auf der Übersicht landen dann zwei Details auf dem
Stapel, im Detail räumt der Pfeil den Stapel ganz leer — und `NavDisplay`
bricht mit `NavDisplay backstack cannot be empty` ab.

## Bekannte Grenzen

- **Drehen führt zurück zur Übersicht.** Der Back Stack liegt in
  `remember`, die Liste ebenfalls; beide beginnen nach dem Neuaufbau der
  Activity von vorn. Einen gespeicherten Back Stack gibt es
  (`rememberNavBackStack`), er wäre hier aber gefährlich: `Detail(2)`
  überlebte das Drehen, der dritte Eintrag nicht. Beides zieht im
  Persistenz-Kapitel gemeinsam um
- **Der Index ist eine Position, keine Identität.** Solange Einträge nur
  hinten dazukommen, ist das harmlos. Sobald sich Einträge löschen oder
  umsortieren lassen, braucht jeder Eintrag eine feste Kennung — die
  liefert die Datenbank

## Starten

```bash
./gradlew :app:installDebug
```
