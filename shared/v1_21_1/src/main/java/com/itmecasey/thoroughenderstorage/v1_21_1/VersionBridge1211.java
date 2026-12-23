package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.storage.EnderStorageSavedData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public final class VersionBridge1211 implements VersionBridge {

    @Override
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ModConstants.MOD_ID, path));
    }

    @Override
    public EnderStorageSavedData getSavedData(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        SavedData1211::new,
                        SavedData1211::load,
                        null
                ),
                EnderStorageSavedData.DATA_NAME
        );
    }

    @Override
    public void openConfigScreen(BlockPos pos, StorageScope scope, String ownerName, ColorCode code, boolean isTank) {
        Minecraft.getInstance().setScreen(ClientScreens1211.storageConfig(pos, scope, ownerName, code));
    }

    @Override
    public void openBagSettingsScreen(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        Minecraft.getInstance().setScreen(ClientScreens1211.bagSettings(autoPickup, scope, ownerName, code));
    }

    @Override
    public String getFluidId(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid).toString();
    }

    @Override
    public Fluid getFluidById(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl != null ? BuiltInRegistries.FLUID.get(rl) : Fluids.EMPTY;
    }

    @Override
    public int getFluidColor(Fluid fluid) {
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) return 0xFF3F76E4;
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return 0xFFFF6619;
        return 0xFF2EC4D6;
    }

    @Override
    public boolean isFluidGlowing(Fluid fluid) {
        return fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA;
    }

    @Override
    public String readTagString(CompoundTag tag, String key) {
        return tag.getString(key);
    }

    @Override
    public int readTagInt(CompoundTag tag, String key) {
        return tag.getInt(key);
    }

    @Override
    public List<CompoundTag> readTagCompoundList(CompoundTag tag, String key) {
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        List<CompoundTag> out = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            out.add(list.getCompound(i));
        }
        return out;
    }

    @Override
    public BlockBehaviour.Properties blockProps(String id) {
        return BlockBehaviour.Properties.of()
                .strength(3.5f, 12.0f)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    @Override
    public Item.Properties itemProps(String id) {
        return new Item.Properties();
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }

    @Override
    public void sendActionBar(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    @Override
    public boolean isOp(ServerPlayer player) {
        return player.hasPermissions(2);
    }

    @Override
    public int getDyeColorId(ItemStack stack) {
        if (stack.getItem() instanceof DyeItem dye) {
            return dye.getDyeColor().getId();
        }
        return 0;
    }

    @Override
    public Fluid getBucketFluid(BucketItem bucket) {
        for (Fluid f : BuiltInRegistries.FLUID) {
            if (f.getBucket() == bucket) {
                return f;
            }
        }
        return Fluids.EMPTY;
    }

    @Override
    public void saveItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    public void loadItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    public void setBagTintColors(ItemStack stack, int c0, int c1, int c2) {
        // 1.21.1 reads tint directly from CustomData via ColorProviderRegistry / RegisterColorHandlersEvent
    }

    @Override
    public Button createStyledButton(int x, int y, int w, int h, Component label, boolean hamburger, Runnable onPress) {
        return ClientScreens1211.styledButton(x, y, w, h, label, hamburger, onPress);
    }

    private static final class SavedData1211 extends EnderStorageSavedData {
        @Override
        public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
            return writeData(compoundTag, provider);
        }

        static SavedData1211 load(CompoundTag tag, HolderLookup.Provider provider) {
            SavedData1211 data = new SavedData1211();
            data.readData(tag, provider);
            return data;
        }
    }
}
