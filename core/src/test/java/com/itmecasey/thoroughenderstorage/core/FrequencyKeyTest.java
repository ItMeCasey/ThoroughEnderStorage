package com.itmecasey.thoroughenderstorage.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FrequencyKeyTest {

    @Test
    void colorCodePackUnpackRoundTrip() {
        ColorCode code = new ColorCode(14, 5, 11);
        int packed = code.pack();
        ColorCode unpacked = ColorCode.unpack(packed);
        assertEquals(code, unpacked);
        assertEquals(14, unpacked.slot0());
        assertEquals(5, unpacked.slot1());
        assertEquals(11, unpacked.slot2());
    }

    @Test
    void publicScopeIgnoresOwnerId() {
        FrequencyKey k1 = new FrequencyKey(StorageScope.PUBLIC, "player-1", new ColorCode(1, 2, 3));
        FrequencyKey k2 = new FrequencyKey(StorageScope.PUBLIC, "player-2", new ColorCode(1, 2, 3));
        assertEquals(k1, k2);
        assertTrue(k1.canAccess("anyone", null, false));
    }

    @Test
    void personalAndTeamAccessChecks() {
        FrequencyKey personal = new FrequencyKey(StorageScope.PERSONAL, "uuid-alice", ColorCode.DEFAULT);
        assertTrue(personal.canAccess("uuid-alice", null, false));
        assertFalse(personal.canAccess("uuid-bob", null, false));
        assertTrue(personal.canAccess("uuid-bob", null, true));

        FrequencyKey team = new FrequencyKey(StorageScope.TEAM, "team-red", ColorCode.DEFAULT);
        assertTrue(team.canAccess("uuid-bob", "team-red", false));
        assertFalse(team.canAccess("uuid-bob", "team-blue", false));
        assertFalse(team.canAccess("uuid-bob", null, false));
    }

    @Test
    void storageKeyRoundTrip() {
        FrequencyKey original = new FrequencyKey(StorageScope.TEAM, "ftb:abc-123", new ColorCode(15, 0, 7));
        String serialized = original.toStorageKey();
        FrequencyKey parsed = FrequencyKey.fromStorageKey(serialized);
        assertEquals(original, parsed);
    }

    @Test
    void tierProgressionAndCapacities() {
        assertEquals(27, StorageTier.BASIC.chestSlots());
        assertEquals(135, StorageTier.ULTIMATE.chestSlots());
        assertEquals(16_000, StorageTier.BASIC.tankMillibuckets());
        assertEquals(256_000, StorageTier.ULTIMATE.tankMillibuckets());
        assertEquals(StorageTier.REINFORCED, StorageTier.BASIC.nextTier());
        assertNull(StorageTier.ULTIMATE.nextTier());
    }
}
