# Uhrzeit anzeigen — Lösung zur Aufgabe aus Kapitel 4

Baut auf `kap04-01-hallo-compose` auf. Die Composable `Begruessung`
zeigt zusätzlich die aktuelle Uhrzeit.

## Was sich gegenüber Schritt 1 geändert hat

Nur `MainActivity.kt`:

- `java.time.LocalTime.now()` liefert die Uhrzeit, ein
  `DateTimeFormatter` mit dem Muster `HH:mm` macht daraus »17:34«
- eine dritte `Text`-Zeile in der `Column`

Warum hier `java.time` und nicht Kotlin: `LocalTime` steckt in
`kotlinx-datetime`, und das ist in 0.8.0 weiterhin experimentell. Die
Standardbibliothek kennt mit `kotlin.time.Instant` nur Zeitpunkte.
Siehe den Kasten hinter der Aufgabe im Buch.

## Bekannte Einschränkung

Die Uhrzeit wird einmal beim Zusammensetzen der Oberfläche ermittelt
und bleibt danach stehen. Eine mitlaufende Uhr braucht Zustand — das
Thema des State-Kapitels.

## Voraussetzungen

- »Android Studio« Rabbit 2 (2026.2.2) oder neuer
- Android SDK 37 (Android 17) installiert
- JDK 17 (wird mit »Android Studio« geliefert)

## Starten

```bash
./gradlew :app:installDebug
```

oder direkt in »Android Studio« öffnen und auf den Pixel-9a-Emulator
deployen.
