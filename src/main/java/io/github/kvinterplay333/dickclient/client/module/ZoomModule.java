package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class ZoomModule extends Module {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Multiplier", 0.30D, 0.10D, 0.80D, 0.05D)
    );

    public ZoomModule() {
        super("Zoom", "Reduces the camera FOV while enabled. Right-click its row to adjust.", Category.RENDER);
    }

    public float getMultiplier() {
        return (float) multiplier.getValue();
    }
}
