package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class FlyModule extends LocalMovementModuleBase {
    private final NumberSetting flySpeed = addSetting(
            new NumberSetting("Fly speed", 0.05D, 0.01D, 0.20D, 0.01D));

    public FlyModule() {
        super("Fly", "Enables local flight; remote servers may correct movement.");
    }

    public float getFlySpeed() { return (float) flySpeed.getValue(); }
}
