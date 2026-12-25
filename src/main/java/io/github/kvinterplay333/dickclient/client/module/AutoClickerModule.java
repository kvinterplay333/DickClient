package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class AutoClickerModule extends Module {
    private final NumberSetting cps = addSetting(new NumberSetting("CPS", 8.0D, 1.0D, 15.0D, 1.0D));
    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.0D, 1.0D, 3.0D, 0.25D));

    public AutoClickerModule() {
        super("AutoClicker", "Repeats vanilla attacks while physical attack is held and a target is under the crosshair. Requires server authorization.",
                Category.COMBAT, ServerFeature.COMBAT_AUTOMATION);
    }

    public int getCps() { return (int) Math.round(cps.getValue()); }
    public double getRange() { return Math.min(3.0D, range.getValue()); }
}
