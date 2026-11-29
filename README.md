# transparent-players

A **client-side** Fabric mod that lets you toggle player transparency — including their armor.

## Features

- Press **H** (default) to toggle transparency on/off.
- All players become see-through, **armor and elytra included**.
- Capes are hidden while toggled.
- Opacity is configurable in `config/transparent-players.json` (`enabled`, `opacity` from `0.0` to `1.0`, default `0.5`).
- **Optional Mod Menu integration:** if [Mod Menu](https://modrinth.com/mod/modmenu) is installed, a config screen (enable toggle + opacity slider) appears in the mod list. The mod works fully without Mod Menu.

## Requirements

- Minecraft `26.3`
- Fabric Loader `>=0.20.1`
- Fabric API

## Building

```sh
./gradlew build
```

The jar is written to `build/libs/transparent-players-1.0.0.jar`.

## Links

- Source: https://github.com/jicbo/transparent-players
- Issues: https://github.com/jicbo/transparent-players/issues

## License

MIT — see [LICENSE](LICENSE).