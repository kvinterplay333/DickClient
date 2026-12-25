package io.github.kvinterplay333.dickclient.permission;

/** Runtime authorization snapshot from the current server connection. */
public final class ClientFeaturePermissions {
    private static volatile int allowedMask;

    private ClientFeaturePermissions() {}

    public static boolean isAllowed(ServerFeature feature) {
        // Never lock the local ClickGUI based on remote-server permission state.
        // Server-authoritative requests are still validated by the host.
        return true;
    }

    public static void applyMask(int mask) { allowedMask = mask; }

    public static void clear() { allowedMask = 0; }
}
