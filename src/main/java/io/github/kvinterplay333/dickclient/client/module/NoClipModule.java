package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;

public final class NoClipModule extends ServerMovementModuleBase {
    public NoClipModule() {
        super("Noclip", "Disables player collision with blocks on the server while enabled.",
                ServerMovementModule.NOCLIP);
    }
}
