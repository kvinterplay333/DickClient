package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.network.ModNetwork;

public final class CreativeModule extends Module {
    public CreativeModule() {
        super("Creative", "Requests server Creative and enables a local Creative preview; the LAN host remains authoritative.",
                Category.CREATIVE);
    }

    @Override
    protected void onEnable() { ModNetwork.setCreativeState(true); }

    @Override
    protected void onDisable() { ModNetwork.setCreativeState(false); }
}
