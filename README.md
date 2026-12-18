# 4xstro Essentials

Fabric-Client-Mod für Minecraft **1.21.11** (Java 21).

## JAR über GitHub Actions erstellen

1. Erstelle auf GitHub ein neues, leeres Repository.
2. Entpacke dieses ZIP und lade **den Inhalt des Ordners `x4stro-essentials`** in das Repository hoch. `build.gradle`, `gradle.properties`, `settings.gradle`, `src/`, `.github/` und `README.md` müssen direkt im Hauptverzeichnis liegen.
3. Öffne den Tab **Actions**. Starte **Build Minecraft Mod** mit **Run workflow** oder pushe einen Commit.
4. Öffne den abgeschlossenen Workflow-Lauf und lade unter **Artifacts** `x4stro-essentials-minecraft-1.21.11` herunter.
5. Entpacke das Artifact und lege die `.jar`-Datei in `.minecraft/mods`.

## Voraussetzungen

- Minecraft 1.21.11
- Fabric Loader mindestens 0.18.0
- Fabric API für Minecraft 1.21.11
- Java 21

Dies ist eine Client-Mod. Für InvSee muss der Server zusätzlich den passenden Befehl bzw. ein entsprechendes Plugin bereitstellen.
