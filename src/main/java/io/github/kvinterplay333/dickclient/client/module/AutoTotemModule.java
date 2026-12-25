package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class AutoTotemModule extends ServerAuthorizedPlayerModule {
    private final NumberSetting healthThreshold = addSetting(
            new NumberSetting("Health threshold", 10.0D, 2.0D, 20.0D, 1.0D)
    );

    public AutoTotemModule() {
        super("AutoTotem", "Moves a totem of undying into the offhand when effective health is low.");
    }

    public int getHealthThreshold() {
        return (int) Math.round(healthThreshold.getValue());
    }
}
