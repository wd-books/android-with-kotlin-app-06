# Mehr als eine Sprache — Code-Stand zu Kapitel 18

Baut auf `kap17-01-statistik` auf. Die App spricht Deutsch und
Englisch, je nach Sprache des Geräts oder der eigenen Einstellung der
App. Datum, Uhrzeit und Dauer richten sich nach Sprache und Gerät.
Im Kapitel spürt der Agent in »Android Studio« die festen Texte und
Formate auf und entwirft die Übersetzung; dieser Stand ist die geprüfte
Fassung.

## Was das Kapitel daran zeigt

- **Texte als Ressourcen:** Alle sichtbaren Texte stehen in
  `res/values/strings.xml`, auch Beschreibungen für TalkBack, die
  Benachrichtigung und der Tagesbericht. Deutsch ist die Standardsprache
  (`tools:locale="de"`)
- **Platzhalter statt Zusammensetzen:** `%1$s erfasst`,
  `%1$s bis %2$s`, `»%1$s« wird endgültig gelöscht.` In Composables mit
  `stringResource`, sonst mit `context.getString`
- **Englisch** in `res/values-en/strings.xml`, mit denselben Namen.
  Fehlt ein Name dort, nimmt Android den deutschen Text, und Lint meldet
  `MissingTranslation`
- **Formate in `Formate.kt`:** Datum über `FormatStyle.FULL` oder ein
  Rumpf mit `DateFormat.getBestDateTimePattern`, Uhrzeit im 24- oder
  12-Stunden-Format nach der Einstellung des Geräts, Dauer aus den
  Ressourcen. Jede Funktion gibt es mit `Context` und als Composable
- **App-Sprache (Android 13+):** `generateLocaleConfig` in
  `app/build.gradle.kts` und `res/resources.properties` mit
  `unqualifiedResLocale=de`
- **Daten in der Sprache der App:** `FeiertagApi` holt die Namen der
  Feiertage mit `languageIsoCode` in der Sprache der App
  (`feiertagssprache()`: Deutsch, sonst Englisch). `Feiertag` speichert
  die Sprache in einer neuen Spalte, Teil des Primärschlüssels.
  Datenbank-Version 4 mit `AutoMigration(from = 3, to = 4)`; vorhandene
  Feiertage bekommen über `defaultValue` die Sprache `DE`
- **Namen der Länder** als Ressourcen (`land_bw` …), in den Einstellungen
  nach dem übersetzten Namen sortiert: Auf Englisch steht _Lower Saxony_
  vor _Mecklenburg-Western Pomerania_. Fotogrößen mit Platzhalter für die
  Pixelzahl
- **Pseudosprachen** für die Debug-Variante: `isPseudoLocalesEnabled`
- **Zwei Previews** in `UebersichtScreen.kt`, eine je Sprache
  (`@Preview(locale = "en")`)
- **Tests unabhängig von der Sprache des Emulators:**
  `BearbeitenScreenTest` holt seine Texte aus den Ressourcen,
  `FormateTest` legt Deutsch und Englisch selbst fest
- **`AGENTS.md`** mit einem neuen Abschnitt »Texte und Formate«

## Ausprobieren

- Sprache nur für die App: App-Infos > _Language_, oder _Settings >
  System > Language & region > App languages_
- Pseudosprachen: Entwickleroptionen einschalten, dann steht dort auch
  _English (Pseudo-Accents)_ und _Arabic (Pseudo-Bidi)_
- Instrumentierte Tests: `./gradlew :app:connectedDebugAndroidTest`

## Was sich gegenüber Kapitel 17 geändert hat

- neu: `Formate.kt`, `res/values-en/strings.xml`,
  `res/resources.properties`, `app/src/androidTest/.../FormateTest.kt`
- `res/values/strings.xml`: alle Texte der App
- alle Bildschirme, `Erinnerung.kt` und `Tagesbericht.kt`: Texte aus den
  Ressourcen; `tagesbericht` bekommt einen `Context`
- `Zeiteintrag.kt`: Formatfunktionen nach `Formate.kt` verschoben
- `ZeitFeld.kt`: `is24Hour` folgt der Einstellung des Geräts
- `MainActivity.kt`: Wochenbeginn aus `LocalLocale` (Lint:
  `NonObservableLocale`)
- `ZeiteintragTest.kt`: die Tests für `alsText` sind nach `FormateTest`
  umgezogen
- `app/build.gradle.kts`: `generateLocaleConfig`, Pseudosprachen
- `Feiertage.kt`, `FeiertagApi.kt`, `ZeiterfassungDatenbank.kt`,
  `MainActivity.kt`: Sprache der Feiertage, Version 4,
  `app/schemas/…/4.json`
- `Einstellungen.kt`: Länder und Fotogrößen als `@StringRes`

## Starten

```bash
./gradlew :app:installDebug
```
