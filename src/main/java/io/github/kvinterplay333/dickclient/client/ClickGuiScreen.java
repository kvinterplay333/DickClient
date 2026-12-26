package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.ChoiceSetting;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.ModuleSetting;
import io.github.kvinterplay333.dickclient.module.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int X = 24, Y = 24, WIDTH = 600, HEADER = 30;
    private static final int TAB_TOP = Y + HEADER + 5, TAB_HEIGHT = 20;
    private static final int CONTENT_TOP = TAB_TOP + TAB_HEIGHT * 2 + 8;
    private static final int SLIDER_LEFT = X + 172, VALUE_LEFT = X + WIDTH - 76;
    private static final int SLIDER_RIGHT = VALUE_LEFT - 12;
    private static final int HEADER_HEIGHT = 23, SETTING_HEIGHT = 18;
    private static final Category[] TABS = Category.values();

    private Category selectedCategory = Category.COMBAT;
    private Module bindingModule;
    private ModuleSetting draggingSetting;
    private NumberSetting editingSetting;
    private String editBuffer = "";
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
        g.drawString(font, "NUM 5: close | LMB: toggle / drag sliders | click value: type | MMB: bind",
                X + 110, Y + 10, 0xFFCCCCCC, false);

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
            g.fill(X + 4, y - 3, X + WIDTH - 4, y + HEADER_HEIGHT - 2, 0x664A3215);
            g.drawString(font, "Binding: " + bindingModule.getName() + " — press key or ESC",
                    X + 10, y + 5, 0xFFFFD479, false);
            y += HEADER_HEIGHT;
        }

        for (Module module : DickClient.MODULES.getModules(selectedCategory)) {
            int moduleHeight = moduleHeight(module);
            boolean hovered = mouseX >= X && mouseX <= X + WIDTH
                    && mouseY >= y - 2 && mouseY < y + moduleHeight - 2;
            if (hovered) g.fill(X + 4, y - 2, X + WIDTH - 4, y + moduleHeight - 2, 0x223F86B5);

            int color = !module.isAuthorized() ? 0xFF888888
                    : module.isEnabled() ? 0xFF7CFF9B : 0xFFE0E0E0;
            String state = !module.isAuthorized() ? "LOCKED" : module.isEnabled() ? "ON" : "OFF";
            String bind = module.getKeyCode() < 0 ? "[-]" : "[key " + module.getKeyCode() + "]";
            g.drawString(font, module.getName(), X + 14, y + 5, color, false);
            g.drawString(font, bind, X + WIDTH - 112, y + 5, 0xFFB8B8D0, false);
            g.drawString(font, state, X + WIDTH - 53, y + 5, color, false);

            List<ModuleSetting> settings = module.getSettings();
            for (int i = 0; i < settings.size(); i++) {
                ModuleSetting setting = settings.get(i);
                int settingY = y + HEADER_HEIGHT + i * SETTING_HEIGHT;
                drawSlider(g, setting, settingY);
            }

            if (hovered) {
                String tip = module.getDescription();
                if (!module.isAuthorized() && module.getRequiredFeature() != null) {
                    tip += " Requires server permission: " + module.getRequiredFeature().getId();
                }
                g.renderTooltip(font, Component.literal(tip), mouseX, mouseY);
            }
            y += moduleHeight;
        }
        g.disableScissor();

        int contentHeight = (bindingModule == null ? 0 : HEADER_HEIGHT)
                + DickClient.MODULES.getModules(selectedCategory).stream().mapToInt(this::moduleHeight).sum();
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

    private void drawSlider(GuiGraphics g, ModuleSetting setting, int y) {
        g.drawString(font, setting.getName(), X + 14, y + 4, 0xFFBFC4D2, false);
        int trackY = y + 8;
        g.fill(SLIDER_LEFT, trackY, SLIDER_RIGHT, trackY + 4, 0xFF383846);

        double progress = sliderProgress(setting);
        int knobX = SLIDER_LEFT + (int) Math.round((SLIDER_RIGHT - SLIDER_LEFT) * progress);
        g.fill(SLIDER_LEFT, trackY, knobX, trackY + 4, 0xFF4F9AE8);
        g.fill(knobX - 3, trackY - 2, knobX + 3, trackY + 6, 0xFFEAF3FF);

        boolean editing = editingSetting == setting;
        g.fill(VALUE_LEFT - 3, y + 1, X + WIDTH - 10, y + 16,
                editing ? 0xFF344A63 : 0xFF292936);
        String value = editing ? editBuffer : setting.getDisplayValue();
        g.drawString(font, value, VALUE_LEFT, y + 4, 0xFFFFFFFF, false);
    }

    private double sliderProgress(ModuleSetting setting) {
        if (setting instanceof NumberSetting number) {
            double range = number.getMaximum() - number.getMinimum();
            return range <= 0.0D ? 0.0D : (number.getValue() - number.getMinimum()) / range;
        }
        if (setting instanceof ChoiceSetting choice) {
            return choice.getChoices().size() <= 1 ? 0.0D
                    : choice.getIndex() / (double) (choice.getChoices().size() - 1);
        }
        return 0.0D;
    }

    private int moduleHeight(Module module) {
        return HEADER_HEIGHT + module.getSettings().size() * SETTING_HEIGHT + 3;
    }

    private void setSliderValue(ModuleSetting setting, double mouseX) {
        double normalized = Math.max(0.0D, Math.min(1.0D,
                (mouseX - SLIDER_LEFT) / (double) (SLIDER_RIGHT - SLIDER_LEFT)));
        if (setting instanceof NumberSetting number) number.setFromSlider(normalized);
        else if (setting instanceof ChoiceSetting choice) choice.setFromSlider(normalized);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (editingSetting != null) {
            boolean clickedEditBox = mouseX >= VALUE_LEFT - 3 && mouseX <= X + WIDTH - 10;
            if (!clickedEditBox) commitEdit();
            else return true;
        }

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
                draggingSetting = null;
                return true;
            }
        }

        if (mouseY < CONTENT_TOP || mouseY > height - Y - 12)
            return super.mouseClicked(mouseX, mouseY, button);

        int y = CONTENT_TOP - (int) scrollAmount + (bindingModule == null ? 0 : HEADER_HEIGHT);
        for (Module module : DickClient.MODULES.getModules(selectedCategory)) {
            List<ModuleSetting> settings = module.getSettings();
            if (button == 0 && mouseX >= SLIDER_LEFT && mouseX <= SLIDER_RIGHT) {
                for (int i = 0; i < settings.size(); i++) {
                    int settingY = y + HEADER_HEIGHT + i * SETTING_HEIGHT;
                    if (mouseY >= settingY && mouseY < settingY + SETTING_HEIGHT) {
                        draggingSetting = settings.get(i);
                        setSliderValue(draggingSetting, mouseX);
                        return true;
                    }
                }
            }

            if (button == 0 && mouseX >= VALUE_LEFT - 3 && mouseX <= X + WIDTH - 10) {
                for (int i = 0; i < settings.size(); i++) {
                    int settingY = y + HEADER_HEIGHT + i * SETTING_HEIGHT;
                    if (mouseY >= settingY && mouseY < settingY + SETTING_HEIGHT
                            && settings.get(i) instanceof NumberSetting number) {
                        editingSetting = number;
                        editBuffer = number.getDisplayValue();
                        return true;
                    }
                }
            }

            if (mouseY >= y - 2 && mouseY < y + HEADER_HEIGHT - 2) {
                if (button == 0) { module.toggle(); bindingModule = null; return true; }
                if (button == 2) { bindingModule = module; return true; }
            }
            if (button == 2 && mouseY >= y && mouseY < y + moduleHeight(module)) {
                bindingModule = module;
                return true;
            }
            y += moduleHeight(module);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingSetting != null && button == 0) {
            setSliderValue(draggingSetting, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingSetting != null) {
            draggingSetting = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        if (editingSetting != null) {
            if ((character >= '0' && character <= '9') || character == '.' || character == '-') {
                if (editBuffer.length() < 12) editBuffer += character;
            }
            return true;
        }
        return super.charTyped(character, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (editingSetting != null) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                commitEdit();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                editingSetting = null;
                editBuffer = "";
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !editBuffer.isEmpty()) {
                editBuffer = editBuffer.substring(0, editBuffer.length() - 1);
                return true;
            }
            return true;
        }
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

    private void commitEdit() {
        if (editingSetting == null) return;
        try {
            editingSetting.setValue(Double.parseDouble(editBuffer));
        } catch (NumberFormatException ignored) {
            // Keep the previous value when the typed text is empty or invalid.
        }
        editingSetting = null;
        editBuffer = "";
    }

    private void clampScroll(int viewport) {
        int content = (bindingModule == null ? 0 : HEADER_HEIGHT)
                + DickClient.MODULES.getModules(selectedCategory).stream().mapToInt(this::moduleHeight).sum();
        scrollAmount = Math.max(0, Math.min(scrollAmount, content - viewport));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX >= X && mouseX <= X + WIDTH && mouseY >= CONTENT_TOP) {
            scrollAmount -= delta * 30.0D;
            clampScroll(Math.max(40, height - Y - 12 - CONTENT_TOP));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
