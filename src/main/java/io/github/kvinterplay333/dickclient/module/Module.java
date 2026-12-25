package io.github.kvinterplay333.dickclient.module;

import java.util.Objects;

/**
 * Base class for client modules.
 *
 * Enabled state is only held in this object's memory. There is deliberately
 * no serialization or disk persistence API.
 */
public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;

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

    /**
     * Called after the module becomes enabled.
     */
    protected void onEnable() {
    }

    /**
     * Called after the module becomes disabled.
     */
    protected void onDisable() {
    }
}
