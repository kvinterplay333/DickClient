package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;

public final class FlyModule extends ServerMovementModuleBase {
    public FlyModule() {
        super("Fly", "Enables normal Minecraft flight ability when authorized by the server owner.",
                ServerMovementModule.FLY);
    }
}
