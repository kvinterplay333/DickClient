package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.combat.CombatTargeting;
import io.github.kvinterplay333.dickclient.client.module.AimAssistModule;
import io.github.kvinterplay333.dickclient.client.module.AutoClickerModule;
import io.github.kvinterplay333.dickclient.client.module.CreativeModule;
import io.github.kvinterplay333.dickclient.client.module.FlyModule;
import io.github.kvinterplay333.dickclient.client.module.KillAuraModule;
import io.github.kvinterplay333.dickclient.client.module.SpeedModule;
import io.github.kvinterplay333.dickclient.client.module.StepModule;
import io.github.kvinterplay333.dickclient.client.module.TriggerBotModule;
import io.github.kvinterplay333.dickclient.client.module.UltraDamageModule;
import io.github.kvinterplay333.dickclient.client.module.ZoomModule;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ClientFeaturePermissions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

@Mod.EventBusSubscriber(
        modid = DickClient.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ClientForgeEvents {
    private static boolean forcedSprint;
    private static long nextAutoClickAt;
    private static boolean localNoClipCaptured;
    private static boolean previousLocalNoClip;
    private static final UUID LOCAL_SPEED_ID = UUID.fromString("aa1c74e8-26c2-4c36-9db7-b45bcb4e8a10");
    private static final UUID LOCAL_STEP_ID = UUID.fromString("f38e87ce-cb3f-4d4d-a2c7-b68c3c0d0b32");
    private static boolean localFlyCaptured;
    private static boolean previousMayfly;
    private static boolean previousFlying;
    private static float previousFlyingSpeed;
    private static boolean localCreativeCaptured;
    private static GameType previousLocalGameType;
    private static boolean previousInstabuild;
    private static boolean previousMayBuild;
    private static boolean creativePreviousMayfly;
    private static boolean creativePreviousFlying;
    private static float creativePreviousFlyingSpeed;
    private static double lastDamageMultiplierSent = Double.NaN;

    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        while (ClientModEvents.OPEN_GUI.consumeClick()) {
            if (minecraft.screen instanceof ClickGuiScreen) minecraft.setScreen(null);
            else if (minecraft.screen == null) minecraft.setScreen(new ClickGuiScreen());
        }

        if (minecraft.player == null) {
            localNoClipCaptured = false;
            localFlyCaptured = false;
            localCreativeCaptured = false;
            lastDamageMultiplierSent = Double.NaN;
            forcedSprint = false;
            return;
        }

        DickClient.MODULES.disableUnauthorized();
        updateLocalNoClip(minecraft);
        updateLocalMovement(minecraft);
        updateLocalCreative(minecraft);
        syncUltraDamage();

        Module sprint = DickClient.MODULES.getModule("Sprint");
        boolean sprintEnabled = sprint != null && sprint.isEnabled();
        if (sprintEnabled) {
            boolean canAutoSprint = minecraft.player.input.forwardImpulse > 0.0F
                    && !minecraft.player.isCrouching()
                    && (minecraft.player.getFoodData().getFoodLevel() > 6
                    || minecraft.player.getAbilities().mayfly);
            if (canAutoSprint) {
                minecraft.player.setSprinting(true);
                forcedSprint = true;
            }
        } else if (forcedSprint) {
            if (!minecraft.options.keySprint.isDown()) minecraft.player.setSprinting(false);
            forcedSprint = false;
        }

        if (minecraft.screen != null || minecraft.gameMode == null) return;

        Module aimModule = DickClient.MODULES.getModule("AimAssist");
        if (aimModule instanceof AimAssistModule aimAssist && aimAssist.isEnabled()) {
            tickAimAssist(minecraft, aimAssist);
        }

        Module auraModule = DickClient.MODULES.getModule("KillAura");
        if (auraModule instanceof KillAuraModule killAura && killAura.isEnabled()) {
            tickKillAura(minecraft, killAura);
        }

        Module triggerModule = DickClient.MODULES.getModule("TriggerBot");
        if (triggerModule instanceof TriggerBotModule triggerBot && triggerBot.isEnabled()) {
            LivingEntity target = CombatTargeting.crosshairLivingTarget(minecraft, triggerBot.getRange());
            if (target != null) CombatTargeting.attackVanilla(minecraft, target, triggerBot.getRange());
        }

        Module clickerModule = DickClient.MODULES.getModule("AutoClicker");
        if (clickerModule instanceof AutoClickerModule autoClicker && autoClicker.isEnabled()) {
            tickAutoClicker(minecraft, autoClicker);
        } else {
            nextAutoClickAt = 0L;
        }
    }

    @SubscribeEvent
    public static void onLocalPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player != Minecraft.getInstance().player) return;
        updateLocalNoClip(Minecraft.getInstance());
    }

    private static void updateLocalNoClip(Minecraft minecraft) {
        if (minecraft.player == null) return;
        Module module = DickClient.MODULES.getModule("Noclip");
        boolean shouldNoClip = module != null && module.isEnabled();
        if (shouldNoClip) {
            if (!localNoClipCaptured) {
                previousLocalNoClip = minecraft.player.noPhysics;
                localNoClipCaptured = true;
            }
            minecraft.player.noPhysics = true;
        } else if (localNoClipCaptured) {
            minecraft.player.noPhysics = previousLocalNoClip;
            localNoClipCaptured = false;
        }
    }

    private static void updateLocalMovement(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        Module fly = DickClient.MODULES.getModule("Fly");
        if (fly instanceof FlyModule && fly.isEnabled()) {
            if (!localFlyCaptured) {
                previousMayfly = player.getAbilities().mayfly;
                previousFlying = player.getAbilities().flying;
                previousFlyingSpeed = player.getAbilities().getFlyingSpeed();
                localFlyCaptured = true;
            }
            player.getAbilities().mayfly = true;
            player.getAbilities().setFlyingSpeed(((FlyModule) fly).getFlySpeed());
        } else {
            restoreLocalFly(player);
        }

        Module speed = DickClient.MODULES.getModule("Speed");
        var speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute != null) {
            if (speed instanceof SpeedModule speedModule && speed.isEnabled()) {
                double amount = speedModule.getBoost();
                AttributeModifier existing = speedAttribute.getModifier(LOCAL_SPEED_ID);
                if (existing == null || existing.getAmount() != amount) {
                    if (existing != null) speedAttribute.removeModifier(LOCAL_SPEED_ID);
                    speedAttribute.addTransientModifier(new AttributeModifier(
                            LOCAL_SPEED_ID, "DickClient local Speed", amount,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            } else if (speedAttribute.getModifier(LOCAL_SPEED_ID) != null) {
                speedAttribute.removeModifier(LOCAL_SPEED_ID);
            }
        }

        Module step = DickClient.MODULES.getModule("Step");
        var stepAttribute = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (stepAttribute != null) {
            if (step instanceof StepModule stepModule && step.isEnabled()) {
                double amount = stepModule.getExtraHeight();
                AttributeModifier existing = stepAttribute.getModifier(LOCAL_STEP_ID);
                if (existing == null || existing.getAmount() != amount) {
                    if (existing != null) stepAttribute.removeModifier(LOCAL_STEP_ID);
                    stepAttribute.addTransientModifier(new AttributeModifier(
                            LOCAL_STEP_ID, "DickClient local Step", amount,
                            AttributeModifier.Operation.ADDITION));
                }
            } else if (stepAttribute.getModifier(LOCAL_STEP_ID) != null) {
                stepAttribute.removeModifier(LOCAL_STEP_ID);
            }
        }
    }

    private static void updateLocalCreative(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        Module creative = DickClient.MODULES.getModule("Creative");
        boolean enabled = creative instanceof CreativeModule && creative.isEnabled();
        if (enabled) {
            if (!localCreativeCaptured) {
                previousLocalGameType = minecraft.gameMode == null
                        ? GameType.SURVIVAL : minecraft.gameMode.getPlayerMode();
                previousInstabuild = player.getAbilities().instabuild;
                previousMayBuild = player.getAbilities().mayBuild;
                creativePreviousMayfly = player.getAbilities().mayfly;
                creativePreviousFlying = player.getAbilities().flying;
                creativePreviousFlyingSpeed = player.getAbilities().getFlyingSpeed();
                localCreativeCaptured = true;
            }

            if (minecraft.gameMode != null && minecraft.gameMode.getPlayerMode() != GameType.CREATIVE) {
                minecraft.gameMode.setLocalMode(GameType.CREATIVE);
            }
            player.getAbilities().instabuild = true;
            player.getAbilities().mayBuild = true;
            player.getAbilities().mayfly = true;
        } else {
            restoreLocalCreative(minecraft);
        }
    }

    private static void restoreLocalCreative(Minecraft minecraft) {
        if (!localCreativeCaptured) return;
        if (minecraft.gameMode != null && previousLocalGameType != null) {
            minecraft.gameMode.setLocalMode(previousLocalGameType);
        }
        if (minecraft.player != null) {
            minecraft.player.getAbilities().instabuild = previousInstabuild;
            minecraft.player.getAbilities().mayBuild = previousMayBuild;
            if (!minecraft.player.isCreative() && !minecraft.player.isSpectator()) {
                minecraft.player.getAbilities().mayfly = creativePreviousMayfly;
                minecraft.player.getAbilities().flying = creativePreviousFlying && creativePreviousMayfly;
                minecraft.player.getAbilities().setFlyingSpeed(creativePreviousFlyingSpeed);
            }
        }
        localCreativeCaptured = false;
        previousLocalGameType = null;
    }

    private static void restoreLocalFly(LocalPlayer player) {
        if (!localFlyCaptured || player == null) return;
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = previousMayfly;
            player.getAbilities().flying = previousFlying && previousMayfly;
            player.getAbilities().setFlyingSpeed(previousFlyingSpeed);
        }
        localFlyCaptured = false;
    }

    private static void restoreLocalMovement(Minecraft minecraft) {
        restoreLocalFly(minecraft.player);
        if (minecraft.player == null) return;
        var speedAttribute = minecraft.player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute != null && speedAttribute.getModifier(LOCAL_SPEED_ID) != null) {
            speedAttribute.removeModifier(LOCAL_SPEED_ID);
        }
        var stepAttribute = minecraft.player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (stepAttribute != null && stepAttribute.getModifier(LOCAL_STEP_ID) != null) {
            stepAttribute.removeModifier(LOCAL_STEP_ID);
        }
    }

    private static void syncUltraDamage() {
        Module module = DickClient.MODULES.getModule("UltraDamage");
        if (module instanceof UltraDamageModule damage && damage.isEnabled()) {
            double multiplier = damage.getMultiplier();
            if (!Double.isFinite(lastDamageMultiplierSent)
                    || Math.abs(lastDamageMultiplierSent - multiplier) > 0.0001D) {
                ModNetwork.setUltraDamageState(true, multiplier);
                lastDamageMultiplierSent = multiplier;
            }
        } else if (Double.isFinite(lastDamageMultiplierSent)) {
            ModNetwork.setUltraDamageState(false, 1.0D);
            lastDamageMultiplierSent = Double.NaN;
        }
    }

    private static void tickAimAssist(Minecraft minecraft, AimAssistModule module) {
        if (!minecraft.options.keyAttack.isDown()) return;
        LivingEntity target = CombatTargeting.findBestTarget(minecraft.player, module.getRange(), module.getFov());
        if (target != null) CombatTargeting.rotateToward(minecraft.player, target, module.getTurnSpeed());
    }

    private static void tickKillAura(Minecraft minecraft, KillAuraModule module) {
        LivingEntity target = CombatTargeting.findBestTarget(minecraft.player, module.getRange(), 65.0F);
        if (target == null) return;

        float angle = CombatTargeting.getAngularDistance(minecraft.player, target);
        CombatTargeting.rotateToward(minecraft.player, target, module.getTurnSpeed());
        if (angle <= 12.0F) CombatTargeting.attackVanilla(minecraft, target, module.getRange());
    }

    private static void tickAutoClicker(Minecraft minecraft, AutoClickerModule module) {
        if (!minecraft.options.keyAttack.isDown()) {
            nextAutoClickAt = 0L;
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextAutoClickAt) return;

        LivingEntity target = CombatTargeting.crosshairLivingTarget(minecraft, module.getRange());
        if (target != null && CombatTargeting.attackVanilla(minecraft, target, module.getRange())) {
            nextAutoClickAt = now + Math.max(1L, 1_000L / module.getCps());
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getKey() == GLFW.GLFW_KEY_KP_6) {
            DickClient.MODULES.disableAll();
            restoreLocalNoClip(minecraft);
            restoreLocalCreative(minecraft);
            restoreLocalMovement(minecraft);
            return;
        }
        if (minecraft.screen == null && event.getKey() != GLFW.GLFW_KEY_KP_5) {
            DickClient.MODULES.toggleForKey(event.getKey());
        }
    }

    private static void restoreLocalNoClip(Minecraft minecraft) {
        if (localNoClipCaptured && minecraft.player != null) {
            minecraft.player.noPhysics = previousLocalNoClip;
        }
        localNoClipCaptured = false;
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton event) {
        if (event.getAction() != GLFW.GLFW_PRESS || !isEnabled("CPS Counter")) return;
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) ClickTracker.recordLeftClick();
        else if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) ClickTracker.recordRightClick();
    }

    @SubscribeEvent
    public static void onFovModifier(ComputeFovModifierEvent event) {
        Module zoom = DickClient.MODULES.getModule("Zoom");
        if (zoom instanceof ZoomModule zoomModule && zoomModule.isEnabled()) {
            event.setNewFovModifier(event.getFovModifier() * zoomModule.getMultiplier());
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        HudRenderer.render(event);
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        Minecraft minecraft = Minecraft.getInstance();
        DickClient.MODULES.disableAll();
        ClientFeaturePermissions.clear();
        ClickTracker.clear();
        SessionTracker.begin();
        forcedSprint = false;
        nextAutoClickAt = 0L;
        localNoClipCaptured = false;
        localFlyCaptured = false;
        localCreativeCaptured = false;
        lastDamageMultiplierSent = Double.NaN;
        if (minecraft.hasSingleplayerServer() || ModNetwork.isRemotePresent(event.getConnection())) {
            ModNetwork.requestPermissions();
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        Minecraft minecraft = Minecraft.getInstance();
        restoreLocalNoClip(minecraft);
        restoreLocalCreative(minecraft);
        restoreLocalMovement(minecraft);
        DickClient.MODULES.disableAll();
        ClientFeaturePermissions.clear();
        ClickTracker.clear();
        SessionTracker.end();
        forcedSprint = false;
        nextAutoClickAt = 0L;
        lastDamageMultiplierSent = Double.NaN;
    }

    private static boolean isEnabled(String name) {
        Module module = DickClient.MODULES.getModule(name);
        return module != null && module.isEnabled();
    }
}
