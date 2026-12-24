package com.itmecasey.thoroughenderstorage.block;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.EnderStorageSavedData;
import com.itmecasey.thoroughenderstorage.storage.FrequencyItemInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class EnderChestBlockEntity extends AbstractEnderStorageBlockEntity {

    private float openProgress = 0.0f;
    private float prevOpenProgress = 0.0f;
    private int openCount = 0;

    public EnderChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.CHEST_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public StorageTier getTier() {
        if (getBlockState().getBlock() instanceof EnderChestBlock chestBlock) {
            return chestBlock.getTier();
        }
        return StorageTier.BASIC;
    }

    /** The shared items of this chest's current code, or null once the chest is gone. */
    public FrequencyItemInventory getSharedInventory() {
        if (level instanceof ServerLevel serverLevel && !isRemoved()) {
            return EnderStorageSavedData.get(serverLevel).getOrCreateChest(getFrequencyKey());
        }
        return null;
    }

    public Container getTieredInventory() {
        FrequencyItemInventory inv = getSharedInventory();
        return inv != null ? inv.view(getTier()) : null;
    }

    public void onPlayerOpen() {
        openCount++;
        if (level != null) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), 1, openCount);
        }
    }

    public void onPlayerClose() {
        openCount = Math.max(0, openCount - 1);
        if (level != null) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), 1, openCount);
        }
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == 1) {
            this.openCount = type;
            return true;
        }
        return super.triggerEvent(id, type);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EnderChestBlockEntity be) {
        be.prevOpenProgress = be.openProgress;
        if (be.openCount > 0 && be.openProgress < 1.0f) {
            be.openProgress = Math.min(1.0f, be.openProgress + 0.1f);
        } else if (be.openCount == 0 && be.openProgress > 0.0f) {
            be.openProgress = Math.max(0.0f, be.openProgress - 0.1f);
        }
    }

    public float getOpenAngle(float partialTick) {
        float lerped = prevOpenProgress + (openProgress - prevOpenProgress) * partialTick;
        float eased = 1.0f - lerped;
        eased = 1.0f - eased * eased * eased;
        return eased;
    }
}
