package io.github.kvinterplay333.dickclient.client.module;

import io.github.kvinterplay333.dickclient.module.ChoiceSetting;
import io.github.kvinterplay333.dickclient.module.NumberSetting;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EnchantPlusModule extends ServerAuthorizedMiscModule {
    private final ChoiceSetting enchantment = addSetting(
            new ChoiceSetting("Enchantment", availableEnchantments(), 0));
    private final NumberSetting level = addSetting(
            new NumberSetting("Level", 10.0D, 1.0D, 32767.0D, 1.0D));

    public EnchantPlusModule() {
        super("EnchantPlus", "One-shot action: applies the selected enchantment and level to the held item.",
                ServerFeature.ITEM_MODIFICATION);
    }

    public int getLevel() { return (int) Math.round(level.getValue()); }
    public String getEnchantmentId() { return enchantment.getValue(); }

    @Override
    protected void onEnable() {
        ModNetwork.requestEnchantPlus(getEnchantmentId(), getLevel());
    }

    private static List<String> availableEnchantments() {
        List<String> ids = new ArrayList<>();
        BuiltInRegistries.ENCHANTMENT.keySet().forEach(key -> ids.add(key.toString()));
        Collections.sort(ids);
        if (ids.isEmpty()) ids.add("minecraft:sharpness");
        return ids;
    }
}
