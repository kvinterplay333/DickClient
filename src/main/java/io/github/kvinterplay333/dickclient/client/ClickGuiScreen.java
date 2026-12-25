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
    private static final int PANEL_WIDTH = 430;
    private static final int HEADER_HEIGHT = 30;
    private static final int ROW_HEIGHT = 22;
    private static final int CONTENT_GAP = 8;
    private Module bindingModule;
    private double scrollAmount;

    public ClickGuiScreen() {
        super(Component.literal("DickClient"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int contentTop = PANEL_Y + HEADER_HEIGHT + CONTENT_GAP;
        int contentBottom = Math.max(contentTop + 40, height - PANEL_Y - 12);
        int viewportHeight = contentBottom - contentTop;
        int panelBottom = contentBottom + 8;
        graphics.fill(PANEL_X, PANEL_Y, PANEL_X + PANEL_WIDTH, panelBottom, 0xE51A1A22);
        graphics.fill(PANEL_X, PANEL_Y, PANEL_X + PANEL_WIDTH, PANEL_Y + HEADER_HEIGHT, 0xFF35354A);
        graphics.drawString(font, "DickClient", PANEL_X + 10, PANEL_Y + 10, 0xFFFFFFFF, false);
        graphics.drawString(font, "NUM 0: close | LMB: toggle | RMB: setting | MMB: bind",
                PANEL_X + 100, PANEL_Y + 10, 0xFFCCCCCC, false);

        clampScroll(viewportHeight);
        graphics.enableScissor(PANEL_X + 2, contentTop, PANEL_X + PANEL_WIDTH - 2, contentBottom);
        int y = contentTop - (int) scrollAmount;
        if (bindingModule != null) {
            graphics.fill(PANEL_X + 4, y - 3, PANEL_X + PANEL_WIDTH - 4, y + ROW_HEIGHT - 2, 0x664A3215);
            graphics.drawString(font, "Binding: " + bindingModule.getName() + " — press key or ESC",
                    PANEL_X + 10, y + 4, 0xFFFFD479, false);
            y += ROW_HEIGHT;
        }

        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (modules.isEmpty()) continue;
            graphics.drawString(font, category.getDisplayName(), PANEL_X + 10, y, 0xFF8FC7FF, false);
            y += ROW_HEIGHT;

            for (Module module : modules) {
                boolean hovered = mouseX >= PANEL_X && mouseX <= PANEL_X + PANEL_WIDTH
                        && mouseY >= y - 2 && mouseY < y + ROW_HEIGHT - 2;
                if (hovered) {
                    graphics.fill(PANEL_X + 4, y - 3, PANEL_X + PANEL_WIDTH - 4, y + ROW_HEIGHT - 2, 0x553F86B5);
                }

                int color = !module.isAuthorized() ? 0xFF888888
                        : module.isEnabled() ? 0xFF7CFF9B : 0xFFE0E0E0;
                String state = !module.isAuthorized() ? "LOCKED" : module.isEnabled() ? "ON" : "OFF";
                String bindText = module.getKeyCode() < 0 ? "[-]" : "[key " + module.getKeyCode() + "]";
                graphics.drawString(font, module.getName(), PANEL_X + 14, y + 4, color, false);
                graphics.drawString(font, settingSummary(module), PANEL_X + 150, y + 4, 0xFFAAAAAA, false);
                graphics.drawString(font, bindText, PANEL_X + PANEL_WIDTH - 110, y + 4, 0xFFB8B8D0, false);
                graphics.drawString(font, state, PANEL_X + PANEL_WIDTH - 52, y + 4, color, false);

                if (hovered) {
                    String tip = module.getDescription();
                    if (!module.isAuthorized()) {
                        tip += " Server operator must grant: /dickclient grant <player> "
                                + module.getRequiredFeature().getId();
                    }
                    graphics.renderTooltip(font, Component.literal(tip), mouseX, mouseY);
                }
                y += ROW_HEIGHT;
            }
            y += 3;
        }
        graphics.disableScissor();

        int contentHeight = calculateContentHeight();
        if (contentHeight > viewportHeight) {
            int trackX = PANEL_X + PANEL_WIDTH - 5;
            graphics.fill(trackX, contentTop, trackX + 2, contentBottom, 0x55333333);
            int thumbHeight = Math.max(24, viewportHeight * viewportHeight / contentHeight);
            int thumbTravel = viewportHeight - thumbHeight;
            int scrollTravel = Math.max(1, contentHeight - viewportHeight);
            int thumbY = contentTop + (int) (thumbTravel * (scrollAmount / scrollTravel));
            graphics.fill(trackX, thumbY, trackX + 2, thumbY + thumbHeight, 0xFF8FC7FF);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int contentTop = PANEL_Y + HEADER_HEIGHT + CONTENT_GAP;
        int contentBottom = Math.max(contentTop + 40, height - PANEL_Y - 12);
        if (mouseY < contentTop || mouseY > contentBottom) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        int y = contentTop - (int) scrollAmount;
        if (bindingModule != null) y += ROW_HEIGHT;

        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (modules.isEmpty()) continue;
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
                        if (!module.getSettings().isEmpty()) module.getSettings().get(0).adjust(1);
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
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int contentTop = PANEL_Y + HEADER_HEIGHT + CONTENT_GAP;
        int contentBottom = Math.max(contentTop + 40, height - PANEL_Y - 12);
        if (mouseX >= PANEL_X && mouseX <= PANEL_X + PANEL_WIDTH
                && mouseY >= contentTop && mouseY <= contentBottom) {
            scrollAmount -= delta * ROW_HEIGHT * 2.0D;
            clampScroll(contentBottom - contentTop);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            bindingModule.setKeyCode(keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode);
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
        if (settings.isEmpty()) return "";
        ModuleSetting setting = settings.get(0);
        return setting.getName() + ": " + setting.getDisplayValue() + " (RMB)";
    }

    private int calculateContentHeight() {
        int rows = bindingModule == null ? 0 : 1;
        int categories = 0;
        for (Category category : Category.values()) {
            List<Module> modules = DickClient.MODULES.getModules(category);
            if (!modules.isEmpty()) {
                categories++;
                rows += 1 + modules.size();
            }
        }
        return rows * ROW_HEIGHT + categories * 3;
    }

    private void clampScroll(int viewportHeight) {
        scrollAmount = Math.max(0.0D, Math.min(scrollAmount, calculateContentHeight() - viewportHeight));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
