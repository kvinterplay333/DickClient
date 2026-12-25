package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.ModuleSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_X = 24;
    private static final int PANEL_Y = 24;
    private static final int PANEL_WIDTH = 390;
    private static final int HEADER_HEIGHT = 30;
    private static final int ROW_HEIGHT = 22;
    private Module bindingModule;

    public ClickGuiScreen() {
        super(Component.literal("DickClient"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int panelHeight = calculatePanelHeight();
        graphics.fill(PANEL_X, PANEL_Y, PANEL_X + PANEL_WIDTH, PANEL_Y + panelHeight, 0xE51A1A22);
        graphics.fill(PANEL_X, PANEL_Y, PANEL_X + PANEL_WIDTH, PANEL_Y + HEADER_HEIGHT, 0xFF35354A);

        graphics.drawString(font, "DickClient", PANEL_X + 10, PANEL_Y + 10, 0xFFFFFFFF, false);
        graphics.drawString(font, "NUM 0: close | LMB: toggle | RMB: setting | MMB: bind",
                PANEL_X + 100, PANEL_Y + 10, 0xFFCCCCCC, false);

        if (bindingModule != null) {
            graphics.drawString(font, "Press a key for " + bindingModule.getName() + " (ESC to clear)",
                    PANEL_X + 10, PANEL_Y + HEADER_HEIGHT + 8, 0xFFFFD479, false);
        }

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
                boolean hovered = mouseX >= PANEL_X && mouseX <= PANEL_X + PANEL_WIDTH
                        && mouseY >= y - 2 && mouseY < y + ROW_HEIGHT - 2;
                if (hovered) {
                    graphics.fill(PANEL_X + 4, y - 3, PANEL_X + PANEL_WIDTH - 4, y + ROW_HEIGHT - 2, 0x553F86B5);
                }

                int color = module.isEnabled() ? 0xFF7CFF9B : 0xFFE0E0E0;
                String state = module.isEnabled() ? "ON" : "OFF";
                String bindText = module.getKeyCode() < 0 ? "[-]" : "[key " + module.getKeyCode() + "]";
                graphics.drawString(font, module.getName(), PANEL_X + 14, y + 4, color, false);
                graphics.drawString(font, settingSummary(module), PANEL_X + 150, y + 4, 0xFFAAAAAA, false);
                graphics.drawString(font, bindText, PANEL_X + PANEL_WIDTH - 88, y + 4, 0xFFB8B8D0, false);
                graphics.drawString(font, state, PANEL_X + PANEL_WIDTH - 34, y + 4, color, false);

                if (hovered) {
                    graphics.renderTooltip(font, Component.literal(module.getDescription()), mouseX, mouseY);
                }
                y += ROW_HEIGHT;
            }
            y += 3;
        }

        if (!anyModules) {
            graphics.drawString(font, "No modules registered.", PANEL_X + 10,
                    PANEL_Y + HEADER_HEIGHT + 12, 0xFFE0E0E0, false);
        }

        if (bindingModule != null) {
            graphics.fill(PANEL_X + 4, PANEL_Y + HEADER_HEIGHT + 1,
                    PANEL_X + PANEL_WIDTH - 4, PANEL_Y + HEADER_HEIGHT + 20, 0x664A3215);
            graphics.drawString(font, "Binding: " + bindingModule.getName() + " — press key or ESC",
                    PANEL_X + 10, PANEL_Y + HEADER_HEIGHT + 7, 0xFFFFD479, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int y = PANEL_Y + HEADER_HEIGHT + 8;
        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (modules.isEmpty()) {
                continue;
            }
            y += ROW_HEIGHT;

            for (Module module : modules) {
                if (mouseX >= PANEL_X && mouseX <= PANEL_X + PANEL_WIDTH
                        && mouseY >= y - 2 && mouseY < y + ROW_HEIGHT - 2) {
                    if (button == 0) {
                        module.toggle();
                        bindingModule = null;
                        return true;
                    }
                    if (button == 1) {
                        if (!module.getSettings().isEmpty()) {
                            module.getSettings().get(0).adjust(1);
                        }
                        return true;
                    }
                    if (button == 2) {
                        bindingModule = module;
                        return true;
                    }
                }
                y += ROW_HEIGHT;
            }
            y += 3;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule.setKeyCode(-1);
            } else {
                bindingModule.setKeyCode(keyCode);
            }
            bindingModule = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private String settingSummary(Module module) {
        List<ModuleSetting> settings = module.getSettings();
        if (settings.isEmpty()) {
            return "";
        }
        ModuleSetting setting = settings.get(0);
        return setting.getName() + ": " + setting.getDisplayValue() + " (RMB)";
    }

    private int calculatePanelHeight() {
        int rows = 0;
        int categories = 0;
        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (!modules.isEmpty()) {
                categories++;
                rows += 1 + modules.size();
            }
        }
        return HEADER_HEIGHT + 8 + rows * ROW_HEIGHT + categories * 3 + 4;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
