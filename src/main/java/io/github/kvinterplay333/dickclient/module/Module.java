package io.github.kvinterplay333.dickclient.module;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Base class for modules. Enabled state, keybinds and settings are kept only
 * in process memory. There is intentionally no serialization API.
 */
public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final List<ModuleSetting> settings = new ArrayList<>();
    private boolean enabled;
    private int keyCode = -1;

    protected Module(String name, String description, Category category) {
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.category = Objects.requireNonNull(category, "category");
        this.enabled = false;
    }

    public final String getName() {
        return name;
    }

    public final String getDescription() {
        return description;
    }

    public final Category getCategory() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final int getKeyCode() {
        return keyCode;
    }

    public final void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public final List<ModuleSetting> getSettings() {
        return List.copyOf(settings);
    }

    protected final <T extends ModuleSetting> T addSetting(T setting) {
        settings.add(Objects.requireNonNull(setting, "setting"));
        return setting;
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }

        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }
}
