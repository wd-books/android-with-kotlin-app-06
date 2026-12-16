# »läuft seit …« — Lösung zur Aufgabe aus Kapitel 6

Baut auf `kap06-01-erfassung` auf. Während eine Erfassung läuft, steht
unter der Schaltfläche, seit wann.

## Was sich gegenüber Schritt 1 geändert hat

Nur `MainActivity.kt`. `Erfassung` bekommt statt des `Boolean` den
Startzeitpunkt selbst:

- `laeuft: Boolean` wird zu `laufendSeit: LocalDateTime?`
- das `Boolean` entsteht in der Composable aus dem Wert, den sie
  ohnehin schon hat
- eine dritte Zeile zeigt `läuft seit …`, aber nur wenn `laufendSeit`
  gefüllt ist

Das ist derselbe Gedanke wie in Kapitel 6: Was sich ableiten lässt,
wird abgeleitet statt als zweiter Wert danebengestellt. Ein separates
`laeuft` neben `laufendSeit` könnte auseinanderlaufen.

## Was die Aufgabe offenlässt

Die zweite Hälfte der Aufgabe — die verstrichene Zeit mitlaufen lassen
— ist bewusst nicht gelöst. Ein Zustand ändert sich nur, wenn ihn
jemand ändert; eine Uhr, die von selbst weiterzählt, braucht einen
Antrieb. Das ist Thema des Coroutines-Kapitels.

## Starten

```bash
./gradlew :app:installDebug
```
