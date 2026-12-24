package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.storage.EnderStorageSavedData;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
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
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

public final class VersionBridge26x implements VersionBridge {

    private static final Codec<SavedData26x> SAVED_DATA_CODEC = CompoundTag.CODEC.xmap(
            tag -> {
                SavedData26x d = new SavedData26x();
                d.unread = tag;
                d.fresh = false;
                return d;
            },
            SavedData26x::toTag
    );

    private static final SavedDataType<SavedData26x> SAVED_DATA_TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, EnderStorageSavedData.DATA_NAME),
            SavedData26x::new,
            SAVED_DATA_CODEC,
            null
    );

    @Override
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, path));
    }

    @Override
    public EnderStorageSavedData getSavedData(ServerLevel overworld) {
        SavedData26x data = overworld.getDataStorage().computeIfAbsent(SAVED_DATA_TYPE);
        data.use(overworld.registryAccess());
        if (data.fresh) {
            data.takeFrom1211(overworld);
            data.fresh = false;
        }
        return data;
    }

    @Override
    public void openConfigScreen(BlockPos pos, StorageScope scope, String ownerName, ColorCode code, boolean isTank) {
        openScreenSafe(ClientScreens26x.storageConfig(pos, scope, ownerName, code));
    }

    @Override
    public void openBagSettingsScreen(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        openScreenSafe(ClientScreens26x.bagSettings(autoPickup, scope, ownerName, code));
    }

    private static void openScreenSafe(net.minecraft.client.gui.screens.Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        try {
            Minecraft.class.getMethod("setScreen", net.minecraft.client.gui.screens.Screen.class).invoke(mc, screen);
        } catch (Throwable ignored) {
            try {
                Minecraft.class.getMethod("setScreenAndShow", net.minecraft.client.gui.screens.Screen.class).invoke(mc, screen);
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }
    }

    @Override
    public String getFluidId(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid).toString();
    }

    @Override
    public Fluid getFluidById(String id) {
        Identifier rl = Identifier.tryParse(id);
        return rl != null ? BuiltInRegistries.FLUID.getValue(rl) : Fluids.EMPTY;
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
        return tag.getString(key).orElse("");
    }

    @Override
    public int readTagInt(CompoundTag tag, String key) {
        return tag.getInt(key).orElse(0);
    }

    @Override
    public List<CompoundTag> readTagCompoundList(CompoundTag tag, String key) {
        ListTag list = tag.getListOrEmpty(key);
        List<CompoundTag> out = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            out.add(list.getCompoundOrEmpty(i));
        }
        return out;
    }

    @Override
    public BlockBehaviour.Properties blockProps(String id) {
        return BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, id)))
                .strength(3.5f, 12.0f)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    @Override
    public Item.Properties itemProps(String id) {
        return new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, id)));
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        throw new UnsupportedOperationException("Use loader-specific BlockEntityType builder on 26.x");
    }

    @Override
    public void sendActionBar(ServerPlayer player, Component message) {
        player.sendSystemMessage(message);
    }

    @Override
    public boolean isOp(ServerPlayer player) {
        var server = ((ServerLevel) player.level()).getServer();
        return server.getPlayerList().isOp(player.nameAndId());
    }

    @Override
    public int getDyeColorId(ItemStack stack) {
        DyeColor color = stack.get(DataComponents.DYE);
        return color != null ? color.getId() : 0;
    }

    @Override
    public Fluid getBucketFluid(BucketItem bucket) {
        return bucket.getContent();
    }

    @Override
    public void saveItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        TagValueOutput out = registries != null
                ? TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries)
                : TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        ContainerHelper.saveAllItems(out, items);
        tag.merge(out.buildResult());
    }

    @Override
    public void loadItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        if (registries == null) return;
        try (ProblemReporter.ScopedCollector problems = new ProblemReporter.ScopedCollector(ModConstants.LOGGER)) {
            ContainerHelper.loadAllItems(TagValueInput.create(problems, registries, tag), items);
        }
    }

    @Override
    public void setBagTintColors(ItemStack stack, int c0, int c1, int c2) {
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new net.minecraft.world.item.component.CustomModelData(List.of(), List.of(), List.of(), List.of(c0, c1, c2)));
    }

    @Override
    public Button createStyledButton(int x, int y, int w, int h, Component label, boolean hamburger, Runnable onPress) {
        return ClientScreens26x.styledButton(x, y, w, h, label, hamburger, onPress);
    }

    /** Items can only be read and written with the world's registries, which the codec above is not given. */
    private static final class SavedData26x extends EnderStorageSavedData {
        private CompoundTag unread;
        private boolean fresh = true;
        private HolderLookup.Provider registries;

        void use(HolderLookup.Provider now) {
            registries = now;
            if (unread != null) {
                readData(unread, now);
                unread = null; // only now: until it is read, a save writes the original back
            }
        }

        /** Minecraft 26.1 looks for saved data in another place and leaves the files of mods behind when it upgrades a world. */
        void takeFrom1211(ServerLevel overworld) {
            Path world = overworld.getServer().getWorldPath(LevelResource.ROOT);
            Path file = world.resolve("data/" + EnderStorageSavedData.DATA_NAME + ".dat");
            // a file of this version that exists but could not be read must not bring back the older contents
            Path current = world.resolve("dimensions/minecraft/overworld/data/" + ModConstants.MOD_ID + "/" + EnderStorageSavedData.DATA_NAME + ".dat");
            if (!Files.exists(file) || Files.exists(current)) {
                return;
            }
            try {
                CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
                int from = root.getIntOr("DataVersion", 3955);
                int to = SharedConstants.getCurrentVersion().dataVersion().version();
                CompoundTag tag = root.getCompoundOrEmpty("data");
                for (Tag chest : tag.getListOrEmpty("Chests")) {
                    ListTag items = ((CompoundTag) chest).getListOrEmpty("Items");
                    for (int i = 0; i < items.size(); i++) {
                        items.set(i, DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, items.get(i)), from, to).getValue());
                    }
                }
                readData(tag, registries);
                setDirty();
            } catch (IOException | RuntimeException e) {
                setDirty(false); // saving the empty contents would hide the old file for good
                throw new IllegalStateException("Could not read the Ender Storage contents in " + file, e);
            }
        }

        CompoundTag toTag() {
            return unread != null ? unread.copy() : writeData(new CompoundTag(), registries);
        }
    }
}
