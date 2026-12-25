package io.github.kvinterplay333.dickclient;

import io.github.kvinterplay333.dickclient.module.ModuleManager;
import net.minecraftforge.fml.common.Mod;

/**
 * Main Forge mod entry point.
 *
 * Module state is intentionally volatile: this mod does not register a config,
 * write module state to disk, or restore state from previous sessions.
 */
@Mod(DickClient.MOD_ID)
public final class DickClient {
    public static final String MOD_ID = "dickclient";

    /**
     * In-memory only module registry. Every Module starts disabled.
     */
    public static final ModuleManager MODULES = new ModuleManager();

    public DickClient() {
        // No Forge config is registered here by design.
    }
}
