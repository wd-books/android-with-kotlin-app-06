# Die Uhr läuft mit — Lösung zur Aufgabe aus Kapitel 8

Baut auf `kap08-01-datenbank` auf. Während eine Erfassung läuft, steht
unter der Schaltfläche, seit wann sie läuft und wie lange schon — und
die Zeit zählt jede Sekunde weiter.

Das ist die zweite Hälfte der Aufgabe aus Kapitel 6 (`kap06-02-seit-wann`),
die dort offenbleiben musste: Ein Zustand ändert sich nur, wenn ihn
jemand ändert. Jetzt gibt es jemanden — eine Coroutine.

## Was sich gegenüber Schritt 1 geändert hat

Nur `UebersichtScreen.kt`:

- `Erfassung` bekommt statt `laeuft: Boolean` den Startzeitpunkt
  `laufendSeit: LocalDateTime?` und leitet das `Boolean` selbst ab
- die neue Composable `Laufzeit` hält die aktuelle Uhrzeit in einem
  Zustand und lässt ihn von einer Coroutine jede Sekunde neu setzen:

```kotlin
LaunchedEffect(seit) {
    while (true) {
        jetzt = LocalDateTime.now()
        delay(1.seconds)
    }
}
```

## Warum `while (true)` hier kein Problem ist

`LaunchedEffect` startet die Coroutine, wenn `Laufzeit` auf dem
Bildschirm erscheint, und bricht sie ab, wenn `Laufzeit` wieder
verschwindet — beim Stoppen, beim Wechsel ins Detail, beim Drehen.
`delay` ist die Stelle, an der der Abbruch greift. Die Schleife endet
also nicht von selbst, aber zuverlässig mit dem Bildschirm.

`delay` hält dabei nichts an: Die Coroutine gibt den Hauptthread ab und
meldet sich nach einer Sekunde zurück. Die Oberfläche bleibt die ganze
Zeit bedienbar.

## Starten

```bash
./gradlew :app:installDebug
```
