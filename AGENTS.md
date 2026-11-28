# AGENTS.md

WorldGuard addon (Minecraft 1.21.4, Spigot API, Java 21) adding `no-physics-*` region flags. Maven project, single module.

## Build

- `mvn clean package` → `target/wg-no-physics-flags-1.0.0.jar`
- Requires JDK 21. No tests exist; verification = successful compile.
- Repos needed: `hub.spigotmc.org/nexus/content/repositories/snapshots/` (spigot-api) and `repo.enginehub.org/repo/` (WorldGuard).

## Critical gotchas

- **Do NOT bump `worldguard-bukkit` past 7.0.16.** 7.0.21+ jars are compiled with Java 25 (class file v69) and fail on JDK 21 with `class file has wrong version 69.0, should be 65.0`. 7.0.16 is Java 21 and API-compatible at runtime with any WG 7.0.x ≥ 7.0.13.
- Custom flags **must be registered in `onLoad()`**, not `onEnable()` — WorldGuard locks its flag registry during its `onEnable()`. `plugin.yml` uses hard `depend: [WorldGuard]` (not softdepend); Bukkit still runs all `onLoad()` before any `onEnable()`.
- flag name reuse would throw `FlagConflictException`; no built-in WG flag uses the `no-physics-` prefix (verified against 7.0.16).
- `plugin.yml` `version` is Maven-filtered from `${project.version}` (resource filtering is enabled); don't hardcode it.
- Java package is `com.namvuive.wgnophysicsflags`; only the Maven artifactId uses hyphens (`wg-no-physics-flags`).

## Code layout

- `WGNoPhysicsFlagsPlugin.java` — flag definitions (default `true` = ALLOW) and registration.
- `NoPhysicsListener.java` — single `BlockPhysicsEvent` handler. Material→flag mapping is a static `EnumMap`; add new blocks there. Keep the early-return on non-matching materials and the cached `RegionQuery` field — this event fires for every block update and is performance-sensitive.
- `README.md` — user-facing docs; keep flag list and limitations in sync when behavior changes.

## Behavior constraints

- Default is ALLOW; only `deny` cancels the event. Region query uses a null (`RegionAssociable`) subject.
- Dragon egg click-teleport is intentionally NOT handled (only its falling physics).
- Don't add per-tick/per-chunk caching of region lookups; WG's `RegionQuery` is already cached.
