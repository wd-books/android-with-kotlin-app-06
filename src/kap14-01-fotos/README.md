# Mit Bild belegt — Code-Stand zu Kapitel 14

Baut auf `kap13-01-feiertage` auf. Jeder Eintrag kann ein Foto tragen:
aufgenommen mit der Kamera-App des Geräts oder aus der Galerie gewählt.
Die App legt es verkleinert in ihrem eigenen Speicher ab, die Größe
stellt man in den Einstellungen ein.

## Was das Kapitel daran zeigt

- **Andere Apps arbeiten lassen**: `TakePicture` öffnet die Kamera-App,
  `PickVisualMedia` die Fotoauswahl des Systems. Beide über
  `rememberLauncherForActivityResult`, beide ohne Berechtigung. Den
  Kamera-Knopf gibt es nur, wenn das Gerät eine Kamera hat
- **FileProvider**: Die Kamera-App schreibt in eine Datei im Cache der
  App, die sie nur als `content://`-Adresse bekommt (`res/xml/fotos.xml`)
- **Verkleinern**: `ImageDecoder` liest das Bild gleich in der Zielgröße
  (`setTargetSize`), nie in voller Auflösung, und dreht es nach dem
  EXIF-Vermerk der Kamera. Abgelegt wird ein JPEG ohne EXIF, also auch
  ohne Ortsangabe, unter `files/fotos/`. `zielGroesse` rechnet Breite und
  Höhe aus und ist eine reine Funktion
- **Einstellungen**: zweiter Abschnitt »Größe der Fotos« mit 1024, 1600
  (Standard) oder 2560 Pixeln für die längere Kante, in DataStore; die
  Auswahl als Optionsfelder (`selectable`, Rolle `RadioButton`)
- **Migration**: Spalte `foto` in `Zeiteintrag`, Datenbank-Version 3,
  `AutoMigration(from = 2, to = 3)`
- **Anzeigen**: Coil (`coil-compose` 3.6.3) mit `AsyncImage`, im
  Bearbeiten-Bildschirm als Vorschau und im Detail in voller Breite,
  beide Bildschirme jetzt scrollbar
- **Aufräumen**: Beim Start der App löscht `Fotoablage.aufraeumen` jedes
  Foto, auf das kein Eintrag mehr zeigt: ersetzte, entfernte, nicht
  gespeicherte und die gelöschter Einträge. Es löscht nur Dateien, die
  älter als einen Tag sind; ein ungespeichertes Foto im Formular
  übersteht so auch einen Neustart der App durch Android

## Ausprobieren

- Einen Eintrag bearbeiten, _Foto aufnehmen_: Im Emulator zeigt die
  Kamera-App eine virtuelle Szene. Auslösen, bestätigen, speichern
- _Aus der Galerie_: Bilder kommen mit
  `adb push bild.jpg /sdcard/Pictures/` und einem Medien-Scan in die
  Auswahl
- In den Einstellungen »Klein« wählen und erneut ein Foto holen: Die
  Datei unter `files/fotos/` hat jetzt höchstens 1024 Pixel

## Was sich gegenüber Kapitel 13 geändert hat

- `gradle/libs.versions.toml`, `app/build.gradle.kts`: Coil
- `AndroidManifest.xml`: `FileProvider`; neu `res/xml/fotos.xml`
- neu: `Fotoablage.kt`, `FotoFeld.kt`, `app/schemas/…/3.json`
- `Zeiteintrag.kt`: Spalte `foto`
- `ZeiterfassungDatenbank.kt`: `fotos()`, Version 3
- `Einstellungen.kt`, `EinstellungenScreen.kt`: `Fotogroesse`, zweiter
  Abschnitt
- `ZeiterfassungApplication.kt`: `fotoablage`, Aufräumen beim Start
- `BearbeitenScreen.kt`: `FotoFeld`, scrollbar
- `DetailScreen.kt`: Foto, scrollbar
- `MainActivity.kt`: Ablage und Fotogröße an die Bildschirme

## Starten

```bash
./gradlew :app:installDebug
```
