# TODO

Feature backlog for TU-BTA. Items are grouped by area; nothing here is scheduled.

## Done

- [x] Comment and refactor the codebase for readability. 2026 pass: split the oversized screens into
      layout/renderer/presenter collaborators, removed the duplicated tab paging and hold-to-repeat
      blocks, regrouped packages and mixins, formatted the tree. See `docs/architecture.md`.
- [x] Legacy Console tooltip textures
- [x] Menu panorama, with the legacy version and time pickers
- [x] Paper doll on the HUD corner, with size and linger options
- [x] Legacy intro sequence and intro music
- [x] Dark mode for the legacy screens and the vanilla container screens
- [x] Controller navigation for lists, tabs and the crafting columns

## Open

### Gameplay and UI

- [ ] Xbox style achievement popups. Today the toasts are only hidden (`hideToasts`), there is no
      replacement popup.
- [ ] Translucent block and item rendering in the legacy menus
- [ ] Flag editor: clear-all button
- [ ] Two-slot crafting scroll
- [ ] Tips GUI

### Controller

- [ ] Controller action wheel bindings
- [ ] Swap X and Y in menus only. The current `CONTROLLER_SWAP_XY` setting swaps them globally.

### Sorting and configuration

- [ ] User-configurable sorting rules. Only "sort craftable first" exists today; category order and
      grouping are fixed in code.

### Revisit

- [ ] Guide book tabs for recipe types, and guide book recipe groups. Both were parked "until 7.1";
      the mod now targets 8.0.1, so the guide book API needs a fresh look before these are sized.

### Long shots

- [ ] Split-screen
- [ ] Direct port of the console edition's achievement art and layout

## Known technical debt

Not features, but worth doing: see the "Known remaining debt" section of `docs/architecture.md`.
The short version is that `LegacySettings` is one 60-option class, three reflective lookups remain
(one of them is unavoidable because paulscode's `SoundSystem` is not on the compile classpath), and
there are no automated tests: the gate is a build plus a dev-client launch that has to reach the main
menu cleanly.
