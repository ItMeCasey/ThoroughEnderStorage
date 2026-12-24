package com.itmecasey.thoroughenderstorage.neoforge;

import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderChestRenderer1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderChestScreen1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderTankRenderer1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderTankScreen1211;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.BiFunction;

public final class NeoForgeVersionHelper {
    private NeoForgeVersionHelper() {}

    public static boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }

    public static TextureAtlasSprite getFluidSprite(Fluid fluid) {
        ResourceLocation tex = IClientFluidTypeExtensions.of(fluid).getStillTexture();
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(tex);
    }

    public static int getFluidTint(Fluid fluid) {
        int c = IClientFluidTypeExtensions.of(fluid).getTintColor();
        return (c & 0xFF000000) == 0 ? (0xFF000000 | c) : c;
    }

    public static void register(IEventBus modBus) {
        var recipes = net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, com.itmecasey.thoroughenderstorage.ModConstants.MOD_ID);
        recipes.register("bag_upgrade", () -> com.itmecasey.thoroughenderstorage.v1_21_1.BagUpgradeRecipe.SERIALIZER);
        recipes.register(modBus);
        modBus.addListener(NeoForgeVersionHelper::registerScreens);
        modBus.addListener(NeoForgeVersionHelper::registerRenderers);
        if (isClient()) {
            modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item e) ->
                    ModRegistry.BAG_ITEMS.values().forEach(bag -> e.register(com.itmecasey.thoroughenderstorage.v1_21_1.BagTint1211::color, bag.get())));
        }
        modBus.addListener(NeoForgeVersionHelper::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(NeoForgeVersionHelper::onItemPickup);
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
        event.register(ModRegistry.CHEST_MENU.get(), EnderChestScreen1211::new);
        event.register(ModRegistry.TANK_MENU.get(), EnderTankScreen1211::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestRenderer1211::new);
        event.registerBlockEntityRenderer(ModRegistry.TANK_BLOCK_ENTITY.get(), EnderTankRenderer1211::new);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModRegistry.CHEST_BLOCK_ENTITY.get(), (be, dir) ->
                new InvWrapper(new com.itmecasey.thoroughenderstorage.storage.LiveChestContainer(be)));

        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModRegistry.TANK_BLOCK_ENTITY.get(), (be, dir) ->
                new IFluidHandler() {
                    @Override
                    public int getTanks() {
                        return 1;
                    }

                    @Override
                    public FluidStack getFluidInTank(int tankIdx) {
                        var t = be.getServerTank();
                        return t != null && !t.isEmpty() ? new FluidStack(t.getFluid(), t.getAmount()) : FluidStack.EMPTY;
                    }

                    @Override
                    public int getTankCapacity(int tankIdx) {
                        return be.getTier().tankMillibuckets();
                    }

                    @Override
                    public boolean isFluidValid(int tankIdx, FluidStack stack) {
                        return !stack.isEmpty();
                    }

                    @Override
                    public int fill(FluidStack resource, FluidAction action) {
                        var t = be.getServerTank();
                        if (t == null || resource.isEmpty()) return 0;
                        int filled = t.fill(resource.getFluid(), resource.getAmount(), be.getTier(), action.simulate());
                        if (filled > 0 && action.execute()) {
                            be.syncToClients();
                        }
                        return filled;
                    }

                    @Override
                    public FluidStack drain(FluidStack resource, FluidAction action) {
                        var t = be.getServerTank();
                        if (t == null || resource.isEmpty() || t.getFluid() != resource.getFluid()) return FluidStack.EMPTY;
                        int drained = t.drain(resource.getFluid(), resource.getAmount(), action.simulate());
                        if (drained > 0 && action.execute()) {
                            be.syncToClients();
                        }
                        return drained > 0 ? new FluidStack(resource.getFluid(), drained) : FluidStack.EMPTY;
                    }

                    @Override
                    public FluidStack drain(int maxDrain, FluidAction action) {
                        var t = be.getServerTank();
                        if (t == null || t.isEmpty()) return FluidStack.EMPTY;
                        var f = t.getFluid();
                        int drained = t.drain(maxDrain, action.simulate());
                        if (drained > 0 && action.execute()) {
                            be.syncToClients();
                        }
                        return drained > 0 ? new FluidStack(f, drained) : FluidStack.EMPTY;
                    }
                });
    }
}
