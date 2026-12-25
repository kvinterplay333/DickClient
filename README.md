# DickClient

Minecraft Forge 1.20.1 client mod targeting Java 17.

## Functional modules

- Movement: Sprint, Fly, Speed, Step, NoFall, LongJump, Noclip
- Creative: Creative
- Render: Zoom
- Combat: AimAssist, KillAura, TriggerBot, AutoClicker
- Player: AutoEat, AutoRespawn, AutoTool, AutoTotem, AutoArmor
- Exploit / Misc: FullCommand, ItemDupe, EnchantPlus
- HUD: Watermark, ArrayList, Coordinates, FPS Counter, CPS Counter, Ping Counter, Keystrokes, ArmorHUD, Speedometer, SessionInfo, TargetHUD

## LAN setup and permissions

Install DickClient on the client and on the Forge server/integrated LAN world. In a LAN world where you are the host/operator, run this once after opening the world to LAN:

```text
/dickclient grant @s all
```

This grants the current player all DickClient feature groups for the current connection. To remove them:

```text
/dickclient revoke @s all
```

Individual groups can also be granted or revoked:

```text
/dickclient grant <player> movement
/dickclient revoke <player> movement
/dickclient grant <player> creative
/dickclient revoke <player> creative
/dickclient grant <player> command
/dickclient revoke <player> command
/dickclient grant <player> items
/dickclient revoke <player> items
```

The `/dickclient` permission-management command requires normal Minecraft operator permission level 2. Grants are runtime-only and are cleared when the player disconnects or the server stops. No module settings or enabled states are written to files.

## Movement

Fly, Speed, Step, NoFall, LongJump and Noclip are handled by the server after movement permission is granted:
- Fly enables vanilla flight ability; double-tap jump to fly.
- Speed adds a transient movement-speed attribute modifier.
- Step adds Forge's transient step-height attribute modifier.
- NoFall cancels server-side fall damage.
- LongJump boosts horizontal and vertical velocity on server-side jump events.
- Noclip disables collision for the player on both client and server while active.

Temporary modifiers and flight/no-clip state are restored when the module is disabled, movement permission is revoked, or the player disconnects.

## Creative

Creative switches the player's game mode on the server and records the previous mode. Disabling the module or revoking the creative permission restores that previous mode. The server remains authoritative for the game-mode change.

## FullCommand

Enable the FullCommand module, then enter commands in chat with the `//Command` prefix:

```text
//Command gamemode creative NickName
//Command effect give @s minecraft:haste 60 2
```

The command is executed by the server as the actual player. The DickClient `command` permission only enables the feature; it does not grant Minecraft operator privileges or bypass vanilla command permission checks. The command therefore works with commands the player is already allowed to use (for example, in a cheats-enabled LAN world where the host is an operator).

## ItemDupe and EnchantPlus

Both modules require the `items` permission and apply changes on the server:
- ItemDupe sets the held stack count to 999 in the current running session.
- EnchantPlus applies compatible enchantments to the held item using the selected level (1–32767). Right-click its row in ClickGUI to increase the level before enabling it.

**Minecraft 1.20.1 save limitation:** vanilla ItemStack NBT serializes the `Count` field as a byte. A count of 999 works in memory and over the current LAN session, but cannot be safely persisted by the vanilla 1.20.1 item-stack format. The count may be corrupted or lost after saving/reloading the world. The mod does not patch vanilla item serialization.

## Combat modules

AimAssist, KillAura, TriggerBot and AutoClicker use vanilla client interaction methods, normal cooldowns and a maximum 3-block target range. The server still validates reach, line of sight, cooldowns, game mode, permissions and its own rules.

## Player modules

AutoEat, AutoRespawn, AutoTool, AutoTotem and AutoArmor require the player group:
- AutoEat uses an edible item from the hotbar or offhand at a configurable food threshold and restores the previous hotbar selection after eating.
- AutoRespawn respawns after the death screen appears.
- AutoTool temporarily selects the best breaking-speed item from the hotbar and restores the previous slot when block breaking stops.
- AutoTotem swaps a totem into the offhand when health plus absorption reaches the configurable threshold.
- AutoArmor equips better armor from the inventory, comparing defense, toughness and remaining durability. It leaves non-armor chest equipment such as an elytra untouched.

These modules use normal inventory clicks and in-game interactions.

## ClickGUI controls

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
