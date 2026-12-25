# Foundation + Kuro base-finding port

## Output
- Modified mod jar: `foundation-game-0.19.0-kuro-base.jar`
  - Built from Foundation `foundation-game-0.19.0 (1).jar` with only the changed/new classes replaced.
  - Original uploaded jars were not modified.
- Reference source copy: `foundation-kuro-base-src/` (same package paths as the mod).

## What was ported
All six Kuro base-finding tools were reimplemented in Foundation's own settings/module/rendering style and exposed as new **Finders** entries:

1. **Chunk Finder** (`KuroBase.ChunkFinder`)
   - Searches loaded chunks in a configurable radius for unnatural kelp, vine and bamboo layouts, geodes/amethyst, full bee hives and machine/chest sound activity.
   - Merges nearby hits into chunk clusters, renders flat chunk outlines/fills at a configurable Y, optional tracers and labels, and notifies in chat/popup.
2. **Stash Finder** (`StashFinder`)
   - Incrementally scans loaded chunks for 14 clue types: deepslate, rotated deepslate, cobbled deepslate, pistons, piston heads, bee hives, sweet berries, dripstone, light sources, vines, 1x1 shafts, covered shafts, dig-downs and surface veins.
   - Supports per-type toggles, scan Y range, radius, stalactite/stalagmite/honey/berry/light/vein/shaft thresholds, filled/outline/dig-tracer rendering and throttled notifications.
3. **Prime Chunk Finder** (`PrimeFinder`)
   - Hooks block updates and light packets (`class_2672`/`class_2676`) to flag chunks where redstone/light blocks change or light data changes **below Y 0**.
   - Skips changes near amethyst/geode blocks, keeps the last 256 flagged chunks, draws chunk outlines at Y 63.02 with neighbour highlighting and optional tracers, and supports ding/chat alerts.
4. **Region Map** (`RegionMap`)
   - DonutSMP 9x9 region grid HUD (`OWWWEEEEE...` layout), server cell numbers, player dot, coordinates, legend, corner/scale/size/margins/opacity settings and optional region-entry alerts.
5. **Player Bypass** (`PlayerBypass`)
   - Tracks simulated players/villagers/mobs in loaded chunks, confirms targets after a minimum age and sighting count, remembers them for a configurable time, and supports chat/popup/ding alerts and automatic waypoints.
   - Tracks base clues from block updates and container/machine sound packets; optional clue boxes.
   - Renders 2D/3D chunk markers, fills, beams, tracers, labels, pinpoint target box/guide arrow/flight circle, status/pinpoint HUD, and optional auto-teleport command with delay/timeout/max count.
6. **Cave Analyzer** (`CaveAnalyzer`)
   - Seed-based deterministic cave shell sampler (Overworld/Nether presets), floor/roof/solid styles, Y range, resolution, range, depth gradient, colour/opacity/max-quad budget, and world-space shell rendering.

## UI / settings integration
- `Settings.java`: added all module toggles and option fields, JSON load/save keys (`chunkFinder`, `stashFinder`, `primeChunkFinder`, `regionMap`, `playerBypass`, `caveAnalyzer`, `cf*`, `sf*`, `pcf*`, `rm*`, `pb*`, `ca*`), copy/reset handling.
- `Modules.java`: expanded module list from 42 to 48, added the six modules (switchable through Foundation keybinds).
- `ToolScreen.java`: added six categories under the **Finders** panel with full option rows, including text fields for Cave Analyzer seed and Player Bypass teleport command/menu item.
- `Settings.panelOf` already maps the new module names to `Finders`.

## Runtime hooks
- `FieldTools.java`: owns the `KuroBase` instance; forwards raw block update, sound, light packet, tick, clear and render calls.
- `WorldFx.java`: calls `KuroBase.renderWorld` in the world render pipeline before buffer submission.
- `Overlay.java`: calls `KuroBase.renderHud` and `KuroBase.renderLabels`; `tag` made package-private for reuse.
- `mixin/SoundHook.java`: added TAIL injections on `ClientPacketListener.method_11128(class_2672)` and `method_11143(class_2676)` to feed Prime Chunk Finder's light tracker.
- `foundation-game.mixins.json` needed no new entries because `SoundHook` was already registered.

## Build notes
- Environment: Java 21, Minecraft 1.21.11 intermediary client/server mappings, Fabric loader/API jars, sponge-mixin.
- Changed/new classes were compiled with `javac -proc:none --release 21` against the original Foundation jar plus dependencies; untouched Foundation bytecode/resources were kept as-is.
- `ToolScreen.java` was regenerated with Vineflower (CFR's Java 21 pattern-switch output was not compilable), case arms were braced to fix scoping, and four lambda-capture/local-name issues were fixed before reapplying the new categories.
- Verification: all 201 classes in the merged output tree load with `Class.forName(..., false, loader)` using the target dependency classpath; zero load/verification failures.
- Full in-game verification is still recommended because rendering/HUD paths and mixin behaviour require a Minecraft client.

## Notes / simplifications
- Kuro's obfuscated module framework was not embedded; logic was rewritten cleanly against Foundation APIs.
- Prime Chunk Finder compares only below-zero light sections and checks amethyst neighbours rather than copying Kuro's exact per-block diff arrays.
- Cave Analyzer uses deterministic noise-based cave sampling seeded by the configured world seed (approximation rather than full vanilla noise-router terrain generation).
- Player Bypass packet-clue setting exists in the UI, but deep packet-based survey solving is simplified to chunk tracking + local block/sound clues + clue-centroid pinpointing.
