# Bearbeiten und Löschen — Code-Stand zu Kapitel 9

Baut auf `kap08-01-datenbank` auf. Das Detail bekommt in der App-Leiste
zwei Symbole: Der Stift öffnet ein Formular, in dem sich Tätigkeit,
Datum, Beginn und Ende ändern lassen. Der Papierkorb löscht den Eintrag,
aber erst nach einer Rückfrage. In der Übersicht wählt das
Kalendersymbol den Tag, den sie zeigt, und _Vergessen zu starten?
Nachtragen_ öffnet dasselbe Formular für einen neuen Eintrag.

## Was das Kapitel daran zeigt

- **Ein Dialog ist Zustand.** `if (offen) AlertDialog(...)`: Es gibt
  kein `show()` und kein `dismiss()`. Der Dialog ist da, solange die
  Composable aufgerufen wird. `onDismissRequest` meldet nur, dass die
  Nutzerin daneben getippt oder zurückgewischt hat — schließen muss der
  Code selbst
- **Rückfrage nur vor dem Unumkehrbaren:** `AlertDialog` vor dem
  Löschen, benannt mit der Handlung (»Löschen«), nicht mit »OK«
- **Auswahl statt Eintippen:** `TimePicker` im `TimePickerDialog`, den
  »Material 3« seit Version 1.4 fertig mitbringt. `is24Hour = true`
  passt die Auswahl an die Anzeige der App an. Das Datum wählt ein
  `DatePicker` im `DatePickerDialog`. Seit »Material 3« 1.5 braucht
  keiner von beiden ein `@OptIn`
- **Der `DatePicker` rechnet in UTC:** Er liefert Millisekunden seit dem
  1. Januar 1970, 0 Uhr UTC. `DatumFeld.kt` rechnet über ganze Tage
  (`toEpochDay`, `ofEpochDay`) um und braucht damit keine Zeitzone.
  Mit `atZone(ZoneId.systemDefault())` landete man westlich von
  Greenwich einen Tag zu früh
- **Formular als Entwurf:** Die Felder arbeiten auf Kopien der Werte.
  Der geänderte Eintrag entsteht bei jeder Recomposition neu mit
  `copy` — so behält er seine `id`. Erst _Speichern_ schreibt ihn in die
  Datenbank, _Abbrechen_ vergisst ihn einfach
- **Prüfen, bevor gespeichert wird:** Leere Tätigkeit → `isError`,
  `supportingText`, _Speichern_ gesperrt
- **Room:** `@Update` und `@Delete` finden die Zeile über den
  Primärschlüssel. `zwischen` liest die Einträge eines Tages; der Tag
  steckt in `ZeiterfassungApp`, und `remember(tag)` baut die Abfrage neu,
  sobald er sich ändert
- **Nachtragen:** ein neuer Eintrag hat die `id` 0. Das Formular merkt
  daran, dass es »Eintrag nachtragen« heißen muss, und der Aufrufer
  nimmt `einfuegen` statt `aendern`
- **Drei Ebenen im Back Stack:** `schliesse(ziel)` entfernt ein Ziel nur,
  wenn es oben liegt. Die Prüfung `size > 1` aus Kapitel 7 reicht nicht
  mehr — ein Doppeltipp auf das X schlösse Formular *und* Detail

## Was sich gegenüber Kapitel 8 geändert hat

- `ZeiterfassungDatenbank.kt`: `zwischen` (Einträge eines Tages),
  `aendern` (`@Update`) und `loeschen` (`@Delete`) im DAO. Die Tabelle
  bleibt gleich, deshalb bleibt auch die `version` bei 1
- `Zeiteintrag.kt`: `alsUhrzeit()` zusätzlich für `LocalTime`,
  `alsDatum()` zusätzlich für `LocalDate`, `alsTag()` als kurzes Datum
  für die Kopfzeile
- `res/drawable`: `baseline_edit_24`, `baseline_delete_24`,
  `baseline_close_24`, `baseline_calendar_today_24` (Vector Assets, ohne
  `android:tint`)
- `ZeitFeld.kt` (neu): zeigt eine Uhrzeit, ein Tipp öffnet die Auswahl
- `DatumFeld.kt` (neu): dasselbe für ein Datum, dazu `DatumAuswahl`, der
  Kalender als Dialog
- `BearbeitenScreen.kt` (neu): das Formular, mit Datum
- `DetailScreen.kt`: Symbole in der App-Leiste, `LoeschenKnopf` mit
  Rückfrage
- `UebersichtScreen.kt`: Kopfzeile mit dem gezeigten Tag und dem
  Kalendersymbol, Schaltfläche zum Nachtragen
- `MainActivity.kt`: Zustand `tag`, Ziele `Bearbeiten` und `Nachtragen`,
  `schliesse`, Einträge ändern, nachtragen und löschen

## Bekannte Grenzen

- **Über Mitternacht:** Liegt das Ende vor dem Beginn, gilt es als
  Uhrzeit des Folgetags — das Formular sagt das neben der Dauer dazu
- **Gelöscht ist gelöscht.** Es gibt kein Rückgängig. Deshalb die
  Rückfrage
- **Die eingebauten Beschriftungen des `TimePicker`** folgen der
  Gerätesprache, nicht der App. Auf einem englisch eingestellten
  Emulator liest ein Screenreader die Ziffern als »9 hours« vor

## Starten

```bash
./gradlew :app:installDebug
```
