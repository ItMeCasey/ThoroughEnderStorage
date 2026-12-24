package com.itmecasey.thoroughenderstorage.neoforge;

import net.neoforged.neoforge.transfer.item.ItemResource;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.FrequencyFluidTank;
import com.itmecasey.thoroughenderstorage.v26_x.EnderChestRenderer26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderChestScreen26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderTankRenderer26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderTankScreen26x;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.TriState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.Set;
import java.util.function.BiFunction;

public final class NeoForgeVersionHelper {
    private NeoForgeVersionHelper() {}

    public static boolean isClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return new BlockEntityType<>(factory::apply, Set.of(blocks));
    }

    public static TextureAtlasSprite getFluidSprite(Fluid fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        return model.stillMaterial().sprite();
    }

    public static int getFluidTint(Fluid fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        if (model.fluidTintSource() == null) {
            return 0xFFFFFFFF;
        }
        int c = model.fluidTintSource().color(fluid.defaultFluidState());
        if (c == -1 && fluid.defaultFluidState().is(net.minecraft.tags.FluidTags.WATER)) {
            return 0xFF3F76E4;
        }
        return (c & 0xFF000000) == 0 ? (0xFF000000 | c) : c;
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(NeoForgeVersionHelper::registerScreens);
        modBus.addListener(NeoForgeVersionHelper::registerRenderers);
        modBus.addListener(NeoForgeVersionHelper::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(NeoForgeVersionHelper::onItemPickup);
        if (isClient() && (Boolean.getBoolean("thoroughenderstorage.captureTour") || Boolean.getBoolean("thoroughenderstorage.smokeExit"))) {
            try {
                Class<?> tour = Class.forName("com.itmecasey.thoroughenderstorage.v26_x.DevShowcaseTour26x");
                var onScreen = tour.getMethod("onScreen", net.minecraft.client.gui.screens.Screen.class);
                var onTick = tour.getMethod("onTick");
                NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> {
                    try { onScreen.invoke(null, event.getScreen()); } catch (Exception ignored) {}
                });
                NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
                    try { onTick.invoke(null); } catch (Exception ignored) {}
                });
            } catch (Exception ignored) {}
        }
    }

    private static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp)) return;
        var entity = event.getItemEntity();
        if (entity.hasPickUpDelay() || entity.getTarget() != null && !entity.getTarget().equals(sp.getUUID())) return;
        if (com.itmecasey.thoroughenderstorage.item.EnderBagItem.tryAutoPickup(sp, entity.getItem())) {
            entity.discard();
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
            event.setCanPickup(TriState.FALSE);
        }
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.CHEST_MENU.get(), EnderChestScreen26x::new);
        event.register(ModRegistry.TANK_MENU.get(), EnderTankScreen26x::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestRenderer26x::new);
        event.registerBlockEntityRenderer(ModRegistry.TANK_BLOCK_ENTITY.get(), EnderTankRenderer26x::new);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModRegistry.CHEST_BLOCK_ENTITY.get(), (be, dir) ->
                new ChestHandler(be));

        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModRegistry.TANK_BLOCK_ENTITY.get(), (be, dir) ->
                new NeoForge26xTankHandler(be));
    }

    private record FluidSnap(Fluid fluid, int amount) {}

    /** The shared slots a chest's tier reaches. It follows the chest when its colors or scope change, and is empty once the chest is gone. */
    private record ChestHandler(EnderChestBlockEntity be) implements ResourceHandler<ItemResource> {
        private ResourceHandler<ItemResource> now(int index) {
            java.util.Objects.checkIndex(index, size());
            var shared = be.getSharedInventory();
            return shared == null ? null : VanillaContainerWrapper.of(shared.all());
        }

        @Override
        public int size() {
            return be.getTier().chestSlots();
        }

        @Override
        public ItemResource getResource(int index) {
            var now = now(index);
            return now == null ? ItemResource.EMPTY : now.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            var now = now(index);
            return now == null ? 0L : now.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            var now = now(index);
            return now == null ? 0L : now.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            var now = now(index);
            return now != null && now.isValid(index, resource);
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext tx) {
            var now = now(index);
            return now == null ? 0 : now.insert(index, resource, amount, tx);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext tx) {
            var now = now(index);
            return now == null ? 0 : now.extract(index, resource, amount, tx);
        }
    }

    /** Undoes a tank's changes when the transfer around them is called off: one per tank, however many blocks share it. */
    private static final class TankJournal extends SnapshotJournal<FluidSnap> {
        private final FrequencyFluidTank tank;
        private final java.util.Set<EnderTankBlockEntity> changed = new java.util.HashSet<>();

        TankJournal(FrequencyFluidTank tank) {
            this.tank = tank;
        }

        void change(EnderTankBlockEntity be, TransactionContext tx) {
            updateSnapshots(tx);
            changed.add(be);
        }

        @Override
        protected FluidSnap createSnapshot() {
            return new FluidSnap(tank.getFluid(), tank.getAmount());
        }

        @Override
        protected void revertToSnapshot(FluidSnap snap) {
            tank.restore(snap.fluid(), snap.amount());
        }

        @Override
        protected void onRootCommit(FluidSnap originalState) {
            // a block next to a tank may move fluid again while the tank tells it about the change
            var tanks = java.util.List.copyOf(changed);
            changed.clear();
            tanks.forEach(EnderTankBlockEntity::syncToClients);
        }
    }

    private record NeoForge26xTankHandler(EnderTankBlockEntity be) implements ResourceHandler<FluidResource> {
        @Override
        public int size() {
            return 1;
        }

        @Override
        public FluidResource getResource(int index) {
            FrequencyFluidTank t = be.getServerTank();
            return t == null || t.isEmpty() ? FluidResource.EMPTY : FluidResource.of(t.getFluid());
        }

        @Override
        public long getAmountAsLong(int index) {
            FrequencyFluidTank t = be.getServerTank();
            return t == null ? 0L : t.getAmount();
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return be.getTier().tankMillibuckets();
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return !resource.isEmpty();
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext tx) {
            FrequencyFluidTank t = be.getServerTank();
            if (t == null || resource.isEmpty() || amount <= 0) return 0;
            int sim = t.fill(resource.getFluid(), amount, be.getTier(), true);
            if (sim > 0) {
                t.transactions(() -> new TankJournal(t)).change(be, tx);
                t.fill(resource.getFluid(), sim, be.getTier(), false);
            }
            return sim;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext tx) {
            FrequencyFluidTank t = be.getServerTank();
            if (t == null || resource.isEmpty() || amount <= 0) return 0;
            int sim = t.drain(resource.getFluid(), amount, true);
            if (sim > 0) {
                t.transactions(() -> new TankJournal(t)).change(be, tx);
                t.drain(resource.getFluid(), sim, false);
            }
            return sim;
        }
    }
}
