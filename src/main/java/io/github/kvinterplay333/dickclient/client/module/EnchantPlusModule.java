package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;

public final class EnchantPlusModule extends ServerAuthorizedMiscModule {
    private final NumberSetting level = addSetting(
            new NumberSetting("Level", 10.0D, 1.0D, 32767.0D, 1.0D)
    );

    public EnchantPlusModule() {
        super("EnchantPlus", "One-shot action: applies compatible enchantments at the selected level to the held item.",
                ServerFeature.ITEM_MODIFICATION);
    }

    public int getLevel() {
        return (int) Math.round(level.getValue());
    }

    @Override
    protected void onEnable() {
        ModNetwork.requestEnchantPlus(getLevel());
    }
}
