# Erfassung mit Start und Stopp — Code-Stand zu Kapitel 6

Baut auf `kap05-01-uebersicht` auf. Die App nimmt jetzt selbst Einträge
auf: Tätigkeit eintippen, _Starten_, später _Stoppen_.

## Was das Kapitel daran zeigt

- **`remember` + `mutableStateOf`** — das eine macht einen Wert
  beständig, das andere beobachtbar. Beide zusammen ergeben Zustand,
  auf den Compose reagiert
- **`toMutableStateList`** meldet Änderungen am Bestand einer Liste;
  eine gewöhnliche `mutableListOf` tut das nicht
- **`LocalDateTime?` statt Boolean plus Wert** — `null` heißt »gerade
  läuft nichts«, der Startzeitpunkt und das Ob stecken in einer
  Variablen
- **State Hoisting:** `Erfassung` bekommt Werte und Funktionen und hält
  selbst keinen Zustand. Sie lässt sich damit in einer Preview mit
  beliebigen Werten aufrufen
- **`aktuelleMinute()`** in `Zeiteintrag.kt` kürzt Start und Ende auf
  die volle Minute. Mit Sekunden passte die Dauer, die in ganzen Minuten
  zählt, nicht mehr zu den angezeigten Uhrzeiten: 10:03:50 bis 10:05:10
  steht als »10:03 bis 10:05« da, ergibt aber nur 1 min

Die Summe in der Kopfzeile wird bei jedem Durchlauf neu aus der Liste
gerechnet. Kommt ein Eintrag dazu, stimmt sie sofort — ohne dass
irgendwo eine Zeile das anstößt.

## Bekannte Grenze

`remember` überlebt Recompositions, aber keine Neuerstellung der
Activity. Beim Drehen des Geräts sind die selbst erfassten Einträge
weg — nachgestellt und im Kapitel als Stolperfalle abgebildet. Für
kleine Werte hilft `rememberSaveable`; die Liste braucht eine echte
Ablage und bekommt sie im Persistenz-Kapitel.

## Starten

```bash
./gradlew :app:installDebug
```
