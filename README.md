# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Functional modules

- Movement: Sprint, Fly, Speed, Step, NoFall
- Render: Zoom
- Combat: AimAssist, KillAura, TriggerBot, AutoClicker
- Player: AutoEat, AutoRespawn, AutoTool, AutoTotem, AutoArmor
- HUD: Watermark, ArrayList, Coordinates, FPS Counter, CPS Counter, Ping Counter, Keystrokes, ArmorHUD, Speedometer, SessionInfo, TargetHUD

## Server permissions

Module categories that require owner authorization stay locked until the matching permission group is granted by an operator (permission level 2+):

```text
/dickclient grant <player> movement
/dickclient revoke <player> movement
/dickclient grant <player> player
/dickclient revoke <player> player
/dickclient grant <player> combat
/dickclient revoke <player> combat
```

All permission grants are runtime-only. They are cleared when the player disconnects or the server stops.

### Movement modules

Fly, Speed, Step and NoFall are applied on the server after permission checks.
- Fly toggles normal vanilla flight ability; double-tap jump to fly.
- Speed adds a transient movement-speed attribute modifier.
- Step adds Forge's transient step-height attribute modifier.
- NoFall cancels LivingFallEvent while the module is active.

The server removes all temporary modifiers and restores the player's previous flight state when the module is disabled, movement permission is revoked, or the player disconnects. The server remains authoritative for movement validation and its own rules.

### Combat modules

AimAssist, KillAura, TriggerBot and AutoClicker require the combat group. They use vanilla client interaction methods, normal cooldowns and a maximum 3-block target range. The server still validates reach, line of sight, cooldowns, game mode, permissions and anti-cheat rules.

### Player modules

AutoEat, AutoRespawn, AutoTool, AutoTotem and AutoArmor require the player group:
- AutoEat uses an edible item from the hotbar or offhand at a configurable food threshold and restores the previous hotbar selection after eating.
- AutoRespawn respawns after the death screen appears.
- AutoTool temporarily selects the best breaking-speed item from the hotbar and restores the previous slot when block breaking stops.
- AutoTotem swaps a totem into the offhand when health plus absorption reaches the configurable threshold.
- AutoArmor equips better armor from the inventory, comparing defense, toughness and remaining durability. It leaves non-armor chest equipment such as an elytra untouched.

These modules use normal inventory clicks and in-game interactions. They do not forge inventory packets or bypass server validation. The server remains authoritative over inventory contents and equipment changes.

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
