package io.github.kvinterplay333.dickclient.movement;

public enum ServerMovementModule {
    FLY("fly"),
    SPEED("speed"),
    STEP("step"),
    NO_FALL("no_fall"),
    LONG_JUMP("long_jump"),
    NOCLIP("noclip");

    private final String id;

    ServerMovementModule(String id) { this.id = id; }

    public String getId() { return id; }

    public static ServerMovementModule byId(String id) {
        if (id == null) return null;
        for (ServerMovementModule module : values()) {
            if (module.id.equalsIgnoreCase(id)) return module;
        }
        return null;
    }
}
