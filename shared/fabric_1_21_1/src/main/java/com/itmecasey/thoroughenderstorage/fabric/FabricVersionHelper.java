package com.itmecasey.thoroughenderstorage.fabric;

import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.network.BagSettingsPayload;
import com.itmecasey.thoroughenderstorage.network.ConfigUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ScrollUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ServerConfigHandler;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderChestRenderer1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderChestScreen1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderTankRenderer1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderTankScreen1211;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

public final class FabricVersionHelper {
    private FabricVersionHelper() {}

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }

    public static TextureAtlasSprite getFluidSprite(Fluid fluid) {
        TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(FluidVariant.of(fluid));
        return sprites != null && sprites.length > 0 ? sprites[0] : null;
    }

    public static int getFluidTint(Fluid fluid) {
        int c = FluidVariantRendering.getColor(FluidVariant.of(fluid));
        return (c & 0xFF000000) == 0 ? (0xFF000000 | c) : c;
    }

    public static void registerMenusAndTab() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ModConstants.MOD_ID + ":bag_upgrade", com.itmecasey.thoroughenderstorage.v1_21_1.BagUpgradeRecipe.SERIALIZER);
        var chestMenuType = Registry.register(
                BuiltInRegistries.MENU,
                ModConstants.MOD_ID + ":ender_chest",
                new ExtendedScreenHandlerType<>((id, inv, data) -> new EnderChestMenu(id, inv, data.tier(), data.pos()), MenuOpenData.STREAM_CODEC)
        );
        ModRegistry.CHEST_MENU = () -> chestMenuType;

        var tankMenuType = Registry.register(
                BuiltInRegistries.MENU,
                ModConstants.MOD_ID + ":ender_tank",
                new ExtendedScreenHandlerType<>((id, inv, data) -> new EnderTankMenu(id, inv, data.tier(), data.pos()), MenuOpenData.STREAM_CODEC)
        );
        ModRegistry.TANK_MENU = () -> tankMenuType;

        var tab = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                ModConstants.MOD_ID + ":main",
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.thoroughenderstorage.main"))
                        .icon(() -> new ItemStack(ModRegistry.CHEST_ITEMS.get(StorageTier.BASIC).get()))
                        .displayItems((params, output) -> {
                            for (StorageTier t : StorageTier.values()) {
                                output.accept(ModRegistry.CHEST_ITEMS.get(t).get());
                                output.accept(ModRegistry.TANK_ITEMS.get(t).get());
                                output.accept(ModRegistry.BAG_ITEMS.get(t).get());
                                if (t.level() > 1) {
                                    output.accept(ModRegistry.UPGRADE_ITEMS.get(t).get());
                                }
                            }
                        })
                        .build()
        );
        ModRegistry.CREATIVE_TAB = () -> tab;
    }

    public static void registerItemTransfer(BlockEntityType<EnderChestBlockEntity> chestBeType) {
        ItemStorage.SIDED.registerForBlockEntity((be, dir) -> {
            var shared = be.getSharedInventory();
            if (shared == null) return null;
            var slots = InventoryStorage.of(shared.all(), null).getSlots().subList(0, be.getTier().chestSlots());
            return new CombinedSlottedStorage<ItemVariant, SingleSlotStorage<ItemVariant>>(slots);
        }, chestBeType);
    }

    public static void openMenu(ServerPlayer player, MenuProvider provider, MenuOpenData data) {
        player.openMenu(new ExtendedScreenHandlerFactory<MenuOpenData>() {
            @Override
            public MenuOpenData getScreenOpeningData(ServerPlayer p) {
                return data;
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player p) {
                return provider.createMenu(syncId, inv, p);
            }
        });
    }

    public static void registerNetworking() {
        PayloadTypeRegistry.playC2S().register(ConfigUpdatePayload.TYPE, ConfigUpdatePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ConfigUpdatePayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ServerConfigHandler.handle(payload, ctx.player()))
        );
        PayloadTypeRegistry.playC2S().register(ScrollUpdatePayload.TYPE, ScrollUpdatePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ScrollUpdatePayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ServerConfigHandler.handleScroll(payload, ctx.player()))
        );
        PayloadTypeRegistry.playC2S().register(BagSettingsPayload.TYPE, BagSettingsPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BagSettingsPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ServerConfigHandler.handleBagSettings(payload, ctx.player()))
        );
    }

    public static void registerClient() {
        MenuScreens.register(ModRegistry.CHEST_MENU.get(), EnderChestScreen1211::new);
        MenuScreens.register(ModRegistry.TANK_MENU.get(), EnderTankScreen1211::new);
        BlockEntityRenderers.register(ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestRenderer1211::new);
        BlockEntityRenderers.register(ModRegistry.TANK_BLOCK_ENTITY.get(), EnderTankRenderer1211::new);

        for (StorageTier tier : StorageTier.values()) {
            ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
                if (tintIndex >= 1 && tintIndex <= 3) {
                    ColorCode code = EnderBagItem.readSyncedCode(stack);
                    return 0xFF000000 | DyeColor.byId(code.slot(tintIndex - 1)).getTextureDiffuseColor();
                }
                return 0xFFFFFFFF;
            }, ModRegistry.BAG_ITEMS.get(tier).get());
        }
    }
}
