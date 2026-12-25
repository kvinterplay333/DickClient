package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.movement.ServerMovementController;
import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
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
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide
                && ServerMovementController.isEnabled(player, ServerMovementModule.LONG_JUMP)) {
            var velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x * 1.65D,
                    Math.max(velocity.y + 0.18D, 0.58D), velocity.z * 1.65D);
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
