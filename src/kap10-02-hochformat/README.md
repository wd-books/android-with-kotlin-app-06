# Zwei Spalten schon im Hochformat — Lösung zur Aufgabe aus Kapitel 10

Baut auf `kap10-01-adaptiv` auf. Ein Tablet im Hochformat ist rund
800 dp breit und damit _medium_. Die Standard-Anordnung zeigt dort nur
einen Bereich; diese Lösung zeigt schon ab 600 dp zwei.

## Was sich gegenüber Schritt 1 geändert hat

Nur eine Zeile in `MainActivity.kt`:

```kotlin
val anordnung = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(fenster)
    .ohneAutoFokus()
```

Alles andere folgt von selbst: `nebeneinander` liest die Zahl der
Bereiche aus derselben Anordnung, der Zurück-Pfeil verschwindet also
auch im Hochformat.

## Lohnt sich das?

Bei 800 dp bleiben neben der Liste (360 dp) gut 400 dp für das Detail —
so viel wie ein Telefon. Für Detail und Formular dieser App reicht das.
Wer breitere Inhalte zeigt, etwa Tabellen, bleibt besser bei einem
Bereich.

## Starten

```bash
./gradlew :app:installDebug
```
