package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.client.module.AutoEatModule;
import io.github.kvinterplay333.dickclient.client.module.AutoRespawnModule;
import io.github.kvinterplay333.dickclient.client.module.AutoToolModule;
import io.github.kvinterplay333.dickclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = DickClient.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class PlayerAutomationEvents {
    private static long nextEatAttempt;
    private static int originalToolSlot = -1;
    private static int automaticToolSlot = -1;

    private PlayerAutomationEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            originalToolSlot = -1;
            automaticToolSlot = -1;
            nextEatAttempt = 0L;
            return;
        }

        tickAutoRespawn(minecraft);
        tickAutoEat(minecraft);
        tickAutoTool(minecraft);
    }

    private static void tickAutoRespawn(Minecraft minecraft) {
        Module module = DickClient.MODULES.getModule("AutoRespawn");
        if (!(module instanceof AutoRespawnModule) || !module.isEnabled() || !module.isAuthorized()) return;

        if (minecraft.screen instanceof DeathScreen
                && minecraft.player.isDeadOrDying()
                && minecraft.gameMode != null) {
            minecraft.player.respawn();
            minecraft.setScreen(null);
        }
    }

    private static void tickAutoEat(Minecraft minecraft) {
        Module module = DickClient.MODULES.getModule("AutoEat");
        if (!(module instanceof AutoEatModule autoEat) || !autoEat.isEnabled() || !autoEat.isAuthorized()) return;
        if (minecraft.screen != null || minecraft.gameMode == null || minecraft.player.isUsingItem()) return;
        if (!minecraft.player.getFoodData().needsFood()
                || minecraft.player.getFoodData().getFoodLevel() > autoEat.getFoodLevel()) return;

        long now = System.currentTimeMillis();
        if (now < nextEatAttempt) return;

        InteractionHand hand = null;
        if (minecraft.player.getMainHandItem().isEdible()) {
            hand = InteractionHand.MAIN_HAND;
        } else if (minecraft.player.getOffhandItem().isEdible()) {
            hand = InteractionHand.OFF_HAND;
        } else {
            int foodSlot = findFoodSlot(minecraft);
            if (foodSlot >= 0) {
                minecraft.player.getInventory().selected = foodSlot;
                hand = InteractionHand.MAIN_HAND;
            }
        }

        if (hand != null) {
            minecraft.gameMode.useItem(minecraft.player, hand);
            nextEatAttempt = now + 750L;
        }
    }

    private static int findFoodSlot(Minecraft minecraft) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = minecraft.player.getInventory().getItem(slot);
            if (stack.isEdible()) return slot;
        }
        return -1;
    }

    private static void tickAutoTool(Minecraft minecraft) {
        Module module = DickClient.MODULES.getModule("AutoTool");
        boolean active = module instanceof AutoToolModule
                && module.isEnabled()
                && module.isAuthorized()
                && minecraft.screen == null
                && minecraft.level != null
                && minecraft.options.keyAttack.isDown()
                && minecraft.hitResult instanceof BlockHitResult
                && minecraft.gameMode != null;

        if (!active) {
            restoreToolSlot(minecraft);
            return;
        }

        BlockHitResult hit = (BlockHitResult) minecraft.hitResult;
        var state = minecraft.level.getBlockState(hit.getBlockPos());
        if (state.isAir()) {
            restoreToolSlot(minecraft);
            return;
        }

        var inventory = minecraft.player.getInventory();
        if (originalToolSlot < 0) originalToolSlot = inventory.selected;

        int bestSlot = inventory.selected;
        float bestSpeed = inventory.getItem(bestSlot).getDestroySpeed(state);
        for (int slot = 0; slot < 9; slot++) {
            float candidateSpeed = inventory.getItem(slot).getDestroySpeed(state);
            if (candidateSpeed > bestSpeed) {
                bestSpeed = candidateSpeed;
                bestSlot = slot;
            }
        }

        if (bestSlot != inventory.selected) {
            inventory.selected = bestSlot;
            automaticToolSlot = bestSlot;
        }
    }

    private static void restoreToolSlot(Minecraft minecraft) {
        if (originalToolSlot >= 0 && minecraft.player != null
                && (automaticToolSlot < 0 || minecraft.player.getInventory().selected == automaticToolSlot)) {
            minecraft.player.getInventory().selected = originalToolSlot;
        }
        originalToolSlot = -1;
        automaticToolSlot = -1;
    }
}
