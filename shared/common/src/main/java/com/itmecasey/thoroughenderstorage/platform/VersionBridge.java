package com.itmecasey.thoroughenderstorage.platform;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.storage.EnderStorageSavedData;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import java.util.List;
import java.util.function.BiFunction;

public interface VersionBridge {

    final class Holder {
        private static VersionBridge instance;

        public static void set(VersionBridge bridge) {
            instance = bridge;
        }

        public static VersionBridge get() {
            if (instance == null) {
                throw new IllegalStateException("VersionBridge has not been initialized!");
            }
            return instance;
        }
    }

    <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path);

    EnderStorageSavedData getSavedData(ServerLevel overworld);

    void openConfigScreen(BlockPos pos, StorageScope scope, String ownerName, ColorCode code, boolean isTank);

    void openBagSettingsScreen(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code);

    String getFluidId(Fluid fluid);

    Fluid getFluidById(String id);

    int getFluidColor(Fluid fluid);

    boolean isFluidGlowing(Fluid fluid);

    String readTagString(CompoundTag tag, String key);

    int readTagInt(CompoundTag tag, String key);

    List<CompoundTag> readTagCompoundList(CompoundTag tag, String key);

    BlockBehaviour.Properties blockProps(String id);

    Item.Properties itemProps(String id);

    <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks);

    void sendActionBar(ServerPlayer player, Component message);

    boolean isOp(ServerPlayer player);

    int getDyeColorId(ItemStack stack);

    Fluid getBucketFluid(BucketItem bucket);

    void saveItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries);

    void loadItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries);

    void setBagTintColors(ItemStack stack, int c0, int c1, int c2);

    Button createStyledButton(int x, int y, int w, int h, Component label, boolean hamburger, Runnable onPress);
}
