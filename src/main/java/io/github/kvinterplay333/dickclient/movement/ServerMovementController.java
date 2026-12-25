package io.github.kvinterplay333.dickclient.movement;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Applies movement changes on the authoritative server only after the
 * connected player has been explicitly authorized by an operator.
 * All runtime state is volatile and never serialized.
 */
public final class ServerMovementController {
    private static final UUID SPEED_MODIFIER_ID = UUID.fromString("6d74b4d7-21b8-4dc1-99ef-a2c37bc0f480");
    private static final UUID STEP_MODIFIER_ID = UUID.fromString("d44162b7-1c88-4d0d-b5ab-1a44e7d2c172");
    private static final Map<UUID, EnumSet<ServerMovementModule>> ACTIVE = new HashMap<>();
    private static final Map<UUID, FlightSnapshot> FLIGHT_SNAPSHOTS = new HashMap<>();
    private static final Map<UUID, Boolean> NOCLIP_SNAPSHOTS = new HashMap<>();

    private ServerMovementController() {}

    public static void setEnabled(ServerPlayer player, ServerMovementModule module, boolean enabled) {
        UUID playerId = player.getUUID();
        if (enabled && !hasMovementPermission(playerId)) return;

        EnumSet<ServerMovementModule> active = ACTIVE.computeIfAbsent(
                playerId, ignored -> EnumSet.noneOf(ServerMovementModule.class));
        if (enabled) active.add(module);
        else active.remove(module);

        if (active.isEmpty()) ACTIVE.remove(playerId);
        refresh(player);
    }

    public static boolean isEnabled(ServerPlayer player, ServerMovementModule module) {
        EnumSet<ServerMovementModule> active = ACTIVE.get(player.getUUID());
        return active != null && active.contains(module) && hasMovementPermission(player.getUUID());
    }

    public static void clearFeatureState(ServerPlayer player, ServerFeature feature) {
        if (feature == ServerFeature.MOVEMENT_AUTOMATION) clear(player);
    }

    public static void clear(ServerPlayer player) {
        ACTIVE.remove(player.getUUID());
        refresh(player);
    }

    public static void refresh(ServerPlayer player) {
        UUID id = player.getUUID();
        EnumSet<ServerMovementModule> active = ACTIVE.get(id);
        boolean permitted = hasMovementPermission(id);

        boolean fly = permitted && active != null && active.contains(ServerMovementModule.FLY);
        boolean speed = permitted && active != null && active.contains(ServerMovementModule.SPEED);
        boolean step = permitted && active != null && active.contains(ServerMovementModule.STEP);
        boolean noclip = permitted && active != null && active.contains(ServerMovementModule.NOCLIP);

        applyFlight(player, fly);
        applyModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_MODIFIER_ID,
                "DickClient authorized Speed", 0.40D, speed);
        applyModifier(player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get()), STEP_MODIFIER_ID,
                "DickClient authorized Step", 0.40D, step);
        applyNoClip(player, noclip);
    }

    private static void applyFlight(ServerPlayer player, boolean enabled) {
        var abilities = player.getAbilities();
        UUID id = player.getUUID();

        if (enabled) {
            FLIGHT_SNAPSHOTS.computeIfAbsent(id,
                    ignored -> new FlightSnapshot(abilities.mayfly, abilities.flying, abilities.getFlyingSpeed()));
            boolean changed = !abilities.mayfly;
            abilities.mayfly = true;
            if (changed) player.onUpdateAbilities();
            return;
        }

        FlightSnapshot snapshot = FLIGHT_SNAPSHOTS.remove(id);
        if (snapshot == null) return;

        if (!player.isCreative() && !player.isSpectator()) {
            abilities.mayfly = snapshot.mayfly();
            abilities.flying = snapshot.flying() && snapshot.mayfly();
            abilities.setFlyingSpeed(snapshot.flyingSpeed());
            if (!abilities.mayfly) abilities.flying = false;
        }
        player.onUpdateAbilities();
    }

    private static void applyNoClip(ServerPlayer player, boolean enabled) {
        UUID id = player.getUUID();
        if (enabled) {
            NOCLIP_SNAPSHOTS.putIfAbsent(id, player.noPhysics);
            player.noPhysics = true;
            return;
        }

        Boolean previous = NOCLIP_SNAPSHOTS.remove(id);
        if (previous != null) {
            player.noPhysics = previous;
            player.hurtMarked = true;
        }
    }

    private static void applyModifier(AttributeInstance attribute, UUID id, String name,
                                      double amount, boolean enabled) {
        if (attribute == null) return;
        AttributeModifier existing = attribute.getModifier(id);
        if (!enabled) {
            if (existing != null) attribute.removeModifier(id);
            return;
        }
        if (existing == null) {
            attribute.addTransientModifier(new AttributeModifier(
                    id, name, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static boolean hasMovementPermission(UUID playerId) {
        return (ServerPermissions.getMask(playerId) & ServerFeature.MOVEMENT_AUTOMATION.getMask()) != 0;
    }

    private record FlightSnapshot(boolean mayfly, boolean flying, float flyingSpeed) {}
}
