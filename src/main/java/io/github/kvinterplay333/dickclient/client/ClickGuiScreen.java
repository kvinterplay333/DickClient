package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Lightweight first-pass ClickGUI. Modules are added to the registry as
 * their implementations are developed.
 */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL_X = 24;
    private static final int PANEL_Y = 24;
    private static final int PANEL_WIDTH = 330;
    private static final int HEADER_HEIGHT = 28;
    private static final int ROW_HEIGHT = 20;

    public ClickGuiScreen() {
        super(Component.literal("DickClient"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int panelHeight = calculatePanelHeight();
        graphics.fill(PANEL_X, PANEL_Y, PANEL_X + PANEL_WIDTH, PANEL_Y + panelHeight, 0xE51A1A22);
        graphics.fill(PANEL_X, PANEL_Y, PANEL_X + PANEL_WIDTH, PANEL_Y + HEADER_HEIGHT, 0xFF35354A);

        graphics.drawString(font, "DickClient", PANEL_X + 10, PANEL_Y + 9, 0xFFFFFFFF, false);
        graphics.drawString(font, "Numpad 0: close", PANEL_X + 205, PANEL_Y + 9, 0xFFCCCCCC, false);

        int y = PANEL_Y + HEADER_HEIGHT + 8;
        boolean anyModules = false;

        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (modules.isEmpty()) {
                continue;
            }

            anyModules = true;
            graphics.drawString(font, category.getDisplayName(), PANEL_X + 10, y, 0xFF8FC7FF, false);
            y += ROW_HEIGHT;

            for (Module module : modules) {
                int color = module.isEnabled() ? 0xFF7CFF9B : 0xFFE0E0E0;
                String state = module.isEnabled() ? "ON" : "OFF";
                graphics.drawString(font, module.getName(), PANEL_X + 18, y, color, false);
                graphics.drawString(font, state, PANEL_X + PANEL_WIDTH - 36, y, color, false);
                y += ROW_HEIGHT;
            }
            y += 4;
        }

        if (!anyModules) {
            graphics.drawString(
                    font,
                    "Module framework ready. Modules are added in the next stage.",
                    PANEL_X + 10,
                    PANEL_Y + HEADER_HEIGHT + 12,
                    0xFFE0E0E0,
                    false
            );
            graphics.drawString(
                    font,
                    "Nothing is saved; all module states start OFF.",
                    PANEL_X + 10,
                    PANEL_Y + HEADER_HEIGHT + 28,
                    0xFFAAAAAA,
                    false
            );
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int y = PANEL_Y + HEADER_HEIGHT + 8;

            for (Category category : Category.values()) {
                List<Module> modules = DickClient.MODULES.getModules(category);
                if (modules.isEmpty()) {
                    continue;
                }

                y += ROW_HEIGHT;
                for (Module module : modules) {
                    if (mouseX >= PANEL_X && mouseX <= PANEL_X + PANEL_WIDTH
                            && mouseY >= y - 3 && mouseY < y + ROW_HEIGHT - 3) {
                        module.toggle();
                        return true;
                    }
                    y += ROW_HEIGHT;
                }
                y += 4;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int calculatePanelHeight() {
        int rows = 0;
        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (!modules.isEmpty()) {
                rows += 1 + modules.size();
            }
        }

        if (rows == 0) {
            return HEADER_HEIGHT + 52;
        }
        return HEADER_HEIGHT + 8 + rows * ROW_HEIGHT + 4 * Category.values().length;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
