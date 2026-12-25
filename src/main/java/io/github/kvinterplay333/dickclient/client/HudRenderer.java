package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.client.event.RenderGuiEvent;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class HudRenderer {
    private HudRenderer() {}

    public static void render(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen instanceof ClickGuiScreen) return;

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int leftY = 8;

        if (enabled("Watermark")) {
            drawPanelText(graphics, font, 8, leftY, "DickClient 0.1.0", 0xFF75D7FF);
            leftY += 16;
        }
        if (enabled("FPS Counter")) {
            drawPanelText(graphics, font, 8, leftY, "FPS: " + minecraft.getFps(), 0xFFFFFFFF);
            leftY += 16;
        }
        if (enabled("Ping Counter")) {
            int ping = -1;
            if (minecraft.getConnection() != null) {
                var info = minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
                if (info != null) ping = info.getLatency();
            }
            drawPanelText(graphics, font, 8, leftY, "Ping: " + (ping < 0 ? "—" : ping + " ms"), 0xFFFFFFFF);
            leftY += 16;
        }
        if (enabled("Speedometer")) {
            double dx = minecraft.player.getDeltaMovement().x;
            double dz = minecraft.player.getDeltaMovement().z;
            double blocksPerSecond = Math.sqrt(dx * dx + dz * dz) * 20.0D;
            drawPanelText(graphics, font, 8, leftY,
                    String.format(Locale.ROOT, "Speed: %.2f b/s", blocksPerSecond), 0xFFFFFFFF);
        }
        if (enabled("Coordinates")) {
            var pos = minecraft.player.blockPosition();
            drawPanelText(graphics, font, 8, screenHeight - 18,
                    String.format(Locale.ROOT, "XYZ: %d %d %d", pos.getX(), pos.getY(), pos.getZ()), 0xFFFFFFFF);
        }
        if (enabled("CPS Counter")) {
            drawPanelText(graphics, font, 8, screenHeight - 34,
                    "CPS: " + ClickTracker.getLeftCps() + " | " + ClickTracker.getRightCps(), 0xFFFFFFFF);
        }
        if (enabled("SessionInfo")) {
            drawPanelText(graphics, font, 8, screenHeight - 50,
                    "Session: " + SessionTracker.getElapsed(), 0xFFFFFFFF);
        }
        if (enabled("TargetHUD") && minecraft.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            String text = String.format(Locale.ROOT, "%s  %.1f / %.1f HP",
                    target.getName().getString(), target.getHealth(), target.getMaxHealth());
            int x = (screenWidth - font.width(text)) / 2;
            drawPanelText(graphics, font, x, screenHeight / 2 + 28, text, 0xFFFFC58A);
        }

        if (enabled("ArrayList")) {
            List<Module> active = DickClient.MODULES.getEnabledModules().stream()
                    .sorted(Comparator.comparingInt((Module module) -> font.width(module.getName())).reversed())
                    .toList();
            int y = 8;
            for (Module module : active) {
                String label = module.getName();
                int x = screenWidth - font.width(label) - 8;
                graphics.fill(x - 4, y - 2, screenWidth - 4, y + font.lineHeight, 0x900E111A);
                graphics.drawString(font, label, x, y, 0xFF8FC7FF, false);
                y += font.lineHeight + 3;
            }
        }
        if (enabled("Keystrokes")) renderKeystrokes(graphics, minecraft, screenWidth - 74, screenHeight - 70);
        if (enabled("ArmorHUD")) renderArmor(graphics, minecraft, screenWidth / 2 - 40, screenHeight - 24);
    }

    private static boolean enabled(String name) {
        Module module = DickClient.MODULES.getModule(name);
        return module != null && module.isEnabled();
    }

    private static void drawPanelText(GuiGraphics graphics, Font font, int x, int y, String text, int color) {
        int width = font.width(text);
        graphics.fill(x - 4, y - 2, x + width + 4, y + font.lineHeight, 0x900E111A);
        graphics.drawString(font, text, x, y, color, false);
    }

    private static void renderKeystrokes(GuiGraphics graphics, Minecraft minecraft, int x, int y) {
        drawKey(graphics, minecraft, x + 24, y, "W", minecraft.options.keyUp.isDown());
        drawKey(graphics, minecraft, x, y + 22, "A", minecraft.options.keyLeft.isDown());
        drawKey(graphics, minecraft, x + 24, y + 22, "S", minecraft.options.keyDown.isDown());
        drawKey(graphics, minecraft, x + 48, y + 22, "D", minecraft.options.keyRight.isDown());
        drawKey(graphics, minecraft, x, y + 44, "JUMP", minecraft.options.keyJump.isDown());
    }

    private static void drawKey(GuiGraphics graphics, Minecraft minecraft, int x, int y, String label, boolean pressed) {
        int color = pressed ? 0xFF327D57 : 0xB0202430;
        graphics.fill(x, y, x + 22, y + 20, color);
        graphics.drawCenteredString(minecraft.font, label, x + 11, y + 6, 0xFFFFFFFF);
    }

    private static void renderArmor(GuiGraphics graphics, Minecraft minecraft, int x, int y) {
        int slot = 0;
        for (ItemStack stack : minecraft.player.getArmorSlots()) {
            if (!stack.isEmpty()) graphics.renderItem(stack, x + slot * 20, y);
            slot++;
        }
    }
}
