package io.github.kvinterplay333.dickclient.server;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

/** Server-authoritative temporary attack-damage modifier. */
public final class ServerDamageController {
    private static final UUID MODIFIER_ID = UUID.fromString("c8da8e69-e5f2-4c33-93d6-4b55f4d0a6ad");

    private ServerDamageController() {}

    public static void setEnabled(ServerPlayer player, boolean enabled, double multiplier) {
        AttributeInstance attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attribute == null) return;

        attribute.removeModifier(MODIFIER_ID);
        if (!enabled) return;

        if ((ServerPermissions.getMask(player.getUUID()) & ServerFeature.COMBAT_AUTOMATION.getMask()) == 0) {
            player.sendSystemMessage(Component.literal(
                    "UltraDamage: the LAN host has not granted combat permission."));
            return;
        }

        double safeMultiplier = Double.isFinite(multiplier)
                ? Math.max(1.0D, Math.min(10.0D, multiplier)) : 1.0D;
        double extra = safeMultiplier - 1.0D;
        if (extra > 0.0D) {
            attribute.addTransientModifier(new AttributeModifier(
                    MODIFIER_ID, "DickClient UltraDamage", extra,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    public static void clear(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attribute != null) attribute.removeModifier(MODIFIER_ID);
    }
}
