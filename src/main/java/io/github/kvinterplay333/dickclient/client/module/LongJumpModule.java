package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;

public final class LongJumpModule extends ServerMovementModuleBase {
    public LongJumpModule() {
        super("LongJump", "Boosts jump distance on the server while the movement permission is active.",
                ServerMovementModule.LONG_JUMP);
    }
}
