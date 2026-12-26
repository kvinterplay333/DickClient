package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Switches to Creative on the authoritative server and restores the previous mode. */
public final class ServerCreativeController {
    private static final Map<UUID, GameType> PREVIOUS_GAME_MODES = new ConcurrentHashMap<>();

    private ServerCreativeController() {}

    public static void setEnabled(ServerPlayer player, boolean enabled) {
        UUID playerId = player.getUUID();
        if (enabled) {
            if (!hasCreativePermission(player)) {
                player.sendSystemMessage(Component.literal(
                        "Creative: the LAN host has not granted creative permission. Local preview only."));
                return;
            }
            PREVIOUS_GAME_MODES.putIfAbsent(playerId, detectGameType(player));
            if (!player.isCreative()) player.setGameMode(GameType.CREATIVE);
        } else {
            restore(player);
        }
    }

    private static boolean hasCreativePermission(ServerPlayer player) {
        if ((ServerPermissions.getMask(player.getUUID()) & ServerFeature.CREATIVE_MODE.getMask()) != 0) {
            return true;
        }
        var server = player.getServer();
        var owner = server == null ? null : server.getSingleplayerProfile();
        return server != null && server.isSingleplayer() && owner != null
                && owner.getId() != null && owner.getId().equals(player.getUUID());
    }

    public static void clear(ServerPlayer player) {
        restore(player);
    }

    private static void restore(ServerPlayer player) {
        GameType previous = PREVIOUS_GAME_MODES.remove(player.getUUID());
        if (previous != null && previous != GameType.CREATIVE && player.isCreative()) {
            player.setGameMode(previous);
        }
    }

    private static GameType detectGameType(ServerPlayer player) {
        if (player.isSpectator()) return GameType.SPECTATOR;
        if (player.isCreative()) return GameType.CREATIVE;
        return player.getAbilities().mayBuild ? GameType.SURVIVAL : GameType.ADVENTURE;
    }
}
