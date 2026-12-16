# Zeiterfassung

Android-App zum Erfassen von Arbeitszeiten. Kotlin, Jetpack Compose mit
Material 3, Navigation 3, Room.

## Code

- Bezeichner auf Deutsch, wie im übrigen Code: Zeiteintrag, taetigkeit
- Zeitspannen als kotlin.time.Duration, Datum und Uhrzeit mit java.time
- Keine neuen Bibliotheken ohne Rückfrage
- Rechnungen in Funktionen ohne Android-Bezug, mit Unit-Test unter
  app/src/test
- Tests nie ändern, nur damit sie bestehen

## Oberfläche

- Neue Bildschirme als Ziel in MainActivity.kt, wie Detail und
  Bearbeiten
- Überschriften mit semantics { heading() }
- Was zusammengehört, mit semantics(mergeDescendants = true) zu einem
  Stopp für TalkBack zusammenfassen
- Muss auch mit doppelter Schriftgröße und im Querformat funktionieren

## Texte und Formate

- Sichtbare Texte nur aus res/values/strings.xml, auf Deutsch; jede
  Übersetzung mit denselben Namen in values-en/strings.xml
- Texte mit Werten über Platzhalter wie %1$s, nie zusammengesetzt
- Datum, Uhrzeit und Dauer nur über die Funktionen in Formate.kt, nie
  mit festem Muster
