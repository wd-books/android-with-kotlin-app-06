# Sicher ändern — Code-Stand zu Kapitel 16

Baut auf `kap15-01-optimierung` auf. Die App prüft zwei Stellen aus dem
Kapitel über Dialoge selbst: die Dauer über Mitternacht und dass
»Speichern« ohne Tätigkeit gesperrt bleibt.

## Was das Kapitel daran zeigt

- **Unit-Tests** unter `app/src/test`, mit JUnit 4 auf dem Rechner:
  `ZeiteintragTest` prüft `dauer` und `alsText`, `MitZeitenTest` die neue
  Funktion `mitZeiten`. Testnamen in Backticks, damit sie sich wie Sätze
  lesen
- **Logik aus der Oberfläche geholt:** Die Rechnung, die aus Tätigkeit, Tag,
  Beginn und Ende den geänderten Eintrag macht und das Ende bei Bedarf
  auf den nächsten Tag legt, steht jetzt als `Zeiteintrag.mitZeiten` in
  `Zeiteintrag.kt`. `BearbeitenScreen` ruft sie nur noch auf
- **Instrumentierter Compose-Test** unter `app/src/androidTest`:
  `BearbeitenScreenTest` zeichnet den Bildschirm, leert die Tätigkeit
  und prüft die gesperrte Schaltfläche, dann ändert er sie und prüft,
  was `onSpeichern` bekommt. Ein dritter Test prüft, dass das leere Feld
  eine Fehlermeldung im Semantik-Baum trägt (`SemanticsProperties.Error`). Mit der Testregel aus
  `androidx.compose.ui.test.junit4.v2` (ab Compose UI 1.11, BOM
  `2026.04.01`); die alte aus `androidx.compose.ui.test.junit4` ist
  veraltet
- Die Beispiele des Assistenten, `ExampleUnitTest` und
  `ExampleInstrumentedTest`, sind gelöscht

## Ausprobieren

- Unit-Tests: grünes Dreieck neben der Klasse oder
  `./gradlew :app:testDebugUnitTest`
- Instrumentierte Tests (Emulator muss laufen): grünes Dreieck neben
  `BearbeitenScreenTest` oder `./gradlew :app:connectedDebugAndroidTest`.
  Der Gradle-Befehl deinstalliert die App am Ende, samt Einträgen

## Was sich gegenüber Kapitel 15 geändert hat

- `Zeiteintrag.kt`: neue Funktion `mitZeiten(taetigkeit, tag, beginn, ende)`
- `BearbeitenScreen.kt`: nutzt `mitZeiten`
- neu: `app/src/test/.../ZeiteintragTest.kt`, `MitZeitenTest.kt`
- neu: `app/src/androidTest/.../BearbeitenScreenTest.kt`
- gelöscht: `ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`

## Starten

```bash
./gradlew :app:installDebug
```
