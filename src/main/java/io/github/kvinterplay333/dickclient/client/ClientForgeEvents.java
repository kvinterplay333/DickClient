package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.client.module.ZoomModule;
import io.github.kvinterplay333.dickclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
        modid = DickClient.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ClientForgeEvents {
    private static boolean forcedSprint;

    private ClientForgeEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        while (ClientModEvents.OPEN_GUI.consumeClick()) {
            if (minecraft.screen instanceof ClickGuiScreen) {
                minecraft.setScreen(null);
            } else if (minecraft.screen == null) {
                minecraft.setScreen(new ClickGuiScreen());
            }
        }

        if (minecraft.player == null) {
            forcedSprint = false;
            return;
        }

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
            if (!minecraft.options.keySprint.isDown()) {
                minecraft.player.setSprinting(false);
            }
            forcedSprint = false;
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null && event.getKey() != GLFW.GLFW_KEY_KP_0) {
            DickClient.MODULES.toggleForKey(event.getKey());
        }
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton event) {
        if (event.getAction() != GLFW.GLFW_PRESS || !isEnabled("CPS Counter")) {
            return;
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            ClickTracker.recordLeftClick();
        } else if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            ClickTracker.recordRightClick();
        }
    }

    @SubscribeEvent
    public static void onFovModifier(ComputeFovModifierEvent event) {
        Module zoom = DickClient.MODULES.getModule("Zoom");
        if (zoom instanceof ZoomModule zoomModule && zoom.isEnabled()) {
            event.setNewFovModifier(event.getFovModifier() * zoomModule.getMultiplier());
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        HudRenderer.render(event);
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        DickClient.MODULES.disableAll();
        ClickTracker.clear();
        SessionTracker.begin();
        forcedSprint = false;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        DickClient.MODULES.disableAll();
        ClickTracker.clear();
        SessionTracker.end();
        forcedSprint = false;
    }

    private static boolean isEnabled(String name) {
        Module module = DickClient.MODULES.getModule(name);
        return module != null && module.isEnabled();
    }
}
