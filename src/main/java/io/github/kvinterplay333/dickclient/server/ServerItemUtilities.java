package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.HashMap;
import java.util.Map;

/** Server-side item utilities for a world explicitly controlled by its operator. */
public final class ServerItemUtilities {
    private static final int MAX_CUSTOM_STACK = 999;

    private ServerItemUtilities() {}

    public static void execute(ServerPlayer player, String action, int level) {
        if ((ServerPermissions.getMask(player.getUUID()) & ServerFeature.ITEM_MODIFICATION.getMask()) == 0) {
            player.sendSystemMessage(Component.literal("DickClient: the server has not granted the items permission."));
            return;
        }

        if ("dupe".equalsIgnoreCase(action)) {
            setHeldStackTo999(player);
        } else if ("enchant".equalsIgnoreCase(action)) {
            enchantHeldItem(player, level);
        }
    }

    private static void setHeldStackTo999(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            player.sendSystemMessage(Component.literal("ItemDupe: hold an item in your main hand first."));
            return;
        }

        // ItemStack stores count as an int in memory. Vanilla 1.20.1 still
        // serializes the Count NBT tag as a byte, so counts above 127 are session-only.
        held.setCount(MAX_CUSTOM_STACK);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        player.sendSystemMessage(Component.literal("ItemDupe: held stack set to 999 (runtime only in vanilla 1.20.1)."));
    }

    private static void enchantHeldItem(ServerPlayer player, int requestedLevel) {
        if (requestedLevel < 1 || requestedLevel > Short.MAX_VALUE) {
            player.sendSystemMessage(Component.literal("EnchantPlus: level must be between 1 and 32767."));
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            player.sendSystemMessage(Component.literal("EnchantPlus: hold an item first."));
            return;
        }

        Map<Enchantment, Integer> enchantments = new HashMap<>(EnchantmentHelper.getEnchantments(held));
        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if (enchantment.canEnchant(held)) {
                enchantments.put(enchantment, requestedLevel);
            }
        }

        if (enchantments.isEmpty()) {
            player.sendSystemMessage(Component.literal("EnchantPlus: no compatible enchantments for this item."));
            return;
        }

        EnchantmentHelper.setEnchantments(enchantments, held);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        player.sendSystemMessage(Component.literal(
                "EnchantPlus: applied " + enchantments.size() + " enchantments at level " + requestedLevel + "."));
    }

}
