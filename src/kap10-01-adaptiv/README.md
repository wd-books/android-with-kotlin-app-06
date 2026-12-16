# Übersicht und Detail nebeneinander — Code-Stand zu Kapitel 10

Baut auf `kap09-01-bearbeiten` auf. Ist das Fenster breit genug, stehen
Übersicht und Detail nebeneinander: links die Liste, rechts das Detail
oder das Formular. Auf schmalen Fenstern bleibt alles wie bisher, ein
Bildschirm nach dem anderen.

## Was das Kapitel daran zeigt

- **Fenster, nicht Gerät:** Entscheidend ist die Breite des Fensters in
  dp, eingeteilt in Fensterklassen (_compact_ unter 600 dp, _medium_ bis
  839, _expanded_ ab 840, darüber _large_ und _extra large_). Ein Tablet
  im Hochformat (800 dp) bleibt einspaltig, ein Telefon im Querformat
  (rund 920 dp) wird zweispaltig
- **Navigation 3 mit Scenes:** `rememberListDetailSceneStrategy` aus
  »Material 3 Adaptive« entscheidet, wie viele Einträge des Back Stack
  gleichzeitig zu sehen sind. Die Einträge bekommen per `metadata` eine
  Rolle: `listPane` (mit Platzhalter) und `detailPane`. Der Back Stack
  selbst bleibt derselbe
- **Die Liste bleibt bedienbar:** Ein Tipp in der Liste nimmt alles über
  der Übersicht vom Stapel und legt das neue Detail darauf
- **Zurück nur, wo es hinführt:** Stehen beide Bereiche nebeneinander,
  bekommt das Detail keinen Zurück-Pfeil (`onZurueck` darf `null` sein)

## Drei Vorgaben, die nicht zur App passen

Alle drei im Emulator nachgestellt, siehe `VERSIONEN.md` im Buch-Repo:

- **`backNavigationBehavior`**: Die Vorgabe `PopUntilScaffoldValueChange`
  nimmt so lange Ziele vom Stapel, bis sich die Aufteilung ändert. Mit
  Platzhalter ändert sie sich beim Schließen des Details nicht, und die
  Zurück-Geste beendet die App. `PopLatest` nimmt genau ein Ziel
- **`shouldAutoFocusCurrentDestination`**: Die Anordnung schiebt den
  Fokus in die Liste, er landet im Eingabefeld, und auf dem Tablet geht
  die Bildschirmtastatur auf. `ohneAutoFokus()` schaltet das ab
- **Hintergrund:** Zwischen den Bereichen und hinter dem Platzhalter
  scheint das Fenster durch, im dunklen Modus als weißer Streifen.
  `NavDisplay` bekommt deshalb den Hintergrund aus dem Theme

## Was sich gegenüber Kapitel 9 geändert hat

- `gradle/libs.versions.toml`, `app/build.gradle.kts`:
  `androidx.compose.material3.adaptive:adaptive-navigation3` 1.3.0. Die
  Compose-BOM des Code-Stands kennt die Bibliothek noch nicht, deshalb
  mit eigener Version
- `MainActivity.kt`: Anordnung aus der Fenstergröße, Scene-Strategie,
  Rollen für die Einträge, Platzhalter, neue Logik für den Tipp in der
  Liste
- `DetailScreen.kt`: `onZurueck` ist optional

## Bekannte Grenzen

- **Kein dritter Bereich.** Das Formular ersetzt das Detail im rechten
  Bereich, statt daneben zu erscheinen
- **Ungespeicherte Änderungen gehen verloren**, wenn man bei offenem
  Formular links einen anderen Eintrag antippt

## Starten

```bash
./gradlew :app:installDebug
```

Zum Ausprobieren eignet sich neben dem »Pixel 9a« ein virtuelles
»Pixel Tablet« (Device Manager, _Form Factor_ _Tablet_).
