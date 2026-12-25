package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class FullCommandModule extends ServerAuthorizedMiscModule {
    public FullCommandModule() {
        super("FullCommand", "Enables the //Command prefix; commands execute on the server with your normal Minecraft permissions.",
                ServerFeature.COMMAND_EXECUTION);
    }
}
