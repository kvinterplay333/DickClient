package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class StepModule extends LocalMovementModuleBase {
    private final NumberSetting height = addSetting(
            new NumberSetting("Extra height", 1.0D, 0.5D, 4.0D, 0.25D));

    public StepModule() {
        super("Step", "Raises local step height; remote servers may correct movement.");
    }

    public double getExtraHeight() { return height.getValue(); }
}
