package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.HashMap;
import java.util.Map;

/** Server-side item utilities for a world explicitly controlled by its operator. */
public final class ServerItemUtilities {
    private ServerItemUtilities() {}

    public static void execute(ServerPlayer player, String action, int value, String option) {
        if ((ServerPermissions.getMask(player.getUUID()) & ServerFeature.ITEM_MODIFICATION.getMask()) == 0) {
            player.sendSystemMessage(Component.literal("DickClient: the server has not granted the items permission."));
            return;
        }

        if ("dupe".equalsIgnoreCase(action)) {
            setHeldStackCount(player, value);
        } else if ("enchant".equalsIgnoreCase(action)) {
            enchantHeldItem(player, option, value);
        }
    }

    private static void setHeldStackCount(ServerPlayer player, int requestedCount) {
        if (requestedCount < 1 || requestedCount > 999) {
            player.sendSystemMessage(Component.literal("ItemDupe: stack count must be between 1 and 999."));
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            player.sendSystemMessage(Component.literal("ItemDupe: hold an item in your main hand first."));
            return;
        }

        held.setCount(requestedCount);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        player.sendSystemMessage(Component.literal("ItemDupe: held stack set to " + requestedCount
                + " (counts above 127 are not safely supported by vanilla 1.20.1 save format)."));
    }

    private static void enchantHeldItem(ServerPlayer player, String enchantmentId, int requestedLevel) {
        if (requestedLevel < 1 || requestedLevel > Short.MAX_VALUE) {
            player.sendSystemMessage(Component.literal("EnchantPlus: level must be between 1 and 32767."));
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            player.sendSystemMessage(Component.literal("EnchantPlus: hold an item first."));
            return;
        }

        ResourceLocation id = ResourceLocation.tryParse(enchantmentId == null ? "" : enchantmentId);
        Enchantment enchantment = id == null ? null : BuiltInRegistries.ENCHANTMENT.get(id);
        if (enchantment == null) {
            player.sendSystemMessage(Component.literal("EnchantPlus: selected enchantment was not found."));
            return;
        }

        Map<Enchantment, Integer> enchantments = new HashMap<>(EnchantmentHelper.getEnchantments(held));
        enchantments.put(enchantment, requestedLevel);
        EnchantmentHelper.setEnchantments(enchantments, held);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        player.sendSystemMessage(Component.literal("EnchantPlus: applied "
                + id + " at level " + requestedLevel + "."));
    }
}
