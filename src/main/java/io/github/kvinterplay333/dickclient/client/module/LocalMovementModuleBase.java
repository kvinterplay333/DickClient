package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.Category;
import io.github.kvinterplay333.dickclient.module.Module;

/** A movement feature implemented only in the local client player state. */
abstract class LocalMovementModuleBase extends Module {
    protected LocalMovementModuleBase(String name, String description) {
        super(name, description, Category.MOVEMENT);
    }
}
