# Einträge zählen — Lösung zur Aufgabe aus Kapitel 18

Baut auf `kap18-01-mehrsprachig` auf. Die Kopfzeile nennt die Zahl der
Einträge: »4 h 0 min in 3 Einträgen erfasst«, auf Englisch »4 h 0 min
tracked in 3 entries«.

## Die Entscheidungen

- **Ein Eintrag:** »in 1 Eintrag erfasst«, »tracked in 1 entry«. Die
  Form wählt Android über `<plurals>`
- **Kein Eintrag:** bleibt »0 min erfasst« wie bisher. Die Menge
  `zero` hilft hier nicht: Deutsch und Englisch nutzen sie nicht, Android
  nimmt bei 0 die Form `other`. Deshalb entscheidet ein `if` vorher

## Was sich gegenüber Schritt 1 geändert hat

- `res/values/strings.xml` und `res/values-en/strings.xml`: neu
  `<plurals name="erfasst_in_eintraegen">` mit den Formen `one` und
  `other`, jede mit zwei Platzhaltern
- `UebersichtScreen.kt`: `Kopfzeile` bekommt `anzahl` und nimmt
  `pluralStringResource`. Die Anzahl steht zweimal im Aufruf: einmal,
  um die Form zu wählen, einmal für den Platzhalter `%1$d`

## Starten

```bash
./gradlew :app:installDebug
```
