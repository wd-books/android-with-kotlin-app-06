# Kürzel im Kreis — Lösung zur Aufgabe aus Kapitel 5

Baut auf `kap05-01-uebersicht` auf. Jede Karte trägt links ein Kürzel
aus den ersten beiden Buchstaben der Tätigkeit, in einem farbigen Kreis.

## Was sich gegenüber Schritt 1 geändert hat

Nur `MainActivity.kt`:

- neue Composable `Kuerzel` — eine `Box` mit `size(40.dp)`,
  `clip(CircleShape)` und `background(...primaryContainer)`, der Text
  darin über `contentAlignment = Alignment.Center` mittig
- in `EintragKarte` davor gesetzt, getrennt durch
  `Spacer(Modifier.width(12.dp))`

Die Reihenfolge der Modifier ist hier sichtbar: `clip` vor `background`
schneidet den Hintergrund zum Kreis. Umgekehrt bliebe das Quadrat
farbig, und nur der Inhalt wäre beschnitten.

Farben wieder aus dem Theme — `primaryContainer` für die Fläche,
`onPrimaryContainer` für die Schrift darauf. Das Paar garantiert den
Kontrast, auch wenn dynamische Farben das Schema verschieben.

## Offene Fragen aus der Aufgabe

Die beiden Fragen am Ende der Aufgabe sind Absicht und bleiben hier
unbeantwortet: Woher das Kürzel käme, wenn der Nutzer die Tätigkeit
selbst eintippt (Zustand, nächstes Kapitel), und was mit einer Liste
passiert, die länger wird als der Bildschirm (`LazyColumn`,
Persistenz-Kapitel).

## Starten

```bash
./gradlew :app:installDebug
```
