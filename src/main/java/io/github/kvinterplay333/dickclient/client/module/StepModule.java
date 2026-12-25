package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;

public final class StepModule extends ServerMovementModuleBase {
    public StepModule() {
        super("Step", "Uses the Forge step-height attribute while authorized by the server owner.",
                ServerMovementModule.STEP);
    }
}
