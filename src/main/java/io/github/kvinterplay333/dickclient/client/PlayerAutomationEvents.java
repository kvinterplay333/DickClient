package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.client.module.AutoArmorModule;
import io.github.kvinterplay333.dickclient.client.module.AutoEatModule;
import io.github.kvinterplay333.dickclient.client.module.AutoRespawnModule;
import io.github.kvinterplay333.dickclient.client.module.AutoTotemModule;
import io.github.kvinterplay333.dickclient.client.module.AutoToolModule;
import io.github.kvinterplay333.dickclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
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
    private static long nextTotemSwap;
    private static long nextArmorEquip;
    private static int originalEatSlot = -1;
    private static int automaticEatSlot = -1;
    private static int originalToolSlot = -1;
    private static int automaticToolSlot = -1;

    private PlayerAutomationEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            originalEatSlot = -1;
            automaticEatSlot = -1;
            originalToolSlot = -1;
            automaticToolSlot = -1;
            nextEatAttempt = 0L;
            nextTotemSwap = 0L;
            nextArmorEquip = 0L;
            return;
        }

        tickAutoRespawn(minecraft);
        tickAutoEat(minecraft);
        tickAutoTool(minecraft);
        tickAutoTotem(minecraft);
        tickAutoArmor(minecraft);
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
        if (minecraft.player.isUsingItem()) return;
        restoreEatSlot(minecraft);

        Module module = DickClient.MODULES.getModule("AutoEat");
        if (!(module instanceof AutoEatModule autoEat) || !autoEat.isEnabled() || !autoEat.isAuthorized()) return;
        if (minecraft.screen != null || minecraft.gameMode == null) return;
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
                if (minecraft.player.getInventory().selected != foodSlot && originalEatSlot < 0) {
                    originalEatSlot = minecraft.player.getInventory().selected;
                    automaticEatSlot = foodSlot;
                } else if (originalEatSlot >= 0) {
                    automaticEatSlot = foodSlot;
                }
                minecraft.player.getInventory().selected = foodSlot;
                hand = InteractionHand.MAIN_HAND;
            }
        }

        if (hand != null) {
            minecraft.gameMode.useItem(minecraft.player, hand);
            nextEatAttempt = now + 750L;
        }
    }

    private static void restoreEatSlot(Minecraft minecraft) {
        if (originalEatSlot < 0) return;
        if (automaticEatSlot < 0 || minecraft.player.getInventory().selected == automaticEatSlot) {
            minecraft.player.getInventory().selected = originalEatSlot;
        }
        originalEatSlot = -1;
        automaticEatSlot = -1;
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

    private static void tickAutoTotem(Minecraft minecraft) {
        Module module = DickClient.MODULES.getModule("AutoTotem");
        if (!(module instanceof AutoTotemModule autoTotem)
                || !autoTotem.isEnabled()
                || !autoTotem.isAuthorized()
                || minecraft.screen != null
                || minecraft.gameMode == null
                || !(minecraft.player.containerMenu instanceof InventoryMenu)
                || minecraft.player.isUsingItem()) return;

        if (minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        float effectiveHealth = minecraft.player.getHealth() + minecraft.player.getAbsorptionAmount();
        if (effectiveHealth > autoTotem.getHealthThreshold()) return;

        long now = System.currentTimeMillis();
        if (now < nextTotemSwap) return;

        for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            if (!minecraft.player.getInventory().getItem(inventorySlot).is(Items.TOTEM_OF_UNDYING)) continue;
            int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            minecraft.gameMode.handleInventoryMouseClick(
                    minecraft.player.containerMenu.containerId, menuSlot, 40, ClickType.SWAP, minecraft.player
            );
            nextTotemSwap = now + 1000L;
            return;
        }
    }

    private static void tickAutoArmor(Minecraft minecraft) {
        Module module = DickClient.MODULES.getModule("AutoArmor");
        if (module == null
                || !module.isEnabled()
                || !module.isAuthorized()
                || minecraft.screen != null
                || minecraft.gameMode == null
                || !(minecraft.player.containerMenu instanceof InventoryMenu)) return;

        long now = System.currentTimeMillis();
        if (now < nextArmorEquip) return;

        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };

        for (EquipmentSlot equipmentSlot : armorSlots) {
            ItemStack equipped = minecraft.player.getItemBySlot(equipmentSlot);
            if (!equipped.isEmpty() && !(equipped.getItem() instanceof ArmorItem)) continue;

            double equippedScore = armorScore(equipped);
            int bestMenuSlot = -1;
            double bestScore = equippedScore;

            for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
                ItemStack candidate = minecraft.player.getInventory().getItem(inventorySlot);
                if (!(candidate.getItem() instanceof ArmorItem armor)
                        || armor.getEquipmentSlot() != equipmentSlot) continue;

                double candidateScore = armorScore(candidate);
                if (candidateScore > bestScore + 0.01D) {
                    bestScore = candidateScore;
                    bestMenuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
                }
            }

            if (bestMenuSlot >= 0) {
                int armorMenuSlot = switch (equipmentSlot) {
                    case HEAD -> 5;
                    case CHEST -> 6;
                    case LEGS -> 7;
                    case FEET -> 8;
                    default -> -1;
                };
                if (armorMenuSlot < 0) continue;

                int containerId = minecraft.player.containerMenu.containerId;
                minecraft.gameMode.handleInventoryMouseClick(containerId, bestMenuSlot, 0, ClickType.PICKUP, minecraft.player);
                minecraft.gameMode.handleInventoryMouseClick(containerId, armorMenuSlot, 0, ClickType.PICKUP, minecraft.player);
                minecraft.gameMode.handleInventoryMouseClick(containerId, bestMenuSlot, 0, ClickType.PICKUP, minecraft.player);
                nextArmorEquip = now + 1000L;
                return;
            }
        }
    }

    private static double armorScore(ItemStack stack) {
        if (!(stack.getItem() instanceof ArmorItem armor)) return -1.0D;
        double durability = stack.getMaxDamage() <= 0
                ? 1.0D
                : (stack.getMaxDamage() - stack.getDamageValue()) / (double) stack.getMaxDamage();
        return armor.getDefense() + armor.getToughness() * 0.5D + durability * 0.1D;
    }
}
