package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class CreativeModule extends Module {
    public CreativeModule() {
        super("Creative", "Switches the current LAN/server game mode to Creative and restores the previous mode when disabled.",
                Category.CREATIVE, ServerFeature.CREATIVE_MODE);
    }

    @Override
    protected void onEnable() {
        ModNetwork.setCreativeState(true);
    }

    @Override
    protected void onDisable() {
        ModNetwork.setCreativeState(false);
    }
}
