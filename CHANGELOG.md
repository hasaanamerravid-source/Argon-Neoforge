# Changelog

## 0.6.0

New version for Minecraft 26.4.1. Structure layout and seeds are still unchanged from vanilla. Every
mixin target class is byte-identical between 26.4 and 26.4.1, so the 26.4 mixins apply without
changes; the release adds runtime switches, a new layout counter, and an integer-only octree query.

### Switches

- New `ArgonOptions`: two JVM system properties read once at startup.
  `-Dargon.layout=false` hands every layout call back to vanilla (`JigsawBlock.canAttach`, both
  `Shapes.create` wraps, the seed join, and the Placer overlap/record wraps all fall through).
  `-Dargon.frameCadence=false` leaves the frame limiter alone and keeps the F3 pacing state off.
  Both default to on, whitespace and case are ignored, and an unrecognised value keeps the default
  instead of switching a feature off.
- The F3 line appends `layout off` or `cadence off` while a switch is off, so a run with a switch
  cannot be mistaken for a normal one.
- The startup log warns which switch is off, naming the property to remove.

### Telemetry

- `ArgonProfiler.LAYOUTS` counts jigsaw structure starts whose free region was carried by the
  octree, bumped once per structure seed in `JigsawPlacementMixin`. It is part of `Snapshot` as
  `layouts()`, cleared by `reset()`, and shown in F3 as `<n>l` after the piece counts.

### Performance

- `BoxOctree.hasRoomFor` no longer touches doubles. The deflated-region containment test (six
  additions and six double comparisons per candidate) is folded once in the constructor into six
  integer thresholds, each settled against the exact predicate so an ulp of rounding at an integer
  boundary cannot flip a candidate, with saturation at the int range. The whole candidate query now
  runs in integer registers. A new differential test checks the thresholds against the original
  double predicate on random fractional region bounds, and it is the test that caught the rounding
  case in the first place.

### Tests

- Added `ArgonOptionsTest`: default, recognised spellings, and typo fallback.
- `ArgonProfilerTest` covers the new `layouts` counter and its reset.
- `BoxOctreeTest` gains `fractionalRegionContainmentMatchesDoubles`.

### Build

- Version is `0.6.0`. The installed jar is `argon-0.6.0.jar`, and the debug line reports
  `0.6.0+26.4.1`. Targets Minecraft 26.4.1 on Java 25.
- NeoForge is `26.4.1.5-beta` (range `[26.4.1.0-beta,26.5.0)`), ModDevGradle is `2.0.151`,
  JUnit is `6.1.3`, and the Gradle wrapper is `9.9.4`.
- Added the GitHub Actions build workflow, mirroring the Fabric repository.

## 0.5.0

New version for Minecraft 26.4. Structure layout and seeds are unchanged from vanilla. This
release ports the debug line to 26.4's debug-entry system and re-checks every mixin target
against the 26.4 bytecode.

### 26.4

- Jigsaw targets still resolve in 26.4. The seed path still builds two `Shapes.create` shapes and
  joins them with `ONLY_FIRST`, and the Placer still builds three shapes around one
  `joinIsNotEmpty` and one `joinUnoptimized`. The captured locals `aabb`, `box`, and `targetBB`
  still each name exactly one variable.
- 26.4 adds corner constraints to jigsaw pieces. A candidate rejected by its `CornerConstraint`
  is rejected between the overlap test and the piece record, so the octree still records only
  the pieces vanilla places.
- `FramerateLimiter.limitDisplayFPS` keeps the same logic in 26.4, so frame cadence is
  unchanged. The 260 cut-off is still vanilla's unlimited cut-off.
- The debug line moved from `DebugScreenOverlay.extractLines`, which 26.4 removed, to a tail
  inject on `DebugEntryVersion.display` in the new debug-entry system. The line still uses the
  priority block and still reads the live frame limit.
- The per-batch brand-line de-duplication is gone with the old extract path: 26.4 renders each
  enabled entry once per frame. The text cache keyed on the layout counters stays.

### Build

- Version is `0.5.0`. The installed jar is `argon-0.5.0.jar`, and the debug line reports
  `0.5.0+26.4`. Targets Minecraft 26.4 on Java 25. NeoForge 26.4.0.0-beta.

