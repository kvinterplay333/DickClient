package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.movement.ServerMovementController;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "dickclient", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerPermissionEvents {
    private ServerPermissionEvents() {}

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerMovementController.clear(player);
            ServerCreativeController.clear(player);
            ServerDamageController.clear(player);
            ServerPermissions.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerMovementController.refresh(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerMovementController.refresh(player);
        }
    }
}
