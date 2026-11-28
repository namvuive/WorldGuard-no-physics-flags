# WGNoPhysicsFlags

A lightweight WorldGuard addon for **Minecraft 1.21.4** (Spigot API) that adds region flags to stop block physics (falling blocks, support checks) for selected block groups.

## Requirements

- Spigot/Paper 1.21.4 (Java 21)
- WorldGuard 7.0.x (7.0.13 or newer recommended)
- WorldEdit (required by WorldGuard)

`WorldGuard` is a hard dependency (`depend`); the server will not load this plugin without it.

## Flags

All flags are `StateFlag`s and default to **ALLOW** (physics behaves normally). Set them to `deny` to stop physics inside a region.

| Flag | Blocks affected |
| --- | --- |
| `allow-physics-sand` | `SAND`, `RED_SAND` |
| `allow-physics-gravel` | `GRAVEL` |
| `allow-physics-concrete-powder` | All 16 concrete powder colors |
| `allow-physics-other` | `ANVIL`, `CHIPPED_ANVIL`, `DAMAGED_ANVIL`, `DRAGON_EGG`, `POINTED_DRIPSTONE`, `SCAFFOLDING` |

## Installation

1. Build the plugin (see below) or drop `wg-no-physics-flags-1.0.0.jar` into your server's `plugins/` folder.
2. Make sure `WorldGuard.jar` and `WorldEdit.jar` are installed.
3. Start the server.

## Usage

Deny physics for a region:

```
/rg flag <region> allow-physics-sand deny
/rg flag <region> allow-physics-gravel deny
/rg flag <region> allow-physics-concrete-powder deny
/rg flag <region> allow-physics-other deny
```

Allow physics again:

```
/rg flag <region> allow-physics-sand allow
```

Reset a flag to its inherited/default value:

```
/rg flag <region> allow-physics-sand -
```

Flags also work on parent regions and in global region (`__global__`), following normal WorldGuard inheritance.

## Build

Requires JDK 21 and Maven.

```
mvn clean package
```

The compiled jar is written to `target/wg-no-physics-flags-1.0.0.jar`.

Compiled against `worldguard-bukkit 7.0.16`; the plugin only uses the stable WorldGuard 7 API, so it runs with any WorldGuard 7.0.x that supports Minecraft 1.21.4.

## How it works

- The four flags are registered in `onLoad()`, before WorldGuard locks its flag registry in `onEnable()`.
- Every block type is looked up in a pre-built `EnumMap<Material, StateFlag>` (O(1), non-matching blocks return immediately), and the region query (`RegionQuery#testState`) is created once at startup.
- Three Bukkit events keep blocks in place inside denied regions:
  - `BlockPhysicsEvent` — cancels the support re-check/re-evaluation for mapped blocks.
  - `EntitySpawnEvent` — if a falling block still spawns (e.g. it was placed in mid-air by a command/plugin that skips physics), the spawn is cancelled and the source block is restored.
  - `EntityChangeBlockEvent` — prevents a falling block from landing/placing itself in a denied region.
- On Paper and Paper-derived servers (Purpur, Leaf, ...) the plugin also hooks `BlockDestroyEvent` reflectively. Blocks that destroy themselves without an entity (scaffolding, pointed dripstone) go through that event, so denying the flag keeps them in place. On pure Spigot this hook is skipped and only the physics-based blocks are covered.

## Limitations

- On pure Spigot, `SCAFFOLDING` and `POINTED_DRIPSTONE` may still break when they lose support; use a Paper-derived server for full coverage.
- Blocks already falling as entities when the flag is applied will not land in denied regions (landing is cancelled), but they may still be moved out of the region first.
- Dragon egg click-teleporting (right-click) is intentionally not handled; only its falling physics is.
- Do not hot-reload the plugin (`/reload`, PlugManX); WorldGuard locks its flag registry at startup. Restart the server after installing/updating the jar.
- Apply flags with WorldGuard commands (`/rg flag`); WorldEdit/FAWE brush operations set blocks with physics disabled and do not necessarily reproduce vanilla falling behavior.
