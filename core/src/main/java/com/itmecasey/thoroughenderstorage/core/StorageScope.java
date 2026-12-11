package com.itmecasey.thoroughenderstorage.core;

/**
 * Access scope for an Ender Chest, Tank, or synced Bag frequency.
 */
public enum StorageScope {
    PUBLIC("public", "Public"),
    PERSONAL("personal", "Personal"),
    TEAM("team", "Team");

    private final String id;
    private final String displayName;

    StorageScope(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public StorageScope next() {
        StorageScope[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static StorageScope byId(String id) {
        for (StorageScope scope : values()) {
            if (scope.id.equalsIgnoreCase(id)) {
                return scope;
            }
        }
        return PUBLIC;
    }
}
