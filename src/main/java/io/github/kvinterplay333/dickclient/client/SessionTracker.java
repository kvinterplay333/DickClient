package io.github.kvinterplay333.dickclient.client;

public final class SessionTracker {
    private static long startedAtMillis;

    private SessionTracker() {
    }

    public static void begin() {
        startedAtMillis = System.currentTimeMillis();
    }

    public static void end() {
        startedAtMillis = 0L;
    }

    public static String getElapsed() {
        if (startedAtMillis == 0L) {
            return "00:00";
        }

        long seconds = Math.max(0L, (System.currentTimeMillis() - startedAtMillis) / 1_000L);
        long hours = seconds / 3_600L;
        long minutes = (seconds % 3_600L) / 60L;
        long remainingSeconds = seconds % 60L;

        if (hours > 0L) {
            return String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds);
        }
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }
}
