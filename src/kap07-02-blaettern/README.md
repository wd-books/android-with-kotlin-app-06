# Blättern im Detail — Lösung zur Aufgabe aus Kapitel 7

Baut auf `kap07-01-detail` auf. Unter den Angaben stehen zwei
Schaltflächen, _Vorheriger_ und _Nächster_. Am Anfang und am Ende der
Liste ist die jeweilige Schaltfläche gesperrt.

## Was sich gegenüber Schritt 1 geändert hat

- `DetailScreen.kt`: zwei neue Parameter vom Typ `(() -> Unit)?`. `null`
  heißt »in diese Richtung geht es nicht weiter« — ein zusätzliches
  `Boolean` ist nicht nötig
- `MainActivity.kt`: Der Host entscheidet, ob es einen Nachbarn gibt,
  und reicht entweder eine Funktion oder `null` hinunter

## Die eigentliche Frage der Aufgabe

Soll _Zurück_ nach dem Blättern zum zuletzt angesehenen Eintrag führen
oder gleich zur Übersicht? Beides ist eine Zeile:

```kotlin
backStack += Ziel.Detail(ziel.index + 1)                     // Stapel wächst
backStack[backStack.lastIndex] = Ziel.Detail(ziel.index + 1) // oberstes Ziel ersetzt
```

Die Lösung ersetzt. Wer durch zehn Einträge blättert, will danach nicht
zehnmal zurück — der Stapel beschreibt, *woher* man kam, nicht jeden
Zwischenschritt.

Über das Ende hinaus springt auch ein schneller Doppeltipp nicht: Jede
Funktion rechnet mit dem Index, der beim Zeichnen des Bildschirms galt,
und am letzten Eintrag gibt es gar keine Funktion mehr, nur `null`.

## Starten

```bash
./gradlew :app:installDebug
```
