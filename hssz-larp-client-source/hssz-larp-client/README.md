# hssz larp client

A client-only Fabric mod project targeting Minecraft 1.21.11 and Java 21.

## Current implementation status

This repository is the continuing project workspace. The current implementation contains:

- Fabric client entrypoint and Right Shift keybind.
- Corruption-tolerant JSON configuration in `config/hssz-larp-client/config.json`.
- Isolated local fake-spawner simulation state.
- Skeleton, Zombie, Creeper, Spider, Iron Golem, Blaze, and Enderman simulation profiles.
- Local loot accumulation, capacity/fill calculation, fake spawner stack valuation, local Sell All and Drop Loot actions.
- Local-only 1-vs-up-to-64 simulated mining controls.
- A basic simulator screen with no world/block/inventory interaction.

The current screen is a development UI, not the final Christmas ClickGUI or custom title screen. The fake spawner is currently a simulator UI and is not a placeable Minecraft block or item.

## Controls

- Press **Right Shift** to open the local spawner simulator.
- Use the screen controls to change the simulated mob, stack count, accumulation, and local actions.

## Build

Requires JDK 21 and network access to the Fabric and Maven repositories.

On Windows:

```powershell
gradle build
```

On Linux/macOS:

```bash
gradle build
```

The final remapped mod JAR is normally written under `build/libs/`.

## Safety boundary

The simulation package intentionally contains no networking, packet, inventory, or world mutation code. “Sell All”, “Drop Loot”, and mining controls alter only local demonstration state. They do not sell items, drop real items, mine blocks, award currency, or interact with a server. This does not establish that any server permits the mod; check the server's rules before connecting.

## Development

See `docs/DEVELOPMENT_PLAN.md`. Continue adding features in this same project directory. Do not create per-phase projects or deliver intermediate JARs. Do not claim a build passed unless Gradle actually completes successfully.
