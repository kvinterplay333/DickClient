package io.github.kvinterplay333.dickclient.module;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();

    public void register(Module module) {
        Objects.requireNonNull(module, "module");
        String key = normalize(module.getName());
        if (modules.putIfAbsent(key, module) != null) {
            throw new IllegalArgumentException("A module named '" + module.getName() + "' is already registered");
        }
    }

    public Module getModule(String name) {
        if (name == null) {
            return null;
        }
        return modules.get(normalize(name));
    }

    public Collection<Module> getModules() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public List<Module> getModules(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules.values()) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return List.copyOf(result);
    }

    public List<Module> getEnabledModules() {
        List<Module> result = new ArrayList<>();
        for (Module module : modules.values()) {
            if (module.isEnabled()) {
                result.add(module);
            }
        }
        return List.copyOf(result);
    }

    public void toggleForKey(int keyCode) {
        if (keyCode < 0) {
            return;
        }
        for (Module module : modules.values()) {
            if (module.getKeyCode() == keyCode) {
                module.toggle();
            }
        }
    }

    /**
     * Called on both login and logout to prevent module state carrying
     * between multiplayer/LAN sessions.
     */
    public void disableAll() {
        for (Module module : modules.values()) {
            module.setEnabled(false);
            module.setKeyCode(-1);
        }
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
