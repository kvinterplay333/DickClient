package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;
import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

abstract class ServerMovementModuleBase extends Module {
    private final ServerMovementModule serverModule;

    protected ServerMovementModuleBase(String name, String description, ServerMovementModule serverModule) {
        super(name, description, Category.MOVEMENT, ServerFeature.MOVEMENT_AUTOMATION);
        this.serverModule = serverModule;
    }

    @Override
    protected final void onEnable() {
        ModNetwork.setMovementModuleState(serverModule, true);
    }

    @Override
    protected final void onDisable() {
        ModNetwork.setMovementModuleState(serverModule, false);
    }
}
