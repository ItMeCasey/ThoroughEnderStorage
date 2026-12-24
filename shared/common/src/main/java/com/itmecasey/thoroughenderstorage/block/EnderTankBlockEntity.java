package com.itmecasey.thoroughenderstorage.block;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.EnderStorageSavedData;
import com.itmecasey.thoroughenderstorage.storage.FrequencyFluidTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class EnderTankBlockEntity extends AbstractEnderStorageBlockEntity {

    // Client-synced mirror of the frequency's fluid & amount for live rendering
    private Fluid clientFluid = Fluids.EMPTY;
    private int clientAmount = 0;

    public EnderTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.TANK_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public StorageTier getTier() {
        if (getBlockState().getBlock() instanceof EnderTankBlock tankBlock) {
            return tankBlock.getTier();
        }
        return StorageTier.BASIC;
    }

    public FrequencyFluidTank getServerTank() {
        if (level instanceof ServerLevel serverLevel && !isRemoved()) {
            return EnderStorageSavedData.get(serverLevel).getOrCreateTank(getFrequencyKey());
        }
        return null;
    }

    public Fluid getRenderedFluid() {
        if (level instanceof ServerLevel) {
            FrequencyFluidTank tank = getServerTank();
            return tank != null ? tank.getFluid() : Fluids.EMPTY;
        }
        return clientFluid;
    }

    public int getRenderedAmount() {
        if (level instanceof ServerLevel) {
            FrequencyFluidTank tank = getServerTank();
            return tank != null ? tank.getAmount() : 0;
        }
        return clientAmount;
    }

    public float getFillRatio() {
        int amt = getRenderedAmount();
        int cap = getTier().tankMillibuckets();
        if (cap <= 0 || amt <= 0) return 0f;
        return Math.min(1.0f, (float) amt / (float) cap);
    }

    @Override
    protected void saveStorageTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveStorageTag(tag, registries);
        // only for the client; a save on 26.x has no registries and must not depend on the shared contents
        if (registries != null && level instanceof ServerLevel) {
            FrequencyFluidTank tank = getServerTank();
            if (tank != null) {
                tag.putString("SyncedFluid", VersionBridge.Holder.get().getFluidId(tank.getFluid()));
                tag.putInt("SyncedAmount", tank.getAmount());
            }
        }
    }

    @Override
    protected void loadStorageTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadStorageTag(tag, registries);
        VersionBridge vb = VersionBridge.Holder.get();
        String fId = vb.readTagString(tag, "SyncedFluid");
        if (!fId.isEmpty()) {
            Fluid f = vb.getFluidById(fId);
            this.clientFluid = f != null ? f : Fluids.EMPTY;
        } else {
            this.clientFluid = Fluids.EMPTY;
        }
        this.clientAmount = vb.readTagInt(tag, "SyncedAmount");
    }
}
