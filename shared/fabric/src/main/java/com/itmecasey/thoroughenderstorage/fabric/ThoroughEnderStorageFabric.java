package com.itmecasey.thoroughenderstorage.fabric;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlock;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlock;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.item.TierUpgradeItem;
import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.TeamBridgeHelper;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.FrequencyFluidTank;
import com.itmecasey.thoroughenderstorage.version.VersionBootstrap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class ThoroughEnderStorageFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new FabricPlatformBridge());

        VersionBridge vb = VersionBridge.Holder.get();

        for (StorageTier tier : StorageTier.values()) {
            String chestId = "ender_chest_" + tier.id();
            EnderChestBlock chestBlock = Registry.register(
                    BuiltInRegistries.BLOCK,
                    ModConstants.MOD_ID + ":" + chestId,
                    new EnderChestBlock(tier, vb.blockProps(chestId))
            );
            BlockItem chestItem = Registry.register(
                    BuiltInRegistries.ITEM,
                    ModConstants.MOD_ID + ":" + chestId,
                    new BlockItem(chestBlock, vb.itemProps(chestId))
            );
            ModRegistry.CHEST_BLOCKS.put(tier, () -> chestBlock);
            ModRegistry.CHEST_ITEMS.put(tier, () -> chestItem);

            String tankId = "ender_tank_" + tier.id();
            EnderTankBlock tankBlock = Registry.register(
                    BuiltInRegistries.BLOCK,
                    ModConstants.MOD_ID + ":" + tankId,
                    new EnderTankBlock(tier, vb.blockProps(tankId))
            );
            BlockItem tankItem = Registry.register(
                    BuiltInRegistries.ITEM,
                    ModConstants.MOD_ID + ":" + tankId,
                    new BlockItem(tankBlock, vb.itemProps(tankId))
            );
            ModRegistry.TANK_BLOCKS.put(tier, () -> tankBlock);
            ModRegistry.TANK_ITEMS.put(tier, () -> tankItem);

            String bagId = "ender_bag_" + tier.id();
            EnderBagItem bagItem = Registry.register(
                    BuiltInRegistries.ITEM,
                    ModConstants.MOD_ID + ":" + bagId,
                    new EnderBagItem(tier, vb.itemProps(bagId).stacksTo(1))
            );
            ModRegistry.BAG_ITEMS.put(tier, () -> bagItem);

            if (tier.level() > 1) {
                String upId = "tier_upgrade_" + tier.id();
                TierUpgradeItem upItem = Registry.register(
                        BuiltInRegistries.ITEM,
                        ModConstants.MOD_ID + ":" + upId,
                        new TierUpgradeItem(tier, vb.itemProps(upId))
                );
                ModRegistry.UPGRADE_ITEMS.put(tier, () -> upItem);
            }
        }

        Block[] chestBlocks = ModRegistry.CHEST_BLOCKS.values().stream().map(s -> (Block) s.get()).toArray(Block[]::new);
        BlockEntityType<EnderChestBlockEntity> chestBeType = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ModConstants.MOD_ID + ":ender_chest",
                FabricVersionHelper.createBlockEntityType(EnderChestBlockEntity::new, chestBlocks)
        );
        ModRegistry.CHEST_BLOCK_ENTITY = () -> chestBeType;

        Block[] tankBlocks = ModRegistry.TANK_BLOCKS.values().stream().map(s -> (Block) s.get()).toArray(Block[]::new);
        BlockEntityType<EnderTankBlockEntity> tankBeType = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ModConstants.MOD_ID + ":ender_tank",
                FabricVersionHelper.createBlockEntityType(EnderTankBlockEntity::new, tankBlocks)
        );
        ModRegistry.TANK_BLOCK_ENTITY = () -> tankBeType;

        FabricVersionHelper.registerMenusAndTab();
        FabricVersionHelper.registerItemTransfer(chestBeType);
        FluidStorage.SIDED.registerForBlockEntity((be, dir) -> new FabricTankStorage(be), tankBeType);
        FabricVersionHelper.registerNetworking();
    }

    private static final class FabricPlatformBridge implements PlatformBridge {
        @Override
        public boolean isClient() {
            return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
        }

        @Override
        public void sendToServer(CustomPacketPayload payload) {
            ClientPlayNetworking.send(payload);
        }

        @Override
        public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
            ServerPlayNetworking.send(player, payload);
        }

        @Override
        public void openMenu(ServerPlayer player, MenuProvider provider, MenuOpenData data) {
            FabricVersionHelper.openMenu(player, provider, data);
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
            return FabricVersionHelper.getFluidSprite(fluid);
        }

        @Override
        public int getFluidTint(Fluid fluid) {
            return FabricVersionHelper.getFluidTint(fluid);
        }

        @Override
        public boolean isFluidGlowing(Fluid fluid) {
            return FluidVariantAttributes.getLuminance(FluidVariant.of(fluid)) > 0;
        }
    }

    private record TankContent(Fluid fluid, int amount) {}

    /** Undoes a tank's changes when the transfer around them is called off. */
    private static final class TankTransactions extends SnapshotParticipant<TankContent> {
        private final FrequencyFluidTank tank;

        TankTransactions(FrequencyFluidTank tank) {
            this.tank = tank;
        }

        @Override
        protected TankContent createSnapshot() {
            return new TankContent(tank.getFluid(), tank.getAmount());
        }

        @Override
        protected void readSnapshot(TankContent content) {
            tank.restore(content.fluid(), content.amount());
        }
    }

    private static final class FabricTankStorage implements SingleSlotStorage<FluidVariant> {
        private final EnderTankBlockEntity be;

        FabricTankStorage(EnderTankBlockEntity be) {
            this.be = be;
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            FrequencyFluidTank tank = be.getServerTank();
            if (tank == null || resource.isBlank() || maxAmount <= 0) return 0;
            int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / 81L);
            if (mb <= 0) return 0;
            if (tank.fill(resource.getFluid(), mb, be.getTier(), true) <= 0) return 0;
            tank.transactions(() -> new TankTransactions(tank)).updateSnapshots(transaction);
            int moved = tank.fill(resource.getFluid(), mb, be.getTier(), false);
            transaction.addOuterCloseCallback(result -> {
                if (result.wasCommitted()) be.syncToClients();
            });
            return moved * 81L;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            FrequencyFluidTank tank = be.getServerTank();
            if (tank == null || resource.isBlank() || maxAmount <= 0) return 0;
            int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / 81L);
            if (mb <= 0) return 0;
            if (tank.drain(resource.getFluid(), mb, true) <= 0) return 0;
            tank.transactions(() -> new TankTransactions(tank)).updateSnapshots(transaction);
            int moved = tank.drain(resource.getFluid(), mb, false);
            transaction.addOuterCloseCallback(result -> {
                if (result.wasCommitted()) be.syncToClients();
            });
            return moved * 81L;
        }

        @Override
        public boolean isResourceBlank() {
            FrequencyFluidTank tank = be.getServerTank();
            return tank == null || tank.isEmpty();
        }

        @Override
        public FluidVariant getResource() {
            FrequencyFluidTank tank = be.getServerTank();
            if (tank == null || tank.getFluid() == Fluids.EMPTY) return FluidVariant.blank();
            return FluidVariant.of(tank.getFluid());
        }

        @Override
        public long getAmount() {
            FrequencyFluidTank tank = be.getServerTank();
            return tank != null ? tank.getAmount() * 81L : 0L;
        }

        @Override
        public long getCapacity() {
            return be.getTier().tankMillibuckets() * 81L;
        }
    }
}
