# Vollständig gezeichnet — Lösung zur Aufgabe aus Kapitel 15

Baut auf `kap15-01-optimierung` auf. Die App meldet, wann die Übersicht
wirklich fertig ist, und die Startmessung erfasst auch diese Zeit.

## Was sich gegenüber Schritt 1 geändert hat

In `MainActivity.kt`, in `ZeiterfassungApp`:

```kotlin
ReportDrawnAfter { abfrage.first() }
```

`first()` wartet auf die erste Antwort der Datenbank, auch wenn sie eine
leere Liste ist. `ReportDrawnWhen { eintraege.isNotEmpty() }` würde an
einem Tag ohne Einträge nie melden. Im Logcat erscheint nach `Displayed`
die Zeile `Fully drawn`.

In `StartupBenchmarks.kt` wartet der `measureBlock` danach, bis sich auf
dem Bildschirm nichts mehr ändert:

```kotlin
measureBlock = {
    startActivityAndWait()
    waitForStableInActiveWindow()
}
```

Ohne das scheitert die Messung mit `No RT frame slice associated with UI
thread frame slice ends after reportFullyDrawn`: Die Aufzeichnung endet
nach dem ersten Bild, bevor das Bild nach der Meldung gezeichnet ist.
Mit dem Warten steht in der Ausgabe zusätzlich `timeToFullDisplayMs`.

## Starten

```bash
./gradlew :app:installRelease
```
