# Overheads Preview

A [RuneLite](https://runelite.net/) plugin that previews the overhead protection
prayer you're **hovering** (Protect from Melee / Missiles / Magic) as a
semi-transparent icon near your player; allowing you to better keep your eyes
on switch-intensive encounters without looking at the prayer tab.

## How it works

- **Hover detection:** on each `ClientTick` the plugin reads the default
  (left-click) menu entry (the same data behind the game's upper-left action
  text) to determine whether the player is hovering an overhead, and attempts
  to render a preview of this hovered prayer above the player.
- **Placement:** This plugin does its best to anchor placement of the overhead
  preview in a stable orientation relative to the active overhead - accomplishing
  this by fetching a parallax-stable world point at the player model's top,
  lifting it above the player's head; and then adjusting for camera pitch
  foreshortening with a few pixels of interpolation. Furthermore, as the
  prayer sprites are circles inscribed in a square sprite with transparent
  corners, we further adjust "inwards" on diagonals to respect the player's
  configured "side gap" placement without extra padding. By default, nothing
  renders unless an overhead prayer is already  active; enable "Show when no prayer active" to always show it.
- **Art:** Uses the original overhead prayer icons, drawn with configurable opacity.

Config: preview opacity, show-when-inactive toggle, side gap, and adjacent
direction.

## Layout

```
overheadspreview/
├── build.gradle                 # Gradle build (JDK 11 toolchain, RuneLite deps)
├── settings.gradle
├── runelite-plugin.properties   # Plugin Hub metadata
├── gradlew / gradlew.bat        # Gradle wrapper (8.10)
└── src/
    ├── main/java/com/overheadspreview/
    │   ├── OverheadsPreviewPlugin.java    # hover detection + state + sprite loading
    │   ├── OverheadsPreviewConfig.java    # user configuration options
    │   └── OverheadsPreviewOverlay.java   # rendering
    └── test/java/com/overheadspreview/
        └── OverheadsPreviewPluginTest.java   # launches RuneLite with this plugin
```

## Building & testing in IntelliJ against local RuneLite

### Prerequisites
- **IntelliJ IDEA** (Community is fine)
- **A JDK 11 or newer.** The build cross-compiles to Java 11 bytecode
  (`options.release = 11`), matching RuneLite, so a newer JDK (17/21/23) can
  compile it. For *running* the dev client, JDK 11 is the RuneLite-supported
  runtime and the safest choice.

### Steps
1. **Open the project**: `File → Open…` and select this `overheadspreview` folder.
   IntelliJ detects `build.gradle` and imports it as a Gradle project (let it
   download dependencies from `https://repo.runelite.net`).
2. **Set the SDK to 11**: `File → Project Structure → Project → SDK → 11`, and in
   `Settings → Build Tools → Gradle` set **Gradle JVM** to 11.
3. **Enable annotation processing** (needed for Lombok):
   `Settings → Build, Execution, Deployment → Compiler → Annotation Processors →
   Enable annotation processing`. Install the **Lombok** plugin if prompted.
4. **Add `-ea` to the run config**: `ExternalPluginManager.loadBuiltin(...)`
   refuses to run without assertions. Run → Edit Configurations → select the
   `OverheadsPreviewPluginTest` app → **VM options: `-ea`** (set it on the
   Application template to have every new config inherit it). The launcher
   already passes `--developer-mode` itself, so no program argument is needed.
5. **Run it**: open `OverheadsPreviewPluginTest`, click the green ▶ gutter arrow next
   to `main()`. This boots a local RuneLite client in developer mode with this
   plugin loaded via `ExternalPluginManager.loadBuiltin(...)`.
6. **Log in (Jagex account)**: click the Jagex auth icon in the sidebar →
   "Add Jagex Account" → complete the Jagex login in the popup → pick a
   character → "Play Now". On later launches you just pick the character and
   "Play Now". (The auth panel only appears in developer mode, which the
   launcher enables.)
7. **See it work**: "Overheads Preview" shows in the plugin list with its config
   panel; hover a protection prayer to preview it near your player.

### Using IntelliJ's runner (recommended over Gradle delegation)
In Settings → Build Tools → Gradle, set **Build and run using → IntelliJ IDEA**.
Delegating runs to Gradle hides the client's real stack traces behind a generic
"non-zero exit value" wrapper.
