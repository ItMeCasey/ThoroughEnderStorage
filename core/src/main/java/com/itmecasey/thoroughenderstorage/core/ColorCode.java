package com.itmecasey.thoroughenderstorage.core;

import java.util.Objects;

/**
 * Immutable 3-slot dye code (0..15 per slot, 4,096 total combinations).
 */
public final class ColorCode {
    public static final ColorCode DEFAULT = new ColorCode(0, 0, 0);

    private final int slot0;
    private final int slot1;
    private final int slot2;

    public ColorCode(int slot0, int slot1, int slot2) {
        this.slot0 = clampDye(slot0);
        this.slot1 = clampDye(slot1);
        this.slot2 = clampDye(slot2);
    }

    private static int clampDye(int id) {
        return Math.max(0, Math.min(15, id));
    }

    public int slot(int index) {
        return switch (index) {
            case 0 -> slot0;
            case 1 -> slot1;
            case 2 -> slot2;
            default -> throw new IndexOutOfBoundsException("Color slot must be 0..2, got " + index);
        };
    }

    public int slot0() {
        return slot0;
    }

    public int slot1() {
        return slot1;
    }

    public int slot2() {
        return slot2;
    }

    public ColorCode withSlot(int index, int dyeId) {
        return switch (index) {
            case 0 -> new ColorCode(dyeId, slot1, slot2);
            case 1 -> new ColorCode(slot0, dyeId, slot2);
            case 2 -> new ColorCode(slot0, slot1, dyeId);
            default -> throw new IndexOutOfBoundsException("Color slot must be 0..2, got " + index);
        };
    }

    public int pack() {
        return (slot0 << 8) | (slot1 << 4) | slot2;
    }

    public static ColorCode unpack(int packed) {
        return new ColorCode((packed >> 8) & 0xF, (packed >> 4) & 0xF, packed & 0xF);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ColorCode that)) return false;
        return slot0 == that.slot0 && slot1 == that.slot1 && slot2 == that.slot2;
    }

    @Override
    public int hashCode() {
        return Objects.hash(slot0, slot1, slot2);
    }

    @Override
    public String toString() {
        return slot0 + "-" + slot1 + "-" + slot2;
    }
}
