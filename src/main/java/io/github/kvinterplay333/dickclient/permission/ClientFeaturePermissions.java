package io.github.kvinterplay333.dickclient.permission;

/** Runtime authorization snapshot from the current server connection. */
public final class ClientFeaturePermissions {
    private static volatile int allowedMask;

    private ClientFeaturePermissions() {}

    public static boolean isAllowed(ServerFeature feature) {
        if (feature == null) return true;
        // The integrated singleplayer owner can use Creative without a grant packet.
        if (feature == ServerFeature.CREATIVE_MODE
                && net.minecraft.client.Minecraft.getInstance().hasSingleplayerServer()) {
            return true;
        }
        return (allowedMask & feature.getMask()) != 0;
    }

    public static void applyMask(int mask) { allowedMask = mask; }

    public static void clear() { allowedMask = 0; }
}
