# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Current modules

Implemented client modules:
- Movement: Sprint
- Render: Zoom (adjustable multiplier)
- HUD: Watermark, ArrayList, Coordinates, FPS Counter, CPS Counter, Ping Counter, Keystrokes, ArmorHUD, Speedometer, SessionInfo

Additional modules are being added in subsequent stages. A module is only listed here when it has a working implementation.

## Controls

- **Numpad 0**: open/close ClickGUI
- **Left click** a module row: toggle
- **Right click** a module row: adjust its first setting, when present
- **Middle click** a module row: capture a keybind; press a key to assign it, or ESC to clear it
- Module keybinds work while no screen is open

## Runtime state policy

- Module enabled/disabled states exist in memory only.
- All modules start disabled.
- Enabled module states are cleared when joining or leaving a world/server.
- Keybind assignments and module setting values exist only in the current game process; they are never written to disk and reset when the game closes.
- CPS and session counters are transient and are cleared on disconnect.
- No module configuration files, config serializers, or persistence layer are included.

Minecraft and Forge still retain their own ordinary game data and options; this policy applies to DickClient's module state and settings.

## Build

Use JDK 17 and run:

```bash
gradle build
```

Forge version: 1.20.1-47.4.32.
