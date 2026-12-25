# Architecture

Better Than Legacy is a client-side Fabric/Babric mod for Better Than Adventure 8.0.1. It replaces
the vanilla GUIs with Legacy Console Edition style screens and adds a controller navigation layer.
Nothing here runs on a dedicated server.

## Layout

```
useless/legacyui/
  LegacyUI.java             entrypoint (halplibe ClientStartEntrypoint): logs, loads the default
                            language file, registers every legacyui texture with the atlas stitcher
  LegacySounds.java         the ui.* click/back/craft/focus/scroll sounds
  LegacyMixinPlugin.java    mixin config plugin; conditions for mod-compat mixins go here
  api/                      addon surface: third-party mods declare LegacyUIApi under the
                            `legacyui` entrypoint to add creative/recipe categories
  settings/                 legacy option registration (LegacySettings) and the option enums
  controller/               controller mapping, stuck-pad guard, diagnostics
  gui/                      theme, drawing primitives, panorama, paper doll, HUD fade
    screens/                the four legacy screens, their session state, options page, and the
                            collaborators that keep them small: CraftingLayout (geometry),
                            CraftingRenderer (all crafting drawing), CraftingWidgets (button and
                            prompt construction), TabPager (shared tab wrap/clamp), FlagCanvas
                            (paint canvas), FlagToolStrip (palette and tools)
    containers/             the menu containers behind those screens
    elements/               buttons, prompts, regions, option list entries
    slots/                  slot subclasses
    console/                the console-edition variants of vanilla screens (main menu, pause,
                            achievements, stats, packs, world settings, options, photo mode) plus
                            ConsoleDialog (modal), ConsoleTabStrip, ConsolePanelInput (controller
                            dispatch), ConsoleRepeat (axis repeat cadence), WorldListPresenter and
                            ServerListPresenter (Play Game rows), TutorialInstaller
  sorting/                  category registry (CategoryRegistry) and its content
                            (CreativeCategories, RecipeCategories)
  helper/                   small utilities shared by several packages
  input/                    ControllerMapping: physical button to key binding translation
  mixins/                   every mixin, grouped by the area it touches
    accessors/              @Accessor/@Invoker interfaces only
    vanilla/                dark-mode and label-colour patches for vanilla container screens
    components/             HUD component mixins
    console/                mixins that power the console screens
    gui/                    screen and HUD mixins that are not console specific
    lang/, multiplayer/, riding/, settings/, gamemodes/
```

## Rules this codebase follows

- One job per class. `Draw` draws, `Panorama` owns the menu panorama, `PaperDoll` the HUD figure,
  `CategoryRegistry` holds the tab tables, `CreativeCategories`/`RecipeCategories` hold the content.
- Settings do not import GUI code. GUI code reads settings, never the other way round. A GUI that
  wants to react to a setting registers its own change callback (`Panorama.installPanoramaHooks()`).
- No reflection where a mixin accessor will do. Private fields of vanilla classes are read through
  `mixins/accessors/*` interfaces; public fields are read directly.
- Screen session state that a container also needs lives in a `*UiState` singleton with private
  fields and accessors (`CraftingUiState`, `CreativeUiState`, `FlagUiState`), not in public statics.
- Interfaces are named for what they are (`ControllerNavigable`), without an `I` prefix.
- Mixin class names never change without updating `legacyui.mixins.json`, which lists all 92 of them.
- Formatting is google-java-format AOSP style: 4 spaces, 100 columns.

## Threads of control

1. `LegacyUI.beforeClientStart` loads the language file and stitches textures, then installs the
   panorama option hooks.
2. `MinecraftMixin` injects `Minecraft.startGame` (HEAD) to register the legacy options, and (TAIL)
   to let every `legacyui` entrypoint register its categories before `CategoryRegistry.build()` runs.
3. `Minecraft.getInventoryScreen` is redirected to `GuiLegacyCreative` / `GuiLegacyInventory` when the
   matching option is on, so the legacy screens take over the inventory key.
4. Controller input is translated by `ControllerMapping`, which turns physical buttons into key
   binding presses (or mouse clicks), so vanilla screens and the legacy screens see normal input.
5. `ConsoleNavigator` adds directional focus movement to screens that do not handle it themselves.

## Known remaining debt

- Largest classes left: `LegacyContainerCrafting` (~620 lines of recipe matching), `GuiConsolePanelScreen`
  (~580, the base of every console screen), `GuiLegacyCrafting` (~570), `GuiLegacyFlag` (~550) and
  `ConsoleNavigator` (~520). `RecipeCategories` is ~630 lines but it is a declarative table of 97
  builders, not logic.
- `LegacySettings` registers ~60 options in one class. They are grouped by comment, not by feature.
- Three reflective lookups remain, and one of them has to: paulscode's `SoundSystem` is only inside the
  runtime client jar, never on the compile classpath, so `SoundEngineNonPositionalMixin` and
  `GuiLegacyIntro` reach it through `SoundEngine.getSoundSystem()`. `ConsoleNavigator` still scans
  fields for text fields and could use accessors.
- `drawingPaperDoll`, `Draw.blockAlpha` and `GuiLegacyCreative.container` are still mutable statics.
- There are no automated tests. The gate is `./gradlew build` plus a dev-client launch that must
  reach the main menu without mixin apply failures.
