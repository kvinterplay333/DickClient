package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;

public final class NoFallModule extends ServerMovementModuleBase {
    public NoFallModule() {
        super("NoFall", "Cancels fall damage on the server only while explicitly authorized.",
                ServerMovementModule.NO_FALL);
    }
}
