# TU-BTA

![TU-BTA](src/main/resources/icon.png)

**Title Update: Better Than Adventure** is a UI overhaul for **Better Than Adventure! 8.0.1** that
rebuilds the game's menus in the style of the Legacy Console Edition *Title Update* builds: the
survival inventory, crafting table, creative menu and banner editor, plus a controller layer designed
around a gamepad rather than a mouse.

Formerly released as *Better Than Legacy*.

## Credits

- **UselessBullets** created the original Better Than Legacy for BTA 7.3.3. The design, the GUI
  concept and most of the codebase are his.
- **Altryen** carried the mod through BTA 8.0.1 as Better Than Legacy: Reborn, including the port to
  the new rendering, container and recipe APIs.
- **Pasithea0** maintains TU-BTA, continuing the mod after both previous authors stepped away.

## What's included

- Legacy Console style Survival inventory, Crafting table, Creative menu and Banner editor
- Controller support throughout: d-pad and left stick navigation, shoulder buttons for tab paging,
  legacy button prompts instead of key names
- Optional dark mode for every legacy screen, and for the vanilla Furnace, Blast Furnace, Trommel,
  Activator, Dispenser and Chest screens
- Legacy main menu and pause menu, with panorama, splash text and the original intro sequence
- Optional HUD fade-out, HUD paper doll and legacy tooltips
- Multi-language support, English and German included

## Controller

- **X** opens the crafting table in survival
- **Y** opens the inventory, and so does **X** in creative
- **B** goes back
- **Shoulder buttons** page through tabs and scroll listings
- **Left stick or d-pad** moves the cursor between slots, with hold-to-repeat

Inventory actions follow the console editions: **X** picks up half a stack, **Y** quick-moves it.

## Requirements

- [Turnip-Labs BTA Babric instance](https://github.com/Turnip-Labs/bta-fabric-instance-repo) (v8.0.1)
- HalpLibe 6.2 or newer
- ModMenu (BTA), optional, for the in-game settings screen

## Building

Requires JDK 17 or newer; the project targets Java 17 and JDK 21 also works. The Gradle wrapper is
included, so no separate Gradle install is needed.

```
./gradlew build
```

On Windows use `gradlew.bat build`. The mod jar ends up in `build/libs`.

## Releasing

1. Pushing to `main` rewrites the draft release with everything since the last tag. Edit its
   notes if you want to.
2. Publish the draft, tagged `v2.2.0`. That is the whole release.

`release.yml` takes the version from the tag, writes `mod_version=2.2.0-8.0.1` into
`gradle.properties` (the BTA version comes from `bta_version`, so it never has to be typed into a
tag), builds, attaches `TU-BTA-<version>.jar`, the sources jar and `sha256sums.txt`, reads the
release back to confirm the assets landed, and commits the version bump to `main`.

To rebuild a release's jars (for example after a failed run), run the **Release** workflow by hand
with that tag as the input.

## Compatibility

- Client-side only. Servers do not need the mod, and it works in multiplayer.
- Conflicts with `guiadditions`.

## Notes

- Only the display name changed. The mod id, package, asset namespace, lang keys and option keys are
  still `legacyui`, so existing settings, worlds and addons keep working.
- `docs/architecture.md` describes how the code is laid out and what is still rough.
- `docs/TODO.md` is the feature backlog.

---

*AI disclosure: the BTA 8.0.1 port and a 2026 code cleanup were done with AI assistance. Every
build is tested and released by hand.*
