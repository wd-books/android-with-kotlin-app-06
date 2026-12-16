# Für alle bedienbar — Code-Stand zu Kapitel 11

Baut auf `kap10-01-adaptiv` auf. Die App sieht fast aus wie vorher,
aber sie sagt mehr: Ein Screenreader wie TalkBack erkennt die
Überschrift, liest Bezeichnung und Wert zusammen und weiß bei den
Uhrzeit-Knöpfen, wofür sie stehen. Bei großer Schrift bleiben die Namen
der Tätigkeiten ganz.

## Was das Kapitel daran zeigt

- **Semantik-Baum:** Compose beschreibt jede Oberfläche zusätzlich als
  Baum aus Knoten mit Text, Rolle und Aktionen. TalkBack liest diesen
  Baum, nicht die Pixel
- **`heading()`**: »Heute« ist eine Überschrift, zu der TalkBack springen
  kann
- **`semantics(mergeDescendants = true)`**: `Angabe` wird ein Stopp
  statt zwei (»Datum. Freitag, 25. September 2026«)
- **`contentDescription` und `clearAndSetSemantics`**: Der Uhrzeit-Knopf
  sagt »Beginn. 10:45. Button«; die sichtbare Bezeichnung darüber wird
  für TalkBack ausgeblendet, damit sie nicht doppelt kommt. Die
  Beschreibung trägt nur die Bezeichnung: Sie ersetzt den Text im Knopf
  nicht, TalkBack liest beides. Mit der Uhrzeit darin hieß es
  »Beginn 10:45. 10:45. Button«
- **`FlowRow`**: Bei großer Schrift rutscht die Dauer in eine eigene
  Zeile, statt den Namen mitten im Wort umzubrechen
- **Nichts nur gekürzt zeigen:** Die Tätigkeit steht im Detail auch im
  Inhalt, nicht nur im Titel, der bei großer Schrift abgeschnitten wird

## Was schon stimmte

- **Kontrast:** im Emulator gemessen 4,9 : 1 für die Texte auf den
  Karten, 6,0 : 1 auf dem Hintergrund (hell), 6,6 : 1 und 8,4 : 1
  (dunkel). WCAG AA verlangt 4,5 : 1
- **Berührungsflächen:** Knöpfe und Symbolknöpfe sind 48 dp groß, auch
  wo sie nur 40 oder 24 dp hoch aussehen

## Was sich gegenüber Kapitel 10 geändert hat

- `UebersichtScreen.kt`: Überschrift, `FlowRow` in der Karte
- `DetailScreen.kt`: `Angabe` fasst zusammen, Tätigkeit als erste Angabe
- `ZeitFeld.kt`, `DatumFeld.kt`: Beschreibung für den Knopf, Bezeichnung
  ausgeblendet

## Starten

```bash
./gradlew :app:installDebug
```

TalkBack im Emulator ausschalten, wenn man sich darin verirrt hat
(macOS und Linux; im Kapitel steht der Weg über die Oberfläche):

```bash
adb shell settings put secure enabled_accessibility_services '""'
```
