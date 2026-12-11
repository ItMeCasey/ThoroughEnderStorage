package com.itmecasey.thoroughenderstorage.core;

/**
 * The 5 capacity tiers for Ender Chests, Ender Tanks, and Ender Bags.
 */
public enum StorageTier {
    BASIC(1, "basic", "Basic", 27, 16_000),
    REINFORCED(2, "reinforced", "Reinforced", 54, 32_000),
    ADVANCED(3, "advanced", "Advanced", 81, 64_000),
    ELITE(4, "elite", "Elite", 108, 128_000),
    ULTIMATE(5, "ultimate", "Ultimate", 135, 256_000);

    public static final int MAX_CHEST_SLOTS = ULTIMATE.chestSlots;
    public static final int MAX_TANK_MILLIBUCKETS = ULTIMATE.tankMillibuckets;

    private final int level;
    private final String id;
    private final String displayName;
    private final int chestSlots;
    private final int tankMillibuckets;

    StorageTier(int level, String id, String displayName, int chestSlots, int tankMillibuckets) {
        this.level = level;
        this.id = id;
        this.displayName = displayName;
        this.chestSlots = chestSlots;
        this.tankMillibuckets = tankMillibuckets;
    }

    public int level() {
        return level;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public int chestSlots() {
        return chestSlots;
    }

    public int tankMillibuckets() {
        return tankMillibuckets;
    }

    public int rows() {
        return chestSlots / 9;
    }

    public StorageTier nextTier() {
        int nextIdx = ordinal() + 1;
        return nextIdx < values().length ? values()[nextIdx] : null;
    }

    public StorageTier previousTier() {
        int prevIdx = ordinal() - 1;
        return prevIdx >= 0 ? values()[prevIdx] : null;
    }

    public static StorageTier byLevel(int level) {
        for (StorageTier tier : values()) {
            if (tier.level == level) {
                return tier;
            }
        }
        return BASIC;
    }

    public static StorageTier byId(String id) {
        for (StorageTier tier : values()) {
            if (tier.id.equalsIgnoreCase(id)) {
                return tier;
            }
        }
        return BASIC;
    }
}
