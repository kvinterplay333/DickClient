# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Functional modules

- Movement: Sprint
- Render: Zoom
- Combat: AimAssist, KillAura, TriggerBot, AutoClicker
- HUD: Watermark, ArrayList, Coordinates, FPS Counter, CPS Counter, Ping Counter, Keystrokes, ArmorHUD, Speedometer, SessionInfo, TargetHUD

### Combat behavior

Combat automation is disabled unless the connected server has the DickClient Forge mod and its operator explicitly grants the feature group. The modules use normal Minecraft client interaction methods. They do not spoof reach, bypass server validation, or send custom attack packets. The server remains authoritative for reach, cooldowns, game mode, permissions and anti-cheat rules.

- AimAssist turns the view smoothly only while the physical attack key is held.
- KillAura selects visible living entities within the vanilla 3-block client range.
- TriggerBot attacks only the living entity currently under the crosshair.
- AutoClicker repeats vanilla attacks only while the physical attack key is held and a living entity is under the crosshair (maximum 15 CPS).

These modules should only be enabled when explicitly allowed by the server owner.

## Server operator permissions

The same Forge mod must be installed on the server. An operator (permission level 2 or higher) can grant or revoke the runtime-only combat feature group:

```text
/dickclient grant <player> combat
/dickclient revoke <player> combat
```

Other reserved feature groups are `player`, `movement`, and `world`. They are not granted by default and will be used as corresponding modules are implemented.

Permissions are stored only in server memory and are removed when the player disconnects or the server stops. The client treats servers without the DickClient channel as unauthorized; the optional channel does not block connections to servers that do not install this mod.

## Controls

- **Numpad 0**: open/close ClickGUI
- **Left click** a module row: toggle
- **Right click** a module row: adjust its first setting, when present
- **Middle click** a module row: capture a keybind; press a key to assign it, or ESC to clear it
- Module keybinds work while no screen is open
- Scroll the ClickGUI with the mouse wheel

## Runtime state policy

- All modules start disabled.
- Module enabled/disabled states reset when joining or leaving a world/server.
- Keybind assignments and module setting values exist only in process memory and reset when the game closes.
- No module configuration files, config serializers, or persistence layer are included.
- Server permission grants are runtime-only and are never saved to files.

Minecraft and Forge still retain their own ordinary game data and options; this policy applies to DickClient's module state and permissions.

## Build

Use JDK 17 and run:

```bash
gradle build
```

Forge version: 1.20.1-47.4.32.
