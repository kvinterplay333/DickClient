package io.github.kvinterplay333.dickclient.module;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Process-local module registry. Nothing in this class writes to disk.
 */
public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();

    public void register(Module module) {
        Objects.requireNonNull(module, "module");
        String key = module.getName().toLowerCase(java.util.Locale.ROOT);
        if (modules.putIfAbsent(key, module) != null) {
            throw new IllegalArgumentException("A module named '" + module.getName() + "' is already registered");
        }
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

    /**
     * Used on disconnect/session transitions so no enabled state leaks
     * into the next world or server session.
     */
    public void disableAll() {
        for (Module module : modules.values()) {
            module.setEnabled(false);
        }
    }
}
