# Schulferien — Lösung zur Aufgabe aus Kapitel 13

Baut auf `kap13-01-feiertage` auf. Unter dem Datum stehen jetzt auch die
Schulferien des gewählten Bundeslands, etwa »Herbstferien«, wenn sie in
den Einstellungen eingeschaltet sind.

## Was sich gegenüber Schritt 1 geändert hat

- `FeiertagApi.kt`: Dieselbe Abfrage gibt es unter `SchoolHolidays`. Die
  Adresse ohne Pfad, eine private Funktion `abrufen(pfad, jahr, land)`
  für beide Abfragen, im DTO zusätzlich `endDate`
- `Feiertage.kt`: neue Entität `Ferien` mit `von` und `bis`. Das Feld
  `jahr` hält fest, für welches Jahr sie geladen wurden, denn die
  Weihnachtsferien kommen in zwei Jahren vor. Ohne `jahr` würde das
  Repository beim Jahreswechsel glauben, das neue Jahr sei schon da.
  `laden` holt Feiertage und Ferien, jedes nur, wenn es fehlt, die
  Ferien außerdem nur, wenn der Schalter an ist
- `ZeiterfassungDatenbank.kt`: Abfragen für Ferien, Version 3 mit einer
  zweiten automatischen Migration

```kotlin
@Query(
    "SELECT * FROM ferien WHERE land = :land " +
        "AND von <= :tag AND bis >= :tag LIMIT 1"
)
fun ferienAm(land: String, tag: LocalDate): Flow<Ferien?>
```

- `Einstellungen.kt`: der Wert `schulferien` unter einem
  `booleanPreferencesKey`, zu Beginn `false`
- `EinstellungenScreen.kt`: `SchalterZeile` mit einem `Switch`, als
  Ganzes antippbar über `toggleable` mit `Role.Switch`
- `MainActivity.kt`, `UebersichtScreen.kt`: Ferien des Tages als eigene
  Zeile in der Kopfzeile, in der Farbe `tertiary`. Ist der Schalter aus,
  fragt die Übersicht gar nicht erst nach Ferien

## Ausprobieren

In den Einstellungen _Schulferien zeigen_ einschalten, Bayern wählen und
den 2. November 2026 ansteuern: Herbstferien. Schalter wieder aus: Die
Zeile verschwindet. Der Datenbestand der API kennt auch einzelne
schulfreie Tage, etwa den Buß- und Bettag in Bayern.

## Starten

```bash
./gradlew :app:installDebug
```
