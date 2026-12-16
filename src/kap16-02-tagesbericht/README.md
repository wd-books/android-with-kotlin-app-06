# Tagesbericht im Test — Lösung zur Aufgabe aus Kapitel 16

Baut auf `kap16-01-testen` auf. Der Tagesbericht aus Kapitel 12 bekommt
seinen Tag als Parameter und liefert für dieselben Werte immer denselben
Text. Damit lässt er sich lokal testen, ohne Emulator.

## Was sich gegenüber Schritt 1 geändert hat

Nur ein neuer Test: `TagesberichtTest` unter `app/src/test` prüft den
ganzen Text für zwei Einträge am Montag, 28. September 2026 — Kopfzeile,
eine Zeile je Eintrag und die Summe.

## Warum das so einfach geht

`tagesbericht` holt nichts selbst, weder den Tag noch die Einträge. Alles
kommt als Parameter herein. Hätte die Funktion das Datum mit
`LocalDate.now()` geholt, bestünde ein Test, der den erwarteten Text
festschreibt, nur an dem Tag, an dem er geschrieben wurde.

## Starten

```bash
./gradlew :app:testDebugUnitTest
```
