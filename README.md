# f1shiyy styles (Fabric, Minecraft 26.2)

Taste **K** öffnet das Menü. Links Kategorien (Crystals, Totems, Schwerter, Rüstung, ... plus jedes
weitere Item/jeder Block einzeln), in der Mitte alle installierten Texture Packs als Variante.
Klick = Pack für diese Kategorie wählen. "Anwenden" erzeugt das Fusion-Pack
`resourcepacks/f1shiyy_styles` und aktiviert es ganz oben.

## Bauen
1. Java 25 installieren.
2. Am einfachsten: auf https://fabricmc.net/develop/template ein Projekt für 26.2 erzeugen
   (liefert gradlew + Wrapper), dann dessen `src/` durch meinen `src/` ersetzen und
   `build.gradle`, `gradle.properties` von mir übernehmen.
3. `./gradlew build` -> `build/libs/f1shiyy-styles-1.0.0+26.2.jar` in den mods-Ordner (+ Fabric API).

## Wenn der Build Fehler meldet
26.2 ändert die GUI-API oft. Alle Zeichenaufrufe stehen in `Draw.java`, die Pack-Aktivierung in
`PackBuilder.activate()`. Fehlerausgabe an Claude schicken -> wird angepasst.
