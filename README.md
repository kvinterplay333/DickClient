# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Functional modules

- Movement: Sprint, Fly, Speed, Step, NoFall, LongJump, Noclip
- Creative: Creative
- Render: Zoom
- Combat: AimAssist, KillAura, TriggerBot, AutoClicker, UltraDamage
- Player: AutoEat, AutoRespawn, AutoTool, AutoTotem, AutoArmor
- Misc: ItemDupe, EnchantPlus
- HUD: Watermark, ArrayList, Coordinates, FPS Counter, CPS Counter, Ping Counter, Keystrokes, ArmorHUD, Speedometer, SessionInfo, TargetHUD

## LAN setup and permissions

Install DickClient on the client and on the Forge server/integrated LAN world. The LAN host/operator controls server-side feature permissions with the server-only `/dickclient grant` and `/dickclient revoke` commands (operator level 2). For example:

```text
/dickclient grant <player> all
/dickclient revoke <player> all
```

Individual groups are `combat`, `player`, `movement`, `world`, `creative` and `items`. Grants are runtime-only and clear when the player disconnects or the server stops. These admin commands are not exposed as a client command-execution module; the former FullCommand and `//Command` feature has been removed from the client GUI.

## Creative and local movement

Creative requests a real game-mode change from the server and also displays a local Creative preview. The server applies real GM1 only when the LAN host has granted the `creative` permission. A client-only preview cannot force a remote server to accept block breaking, item spawning, or inventory changes.

Fly, Speed, Step and Noclip provide local player-side effects. Remote servers can correct or reject movement. Server-authoritative movement features such as NoFall and LongJump still depend on server permission.

## ItemDupe and EnchantPlus

Both modules require the `items` permission:
- ItemDupe sets the held stack to the selected count from 1 to 999.
- EnchantPlus applies one selected enchantment and level (1–32767) to the held item. Pick the enchantment on its slider and set the level on the second slider.

**Minecraft 1.20.1 save limitation:** vanilla ItemStack NBT serializes the `Count` field as a byte. Counts above 127 are not safely supported by the vanilla save format and may be corrupted or lost after saving/reloading a world.

## UltraDamage

UltraDamage applies a temporary server-side attack-damage attribute multiplier from ×1 to ×10. The player must have the host-granted `combat` permission. The server is authoritative and removes the modifier when permission is revoked or the player disconnects.

## Combat modules

AimAssist, KillAura, TriggerBot and AutoClicker use vanilla client interaction methods, normal cooldowns and a maximum 3-block target range. The server still validates reach, line of sight, cooldowns, game mode, permissions and its own rules.

## ClickGUI controls

- **Numpad 5**: open/close ClickGUI
- **Left click** a module header: toggle
- **Drag any slider**: set a numeric or choice setting
- **Click a numeric value**: type a custom value, then press Enter
- **Middle click** a module header: capture a keybind; press a key to assign it, or ESC to clear it
- **Mouse wheel**: scroll the module list

All module states reset when joining a world/server. Keybinds and setting values remain in memory until the game closes; they are not saved to configuration files.

## Build

Use JDK 17 and run:

```bash
gradle build
```

Forge version: 1.20.1-47.4.32.

The GitHub Actions workflow uploads the reobfuscated mod JAR as the DickClient-Forge-1.20.1 artifact after each successful build.
