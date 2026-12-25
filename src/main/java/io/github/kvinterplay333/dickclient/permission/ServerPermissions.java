package io.github.kvinterplay333.dickclient.permission;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Server-side permission grants are deliberately volatile and never saved. */
public final class ServerPermissions {
    private static final ConcurrentMap<UUID, Integer> ALLOWED = new ConcurrentHashMap<>();

    private ServerPermissions() {}

    public static void grant(UUID playerId, ServerFeature feature) {
        ALLOWED.merge(playerId, feature.getMask(), (oldMask, newMask) -> oldMask | newMask);
    }

    public static void grantAll(UUID playerId) {
        int allMask = 0;
        for (ServerFeature feature : ServerFeature.values()) allMask |= feature.getMask();
        ALLOWED.put(playerId, allMask);
    }

    public static void revoke(UUID playerId, ServerFeature feature) {
        ALLOWED.computeIfPresent(playerId, (ignored, oldMask) -> {
            int updated = oldMask & ~feature.getMask();
            return updated == 0 ? null : updated;
        });
    }

    public static void revokeAll(UUID playerId) {
        ALLOWED.remove(playerId);
    }

    public static int getMask(UUID playerId) {
        return ALLOWED.getOrDefault(playerId, 0);
    }

    public static void remove(UUID playerId) {
        ALLOWED.remove(playerId);
    }
}
