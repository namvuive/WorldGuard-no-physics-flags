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
| `no-physics-sand` | `SAND`, `RED_SAND` |
| `no-physics-gravel` | `GRAVEL` |
| `no-physics-concrete-powder` | All 16 concrete powder colors |
| `no-physics-other` | `ANVIL`, `CHIPPED_ANVIL`, `DAMAGED_ANVIL`, `DRAGON_EGG`, `POINTED_DRIPSTONE`, `SCAFFOLDING` |

## Installation

1. Build the plugin (see below) or drop `wg-no-physics-flags-1.0.0.jar` into your server's `plugins/` folder.
2. Make sure `WorldGuard.jar` and `WorldEdit.jar` are installed.
3. Start the server.

## Usage

Deny physics for a region:

```
/rg flag <region> no-physics-sand deny
/rg flag <region> no-physics-gravel deny
/rg flag <region> no-physics-concrete-powder deny
/rg flag <region> no-physics-other deny
```

Allow physics again:

```
/rg flag <region> no-physics-sand allow
```

Reset a flag to its inherited/default value:

```
/rg flag <region> no-physics-sand -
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
- A single `BlockPhysicsEvent` listener looks up the block type in a pre-built `EnumMap<Material, StateFlag>` (O(1), non-matching blocks return immediately).
- Only when the block belongs to one of the flag groups is the region query performed (`RegionQuery#testState`, cached once at startup). If the flag evaluates to `DENY`, the event is cancelled and the block does not fall or re-evaluate its support.

## Limitations

- Blocks already falling as entities before the flag is applied will still land.
