# transparent-players

A **client-side** Fabric mod that lets you toggle player transparency, including their armor, wearables, and held items.

## Features

- Press **H** (default) to toggle transparency on/off.
- Independent toggles and opacity sliders for:
  - **Player models** (default opacity `0.5`)
  - **Armor & wearables** — armor and elytra included (default opacity `0.5`)
  - **Held items** — rendered translucently at the configured opacity, or hidden entirely at `0.0` (default opacity `0.5`)
- Capes are hidden while toggled.
- Worn heads (player/mob heads, carved pumpkins) are hidden while transparency is enabled, revealing the player's own transparent head underneath.
- **Forced Improved Transparency (OIT)** by default so transparent players sort correctly against portals, glass, and water. Can be toggled off in the config.
- Settings are saved to `config/transparent-players.json`:
  - `enabled` — master toggle
  - `playerModelsEnabled` / `playerModelsOpacity`
  - `armorWearablesEnabled` / `armorWearablesOpacity`
  - `heldItemsEnabled` / `heldItemsOpacity`
  - `forceImprovedTransparency`
  - Opacity values range from `0.0` (invisible/hidden) to `1.0` (opaque).
- **Optional Mod Menu integration:** if [Mod Menu](https://modrinth.com/mod/modmenu) is installed, a config screen with the master toggle, per-category toggles and opacity sliders, and the Force OIT toggle appears in the mod list. The mod works fully without Mod Menu.

## Requirements

- Minecraft `26.3`
- Fabric Loader `>=0.20.1`
- Fabric API
- Java `25`

## Building

```sh
./gradlew build
```

The jar is written to `build/libs/transparent-players-1.0.3.jar`.
