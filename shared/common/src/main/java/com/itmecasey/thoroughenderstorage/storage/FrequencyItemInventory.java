package com.itmecasey.thoroughenderstorage.storage;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Shared 135-slot backing inventory for a single Chest FrequencyKey.
 * Individual chests and bags access this through a TieredContainerView capped to their own StorageTier.
 */
public final class FrequencyItemInventory {
    private final NonNullList<ItemStack> items = NonNullList.withSize(StorageTier.MAX_CHEST_SLOTS, ItemStack.EMPTY);
    private final Runnable markDirty;
    private final Map<StorageTier, TieredContainerView> views = new EnumMap<>(StorageTier.class);

    public FrequencyItemInventory(Runnable markDirty) {
        this.markDirty = markDirty;
    }

    public NonNullList<ItemStack> rawItems() {
        return items;
    }

    public void setChanged() {
        markDirty.run();
    }

    /** One view per tier, always the same object. */
    public TieredContainerView view(StorageTier tier) {
        return views.computeIfAbsent(tier, t -> new TieredContainerView(this, t));
    }

    /** All slots. The loaders keep one undo record per container, so every tier has to move items through this one. */
    public TieredContainerView all() {
        StorageTier[] tiers = StorageTier.values();
        return view(tiers[tiers.length - 1]);
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        VersionBridge.Holder.get().saveItems(tag, items, registries);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        items.clear();
        VersionBridge.Holder.get().loadItems(tag, items, registries);
    }

    public static final class TieredContainerView implements WorldlyContainer {
        private final FrequencyItemInventory backing;
        private final int size;
        private final int[] slots;

        public TieredContainerView(FrequencyItemInventory backing, StorageTier tier) {
            this.backing = backing;
            this.size = tier.chestSlots();
            this.slots = new int[this.size];
            for (int i = 0; i < this.size; i++) {
                this.slots[i] = i;
            }
        }

        @Override
        public int getContainerSize() {
            return size;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < size; i++) {
                if (!backing.items.get(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            if (slot < 0 || slot >= size) return ItemStack.EMPTY;
            return backing.items.get(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            if (slot < 0 || slot >= size) return ItemStack.EMPTY;
            ItemStack result = ContainerHelper.removeItem(backing.items, slot, amount);
            if (!result.isEmpty()) {
                setChanged();
            }
            return result;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            if (slot < 0 || slot >= size) return ItemStack.EMPTY;
            return ContainerHelper.takeItem(backing.items, slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot < 0 || slot >= size) return;
            backing.items.set(slot, stack);
            if (stack.getCount() > getMaxStackSize()) {
                stack.setCount(getMaxStackSize());
            }
            setChanged();
        }

        @Override
        public void setChanged() {
            backing.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < size; i++) {
                backing.items.set(i, ItemStack.EMPTY);
            }
            setChanged();
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return slots;
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
            return index >= 0 && index < size;
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return index >= 0 && index < size;
        }
    }
}
