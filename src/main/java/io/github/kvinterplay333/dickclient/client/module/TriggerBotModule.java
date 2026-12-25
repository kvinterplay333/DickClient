package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class TriggerBotModule extends Module {
    public TriggerBotModule() {
        super("TriggerBot", "Attacks the living entity under the crosshair when vanilla cooldown is ready. Requires server authorization.",
                Category.COMBAT, ServerFeature.COMBAT_AUTOMATION);
    }
}
