package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

abstract class ServerAuthorizedPlayerModule extends Module {
    protected ServerAuthorizedPlayerModule(String name, String description) {
        super(name, description, Category.PLAYER, ServerFeature.PLAYER_AUTOMATION);
    }
}