## 0.4.0

New version for Minecraft 26.3. No change to vanilla output: structure layout, seeds, and frame
pacing produce the same result as before; everything added is opt-in telemetry, pure logic, and a
single shared implementation across loaders.

### Sync

The Fabric and NeoForge builds now ship the same shared sources. Previously small differences
existed for no reason; both loaders carry identical `argon.*` code, mixins, `argon.mixins.json`,
and tests, differing only in the loader entry point, `LoaderNames`, and the loader metadata.

### Profiling

- `ArgonProfiler` gains two counters alongside `PIECES_TESTED` and `OCTREE_CHECKS_SAVED`:
  `SHAPES_DEFERRED` (vanilla `Shapes.create` calls Argon did not build) and `SHAPES_RESOLVED`
  (deferred shapes that had to be built anyway for a vanilla fall-through). Both are `LongAdder`s
  for the multi-threaded worldgen path.
- `ArgonProfiler.snapshot()` returns an immutable `Snapshot` of every counter.
- The F3 line appends `<deferred>d <resolved>r` next to the existing `<tested>p <saved>o` counts
  when any jigsaw work has happened.

### Frame Cadence

- `FrameCadence.releasedFrames()` and `lateFrames()` report paced-frame counts since construction
  or the last `resetStatistics()`.
- `FrameCadence.resetStatistics()` clears those counts without touching the pacing clock. Pacing
  behaviour itself is unchanged.

### Low-level helpers

- `argon.util.Arithmetic` adds `saturatedAdd`/`saturatedSubtract` (int and long, no wrapping),
  full-range `long` `order`, `clamp`, `floorDiv`, `ceilDiv`, `floorMod`, matching `Math` semantics
  on the integer edges.
- New `argon.util.ChunkMath`: pure section/chunk coordinate math (`blockToSection`, `sectionToBlock`,
  `blockInSection`, `blockToChunk`, `chunkToBlock`, `chunkKey`, `chunkX`, `chunkZ`) with negative
  coordinates rounding toward negative infinity and no game state.
- The synchronized `JigsawMatch` attach rule, `BoxOctree`, `DeferredShape`, and `TrojanVoxelShape`
  are unchanged; the cross-product parity test against `JigsawBlock.canAttach` now runs on both
  loaders.

### Build

- Version is `0.4.0`. The installed jar is `argon-0.4.0.jar`, and the F3 brand line reports
  `0.4.0+26.3`. Targets Minecraft 26.3 on Java 25.

## 0.3.2

Maintenance release. No behavioral changes to layout or frame cadence; rebuilt against the current toolchain and dependency set.

### Build

- Version is `0.3.2`. The installed jar is `argon-0.3.2.jar`, and the F3 brand line reports `0.3.2+26.3`.

## 0.3.1

NeoForge port of Argon 0.3.1. Structure layout and seeds are unchanged. This version removes the remaining vanilla shape work from the candidate path, halves the octree leaf footprint, and trims the frame clock.

### NeoForge

- The layout mixins add the same `Shapes.create` wraps as the Fabric build. Every target is still a string with `remap = false`.
- No metadata or build change beyond the version. `neoforge.mods.toml` still takes the version, ranges, id, name and license from the Gradle properties.

### Layout

- The region shape, a piece's local free shape, and both candidate shapes are now deferred. `DeferredShape` carries the box and builds `Shapes.create(box)` only if a call reaches vanilla. Argon's own test and record wraps answer from the octree, so a candidate no longer allocates an `ArrayVoxelShape` and its three coordinate lists just to have them discarded. The seed's two shapes are deferred the same way.
- `BoxOctree` leaves hold six ints per box with an inclusive maximum instead of six doubles with a widened half-open maximum. This halves the leaf array and removes the int-to-double conversion on insert and the deflated doubles on the leaf scan. The 0.25 deflate is the inclusive cell test for integer boxes, so the hot query compares the candidate's `BoundingBox` ints directly. A piece at `Integer.MAX_VALUE` still fits without widening, and the coordinate-limit test still covers it.
- A node subdivides when the leaf is full rather than one insertion later, so the 32-box array that used to be copied and then discarded is never allocated.
- The child array is sized to the axes that actually split (two, four, or eight slots) instead of always eight.
- `intersectsAnyBox` stays a half-open query for fractional callers and tests, but it is no longer on the layout path.

