package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class AimAssistModule extends Module {
    private final NumberSetting speed = addSetting(new NumberSetting("Turn speed", 5.0D, 1.0D, 20.0D, 1.0D));

    public AimAssistModule() {
        super("AimAssist", "Smoothly assists aim while the attack key is held. Requires server authorization.",
                Category.COMBAT, ServerFeature.COMBAT_AUTOMATION);
    }

    public float getTurnSpeed() { return (float) speed.getValue(); }
}
