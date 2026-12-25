package io.github.kvinterplay333.dickclient;

import io.github.kvinterplay333.dickclient.module.ModuleManager;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(DickClient.MOD_ID)
public final class DickClient {
    public static final String MOD_ID = "dickclient";
    public static final ModuleManager MODULES = new ModuleManager();

    public DickClient() {
        // The channel is common-side and also available to the integrated/server runtime.
        // No module settings or server permissions are written to disk.
        ModNetwork.register();
    }
}
