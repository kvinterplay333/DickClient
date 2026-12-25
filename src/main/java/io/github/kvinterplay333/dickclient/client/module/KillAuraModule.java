package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class KillAuraModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.0D, 2.0D, 3.0D, 0.25D));

    public KillAuraModule() {
        super("KillAura", "Attacks the nearest visible living target within vanilla reach. Requires server authorization.",
                Category.COMBAT, ServerFeature.COMBAT_AUTOMATION);
    }

    public double getRange() { return Math.min(3.0D, range.getValue()); }
}
