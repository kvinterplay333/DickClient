package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class ItemDupeModule extends ServerAuthorizedMiscModule {
    private final NumberSetting count = addSetting(
            new NumberSetting("Stack count", 64.0D, 1.0D, 999.0D, 1.0D));

    public ItemDupeModule() {
        super("ItemDupe", "One-shot action: sets the held stack to the selected count (1–999) on the modded LAN server.",
                ServerFeature.ITEM_MODIFICATION);
    }

    public int getCount() { return (int) Math.round(count.getValue()); }

    @Override
    protected void onEnable() {
        ModNetwork.requestItemDupe(getCount());
    }
}
