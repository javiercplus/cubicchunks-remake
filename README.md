# CubicChunks Re:Make

**Infinite vertical worlds for Minecraft 26.3 and 26.4 — on the vanilla renderer, no Sodium required.**

CubicChunks Re:Make replaces Minecraft's 16×256×16 columns with true **16×16×16 cubes**, so you can
dig, build and explore from `Y = -∞` to `Y = +∞`. Everything is built on top of the vanilla renderer
and vanilla collisions, so it drops cleanly into a normal client — no Sodium fork, no extra rendering
mod needed.

> Author: **JavierC** · [www.javierc.online](https://www.javierc.online) · `franckey@javierc.online`
> Support & donations: **[https://ko-fi.com/javiercplus](https://ko-fi.com/javiercplus)**

---

## Features

- **Infinite vertical world.** Cubic 16×16×16 chunks generate vertically without end, both above and
  deep below `Y = 0`. No world-height ceiling, no bedrock floor cutting exploration short.
- **Deep ore veins.** Ores generate in 3D throughout the deep underground, not just the vanilla band.
- **3D underground structures.** A deterministic, cube-local structure pass places the iconic
  underground set — even far outside vanilla's build range:
  - **Abandoned Mineshafts** — timbered galleries, rails, support fences, torches, cobwebs, loot
    chests and the occasional cave-spider spawner.
  - **Monster Rooms / Dungeons** — cobblestone chambers with configured spawners and loot chests.
  - **Amethyst Geodes** — hollow basalt → calcite → amethyst shells with budding crystals.
  - **Ancient Cities** — deep-dark halls of deepslate bricks and sculk, soul lanterns and
    reinforced-deepslate monuments.
  - **Strongholds** — stone-brick corridors, libraries and a full End-portal frame ring.
  - **Ruined Portals** — netherrack platforms, obsidian/crying-obsidian arches and gold accents.
  - **Trial Chambers** — tuff-brick halls with spawners, suspicious gravel and reward chests.
  - **Underground Lakes** — lava pools at depth and water pockets at mid elevations.
- **Real 3D lighting.** `CubicLight` propagates block light between cubes; caves are genuinely dark
  and light up around torches, lava, soul lanterns and other emitters. Cubic sections store real
  sky-light and block-light nibbles, so deep caverns are dark and high-altitude cubes are bright.
- **3D collisions and raycasting.** `BlockCollisions` and `Level.clip` work across cube boundaries,
  so movement, block breaking and long-distance selection behave like vanilla — in every direction.
- **Vanilla renderer.** Mesh updates are pushed through the vanilla `SectionRenderDispatcher`. No
  Sodium (or other rendering overhaul) is required or assumed.
- **Compact paletted storage.** Cubes are saved in a compact, paletted binary format with a dirty
  flag, keeping memory use modest (~600 MiB) at a steady 60 FPS.

## Configuration

Open the config screen (Mod Menu / Forge config) or edit the common config to:

- Toggle `generateUndergroundStructures`.
- Tune `undergroundStructureFrequency` (0.0–4.0) to make exploration sparser or denser.

## Repository layout

- `modern/` — the Minecraft 26.3 / Java 25 implementation.
  - `modern/common` — loader-agnostic core (`cc_core`).
  - `modern/game` — shared game logic (cubes, lighting, structures).
  - `modern/game-client` — shared client logic (rendering, prediction).
  - `modern/forge` — Forge 26.3 mod (`cubichunks_remake-26.3-2026.12.13.jar`).
  - `modern/fabric` — Fabric 26.3 mod (`cubichunks_remake-fabric-26.3-2026.12.13.jar`).
- `modern-26.4/` — the Minecraft 26.4 / Java 25 implementation (same architecture as `modern/`).
  - `modern-26.4/common` — loader-agnostic core (`cc_core`).
  - `modern-26.4/game` — shared game logic (cubes, lighting, structures).
  - `modern-26.4/game-client` — shared client logic (rendering, prediction).
  - `modern-26.4/forge` — Forge 26.4 mod (`cubichunks_remake-26.4-2026.12.13.jar`).
  - `modern-26.4/fabric` — Fabric 26.4 mod (`cubichunks_remake-fabric-26.4-2026.12.13.jar`).
- `OLDCODE/` — the legacy Minecraft 1.12.2 sources, kept for historical reference only.

## Building

Requires **Java 25**.

```bash
# Forge (Minecraft 26.3)
cd modern/forge && JAVA_HOME=/path/to/jdk-25 ./gradlew build
# Fabric (Minecraft 26.3)
cd modern/fabric && JAVA_HOME=/path/to/jdk-25 ./gradlew build
# Forge (Minecraft 26.4)
cd modern-26.4/forge && JAVA_HOME=/path/to/jdk-25 ./gradlew build
# Fabric (Minecraft 26.4)
cd modern-26.4/fabric && JAVA_HOME=/path/to/jdk-25 ./gradlew build
```

Output jars:

- `modern/forge/build/libs/cubichunks_remake-26.3-2026.12.13.jar`
- `modern/fabric/build/libs/cubichunks_remake-fabric-26.3-2026.12.13.jar`
- `modern-26.4/forge/build/libs/cubichunks_remake-26.4-2026.12.13.jar`
- `modern-26.4/fabric/build/libs/cubichunks_remake-fabric-26.4-2026.12.13.jar`

## Credits

- **JavierC** — Re:Make author and maintainer.
- **OpenCubicChunks** (Barteks2x, Robinton and contributors) — original CubicChunks concept and
  inspiration. This project would not exist without their work.

## License

Released under the **WTFPL-BABE PUBLIC LICENSE** — see [LICENSE](LICENSE). Do what the fuck you want
to, babe; credits are appreciated.

---

**Enjoying the infinite underground?** [Buy me a coffee on Ko-fi](https://ko-fi.com/javiercplus) ☕
