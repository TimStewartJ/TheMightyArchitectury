# Changelog

All notable changes to The Mighty Architectury. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). One entry covers every Minecraft version
the release ships for; version-specific notes say which versions they apply to.

## [3.3.0] - 2026-12-23

### Added

- **Minecraft 26.4 and 26.4.1** on Fabric and NeoForge (beta). Requires Java 25 and either Fabric Loader
  0.20.1 or newer with Fabric API, or NeoForge 26.4.0.19-beta or newer.
- **Twelve new block palettes**, made by [BrigBryu](https://github.com/BrigBryu): Slate, Dark Oak,
  Tavern, Mossy, Mangrove, Copper, Seaside, Amethyst, Green Palace, Red Palace, Cherry and Pale Oak.
  Cherry needs Minecraft 1.20 or newer and Pale Oak needs 1.21.4 or newer; older versions leave them
  out of the palette list.

## [3.2.2] - 2026-11-12

### Fixed

- **The preview of a large build no longer drags the frame rate down, most of all with shaders.**
  The preview was rebuilt from scratch every frame; it is now prepared once each time it changes.
  Measured on 26.3 with a 166,000-vertex preview: 77-80 FPS before and 103-177 FPS after with the
  Bliss shader pack, and about 100 FPS before and 420-540 FPS after without shaders. The preview
  looks the same. Minecraft 26.2 and 26.3 only; older versions draw the preview as before.

## [3.2.1] - 2026-11-01

### Fixed

- **Saving a build on Minecraft 26.3 did not save the build.** 26.3 changed how vanilla's structure
  saver reads blocks, and it read the world near coordinates 0, 0 instead of your design. That area
  is usually not loaded, so the file had the right size but held only air, and printing it (for
  example with BuildPrint) placed nothing. Every 26.3 release since 2.1.0 was affected; other
  Minecraft versions were not. Schematics saved on 26.3 before this fix cannot be repaired:
  compose the build again and save it.

## [3.2.0] - 2026-11-01

### Changed

- **Esc now cancels what you are in the middle of** instead of opening the pause menu. A hint beside
  the crosshair shows what it will cancel, for example **[ESC] Cancel room**:
  - a room or tower you have clicked the first corner of;
  - a design copied with *Reuse Patterns*;
  - printing to a server without the mod. Printing again later places only the blocks still
    missing;
  - a design the exporter has outlined and is waiting for a second click to export;
  - the tool wheel while it is held open, which closes without changing tools.

  When nothing is in progress, Esc opens the pause menu as usual, so a second press always gets
  you there.
- **Esc no longer pauses the architect.** It used to switch the composer or preview to *Paused*
  and hide it, even when Esc only closed your inventory or the architect menu. Your build now
  stays on screen through the pause menu. Leaving the world still pauses it, as before.

## [3.1.0] - 2026-10-25

### Added

- **The blueprint view can be turned off.** While you compose, the world is tinted blue and you
  get night vision. Press **B** in the architect menu (**G**) to switch both off or back on. The
  choice is remembered in `mightyarchitect/settings.json`. Controls also has a *Toggle Blueprint
  View* key, unbound by default.
- **Draft from a detached camera.** The composer tools now aim from wherever the camera is, not
  from your character. Spectating a mob or using a free-camera mod (Freecam, Tweakeroo) lets you
  draw rooms and towers from above or far away, in survival too. Placing blocks is unchanged:
  printing is still checked against your character's position and permissions.
- **Printing tells you when a build is out of range.** A server running the mod only places printed
  blocks within 256 blocks of you. Printing a build that reaches farther now refuses and says how
  far it reaches, instead of leaving part of it unbuilt. The build stays loaded, so you can move
  closer and print again. The preview warns as soon as the build goes out of range.
- **Freecam compatibility.** In Freecam's player-control and "interact from player" modes, the
  tools aim from your character, like Freecam's own crosshair. Freecam is optional.
- **Aim sources for other camera mods.** A camera mod can tell the tools where to aim by
  registering an `AimSource` with `ArchitectAim.register`. A source that throws an error is
  switched off and logged, and the tools keep working.

### Fixed

- **The second corner of a room or tower lands under your crosshair.** The outline is drawn at the
  first corner's height, but the second corner used to follow the terrain under the crosshair. On
  hills, or from a camera high above, the corner looked shifted, and the terrain's height changed
  the shape: a lower second click moved the whole room down, and towers came out wider. The second
  corner is now aimed on the first corner's level.
- **You can see how high a room's outline sits.** While you draw a room or tower, lines run from
  its corners down to the ground (dark grey), or up out of it where the ground rises through the
  floor (red). Looking above the horizon no longer makes the second corner disappear; it stays
  where it was.
- **Minecraft 1.19.4 to 1.21.1: the blueprint view comes back after the camera changes.** These
  versions drop the screen effect whenever the camera entity changes, for example when a
  free-camera mod is toggled while composing. The mod now puts it back on the next tick.

## [3.0.0] - 2026-10-23

### Changed

- **Servers running the mod no longer lock out players who don't have it.** The mod used to add a
  wand and two marker blocks, and Fabric turns away players who are missing a server's blocks
  ("This server requires Fabric API installed on your client!"). It now adds none, so a server can
  install it just for faster printing.
- **The theme-making tools are now vanilla items.** Open the exporter toolkit as before (**G**, edit
  a theme, then **1**):
  - **Design Exporter:** a named blaze rod. Plain blaze rods don't work.
  - **Design Marker:** a lodestone.
  - **Layer markers:** glazed terracotta. White is *Once*, lime *Clone x1*, green *Clone x3*,
    yellow *Optional*, light blue *Mask above*, blue *Mask below*. Right-click a side to change it;
    sneak to go back.
- While you edit a theme, markers are labelled and each lodestone shows where its design goes: an
  orange box until it has markers, then a green outline of what will be exported. Clicking a
  lodestone with no markers tells you where to put them.
- Changing a marker needs creative mode or operator, like printing. Toolkits work in creative mode
  on any server.
- Exporting refuses a scanner palette that contains a marker block.

### Removed

- The old wand and marker blocks (`architect_wand`, `slice_marker`, `design_anchor`). **They turn
  into air in existing worlds**, so replace them with the new tools before exporting again. Your
  exported designs, themes and palettes are not affected.

## [2.1.1] - 2026-10-16

### Fixed

- **Minecraft 26.x: building previews supply normals to shader-extended vertex formats.**
  Cached block meshes no longer crash when replayed into Iris buffers that require normals.
  Missing normals are derived from each quad and follow the preview's normal transform.

### Changed

- Mod jars include the original MIT license notice.

### Known issues

- **Minecraft 26.3 with Iris on Mesa:** disable Sodium's **Use No Error GL Context**
  option to avoid a separate upstream shader-startup crash
  ([IrisShaders/Iris#3367](https://github.com/IrisShaders/Iris/issues/3367)).
  The Vanilla Architects pack applies this compatibility setting.

## [2.1.0] - 2026-09-19

### Added

- **Minecraft 26.3**, on Fabric and NeoForge. Initially shipped as a beta; the existing files were
  promoted to release on 2026-10-09 without changing their jars. The NeoForge build targets
  NeoForge 26.3.0.6-beta or newer.

### Fixed

- **Fabric 26.2: the blueprint view works.** In 2.0.0 the world kept its normal colours while
  composing on that one build, because the piece that applies the effect was never registered
  there. NeoForge 26.2 and every other version were unaffected.
- **Saving a build as a schematic works again on Minecraft 1.21.6 and newer.** In 2.0.0, confirming
  the save prompt on 1.21.6, 1.21.8, 1.21.10, 1.21.11, 26.1 and 26.2 did nothing: no file was
  written and the prompt stayed open. 1.21.4 and older were unaffected.

### Changed

- The Minecraft 26.1 and 26.2 builds are full releases now; they shipped as betas in 2.0.0.
- Minecraft 1.19.4 to 1.21.4 behave exactly as in 2.0.0; those jars are rebuilt from the same code.

## [2.0.0] - 2026-08-25

This release supersedes every previously published jar from 0.8.0 (1.19.4) through 0.11.0 (1.21.11)
and is the first built from the single-branch, multi-version codebase. It ships for 13 Minecraft
versions — 1.19.4, 1.20.1, 1.20.2, 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.6, 1.21.8, 1.21.10, 1.21.11,
26.1 and 26.2 — on Fabric everywhere, NeoForge from 1.20.4, and Forge on 1.19.4 and 1.20.1. 1.20.2
is Fabric-only: no NeoForge 20.2 build was ever published with the metadata the toolchain needs.
Architectury API is no longer required; Fabric builds still need Fabric API. Versions that had a
published 0.x build ship as full releases; the six Minecraft versions that have never had a build
(1.20.2, 1.20.4, 1.20.6, 1.21.8, 26.1, 26.2) ship as betas until they have users behind them.

### Security — update now if you run a server with the mod installed

- **Serverbound packets are now authorized.** Every earlier version let any client carrying the
  mod rewrite loaded chunks and place signs anywhere on any server that also had it — no gamemode,
  permission, distance or size check. Building now requires creative mode or permission level 2,
  and every placement is checked against world bounds, loaded chunks, a 256-block reach, the world
  border, spawn protection and claim mods (`Level#mayInteract`), and a per-player placement budget.
  Packet sizes are validated before anything is allocated.
  ([#35](https://github.com/TimStewartJ/TheMightyArchitectury/pull/35))
- Multiplayer printing no longer changes `sendCommandFeedback` or `logAdminCommands`. Earlier
  versions turned both off while printing and only restored them if the print finished, so a
  crash or disconnect mid-print left the server without admin-command logging. **The update does
  not repair that automatically**: if a server ever ran an older version, check
  `/gamerule logAdminCommands`.
- Saving themes, palettes, designs and schematics is atomic. A crash during a save no longer
  destroys the file being written.

### Fixed

- Exported designs named from a sign are no longer saved as `SignText@…` on 1.20 and newer.
  Sign naming works again and re-exporting a design overwrites it instead of leaving an orphan.
  ([#38](https://github.com/TimStewartJ/TheMightyArchitectury/pull/38))
- Extending a built-in theme with your own designs no longer deletes the built-in designs in the
  same layer.
- Editing one theme's palette no longer changes the default palette for every other theme.
- Palettes and themes load outside a world; the title screen no longer crashes on them.
- One malformed palette file, or one unknown theme enum value, no longer prevents every other
  palette or theme from loading. Failures are logged and skipped.
- Exporting a theme no longer fails silently when its export folder is missing.
- Theme and design names are sanitized before they become file names (path separators, `..`,
  reserved Windows device names).
- The composer's layout HUD is visible again on 1.21.1 and 1.21.4
  ([#26](https://github.com/TimStewartJ/TheMightyArchitectury/issues/26)).
- Opening the palette picker on NeoForge no longer crashes with `IllegalAccessError`
  ([#27](https://github.com/TimStewartJ/TheMightyArchitectury/issues/27)).
- The composer HUD renders on 1.21.6, 1.21.8, 1.21.10 and 1.21.11.
- Item model definitions are included on 1.21.4 and 1.21.6, where items need them to render.
- Palette previews render from 1.21.6 onward.
- World-space measurement labels are drawn on a backdrop their text contrasts with, on every
  version ([#34](https://github.com/TimStewartJ/TheMightyArchitectury/pull/34)).
- The theme-settings screen's name and author fields can be typed into, and resizing the window
  no longer duplicates its widgets ([#36](https://github.com/TimStewartJ/TheMightyArchitectury/pull/36)).
- The tool bar no longer leaks its tint into whatever vanilla draws next.
- Resource-pack formats are correct on 1.21.4, 1.21.10 and 1.21.11 (the jars claimed the wrong
  `pack_format`).
- Each jar now declares a bounded Minecraft range instead of an open-ended one, so installing a
  jar on a version it was not built for is refused by the loader instead of crashing in game. The
  1.21.1, 1.21.4, 1.21.6 and 1.21.8 jars no longer claim 1.21.2–1.21.3, 1.21.5, 1.21.7 or 1.21.9,
  where they would fail (renamed or removed render, registry and input APIs, and a NeoForge
  packet-sender move during its 21.7 line).
- Large builds no longer stall the client when you change palettes or re-roll. The work is spread
  across ticks and the previous preview stays visible until the replacement is ready
  ([#42](https://github.com/TimStewartJ/TheMightyArchitectury/pull/42)).
- Preview textures no longer go stale after a resource reload (F3+T).
- The same sketch now materializes identically every time; block randomization is seeded.

### Changed

- **Your themes and palettes now live in `<game directory>/mightyarchitect/`** instead of three
  generic folders in the instance root ([#41](https://github.com/TimStewartJ/TheMightyArchitectury/pull/41)).
  On first launch the mod *copies* `themes/` and `palettes/` there; the originals are left exactly
  where they were and are still read, so nothing is lost if something goes wrong. `schematics/` is
  deliberately not moved — it is shared with Create. Note that files you create *after* updating
  are written only to the new location, so going back to an older version will not see them.
- Theme, palette and design files are read and written with proper codecs instead of
  string round-tripping. Every existing file still loads; new files carry a `DataVersion`.
- Multiplayer printing on a server that has the mod now uses the mod's own packets whenever the
  connection advertises them, so it no longer spams command feedback or loses blocks to command
  limits ([#43](https://github.com/TimStewartJ/TheMightyArchitectury/pull/43)).
- On a vanilla or mod-less server, printing still falls back to commands, but more safely: block
  states are serialized the way `/setblock` expects, short runs are batched into bounded `/fill`
  commands, at most one command is sent per tick, and each batch is re-planned against the current
  world right before it is sent. Blocks that already match are left untouched.
- Palette names sort naturally in the picker (`p2` before `p10`).
- The mod list shows the mod's icon and links to Modrinth and the issue tracker on every loader.

### Added

- Support for Minecraft 1.20.2, 1.20.4, 1.20.6, 1.21.8, 26.1 and 26.2.
- **Resource packs can ship complete themes.** Put a theme under
  `assets/mightyarchitect/themes/<name>/theme.json` and it appears in the theme list; packs can also
  override the built-in themes and palettes, and F3+T reloads them. `theme.json` gained an optional
  `HeightSequence` so a pack-provided theme can define its own floor heights.

### Removed

- **Minecraft 1.19.2 and 1.19.3** are not part of this release. Their last builds (0.6.2 and 0.7.0)
  predate the server-side authorization fix above: **do not install them on a multiplayer server.**
  The mod is client-side and works without a server install, so a server that has them should
  simply remove them; players lose nothing. A 1.19.2 build is not ruled out — open an issue if you
  need one.
- The Architectury API dependency.

### Internal

No player-visible change relative to the last published jars; listed because they change how the
jars are built and verified.

- Every jar is now built from one source tree with [Stonecutter](https://stonecutter.kikugie.dev/)
  and each loader's own toolchain (Fabric Loom, ModDevGradle); there are no per-version branches.
- Every release build runs a JUnit suite, a dedicated-server print test and a client test against
  both the development classpath and the packaged jar, on all 25 targets.
- The blueprint post-effect is reached through an accessor mixin rather than reflection that
  matched a vanilla method by shape, and the legacy-Forge mixin configs name their refmap
  ([#36](https://github.com/TimStewartJ/TheMightyArchitectury/pull/36),
  [#37](https://github.com/TimStewartJ/TheMightyArchitectury/pull/37)).

[2.1.1]: https://github.com/TimStewartJ/TheMightyArchitectury/releases/tag/v2.1.1
[2.1.0]: https://github.com/TimStewartJ/TheMightyArchitectury/releases/tag/v2.1.0
[2.0.0]: https://github.com/TimStewartJ/TheMightyArchitectury/releases/tag/v2.0.0
