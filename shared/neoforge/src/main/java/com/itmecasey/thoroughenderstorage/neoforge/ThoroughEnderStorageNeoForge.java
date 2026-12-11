package com.itmecasey.thoroughenderstorage.neoforge;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlock;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlock;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.item.TierUpgradeItem;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.network.BagSettingsPayload;
import com.itmecasey.thoroughenderstorage.network.ConfigUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ScrollUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ServerConfigHandler;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.TeamBridgeHelper;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.version.VersionBootstrap;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

@Mod(ModConstants.MOD_ID)
public class ThoroughEnderStorageNeoForge {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ModConstants.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModConstants.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ModConstants.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ModConstants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);

    public ThoroughEnderStorageNeoForge(IEventBus modBus) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new NeoForgePlatformBridge());

        VersionBridge vb = VersionBridge.Holder.get();

        for (StorageTier tier : StorageTier.values()) {
            String chestId = "ender_chest_" + tier.id();
            Supplier<EnderChestBlock> chestBlock = BLOCKS.register(chestId, () -> new EnderChestBlock(tier, vb.blockProps(chestId)));
            Supplier<BlockItem> chestItem = ITEMS.register(chestId, () -> new BlockItem(chestBlock.get(), vb.itemProps(chestId)));
            ModRegistry.CHEST_BLOCKS.put(tier, chestBlock);
            ModRegistry.CHEST_ITEMS.put(tier, chestItem);

            String tankId = "ender_tank_" + tier.id();
            Supplier<EnderTankBlock> tankBlock = BLOCKS.register(tankId, () -> new EnderTankBlock(tier, vb.blockProps(tankId)));
            Supplier<BlockItem> tankItem = ITEMS.register(tankId, () -> new BlockItem(tankBlock.get(), vb.itemProps(tankId)));
            ModRegistry.TANK_BLOCKS.put(tier, tankBlock);
            ModRegistry.TANK_ITEMS.put(tier, tankItem);

            String bagId = "ender_bag_" + tier.id();
            Supplier<EnderBagItem> bagItem = ITEMS.register(bagId, () -> new EnderBagItem(tier, vb.itemProps(bagId).stacksTo(1)));
            ModRegistry.BAG_ITEMS.put(tier, bagItem);

            if (tier.level() > 1) {
                String upId = "tier_upgrade_" + tier.id();
                Supplier<TierUpgradeItem> upItem = ITEMS.register(upId, () -> new TierUpgradeItem(tier, vb.itemProps(upId)));
                ModRegistry.UPGRADE_ITEMS.put(tier, upItem);
            }
        }

        ModRegistry.CHEST_BLOCK_ENTITY = BLOCK_ENTITIES.register("ender_chest", () -> {
            Block[] arr = ModRegistry.CHEST_BLOCKS.values().stream().map(Supplier::get).toArray(Block[]::new);
            return NeoForgeVersionHelper.createBlockEntityType(EnderChestBlockEntity::new, arr);
        });

        ModRegistry.TANK_BLOCK_ENTITY = BLOCK_ENTITIES.register("ender_tank", () -> {
            Block[] arr = ModRegistry.TANK_BLOCKS.values().stream().map(Supplier::get).toArray(Block[]::new);
            return NeoForgeVersionHelper.createBlockEntityType(EnderTankBlockEntity::new, arr);
        });

        ModRegistry.CHEST_MENU = MENUS.register("ender_chest", () ->
                IMenuTypeExtension.create((id, inv, buf) -> {
                    MenuOpenData data = MenuOpenData.STREAM_CODEC.decode(buf);
                    return new EnderChestMenu(id, inv, data.tier(), data.pos());
                }));

        ModRegistry.TANK_MENU = MENUS.register("ender_tank", () ->
                IMenuTypeExtension.create((id, inv, buf) -> {
                    MenuOpenData data = MenuOpenData.STREAM_CODEC.decode(buf);
                    return new EnderTankMenu(id, inv, data.tier(), data.pos());
                }));

        ModRegistry.CREATIVE_TAB = TABS.register("main", () -> CreativeModeTab.builder()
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
                .build());

        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        TABS.register(modBus);

        modBus.addListener(this::registerPayloads);
        NeoForgeVersionHelper.register(modBus);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                ConfigUpdatePayload.TYPE,
                ConfigUpdatePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        ServerConfigHandler.handle(payload, sp);
                    }
                })
        );
        registrar.playToServer(
                ScrollUpdatePayload.TYPE,
                ScrollUpdatePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        ServerConfigHandler.handleScroll(payload, sp);
                    }
                })
        );
        registrar.playToServer(
                BagSettingsPayload.TYPE,
                BagSettingsPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        ServerConfigHandler.handleBagSettings(payload, sp);
                    }
                })
        );
    }

    private static final class NeoForgePlatformBridge implements PlatformBridge {
        @Override
        public boolean isClient() {
            return NeoForgeVersionHelper.isClient();
        }

        @Override
        public void sendToServer(CustomPacketPayload payload) {
            NeoForgeVersionHelper.sendToServer(payload);
        }

        @Override
        public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
            PacketDistributor.sendToPlayer(player, payload);
        }

        @Override
        public void openMenu(ServerPlayer player, MenuProvider provider, MenuOpenData data) {
            player.openMenu(provider, buf -> MenuOpenData.STREAM_CODEC.encode(buf, data));
        }

        @Override
        public String getTeamId(ServerPlayer player) {
            return TeamBridgeHelper.getTeamId(player);
        }

        @Override
        public String getTeamDisplayName(MinecraftServer server, String teamId) {
            return TeamBridgeHelper.getTeamDisplayName(server, teamId);
        }

        @Override
        public TextureAtlasSprite getFluidSprite(Fluid fluid) {
            return NeoForgeVersionHelper.getFluidSprite(fluid);
        }

        @Override
        public int getFluidTint(Fluid fluid) {
            return NeoForgeVersionHelper.getFluidTint(fluid);
        }

        @Override
        public boolean isFluidGlowing(Fluid fluid) {
            return fluid.getFluidType().getLightLevel() > 0;
        }
    }
}
