# Eigene Fehlermeldung — Lösung zur Aufgabe aus Kapitel 11

Baut auf `kap11-01-barrierefrei` auf. Ohne Tätigkeit meldet das
Eingabefeld dem Screenreader nicht mehr die allgemeine Fehlermeldung von
»Material 3« (auf einem englisch eingestellten Gerät »Invalid input«),
sondern »Die Tätigkeit fehlt«.

## Was sich gegenüber Schritt 1 geändert hat

Nur `BearbeitenScreen.kt`, am `OutlinedTextField`:

```kotlin
modifier = Modifier
    .fillMaxWidth()
    .semantics {
        if (ohneTaetigkeit) error("Die Tätigkeit fehlt")
    }
```

`isError = true` setzt im Semantik-Baum die Eigenschaft `Error` mit
einem allgemeinen Text. Die eigene Zuweisung über `semantics` ersetzt
ihn. TalkBack sagt danach »Error: Die Tätigkeit fehlt. Editing. Edit
box. Tätigkeit. Woran hast du gearbeitet?« (englischer Emulator).

Die Meldung endet ohne Punkt, weil TalkBack selbst einen anhängt; mit
Punkt stand in der Ansage »fehlt..«.

## Warum nicht einfach die sichtbare Meldung?

Der Hinweis unter dem Feld, »Woran hast du gearbeitet?«, liest TalkBack
ohnehin mit. Die Fehlermeldung sagt etwas anderes: dass hier etwas
nicht stimmt und was. Beides zusammen ergibt den ganzen Satz.

## Starten

```bash
./gradlew :app:installDebug
```
