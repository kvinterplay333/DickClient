package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.movement.ServerMovementController;
import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "dickclient", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerMovementEvents {
    private ServerMovementEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END
                && event.player instanceof ServerPlayer player
                && !player.level().isClientSide) {
            ServerMovementController.refresh(player);
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide
                && ServerMovementController.isEnabled(player, ServerMovementModule.NO_FALL)) {
            event.setCanceled(true);
        }
    }
}
