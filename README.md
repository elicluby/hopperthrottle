# HopperThrottle – Paper-Plugin für Minecraft 1.21

Hoppers, über denen **direkt ein Wasserblock** liegt, sammeln Items langsamer ein: einmal pro
`pickup-delay-ticks`, danach erst wieder nach Ablauf der Wartezeit. Dadurch treiben Items
(z. B. Knochenmehl) im Wasser weiter und werden nicht sofort vom ersten Hopper verschluckt.
Hopper ohne Wasser darüber verhalten sich unverändert.

## Voraussetzungen

* **Paper 1.21.x** (kompiliert gegen `paper-api:1.21.11-R0.1-SNAPSHOT`, `api-version: '1.21'`)
* **Java 21 oder neuer**

## Installieren

1. Server stoppen.
2. `hopperthrottle-1.0.0.jar` (aus `build/libs/` oder `dist/`) nach `plugins/` kopieren.
3. Server starten. Es entsteht `plugins/HopperThrottle/config.yml`.
4. Werte anpassen und `/hopperthrottle reload` ausführen (oder Server neu starten).
5. Prüfen: `/plugins` zeigt `HopperThrottle (1.0.0)`.

Eine bereits laufende Jar nicht im Betrieb ersetzen – Windows blockiert das, die alte Datei
bleibt liegen. Server stoppen, alte Jar löschen, neue kopieren, starten.

## Konfiguration

`plugins/HopperThrottle/config.yml`:

| Schlüssel | Standard | Bedeutung |
|---|---|---|
| `pickup-delay-ticks` | `20` | Wartezeit zwischen zwei Einsammel-Vorgängen eines Hoppers unter Wasser (20 Ticks = 1 s). `0` = Drosselung aus. |
| `enabled-worlds` | `[]` | Welten, in denen gedrosselt wird. Leer = alle Welten. Namen werden ohne Beachtung der Groß-/Kleinschreibung verglichen. |
| `only-item-types` | `[]` | Nur diese Materialien drosseln, z. B. `[BONE_MEAL]`. Leer = alle Items. Unbekannte Namen werden beim Laden im Serverlog gemeldet und ignoriert. |

„Direkt darüber“ heißt: der Block auf der Position über dem Hopper ist Wasser (auch fließendes)
oder ein wassergeloggter Block (z. B. eine Treppe im Wasser).

## Befehle und Rechte

```
/hopperthrottle reload    Config neu laden
```

| Recht | Standard | Bedeutung |
|---|---|---|
| `hopperthrottle.admin` | OP | `/hopperthrottle reload` |

## Wie es arbeitet

* Nur Event-basiert: `InventoryPickupItemEvent` wird ausgewertet, es läuft keine Schleife über
  alle Hopper.
* Pro Hopper-Position (`Welt + X/Y/Z`) wird der Tick des letzten erlaubten Einsammelns in einer
  Map gespeichert. Liegt der Versuch innerhalb der Wartezeit, wird das Event abgebrochen.
* Aufräumen ohne Speicherleck: Einträge verfallen, sobald die Wartezeit abgelaufen ist,
  außerdem werden sie beim Entladen des Chunks und beim Abbauen des Hoppers entfernt. Zusätzlich
  räumt alle 10 Sekunden ein Sweep abgelaufene Einträge sowie Hopper, die es nicht mehr gibt,
  aus ungeladenen Chunks weg.
* Hopper-Minecarts werden nicht gedrosselt (ein „Block darüber“ hat bei ihnen keine Bedeutung).

## Bauen

```bash
./gradlew build        # Windows: gradlew.bat build
```

Ergebnis: `build/libs/hopperthrottle-1.0.0.jar`

## Projektstruktur

```
src/main/java/com/hopperthrottle/
├── HopperThrottlePlugin.java      Einstiegspunkt, Verdrahtung, Sweep
├── command/ReloadCommand.java     /hopperthrottle reload
├── config/PluginConfig.java       liest und prüft die config.yml
├── listener/PickupListener.java   InventoryPickupItemEvent → Drosselung
├── listener/CleanupListener.java  Chunk-Unload und Hopper-Abbau
└── logic/
    ├── HopperKey.java             Position als Map-Schlüssel (Welt + XYZ)
    └── PickupThrottle.java        Zeitstempel-Map und Aufräumen
```
