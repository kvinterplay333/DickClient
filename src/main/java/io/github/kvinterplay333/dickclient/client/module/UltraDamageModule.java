package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.NumberSetting;

public final class UltraDamageModule extends Module {
    private final NumberSetting multiplier = addSetting(
            new NumberSetting("Damage multiplier", 2.0D, 1.0D, 10.0D, 0.5D));

    public UltraDamageModule() {
        super("UltraDamage", "Changes the local attack-damage attribute; multiplayer servers calculate damage themselves.",
                Category.COMBAT);
    }

    public double getMultiplier() { return multiplier.getValue(); }
}
