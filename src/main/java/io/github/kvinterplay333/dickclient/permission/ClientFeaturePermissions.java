package io.github.kvinterplay333.dickclient.permission;

/** Runtime authorization snapshot from the current server connection. */
public final class ClientFeaturePermissions {
    private static volatile int allowedMask;

    private ClientFeaturePermissions() {}

    public static boolean isAllowed(ServerFeature feature) {
        return feature != null && (allowedMask & feature.getMask()) != 0;
    }

    public static void applyMask(int mask) { allowedMask = mask; }

    public static void clear() { allowedMask = 0; }
}
