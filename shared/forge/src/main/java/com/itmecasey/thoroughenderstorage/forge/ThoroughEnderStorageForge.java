package com.itmecasey.thoroughenderstorage.forge;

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
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ModConstants.MOD_ID)
public class ThoroughEnderStorageForge {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ModConstants.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModConstants.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ModConstants.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ModConstants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);

    public ThoroughEnderStorageForge(FMLJavaModLoadingContext context) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new ForgePlatformBridge());

        VersionBridge vb = VersionBridge.Holder.get();

        for (StorageTier tier : StorageTier.values()) {
            String chestId = "ender_chest_" + tier.id();
            RegistryObject<EnderChestBlock> chestBlock = BLOCKS.register(chestId, () -> new EnderChestBlock(tier, vb.blockProps(chestId)));
            RegistryObject<BlockItem> chestItem = ITEMS.register(chestId, () -> new BlockItem(chestBlock.get(), vb.itemProps(chestId)));
            ModRegistry.CHEST_BLOCKS.put(tier, chestBlock);
            ModRegistry.CHEST_ITEMS.put(tier, chestItem);

            String tankId = "ender_tank_" + tier.id();
            RegistryObject<EnderTankBlock> tankBlock = BLOCKS.register(tankId, () -> new EnderTankBlock(tier, vb.blockProps(tankId)));
            RegistryObject<BlockItem> tankItem = ITEMS.register(tankId, () -> new BlockItem(tankBlock.get(), vb.itemProps(tankId)));
            ModRegistry.TANK_BLOCKS.put(tier, tankBlock);
            ModRegistry.TANK_ITEMS.put(tier, tankItem);

            String bagId = "ender_bag_" + tier.id();
            RegistryObject<EnderBagItem> bagItem = ITEMS.register(bagId, () -> new EnderBagItem(tier, vb.itemProps(bagId).stacksTo(1)));
            ModRegistry.BAG_ITEMS.put(tier, bagItem);

            if (tier.level() > 1) {
                String upId = "tier_upgrade_" + tier.id();
                RegistryObject<TierUpgradeItem> upItem = ITEMS.register(upId, () -> new TierUpgradeItem(tier, vb.itemProps(upId)));
                ModRegistry.UPGRADE_ITEMS.put(tier, upItem);
            }
        }

        ModRegistry.CHEST_BLOCK_ENTITY = BLOCK_ENTITIES.register("ender_chest", () -> {
            Block[] arr = ModRegistry.CHEST_BLOCKS.values().stream().map(s -> (Block) s.get()).toArray(Block[]::new);
            return ForgeVersionHelper.createBlockEntityType(EnderChestBlockEntity::new, arr);
        });

        ModRegistry.TANK_BLOCK_ENTITY = BLOCK_ENTITIES.register("ender_tank", () -> {
            Block[] arr = ModRegistry.TANK_BLOCKS.values().stream().map(s -> (Block) s.get()).toArray(Block[]::new);
            return ForgeVersionHelper.createBlockEntityType(EnderTankBlockEntity::new, arr);
        });

        ModRegistry.CHEST_MENU = MENUS.register("ender_chest", () ->
                IForgeMenuType.create((id, inv, buf) -> {
                    MenuOpenData data = MenuOpenData.STREAM_CODEC.decode(buf);
                    return new EnderChestMenu(id, inv, data.tier(), data.pos());
                }));

        ModRegistry.TANK_MENU = MENUS.register("ender_tank", () ->
                IForgeMenuType.create((id, inv, buf) -> {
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

        ForgeVersionHelper.register(context, BLOCKS, ITEMS, BLOCK_ENTITIES, MENUS, TABS);
    }

    private static final class ForgePlatformBridge implements PlatformBridge {
        @Override
        public boolean isClient() {
            return FMLEnvironment.dist == Dist.CLIENT;
        }

        @Override
        public void sendToServer(CustomPacketPayload payload) {
            ForgeVersionHelper.sendToServer(payload);
        }

        @Override
        public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
            ForgeVersionHelper.sendToPlayer(player, payload);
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
            return ForgeVersionHelper.getFluidSprite(fluid);
        }

        @Override
        public int getFluidTint(Fluid fluid) {
            return ForgeVersionHelper.getFluidTint(fluid);
        }

        @Override
        public boolean isFluidGlowing(Fluid fluid) {
            return fluid.getFluidType().getLightLevel() > 0;
        }
    }
}
