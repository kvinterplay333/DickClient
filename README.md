# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Functional modules

- Movement: Sprint, Fly, Speed, Step, NoFall
- Render: Zoom
- Combat: AimAssist, KillAura, TriggerBot, AutoClicker
- HUD: Watermark, ArrayList, Coordinates, FPS Counter, CPS Counter, Ping Counter, Keystrokes, ArmorHUD, Speedometer, SessionInfo, TargetHUD

### Movement authorization

Fly, Speed, Step and NoFall are server-authorized features. The client sends a state request when the user enables or disables one. The server verifies that the player was granted the movement feature group before applying anything.

- Fly toggles the normal vanilla flight ability on the server. Double-tap jump to start or stop flying.
- Speed applies a transient movement-speed attribute modifier on the server.
- Step applies Forge's transient step-height attribute modifier on the server.
- NoFall cancels the server's LivingFallEvent while enabled.

The modifiers and flight snapshot are runtime-only. On disconnect, revocation or module disable, the server restores the previous flight state and removes the modifiers. The server remains authoritative for movement validation and its own rules.

Grant movement access from the server console or as an operator (permission level 2+):

```text
/dickclient grant <player> movement
/dickclient revoke <player> movement
```

The same Forge mod must be installed on the server. Servers without the DickClient network channel can still be joined, but server-dependent modules remain locked. The client does not bypass permission checks or anti-cheat systems.

## Combat authorization

Combat automation is disabled unless the connected server has the DickClient Forge mod and its operator explicitly grants the feature group.

```text
/dickclient grant <player> combat
/dickclient revoke <player> combat
```

The modules use normal Minecraft client interaction methods and do not spoof reach or send custom attack packets. The server remains authoritative for reach, cooldowns, game mode, permissions and anti-cheat rules.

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
- Server permission grants and movement state are runtime-only and never saved to files.

Minecraft and Forge still retain their own ordinary game data and options; this policy applies to DickClient's module state and permissions.

## Build

Use JDK 17 and run:

```bash
gradle build
```

Forge version: 1.20.1-47.4.32.

The GitHub Actions workflow uploads the reobfuscated mod JAR as the DickClient-Forge-1.20.1 artifact after each successful build.
