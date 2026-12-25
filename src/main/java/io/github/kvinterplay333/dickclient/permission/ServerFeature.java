package io.github.kvinterplay333.dickclient.permission;

public enum ServerFeature {
    COMBAT_AUTOMATION("combat"),
    PLAYER_AUTOMATION("player"),
    MOVEMENT_AUTOMATION("movement"),
    WORLD_AUTOMATION("world"),
    CREATIVE_MODE("creative"),
    COMMAND_EXECUTION("command"),
    ITEM_MODIFICATION("items");

    private final String id;

    ServerFeature(String id) { this.id = id; }

    public String getId() { return id; }

    public int getMask() { return 1 << ordinal(); }

    public static ServerFeature byId(String id) {
        if (id == null) return null;
        for (ServerFeature feature : values()) {
            if (feature.id.equalsIgnoreCase(id)) return feature;
        }
        return null;
    }
}
