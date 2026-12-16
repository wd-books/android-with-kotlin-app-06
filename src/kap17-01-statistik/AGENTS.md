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
