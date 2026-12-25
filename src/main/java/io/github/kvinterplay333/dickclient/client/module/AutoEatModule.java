package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class AutoEatModule extends ServerAuthorizedPlayerModule {
    private final NumberSetting foodLevel = addSetting(
            new NumberSetting("Food level", 14.0D, 8.0D, 20.0D, 1.0D)
    );

    public AutoEatModule() {
        super("AutoEat", "Uses an available edible item when hunger reaches the selected threshold.");
    }

    public int getFoodLevel() {
        return (int) Math.round(foodLevel.getValue());
    }
}
