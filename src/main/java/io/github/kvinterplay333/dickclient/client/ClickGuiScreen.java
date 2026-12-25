package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.ModuleSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
    private static final int X = 24, Y = 24, WIDTH = 430, HEADER = 30, ROW = 23;
    private static final int TAB_TOP = Y + HEADER + 5;
    private static final int TAB_HEIGHT = 20;
    private static final int CONTENT_TOP = TAB_TOP + TAB_HEIGHT * 2 + 8;
    private static final Category[] TABS = Category.values();

    private final Map<Module, Integer> selectedSettings = new IdentityHashMap<>();
    private Category selectedCategory = Category.COMBAT;
    private Module bindingModule;
    private double scrollAmount;

    public ClickGuiScreen() {
        super(Component.literal("DickClient"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int bottom = Math.max(CONTENT_TOP + 40, height - Y - 12);
        g.fill(X, Y, X + WIDTH, bottom + 8, 0xE51A1A22);
        g.fill(X, Y, X + WIDTH, Y + HEADER, 0xFF35354A);
        g.drawString(font, "DickClient", X + 10, Y + 10, 0xFFFFFFFF, false);
        g.drawString(font, "NUM 5: close | LMB: toggle | RMB: setting | wheel: select setting | MMB: bind",
                X + 105, Y + 10, 0xFFCCCCCC, false);

        int tabWidth = (WIDTH - 16) / 4;
        for (int i = 0; i < TABS.length; i++) {
            Category category = TABS[i];
            int col = i % 4, row = i / 4;
            int tx = X + 8 + col * tabWidth;
            int ty = TAB_TOP + row * TAB_HEIGHT;
            boolean selected = category == selectedCategory;
            boolean hovered = mouseX >= tx && mouseX < tx + tabWidth - 3
                    && mouseY >= ty && mouseY < ty + TAB_HEIGHT - 2;
            g.fill(tx, ty, tx + tabWidth - 3, ty + TAB_HEIGHT - 2,
                    selected ? 0xFF416B91 : hovered ? 0xFF454555 : 0xFF292936);
            String label = category.getDisplayName();
            if (label.length() > 13) label = label.substring(0, 12);
            g.drawCenteredString(font, label, tx + (tabWidth - 3) / 2, ty + 5,
                    selected ? 0xFFFFFFFF : 0xFFBBBBCC);
        }

        int viewport = bottom - CONTENT_TOP;
        clampScroll(viewport);
        g.enableScissor(X + 2, CONTENT_TOP, X + WIDTH - 2, bottom);
        int y = CONTENT_TOP - (int) scrollAmount;
        if (bindingModule != null) {
            g.fill(X + 4, y - 3, X + WIDTH - 4, y + ROW - 2, 0x664A3215);
            g.drawString(font, "Binding: " + bindingModule.getName() + " — press key or ESC",
                    X + 10, y + 5, 0xFFFFD479, false);
            y += ROW;
        }

        for (Module module : DickClient.MODULES.getModules(selectedCategory)) {
            boolean hovered = mouseX >= X && mouseX <= X + WIDTH
                    && mouseY >= y - 2 && mouseY < y + ROW - 2;
            if (hovered) g.fill(X + 4, y - 3, X + WIDTH - 4, y + ROW - 2, 0x553F86B5);
            int color = !module.isAuthorized() ? 0xFF888888
                    : module.isEnabled() ? 0xFF7CFF9B : 0xFFE0E0E0;
            String state = !module.isAuthorized() ? "LOCKED" : module.isEnabled() ? "ON" : "OFF";
            String bind = module.getKeyCode() < 0 ? "[-]" : "[key " + module.getKeyCode() + "]";
            g.drawString(font, module.getName(), X + 14, y + 5, color, false);
            g.drawString(font, settingSummary(module), X + 150, y + 5, 0xFFAAAAAA, false);
            g.drawString(font, bind, X + WIDTH - 110, y + 5, 0xFFB8B8D0, false);
            g.drawString(font, state, X + WIDTH - 52, y + 5, color, false);
            if (hovered) {
                String tip = module.getDescription();
                if (!module.isAuthorized()) tip += " Requires server permission: "
                        + module.getRequiredFeature().getId();
                g.renderTooltip(font, Component.literal(tip), mouseX, mouseY);
            }
            y += ROW;
        }
        g.disableScissor();

        int contentHeight = (bindingModule == null ? 0 : ROW)
                + DickClient.MODULES.getModules(selectedCategory).size() * ROW;
        if (contentHeight > viewport) {
            int trackX = X + WIDTH - 5;
            g.fill(trackX, CONTENT_TOP, trackX + 2, bottom, 0x55333333);
            int thumb = Math.max(24, viewport * viewport / contentHeight);
            int thumbY = CONTENT_TOP + (int) ((viewport - thumb)
                    * (scrollAmount / Math.max(1, contentHeight - viewport)));
            g.fill(trackX, thumbY, trackX + 2, thumbY + thumb, 0xFF8FC7FF);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tabWidth = (WIDTH - 16) / 4;
        if (mouseY >= TAB_TOP && mouseY < CONTENT_TOP - 5
                && mouseX >= X + 8 && mouseX < X + WIDTH - 8 && button == 0) {
            int col = Math.min(3, (int) (mouseX - X - 8) / tabWidth);
            int row = (int) (mouseY - TAB_TOP) / TAB_HEIGHT;
            int index = row * 4 + col;
            if (index >= 0 && index < TABS.length) {
                selectedCategory = TABS[index];
                scrollAmount = 0;
                bindingModule = null;
                return true;
            }
        }
        if (mouseY < CONTENT_TOP || mouseY > height - Y - 12)
            return super.mouseClicked(mouseX, mouseY, button);
        int y = CONTENT_TOP - (int) scrollAmount + (bindingModule == null ? 0 : ROW);
        for (Module module : DickClient.MODULES.getModules(selectedCategory)) {
            if (mouseX >= X && mouseX <= X + WIDTH && mouseY >= y - 2 && mouseY < y + ROW - 2) {
                if (button == 0) { module.toggle(); bindingModule = null; return true; }
                if (button == 1) {
                    List<ModuleSetting> settings = module.getSettings();
                    if (!settings.isEmpty()) {
                        int selected = Math.floorMod(selectedSettings.getOrDefault(module, 0), settings.size());
                        settings.get(selected).adjust(hasShiftDown() ? -1 : 1);
                    }
                    return true;
                }
                if (button == 2) { bindingModule = module; return true; }
            }
            y += ROW;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX >= X && mouseX <= X + WIDTH && mouseY >= CONTENT_TOP) {
            int y = CONTENT_TOP - (int) scrollAmount + (bindingModule == null ? 0 : ROW);
            for (Module module : DickClient.MODULES.getModules(selectedCategory)) {
                if (mouseY >= y - 2 && mouseY < y + ROW - 2 && !module.getSettings().isEmpty()) {
                    int count = module.getSettings().size();
                    int current = Math.floorMod(selectedSettings.getOrDefault(module, 0), count);
                    selectedSettings.put(module, Math.floorMod(current + (delta > 0 ? -1 : 1), count));
                    return true;
                }
                y += ROW;
            }
            scrollAmount -= delta * ROW * 2.0D;
            clampScroll(Math.max(40, height - Y - 12 - CONTENT_TOP));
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
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_KP_5) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private String settingSummary(Module module) {
        List<ModuleSetting> settings = module.getSettings();
        if (settings.isEmpty()) return "";
        int selected = Math.floorMod(selectedSettings.getOrDefault(module, 0), settings.size());
        ModuleSetting setting = settings.get(selected);
        return setting.getName() + ": " + setting.getDisplayValue()
                + " [" + (selected + 1) + "/" + settings.size() + "]";
    }

    private void clampScroll(int viewport) {
        int content = (bindingModule == null ? 0 : ROW)
                + DickClient.MODULES.getModules(selectedCategory).size() * ROW;
        scrollAmount = Math.max(0, Math.min(scrollAmount, content - viewport));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