### Frame Cadence

- The cached interval is rounded to the nearest nanosecond instead of truncated.
- `waitUntil` returns the clock reading that showed the deadline, and the jitter estimate uses it, so a paced frame reads the clock one fewer time.

### Build

- Version is `0.3.1`. The installed jar is `argon-0.3.1.jar`, and the F3 brand line reports `0.3.1+26.3`.

### Tests

- Added `DeferredShapeTest`, which checks the carrier against `Shapes.create` for a world-space box and for a box inside the unit cube, including the memoised resolution.
- Added a fractional half-open probe test against the new integer leaf storage, and extended the coordinate-limit test to the half-open query at `Integer.MAX_VALUE`.
- The mixin injection test now covers the two seed and three Placer `Shapes.create` call sites as well.

## 0.3.0

NeoForge port of Argon 0.3.0. Structure layout and seeds are unchanged. This version is edge-case correctness, thin-region layout performance, and improvements in reliability.

### NeoForge 

- The mod entry point is a `@Mod` class and the metadata is `META-INF/neoforge.mods.toml`. The loader name in the log line and in the F3 line reads `NeoForge`.
- The mixin targets are written the way NeoForge needs them. Every target is a string with `remap = false`, because NeoForge runs the game under the official Mojang mappings and there is no refmap to remap against.
- The build uses ModDevGradle 2.0.148 against NeoForge 26.3.0.103, with the Gradle configuration cache on.
- The decompile and recompile pipeline is deliberately left on. The layout mixins capture vanilla locals by name, and the local variable table only carries those names in a jar that was produced by recompiling the decompiled sources. The pipeline that skips recompilation hands back a jar whose locals are still the obfuscated ones, so every `@Local(name = ...)` capture would fail to resolve at runtime.
- The centre-piece capture in `JigsawPlacementMixin` is keyed on the local name `box`. The earlier NeoForge build took the first `BoundingBox` argument instead, which is the centre piece itself and not the box the target reads, so the capture was of the wrong variable.
- `neoforge.mods.toml` uses `iconFile` rather than the deprecated `logoFile`, and requires NeoForge 26.3.0 or newer.
- The mod id, the mod name, the licence, the version and both version ranges come from the Gradle properties, so the metadata and the build cannot drift apart.
- The unit tests run inside the loader, because the game registries a jigsaw block state comes from are only populated once the loader is up. The injection test moved out of the `argon.mixin` package, which the loader owns and will not load a test class from.

### Layout

- `BoxOctree` widens a `BoundingBox` before adding one to its maximum coordinates. At `Integer.MAX_VALUE` the old int addition wrapped negative, so a piece at the positive coordinate limit was silently left out of the tree and an overlapping candidate was accepted. The 0.25-deflated query box uses the same widening.
- A node now subdivides along whichever axes are at least two blocks wide instead of refusing to split unless all three were. A flat or rod-shaped structure region used to keep every piece in one leaf and scan them linearly.
- The root starts at depth zero, so `MAXIMUM_DEPTH = 5` now allows five subdivision levels instead of four.
- The active child count is sized to the number of axes that actually split, up to eight, so a one- or two-axis split does not walk empty child slots.
- Removed the unused `ArgonProfiler.TOTAL_LAYOUT_TIME_NS` counter.

### Frame Cadence

- `FrameCadence.waitUntil` clears the thread's interrupt flag while it parks and restores it before returning. `LockSupport.parkNanos` returns immediately while the flag is set, so an interrupted render thread used to busy-spin through the park window; the interrupt is still delivered after the wait.
- The F3 line reads the live frame limit instead of trusting the pacing flag. Vanilla only calls the frame limiter while the cap is below 260, so the limiter mixin never sees an unlimited frame rate and the pacing state used to stay set from the last limited frame. The line now reports the frame rate that is actually being applied.

### Debug

- `TrojanVoxelShape.getCoords` now returns the coordinates of its filled 1x1x1 placeholder. It used to return an empty list for a non-empty discrete shape, so any accidental vanilla shape query on the carrier would index an empty coordinate list instead of seeing a small valid shape.

### Tests

