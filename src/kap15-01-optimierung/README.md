# Schlank und schnell — Code-Stand zu Kapitel 15

Baut auf `kap14-01-fotos` auf. Am Code der App ändert sich nichts,
nur am Bauen: Die Release-Variante wird mit R8 verkleinert und bekommt
ein Baseline Profile, ein neues Modul misst den Start.

## Was das Kapitel daran zeigt

- **Release-Variante**: signiert mit dem Debug-Schlüssel, damit sie sich
  ohne eigenen Schlüssel installieren lässt. Nur zum Ausprobieren, für
  den Play Store braucht es einen eigenen
- **R8**: `optimization { enable = true }` im Build-Typ `release`
  (Schreibweise seit AGP 9.3). Die APK schrumpft von 31,6 auf 4,3 MB,
  die Debug-Variante hat 40,9 MB (Angaben wie im APK Analyzer, 1 MB =
  1024 × 1024 Byte; gemessen am 29.11.2026, mit Ktor, OkHttp und Coil)
- **Baseline Profile**: Modul `baselineprofile`, angelegt mit der
  Vorlage _Baseline Profile Generator_ (ohne Gradle Managed Device).
  `BaselineProfileGenerator` zeichnet den Start auf, `StartupBenchmarks`
  misst ihn ohne und mit Profil. Die englischen Kommentare der Vorlage
  sind gekürzt
- **Build-Typ `nonMinifiedRelease`** in `app/build.gradle.kts`, von Hand
  angelegt: Das Baseline-Profile-Plugin 1.5.0 schaltet für diese
  Variante nur `isMinifyEnabled` ab, nicht `optimization`. Ohne den
  Eintrag entsteht das Profil aus einem verkleinerten Build und enthält
  verkürzte Namen
- **Emulator**: `androidx.benchmark.suppressErrors = EMULATOR` in
  `baselineprofile/build.gradle.kts`, weil das Buch ohne echtes Gerät
  auskommt

## Ausprobieren

- Im Tool-Window _Build Variants_ für `:app` `release` wählen und
  starten. Im Logcat den Filter auf `Displayed` setzen
- Profil erzeugen: Run-Konfiguration _Generate Baseline Profile for app_
  oder `./gradlew :app:generateReleaseBaselineProfile`. Ergebnis unter
  `app/src/release/generated/baselineProfiles/`
- Messen: `StartupBenchmarks` über das Symbol neben der Klasse oder
  `./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest`

**Achtung:** Erzeugen und Messen deinstallieren die App am Ende, mit
allen Einträgen.

## Was sich gegenüber Kapitel 14 geändert hat

- `app/build.gradle.kts`: Signatur, R8, Build-Typ `nonMinifiedRelease`,
  Plugin `androidx.baselineprofile`, `profileinstaller`,
  `baselineProfile(project(":baselineprofile"))`
- `gradle/libs.versions.toml`, `build.gradle.kts`, `settings.gradle.kts`:
  Plugins `com.android.test` und `androidx.baselineprofile`, Bibliotheken
  für Macrobenchmark und UI Automator, neues Modul
- neu: Modul `baselineprofile/` mit `BaselineProfileGenerator.kt` und
  `StartupBenchmarks.kt`
- neu: `app/src/release/generated/baselineProfiles/` mit
  `baseline-prof.txt` und `startup-prof.txt`

## Starten

```bash
./gradlew :app:installRelease
```
