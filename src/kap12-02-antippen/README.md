# Erinnerung antippen — Lösung zur Aufgabe aus Kapitel 12

Baut auf `kap12-01-hintergrund` auf. Ein Tipp auf die Erinnerung öffnet
die Zeiterfassung, und die Benachrichtigung verschwindet dabei.

## Was sich gegenüber Schritt 1 geändert hat

Nur `Erinnerung.kt`, im `ErinnerungsWorker`:

```kotlin
val oeffnen = PendingIntent.getActivity(
    app,
    0,
    Intent(app, MainActivity::class.java),
    PendingIntent.FLAG_IMMUTABLE
)
```

und am `NotificationCompat.Builder`:

```kotlin
.setContentIntent(oeffnen)
.setAutoCancel(true)
```

Ein `PendingIntent` ist ein Intent, den eine andere App später im Namen
der Zeiterfassung ausführen darf, hier die Benachrichtigungsleiste.
`FLAG_IMMUTABLE` verhindert, dass sie ihn dabei verändert; seit
Android 12 muss eines der beiden Flags `FLAG_IMMUTABLE` oder
`FLAG_MUTABLE` gesetzt sein.

## Geprüft

- App weggewischt: Der Tipp startet sie neu, die Erfassung läuft
- App im Hintergrund: Der Tipp holt dieselbe Activity nach vorn, es
  entsteht keine zweite

## Starten

```bash
./gradlew :app:installDebug
```
