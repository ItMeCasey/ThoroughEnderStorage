package com.itmecasey.thoroughenderstorage.core;

import java.util.Objects;

/**
 * Unique key identifying a shared Ender Chest or Ender Tank frequency.
 */
public final class FrequencyKey {
    private final StorageScope scope;
    private final String ownerId;
    private final ColorCode code;

    public FrequencyKey(StorageScope scope, String ownerId, ColorCode code) {
        this.scope = Objects.requireNonNull(scope, "scope");
        this.ownerId = scope == StorageScope.PUBLIC ? "" : (ownerId == null ? "" : ownerId);
        this.code = Objects.requireNonNull(code, "code");
    }

    public StorageScope scope() {
        return scope;
    }

    public String ownerId() {
        return ownerId;
    }

    public ColorCode code() {
        return code;
    }

    /**
     * Checks whether a player with the given UUID and team ID may access or modify this frequency.
     */
    public boolean canAccess(String playerUuid, String playerTeamId, boolean isOp) {
        if (isOp || scope == StorageScope.PUBLIC) {
            return true;
        }
        if (scope == StorageScope.PERSONAL) {
            return !ownerId.isEmpty() && ownerId.equals(playerUuid);
        }
        if (scope == StorageScope.TEAM) {
            return !ownerId.isEmpty() && ownerId.equals(playerTeamId);
        }
        return false;
    }

    public String toStorageKey() {
        return scope.id() + "|" + ownerId + "|" + code.pack();
    }

    public static FrequencyKey fromStorageKey(String key) {
        String[] parts = key.split("\\|", 3);
        if (parts.length != 3) {
            return new FrequencyKey(StorageScope.PUBLIC, "", ColorCode.DEFAULT);
        }
        StorageScope scope = StorageScope.byId(parts[0]);
        String owner = parts[1];
        int packed = 0;
        try {
            packed = Integer.parseInt(parts[2]);
        } catch (NumberFormatException ignored) {
        }
        return new FrequencyKey(scope, owner, ColorCode.unpack(packed));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FrequencyKey that)) return false;
        return scope == that.scope && ownerId.equals(that.ownerId) && code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scope, ownerId, code);
    }

    @Override
    public String toString() {
        return toStorageKey();
    }
}
