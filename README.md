# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Current development state

This repository is being bootstrapped. The first implementation milestone provides the Forge project, an in-memory module manager, and a ClickGUI keybind.

## Runtime state policy

- Module enabled/disabled states exist in memory only.
- All modules start disabled.
- Module state is reset when the client disconnects from a world/server.
- No module configuration files, config screens that write to disk, serializers, or persistence layer are included.
- The ClickGUI is bound to **Numpad 0** (KP0).

Minecraft and Forge still retain their own ordinary game data and options; this policy applies to DickClient's module state and settings.

## Build

Use JDK 17 and run:

```bash
gradle build
```

Forge version: 1.20.1-47.4.32.
