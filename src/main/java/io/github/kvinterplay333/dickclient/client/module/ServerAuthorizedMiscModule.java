package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

abstract class ServerAuthorizedMiscModule extends Module {
    protected ServerAuthorizedMiscModule(String name, String description, ServerFeature feature) {
        super(name, description, Category.MISC, feature);
    }
}
