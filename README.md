# LocalSkinChanger — Fabric 1.21.11

Diese clientseitige Fabric-Mod ist dafür gedacht, die angezeigte Skin-Textur anderer Minecraft-Spieler nur auf deinem eigenen Client zu ersetzen. Skin-Zuordnungen werden lokal gespeichert und nicht an den Server übertragen.

## Automatischer Online-Build (kein Java auf deinem PC nötig)

Das Projekt enthält einen GitHub-Actions-Workflow. GitHub richtet Java und Gradle auf einem Online-Runner ein, baut die Mod und stellt die JAR-Datei als Download bereit.

1. Lade dieses ZIP herunter und entpacke es.
2. Melde dich auf [GitHub](https://github.com/) an und öffne [New repository](https://github.com/new).
3. Erstelle ein Repository namens `LocalSkinChanger`. Du kannst es **Private** lassen. Füge beim Erstellen kein zusätzliches README oder .gitignore hinzu.
4. Öffne das neue Repository und wähle **Add file → Upload files**.
5. Lade den Inhalt dieses Projektordners hoch. Wichtig: `src`, `build.gradle`, `settings.gradle`, `gradle.properties` und den Ordner `.github` müssen mit hochgeladen werden.
6. Klicke **Commit changes**. Dadurch startet der Online-Build automatisch.
7. Öffne oben den Reiter **Actions**, wähle den neuesten Lauf **Build LocalSkinChanger** und warte, bis er mit einem grünen Haken abgeschlossen ist.
8. Lade unter **Artifacts** die Datei `localskinchanger-1.0.0.jar` herunter.

Falls der Lauf rot/fehlgeschlagen ist, öffne ihn und schicke einen Screenshot der Fehlermeldung. Dann lässt sich der Build-Fehler gezielt korrigieren.

## Lokaler Build (optional, Windows)

- Minecraft 1.21.11
- Java JDK 21
- Fabric Loader 0.18.4 oder neuer
- Fabric API 0.141.1+1.21.11

Mit Java 21 installiert: `build.bat` ausführen. Die fertige Datei liegt danach in `build/libs/localskinchanger-1.0.0.jar`.

## Installation

1. Minecraft 1.21.11 mit Fabric starten.
2. Fabric API in den Mods-Ordner legen.
3. `localskinchanger-1.0.0.jar` ebenfalls in den Mods-Ordner kopieren.
4. Im Spiel **O** drücken, um das Menü zu öffnen.
5. Einen Spielernamen eintragen, eine 64×64-PNG-Datei auswählen und **Skin anwenden** wählen.

Die Skins und Zuordnungen werden in `.minecraft/config/localskinchanger/` gespeichert.

## Hinweis

Der Online-Workflow ist vorbereitet, aber der Build wurde in dieser Umgebung nicht ausgeführt. Erst ein erfolgreicher grüner GitHub-Actions-Lauf bestätigt, dass die JAR für die konkrete Toolchain kompiliert wurde.
