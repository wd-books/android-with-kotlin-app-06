# Wochen blättern — Lösung zur Aufgabe aus Kapitel 17

Baut auf `kap17-01-statistik` auf. In der Statistik blätterst du mit
den Pfeilen oben rechts zur Vorwoche und wieder zurück.

## Die Entscheidungen

- **Nicht in die Zukunft:** In der laufenden Woche ist »Nächste Woche«
  gesperrt
- **Titel:** »Diese Woche« für die laufende, sonst der Zeitraum, etwa
  »21.9. bis 27.9.«
- **Drehen:** Die gewählte Woche steckt in `rememberSaveable` und
  übersteht das Drehen, auch wenn die Statistik danach rechts neben der
  Liste steht

## Was sich gegenüber Schritt 1 geändert hat

`wochenstatistik` bleibt, wie sie war: Sie bekommt ihren Tag schon von
außen. In `MainActivity.kt` merkt sich die Statistik einen Tag statt
immer `LocalDate.now()` zu nehmen, und die Abfrage wandert mit:

```kotlin
var tag by rememberSaveable { mutableStateOf(heute) }
val woche by remember(tag) {
    dao.seit(tag.minusWeeks(1).atStartOfDay())
}.collectAsStateWithLifecycle(emptyList())
val statistik = wochenstatistik(tag, woche, wochenbeginn)
```

Die Abfrage liefert alles ab einer Woche vor dem gewählten Tag, für
eine frühere Woche also auch die Einträge der Wochen danach. Die
aussortieren muss niemand extra: Das erledigt schon `filter` in
`wochenstatistik`.

`StatistikScreen` bekommt `aktuelleWoche`, `onVorwoche` und
`onFolgewoche`, dazu zwei Symbole, `baseline_chevron_left_24.xml` und
`baseline_chevron_right_24.xml`.

## Starten

```bash
./gradlew :app:installDebug
```
