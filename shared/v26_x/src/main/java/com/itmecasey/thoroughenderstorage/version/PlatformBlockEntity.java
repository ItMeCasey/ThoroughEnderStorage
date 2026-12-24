package com.itmecasey.thoroughenderstorage.version;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class PlatformBlockEntity extends BlockEntity {

    protected PlatformBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract void saveStorageTag(CompoundTag tag, HolderLookup.Provider registries);

    protected abstract void loadStorageTag(CompoundTag tag, HolderLookup.Provider registries);

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        saveStorageTag(tag, null);
        output.store("TESData", CompoundTag.CODEC, tag);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        // 1.21.1 saved the same values without the TESData tag around them
        input.read("TESData", CompoundTag.CODEC)
                .or(() -> input.getString("Scope").map(scope -> {
                    CompoundTag tag = new CompoundTag();
                    tag.putString("Scope", scope);
                    tag.putString("OwnerId", input.getStringOr("OwnerId", ""));
                    tag.putString("OwnerName", input.getStringOr("OwnerName", ""));
                    tag.putInt("ColorCode", input.getIntOr("ColorCode", 0));
                    return tag;
                }))
                .ifPresent(tag -> loadStorageTag(tag, null));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag outer = super.getUpdateTag(registries);
        CompoundTag inner = new CompoundTag();
        saveStorageTag(inner, registries);
        outer.put("TESData", inner);
        return outer;
    }
}
