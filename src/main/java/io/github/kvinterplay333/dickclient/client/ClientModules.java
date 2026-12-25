package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.client.module.AimAssistModule;
import io.github.kvinterplay333.dickclient.client.module.AutoArmorModule;
import io.github.kvinterplay333.dickclient.client.module.AutoClickerModule;
import io.github.kvinterplay333.dickclient.client.module.AutoEatModule;
import io.github.kvinterplay333.dickclient.client.module.AutoRespawnModule;
import io.github.kvinterplay333.dickclient.client.module.AutoTotemModule;
import io.github.kvinterplay333.dickclient.client.module.AutoToolModule;
import io.github.kvinterplay333.dickclient.client.module.CreativeModule;
import io.github.kvinterplay333.dickclient.client.module.EnchantPlusModule;
import io.github.kvinterplay333.dickclient.client.module.FlyModule;
import io.github.kvinterplay333.dickclient.client.module.FullCommandModule;
import io.github.kvinterplay333.dickclient.client.module.ItemDupeModule;
import io.github.kvinterplay333.dickclient.client.module.KillAuraModule;
import io.github.kvinterplay333.dickclient.client.module.LongJumpModule;
import io.github.kvinterplay333.dickclient.client.module.NoClipModule;
import io.github.kvinterplay333.dickclient.client.module.NoFallModule;
import io.github.kvinterplay333.dickclient.client.module.SpeedModule;
import io.github.kvinterplay333.dickclient.client.module.SprintModule;
import io.github.kvinterplay333.dickclient.client.module.StepModule;
import io.github.kvinterplay333.dickclient.client.module.TriggerBotModule;
import io.github.kvinterplay333.dickclient.client.module.UltraDamageModule;
import io.github.kvinterplay333.dickclient.client.module.ZoomModule;
import io.github.kvinterplay333.dickclient.module.BasicModule;
import io.github.kvinterplay333.dickclient.module.Category;

public final class ClientModules {
    private static boolean registered;

    private ClientModules() {}

    public static void registerAll() {
        if (registered) return;
        registered = true;

        DickClient.MODULES.register(new SprintModule());
        DickClient.MODULES.register(new FlyModule());
        DickClient.MODULES.register(new SpeedModule());
        DickClient.MODULES.register(new StepModule());
        DickClient.MODULES.register(new NoFallModule());
        DickClient.MODULES.register(new LongJumpModule());
        DickClient.MODULES.register(new NoClipModule());
        DickClient.MODULES.register(new ZoomModule());

        DickClient.MODULES.register(new AimAssistModule());
        DickClient.MODULES.register(new KillAuraModule());
        DickClient.MODULES.register(new TriggerBotModule());
        DickClient.MODULES.register(new AutoClickerModule());
        DickClient.MODULES.register(new UltraDamageModule());

        DickClient.MODULES.register(new AutoEatModule());
        DickClient.MODULES.register(new AutoRespawnModule());
        DickClient.MODULES.register(new AutoToolModule());
        DickClient.MODULES.register(new AutoTotemModule());
        DickClient.MODULES.register(new AutoArmorModule());

        DickClient.MODULES.register(new CreativeModule());
        DickClient.MODULES.register(new FullCommandModule());
        DickClient.MODULES.register(new ItemDupeModule());
        DickClient.MODULES.register(new EnchantPlusModule());

        registerHud("Watermark", "Shows the DickClient watermark.");
        registerHud("ArrayList", "Shows currently enabled modules on the right.");
        registerHud("Coordinates", "Shows the player's current block coordinates.");
        registerHud("FPS Counter", "Shows the current client frame rate.");
        registerHud("CPS Counter", "Counts physical left/right mouse clicks per second.");
        registerHud("Ping Counter", "Shows the current connection latency.");
        registerHud("Keystrokes", "Shows the current WASD and jump key states.");
        registerHud("ArmorHUD", "Shows the player's equipped armor items.");
        registerHud("Speedometer", "Shows horizontal movement speed in blocks per second.");
        registerHud("SessionInfo", "Shows elapsed time in the current connection session.");
        registerHud("TargetHUD", "Shows health of the living entity currently under the crosshair.");
    }

    private static void registerHud(String name, String description) {
        DickClient.MODULES.register(new BasicModule(name, description, Category.HUD));
    }
}
