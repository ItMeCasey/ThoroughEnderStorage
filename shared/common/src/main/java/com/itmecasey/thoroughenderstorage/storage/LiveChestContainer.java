package com.itmecasey.thoroughenderstorage.storage;

import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** What a pipe may hold on to: it follows the chest when its colors or scope change, and is empty once the chest is gone. */
public final class LiveChestContainer implements Container {
    private final EnderChestBlockEntity chest;

    public LiveChestContainer(EnderChestBlockEntity chest) {
        this.chest = chest;
    }

    @Override
    public int getContainerSize() {
        return chest.getTier().chestSlots();
    }

    @Override
    public boolean isEmpty() {
        Container now = chest.getTieredInventory();
        return now == null || now.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        Container now = chest.getTieredInventory();
        return now == null ? ItemStack.EMPTY : now.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        Container now = chest.getTieredInventory();
        return now == null ? ItemStack.EMPTY : now.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        Container now = chest.getTieredInventory();
        return now == null ? ItemStack.EMPTY : now.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        Container now = chest.getTieredInventory();
        if (now != null) now.setItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return chest.getTieredInventory() != null;
    }

    @Override
    public void setChanged() {
        Container now = chest.getTieredInventory();
        if (now != null) now.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return !chest.isRemoved();
    }

    @Override
    public void clearContent() {
        Container now = chest.getTieredInventory();
        if (now != null) now.clearContent();
    }
}
