package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.client.module.SprintModule;
import io.github.kvinterplay333.dickclient.client.module.ZoomModule;
import io.github.kvinterplay333.dickclient.module.BasicModule;
import io.github.kvinterplay333.dickclient.module.Category;

/**
 * Client-only module registration. Every module is constructed disabled,
 * and no module settings are loaded from or written to disk.
 */
public final class ClientModules {
    private static boolean registered;

    private ClientModules() {
    }

    public static void registerAll() {
        if (registered) {
            return;
        }
        registered = true;

        DickClient.MODULES.register(new SprintModule());
        DickClient.MODULES.register(new ZoomModule());

        registerHud("Watermark", "Shows the DickClient watermark.");
        registerHud("ArrayList", "Shows currently enabled modules on the right.");
        registerHud("Coordinates", "Shows the player's current block coordinates.");
        registerHud("FPS Counter", "Shows the current client frame rate.");
        registerHud("CPS Counter", "Counts local left/right mouse clicks per second.");
        registerHud("Ping Counter", "Shows the current connection latency.");
        registerHud("Keystrokes", "Shows the current WASD and jump key states.");
        registerHud("ArmorHUD", "Shows the player's equipped armor items.");
        registerHud("Speedometer", "Shows horizontal movement speed in blocks per second.");
        registerHud("SessionInfo", "Shows elapsed time in the current connection session.");
    }

    private static void registerHud(String name, String description) {
        DickClient.MODULES.register(new BasicModule(name, description, Category.HUD));
    }
}
