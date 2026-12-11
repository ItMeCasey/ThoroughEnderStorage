package com.itmecasey.thoroughenderstorage.storage;

import com.itmecasey.thoroughenderstorage.core.FrequencyKey;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/**
 * Overworld-persisted storage for all Ender Chest and Ender Tank frequencies.
 * Version-specific subclasses handle 1.21.1 vs 26.x SavedData serialization hooks.
 */
public abstract class EnderStorageSavedData extends SavedData {
    public static final String DATA_NAME = "thoroughenderstorage_data";

    private final Map<FrequencyKey, FrequencyItemInventory> chests = new HashMap<>();
    private final Map<FrequencyKey, FrequencyFluidTank> tanks = new HashMap<>();

    public static EnderStorageSavedData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return VersionBridge.Holder.get().getSavedData(overworld);
    }

    public FrequencyItemInventory getOrCreateChest(FrequencyKey key) {
        return chests.computeIfAbsent(key, k -> new FrequencyItemInventory(this::setDirty));
    }

    public FrequencyFluidTank getOrCreateTank(FrequencyKey key) {
        return tanks.computeIfAbsent(key, k -> new FrequencyFluidTank(this::setDirty));
    }

    public CompoundTag writeData(CompoundTag root, HolderLookup.Provider registries) {
        ListTag chestList = new ListTag();
        for (Map.Entry<FrequencyKey, FrequencyItemInventory> entry : chests.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("Key", entry.getKey().toStorageKey());
            entry.getValue().save(entryTag, registries);
            chestList.add(entryTag);
        }
        root.put("Chests", chestList);

        ListTag tankList = new ListTag();
        for (Map.Entry<FrequencyKey, FrequencyFluidTank> entry : tanks.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("Key", entry.getKey().toStorageKey());
            entry.getValue().save(entryTag);
            tankList.add(entryTag);
        }
        root.put("Tanks", tankList);
        return root;
    }

    public void readData(CompoundTag root, HolderLookup.Provider registries) {
        chests.clear();
        tanks.clear();
        VersionBridge vb = VersionBridge.Holder.get();

        for (CompoundTag entryTag : vb.readTagCompoundList(root, "Chests")) {
            String keyStr = vb.readTagString(entryTag, "Key");
            if (!keyStr.isEmpty()) {
                FrequencyKey key = FrequencyKey.fromStorageKey(keyStr);
                FrequencyItemInventory inv = new FrequencyItemInventory(this::setDirty);
                inv.load(entryTag, registries);
                chests.put(key, inv);
            }
        }

        for (CompoundTag entryTag : vb.readTagCompoundList(root, "Tanks")) {
            String keyStr = vb.readTagString(entryTag, "Key");
            if (!keyStr.isEmpty()) {
                FrequencyKey key = FrequencyKey.fromStorageKey(keyStr);
                FrequencyFluidTank tank = new FrequencyFluidTank(this::setDirty);
                tank.load(entryTag);
                tanks.put(key, tank);
            }
        }
    }
}