- Added a differential test that compares `BoxOctree.hasRoomFor` with the real vanilla `Shapes.join` and `Shapes.joinIsNotEmpty` free-space algebra, candidate for candidate.
- Added a differential test that compares Argon's attach rule with vanilla's `JigsawBlock.canAttach` over the whole cross product of parent and child orientations, joint types and name matches.
- Added regression tests for a piece at `Integer.MAX_VALUE`, for subdivision of a region one block wide on an axis, for the carrier's placeholder coordinates, and for interrupt preservation in frame pacing.

## 0.2.4

Every layout change in this entry was checked against the vanilla source of `JigsawPlacement`, `JigsawBlock`, `BooleanOp`, and `Shapes`, and the octree is verified candidate-for-candidate against vanilla's own free-space algebra.

- `JigsawBlock.canAttach` now keeps vanilla's `target.name() == null` guard. A null child name means the connector matches anything. Vanilla templates never produce one because `JigsawBlockInfo.parse` defaults the name, but a mod that builds a `JigsawBlockInfo` directly does, and the name-first matcher used to reject those.
- Removed the rigid-child skip. It skipped a child when the parent connector faced outside the structure box or into a placed piece, on the claim that vanilla would reject it. The connector is only recorded when it sits inside the parent piece, and the parent piece is already in the octree, so the guard was true for every recorded connector and it dropped rigid children that vanilla places. Those candidates run vanilla now.
- Removed the tried-element identity list. In 26.3 the wrapped `Lists.newArrayList` is the candidate piece list, which is iterated but never `contains`-checked, so the identity map was written on every add and read never. Deduplicating it was rejected because dropping a repeated candidate changes which pieces are tried and therefore the random sequence.
- The octree query is named for the answer it gives. `hasRoomFor` is the accept case, and the overlap wrap stands in for the reject side of `joinIsNotEmpty`, so both agree with vanilla's `!joinIsNotEmpty(free, deflated, ONLY_SECOND)`.
- `JigsawPlacement$Placer.tryPlacingChildren` takes `PoolElementStructurePiece`, `MutableObject`, depth, the rigid flag, `LevelHeightAccessor`, `RandomState`, `PoolAliasLookup`, and `LiquidSettings`. The overlap and piece-recording wraps target that descriptor and capture the candidate piece `BoundingBox` as a local.
- A child attached inside its own parent piece runs against vanilla's per-piece `sourceFree` shape, which the octree does not model. Those calls are left alone, and pieces placed that way are always inside the parent box, which is in the octree, so the carrier path stays correct without them.

### Layout

- Piece overlap uses a box octree. A candidate is tested against nearby pieces on the 0.25-deflated box, and the accept or reject answer matches vanilla AABB checks.
- Piece bounds are six doubles in one flat array per leaf, not `AABB` objects, so a scan walks contiguous memory and never dereferences a box. The duplicate check compares those doubles instead of boxing them through `AABB.equals`.
- An octant is only created once some piece reaches it. Empty octants cost no object and no boundary test per query, which is the common case when pieces are small against a large structure box.
- Inserting a piece and testing one allocate nothing. The `AABB.of` copy and the 0.25 deflate are computed straight off the piece `BoundingBox`.
- Octree nodes do not split when a half-extent is under 2 blocks.
- Accepted pieces are recorded on `Shapes.joinUnoptimized` (`require = 1`), the 26.3 accept path, and the carrier is returned so the octree keeps the same contents the `VoxelShape` would have carried.
- `JigsawBlock.canAttach` uses Argon's name-first matcher. Vanilla reads the front and the top out of two properties per block; both live in `ORIENTATION`, so one lookup per block yields both.
- Layout counters are `LongAdder`, not `AtomicLong`, because they are bumped once per candidate piece and worldgen runs that loop across chunk threads.

### Frame Cadence

- The frame limiter is replaced for caps below 260 and left alone at 260 and above, so an unlimited frame rate is not paced.
- The park and spin split tracks the scheduler instead of being fixed, and stays between 20 µs and 1 ms.
- The frame clock advances to the target time so it does not drift, and a cap change or a long stall resets it so it does not try to catch up.

### Debug

- The F3 line is built only when a brand slot is actually filled, and the text is cached until a counter moves.
