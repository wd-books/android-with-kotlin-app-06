# Tagesübersicht — Code-Stand zu Kapitel 5

Baut auf `kap04-01-hallo-compose` auf. Aus der einzelnen Begrüßung wird
ein Übersichtsbildschirm mit Kopfzeile und drei Einträgen als Karten.

## Was das Kapitel daran zeigt

- **Schachtelung:** `Column` für den Tag, darin je Eintrag eine `Row`,
  darin wieder eine `Column` für Tätigkeit und Uhrzeit
- **`weight(1f)`** an der linken Spalte drückt die Dauer an den rechten
  Rand, ohne feste Breiten
- **`Arrangement.spacedBy`** setzt den Abstand zwischen den Karten an
  einer Stelle statt an jeder einzeln
- **Rollen statt Werte:** kein Farbwert und keine Schriftgröße im Code,
  nur `MaterialTheme.colorScheme.*` und `MaterialTheme.typography.*`
- **Eigenes App-Symbol:** mit _Image Asset_ angelegt, weiße Uhr
  (Clip Art `schedule`) auf `#6650A4`, die einfarbige Ebene ist der
  Vordergrund. `app/src/main/ic_launcher-playstore.png` ist das Symbol
  für den Play Store und wandert nicht in die App. Das Gitter der
  Vorlage (`drawable/ic_launcher_background.xml`) ist gelöscht; der
  Ordner `mipmap-anydpi-v26` bleibt so, wie der Assistent ihn anlegt,
  auch wenn Lint das `-v26` bei `minSdk 30` für überflüssig hält
- **»Material 3 Expressive«:** `ui/theme/Theme.kt` ruft
  `MaterialExpressiveTheme` statt `MaterialTheme` auf, stabil seit
  `material3` 1.5.0. Das ändert nur die Bewegung (weichere Federn mit
  leichtem Überschwingen); Farben, Formen und Schrift bleiben, weil die
  App ihr eigenes Farbschema mitgibt. Ein Projekt aus dem Assistenten
  hat noch `material3` 1.4, dort ist die Funktion `internal`

`Zeiteintrag.kt` hält die Daten, alles typisiert: `von` und `bis` sind
`LocalDateTime`, die Dauer eine `kotlin.time.Duration`. Sie steht nicht
im Konstruktor, sondern wird aus `von` und `bis` abgeleitet — sonst
könnten die drei Werte einander widersprechen.

**Warum Datum und nicht nur Uhrzeit:** Ohne Datum ergibt eine Schicht
von 22:00 bis 02:00 eine negative Dauer. Angezeigt wird trotzdem nur
der Uhrzeit-Anteil.

**Bekannte Grenze:** `LocalDateTime` kennt keine Zeitzone. Eine Schicht
über die Zeitumstellung hinweg wird deshalb um eine Stunde falsch
gerechnet. Für eine lokale Zeiterfassung ist das vertretbar; wer es
genau braucht, müsste auf `Instant` oder `ZonedDateTime` gehen.

## Bewusst noch nicht drin

- Die Einträge stehen fest im Code. Eingabe und Zustand sind Thema des
  nächsten Kapitels.
- Die `Column` scrollt nicht. Sobald die Liste aus einer Datenbank
  kommt, wird daraus eine `LazyColumn`.

## Voraussetzungen

- »Android Studio« Rabbit 2 (2026.2.2) oder neuer
- Android SDK 37 (Android 17) installiert
- JDK 17 (wird mit »Android Studio« geliefert)

## Starten

```bash
./gradlew :app:installDebug
```
