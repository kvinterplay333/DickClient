package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class SpeedModule extends LocalMovementModuleBase {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Speed boost", 0.50D, 0.10D, 4.00D, 0.10D));

    public SpeedModule() {
        super("Speed", "Boosts local movement speed; remote servers may correct movement.");
    }

    public double getBoost() { return multiplier.getValue(); }
}
