package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class ItemDupeModule extends ServerAuthorizedMiscModule {
    public ItemDupeModule() {
        super("ItemDupe", "One-shot action: sets the held stack to 999 on this modded LAN server (vanilla save limitation).",
                ServerFeature.ITEM_MODIFICATION);
    }

    @Override
    protected void onEnable() {
        ModNetwork.requestItemDupe();
    }
}
