package io.github.kvinterplay333.dickclient.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public final class CombatTargeting {
    private CombatTargeting() {}

    public static LivingEntity findBestTarget(LocalPlayer player, double range, float maximumFov) {
        return player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(range),
                        entity -> isValidTarget(player, entity, range) && player.hasLineOfSight(entity))
                .stream()
                .filter(entity -> getAngularDistance(player, entity) <= maximumFov)
                .min(Comparator.comparingDouble(entity -> player.distanceToSqr(entity)
                        + getAngularDistance(player, entity) * 0.02D))
                .orElse(null);
    }

    public static LivingEntity crosshairLivingTarget(Minecraft minecraft, double maximumRange) {
        if (minecraft.player == null || !(minecraft.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity living)) {
            return null;
        }
        return isValidTarget(minecraft.player, living, maximumRange)
                && minecraft.player.hasLineOfSight(living) ? living : null;
    }

    public static boolean isValidTarget(LocalPlayer player, LivingEntity target, double range) {
        return player != null && target != null && target != player && target.isAlive()
                && !target.isRemoved() && !target.isSpectator() && player.distanceTo(target) <= range;
    }

    public static float getAngularDistance(LocalPlayer player, LivingEntity target) {
        float[] rotation = getRotation(player, target);
        float yawDelta = Mth.wrapDegrees(rotation[0] - player.getYRot());
        float pitchDelta = Mth.wrapDegrees(rotation[1] - player.getXRot());
        return (float) Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
    }

    public static void rotateToward(LocalPlayer player, LivingEntity target, float maximumStep) {
        float[] rotation = getRotation(player, target);
        float yawDelta = Mth.wrapDegrees(rotation[0] - player.getYRot());
        float pitchDelta = Mth.wrapDegrees(rotation[1] - player.getXRot());
        player.setYRot(player.getYRot() + Mth.clamp(yawDelta, -maximumStep, maximumStep));
        player.setXRot(Mth.clamp(player.getXRot()
                + Mth.clamp(pitchDelta, -maximumStep, maximumStep), -90.0F, 90.0F));
    }

    public static boolean attackVanilla(Minecraft minecraft, LivingEntity target, double maximumRange) {
        LocalPlayer player = minecraft.player;
        double validatedRange = Math.min(maximumRange, 3.0D);
        if (minecraft.gameMode == null || !isValidTarget(player, target, validatedRange)
                || !player.hasLineOfSight(target) || player.getAttackStrengthScale(0.5F) < 1.0F) {
            return false;
        }

        // Standard vanilla interaction: server still validates reach, line of sight,
        // cooldowns, game mode and any server-side anti-cheat rules.
        minecraft.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    private static float[] getRotation(LocalPlayer player, LivingEntity target) {
        Vec3 difference = target.getEyePosition().subtract(player.getEyePosition());
        double horizontal = Math.sqrt(difference.x * difference.x + difference.z * difference.z);
        float yaw = (float) (Mth.atan2(difference.z, difference.x) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) -(Mth.atan2(difference.y, horizontal) * (180.0D / Math.PI));
        return new float[]{yaw, pitch};
    }
}
