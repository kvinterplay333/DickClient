package io.github.kvinterplay333.dickclient.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.combat.CombatTargeting;
import io.github.kvinterplay333.dickclient.client.module.AimAssistModule;
import io.github.kvinterplay333.dickclient.client.module.AutoClickerModule;
import io.github.kvinterplay333.dickclient.client.module.KillAuraModule;
import io.github.kvinterplay333.dickclient.client.module.TriggerBotModule;
import io.github.kvinterplay333.dickclient.client.module.ZoomModule;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ClientFeaturePermissions;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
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

    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        while (ClientModEvents.OPEN_GUI.consumeClick()) {
            if (minecraft.screen instanceof ClickGuiScreen) {
                minecraft.setScreen(null);
            } else if (minecraft.screen == null) {
                minecraft.setScreen(new ClickGuiScreen());
            }
        }

        if (minecraft.player == null) {
            localNoClipCaptured = false;
            forcedSprint = false;
            return;
        }

        DickClient.MODULES.disableUnauthorized();
        updateLocalNoClip(minecraft);
        updateLocalMovement(minecraft);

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
        if (triggerModule instanceof TriggerBotModule && triggerModule.isEnabled()) {
            LivingEntity target = CombatTargeting.crosshairLivingTarget(minecraft, 3.0D);
            if (target != null) CombatTargeting.attackVanilla(minecraft, target, 3.0D);
        }

        Module clickerModule = DickClient.MODULES.getModule("AutoClicker");
        if (clickerModule instanceof AutoClickerModule autoClicker && autoClicker.isEnabled()) {
            tickAutoClicker(minecraft, autoClicker);
        } else {
            nextAutoClickAt = 0L;
        }
    }

    private static void updateLocalNoClip(Minecraft minecraft) {
        Module module = DickClient.MODULES.getModule("Noclip");
        boolean shouldNoClip = module != null && module.isEnabled() && module.isAuthorized();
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
        var player = minecraft.player;
        Module fly = DickClient.MODULES.getModule("Fly");
        boolean flyEnabled = fly != null && fly.isEnabled();
        if (flyEnabled) {
            if (!localFlyCaptured) {
                previousMayfly = player.getAbilities().mayfly;
                previousFlying = player.getAbilities().flying;
                previousFlyingSpeed = player.getAbilities().getFlyingSpeed();
                localFlyCaptured = true;
            }
            player.getAbilities().mayfly = true;
            player.getAbilities().setFlyingSpeed(Math.max(previousFlyingSpeed, 0.05F));
        } else {
            restoreLocalFly(player);
        }

        Module speed = DickClient.MODULES.getModule("Speed");
        var speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute != null) {
            if (speed != null && speed.isEnabled()) {
                if (speedAttribute.getModifier(LOCAL_SPEED_ID) == null) {
                    speedAttribute.addTransientModifier(new AttributeModifier(
                            LOCAL_SPEED_ID, "DickClient local Speed", 0.50D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            } else if (speedAttribute.getModifier(LOCAL_SPEED_ID) != null) {
                speedAttribute.removeModifier(LOCAL_SPEED_ID);
            }
        }

        Module step = DickClient.MODULES.getModule("Step");
        var stepAttribute = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (stepAttribute != null) {
            if (step != null && step.isEnabled()) {
                if (stepAttribute.getModifier(LOCAL_STEP_ID) == null) {
                    stepAttribute.addTransientModifier(new AttributeModifier(
                            LOCAL_STEP_ID, "DickClient local Step", 1.0D,
                            AttributeModifier.Operation.ADDITION));
                }
            } else if (stepAttribute.getModifier(LOCAL_STEP_ID) != null) {
                stepAttribute.removeModifier(LOCAL_STEP_ID);
            }
        }
    }

    private static void restoreLocalFly(net.minecraft.client.player.LocalPlayer player) {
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

    private static void restoreLocalNoClip(Minecraft minecraft) {
        if (localNoClipCaptured && minecraft.player != null) {
            minecraft.player.noPhysics = previousLocalNoClip;
        }
        localNoClipCaptured = false;
    }

    @SubscribeEvent
    public static void registerFullCommandAlias(RegisterClientCommandsEvent event) {
        // ChatScreen removes one leading slash before forwarding a command.
        // Registering this literal makes the user's exact //Command prefix resolve locally.
        event.getDispatcher().register(Commands.literal("/Command")
                .then(Commands.argument("command", StringArgumentType.greedyString())
                        .executes(context -> dispatchFullCommand(
                                StringArgumentType.getString(context, "command")))));
    }

    @SubscribeEvent
    public static void onClientChat(ClientChatEvent event) {
        String message = event.getMessage();
        if (message == null || !message.startsWith("//Command")) return;
        event.setCanceled(true);
        dispatchFullCommand(message.substring("//Command".length()).trim());
    }

    private static int dispatchFullCommand(String command) {
        Minecraft minecraft = Minecraft.getInstance();
        Module module = DickClient.MODULES.getModule("FullCommand");
        if (module == null || !module.isEnabled() || !module.isAuthorized()) {
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(Component.literal(
                        "FullCommand is disabled or not authorized. Enable it and ask the LAN host for command permission."),
                        false);
            }
            return 0;
        }

        command = command == null ? "" : command.trim();
        if (command.isEmpty() || command.length() > 2048
                || command.indexOf('\n') >= 0 || command.indexOf('\r') >= 0) {
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(Component.literal(
                        "Usage: //Command gamemode creative NickName"), false);
            }
            return 0;
        }

        ModNetwork.sendFullCommand(command);
        return 1;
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
        CombatTargeting.rotateToward(minecraft.player, target, 18.0F);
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
            restoreLocalMovement(minecraft);
            return;
        }
        if (minecraft.screen == null && event.getKey() != GLFW.GLFW_KEY_KP_5) {
            DickClient.MODULES.toggleForKey(event.getKey());
        }
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton event) {
        if (event.getAction() != GLFW.GLFW_PRESS || !isEnabled("CPS Counter")) return;
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            ClickTracker.recordLeftClick();
        } else if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            ClickTracker.recordRightClick();
        }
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

        if (minecraft.hasSingleplayerServer() || ModNetwork.isRemotePresent(event.getConnection())) {
            ModNetwork.requestPermissions();
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        Minecraft minecraft = Minecraft.getInstance();
        restoreLocalNoClip(minecraft);
        restoreLocalMovement(minecraft);
        DickClient.MODULES.disableAll();
        ClientFeaturePermissions.clear();
        ClickTracker.clear();
        SessionTracker.end();
        forcedSprint = false;
        nextAutoClickAt = 0L;
    }

    private static boolean isEnabled(String name) {
        Module module = DickClient.MODULES.getModule(name);
        return module != null && module.isEnabled();
    }
}
