# Tag für Tag — Lösung zur Aufgabe aus Kapitel 9

Baut auf `kap09-01-bearbeiten` auf. In der Kopfzeile der Übersicht
stehen links vom Kalender zwei Pfeile: einer zum Vortag, einer zum
Folgetag.

## Was sich gegenüber Schritt 1 geändert hat

- `UebersichtScreen.kt`: In `Kopfzeile` zwei `IconButton`, die
  `onTagChange` mit `tag.minusDays(1)` und `tag.plusDays(1)` aufrufen
- `res/drawable`: `baseline_chevron_left_24` und
  `baseline_chevron_right_24` (Vector Assets, mit _Enable auto mirroring
  for RTL layout_, weil sie in eine Richtung zeigen)

## Warum so wenig

Die Kopfzeile weiß bereits, welcher Tag gezeigt wird, und sie kann ihn
über `onTagChange` ändern lassen. Der Kalender nutzt genau das. Die
Pfeile tun dasselbe, nur mit einem ausgerechneten Tag statt einem
gewählten. Abfrage, Summe und Liste folgen von selbst, weil
`remember(tag)` in `ZeiterfassungApp` die Abfrage neu baut.

## In die Zukunft?

Der rechte Pfeil ist ausgegraut, solange die Übersicht heute zeigt:
`enabled = tag < LocalDate.now()`. Für morgen gibt es noch nichts zu
erfassen, und nachtragen lässt sich nur, was schon war.

## Starten

```bash
./gradlew :app:installDebug
```
