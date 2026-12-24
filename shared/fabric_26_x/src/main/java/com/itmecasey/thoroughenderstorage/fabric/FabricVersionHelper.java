package com.itmecasey.thoroughenderstorage.fabric;

import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.network.BagSettingsPayload;
import com.itmecasey.thoroughenderstorage.network.ConfigUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ScrollUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ServerConfigHandler;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.v26_x.EnderChestRenderer26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderChestScreen26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderTankRenderer26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderTankScreen26x;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.FluidModel;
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
        return FabricBlockEntityTypeBuilder.<T>create(factory::apply, blocks).build();
    }

    public static TextureAtlasSprite getFluidSprite(Fluid fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        return model.stillMaterial().sprite();
    }

    public static int getFluidTint(Fluid fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        if (model.tintSource() == null) {
            return 0xFFFFFFFF;
        }
        int c = model.tintSource().color(fluid.defaultFluidState().createLegacyBlock());
        if (c == -1 && fluid.defaultFluidState().is(net.minecraft.tags.FluidTags.WATER)) {
            return 0xFF3F76E4;
        }
        return (c & 0xFF000000) == 0 ? (0xFF000000 | c) : c;
    }

    public static void registerMenusAndTab() {
        var chestMenuType = Registry.register(
                BuiltInRegistries.MENU,
                ModConstants.MOD_ID + ":ender_chest",
                new ExtendedMenuType<>((id, inv, data) -> new EnderChestMenu(id, inv, data.tier(), data.pos()), MenuOpenData.STREAM_CODEC)
        );
        ModRegistry.CHEST_MENU = () -> chestMenuType;

        var tankMenuType = Registry.register(
                BuiltInRegistries.MENU,
                ModConstants.MOD_ID + ":ender_tank",
                new ExtendedMenuType<>((id, inv, data) -> new EnderTankMenu(id, inv, data.tier(), data.pos()), MenuOpenData.STREAM_CODEC)
        );
        ModRegistry.TANK_MENU = () -> tankMenuType;

        var tab = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                ModConstants.MOD_ID + ":main",
                FabricCreativeModeTab.builder()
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
            var slots = ContainerStorage.of(shared.all(), null).getSlots().subList(0, be.getTier().chestSlots());
            return new CombinedSlottedStorage<ItemVariant, SingleSlotStorage<ItemVariant>>(slots);
        }, chestBeType);
    }

    public static void openMenu(ServerPlayer player, MenuProvider provider, MenuOpenData data) {
        player.openMenu(new ExtendedMenuProvider<MenuOpenData>() {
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
        PayloadTypeRegistry.serverboundPlay().register(ConfigUpdatePayload.TYPE, ConfigUpdatePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ConfigUpdatePayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ServerConfigHandler.handle(payload, ctx.player()))
        );
        PayloadTypeRegistry.serverboundPlay().register(ScrollUpdatePayload.TYPE, ScrollUpdatePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ScrollUpdatePayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ServerConfigHandler.handleScroll(payload, ctx.player()))
        );
        PayloadTypeRegistry.serverboundPlay().register(BagSettingsPayload.TYPE, BagSettingsPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BagSettingsPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ServerConfigHandler.handleBagSettings(payload, ctx.player()))
        );
    }

    public static void registerClient() {
        MenuScreens.register(ModRegistry.CHEST_MENU.get(), EnderChestScreen26x::new);
        MenuScreens.register(ModRegistry.TANK_MENU.get(), EnderTankScreen26x::new);
        BlockEntityRenderers.register(ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestRenderer26x::new);
        BlockEntityRenderers.register(ModRegistry.TANK_BLOCK_ENTITY.get(), EnderTankRenderer26x::new);
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if ("true".equalsIgnoreCase(System.getProperty("thoroughenderstorage.smokeExit"))
                    && screen instanceof net.minecraft.client.gui.screens.TitleScreen) {
                ModConstants.LOGGER.info("Thorough Ender Storage Fabric 26.x smoke test passed, stopping client.");
                client.stop();
            }
        });
    }
}
