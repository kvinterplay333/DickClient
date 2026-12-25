package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;

public final class SpeedModule extends ServerMovementModuleBase {
    public SpeedModule() {
        super("Speed", "Applies a server-authorized movement-speed attribute modifier.",
                ServerMovementModule.SPEED);
    }
}
