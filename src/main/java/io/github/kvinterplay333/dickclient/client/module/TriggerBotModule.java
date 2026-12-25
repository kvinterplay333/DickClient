package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class TriggerBotModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.0D, 1.0D, 3.0D, 0.25D));

    public TriggerBotModule() {
        super("TriggerBot", "Attacks the living entity under the crosshair when vanilla cooldown is ready. Requires server authorization.",
                Category.COMBAT, ServerFeature.COMBAT_AUTOMATION);
    }

    public double getRange() { return Math.min(3.0D, range.getValue()); }
}
