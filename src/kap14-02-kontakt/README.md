# Für wen — Lösung zur Aufgabe aus Kapitel 14

Baut auf `kap14-01-fotos` auf. Ein Eintrag sagt jetzt auch, für wen die
Arbeit war. Den Namen tippt man ein oder holt ihn aus den Kontakten.

## Was sich gegenüber Schritt 1 geändert hat

- `Zeiteintrag.kt`: Spalte `kunde`; `ZeiterfassungDatenbank.kt`:
  Version 4 mit einer weiteren automatischen Migration
- neu: `Kontakt.kt` mit `kontaktName(uri)`, Symbol `baseline_person_24`
- `BearbeitenScreen.kt`: Feld »Für wen« mit dem Personensymbol am Ende

```kotlin
val kontakt = rememberLauncherForActivityResult(
    ActivityResultContracts.PickContact()
) { uri ->
    if (uri != null) kunde = context.kontaktName(uri) ?: kunde
}
```

- `DetailScreen.kt`: Angabe »Für wen«, wenn es eine gibt

Dasselbe Muster wie bei den Fotos: Die Kontakte-App zeigt die Auswahl,
die Zeiterfassung bekommt eine `content://`-Adresse zurück und darf genau
diesen einen Kontakt lesen. Eine Berechtigung `READ_CONTACTS` braucht sie
nicht. Ab Android 17 zeigt das System dafür eine eigene Auswahl mit dem
Hinweis, dass die App nur die gewählten Kontakte sieht.

## Ausprobieren

Im Emulator gibt es zunächst keine Kontakte. Einen legt man mit der
Kontakte-App an oder über die Kommandozeile:

```bash
adb shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n:
adb shell "content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:1 --bind mimetype:s:vnd.android.cursor.item/name --bind data1:s:'Familie Berger'"
```

## Starten

```bash
./gradlew :app:installDebug
```
