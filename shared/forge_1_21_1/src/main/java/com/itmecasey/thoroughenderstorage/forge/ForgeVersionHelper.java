package com.itmecasey.thoroughenderstorage.forge;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.network.BagSettingsPayload;
import com.itmecasey.thoroughenderstorage.network.ConfigUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ScrollUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ServerConfigHandler;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.LiveChestContainer;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderChestRenderer1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderChestScreen1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderTankRenderer1211;
import com.itmecasey.thoroughenderstorage.v1_21_1.EnderTankScreen1211;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ForgeVersionHelper {
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(
            ResourceLocation.fromNamespaceAndPath(ModConstants.MOD_ID, "main")
    ).networkProtocolVersion(1).simpleChannel();

    static {
        CHANNEL.messageBuilder(ConfigUpdatePayload.class)
                .encoder((msg, buf) -> ConfigUpdatePayload.STREAM_CODEC.encode(buf, msg))
                .decoder(ConfigUpdatePayload.STREAM_CODEC::decode)
                .consumerMainThread((msg, ctx) -> {
                    ServerConfigHandler.handle(msg, ctx.getSender());
                    ctx.setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(ScrollUpdatePayload.class)
                .encoder((msg, buf) -> ScrollUpdatePayload.STREAM_CODEC.encode(buf, msg))
                .decoder(ScrollUpdatePayload.STREAM_CODEC::decode)
                .consumerMainThread((msg, ctx) -> {
                    ServerConfigHandler.handleScroll(msg, ctx.getSender());
                    ctx.setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(BagSettingsPayload.class)
                .encoder((msg, buf) -> BagSettingsPayload.STREAM_CODEC.encode(buf, msg))
                .decoder(BagSettingsPayload.STREAM_CODEC::decode)
                .consumerMainThread((msg, ctx) -> {
                    ServerConfigHandler.handleBagSettings(msg, ctx.getSender());
                    ctx.setPacketHandled(true);
                })
                .add();
    }

    private ForgeVersionHelper() {}

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(java.util.function.BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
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

    public static void register(FMLJavaModLoadingContext context, DeferredRegister<?>... registers) {
        IEventBus bus = context.getModEventBus();
        var recipes = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.RECIPE_SERIALIZERS, ModConstants.MOD_ID);
        recipes.register("bag_upgrade", () -> com.itmecasey.thoroughenderstorage.v1_21_1.BagUpgradeRecipe.SERIALIZER);
        recipes.register(bus);
        for (DeferredRegister<?> reg : registers) {
            reg.register(bus);
        }
        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(ForgeVersionHelper::onClientSetup);
            bus.addListener(ForgeVersionHelper::onRegisterRenderers);
            bus.addListener((net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) ->
                    ModRegistry.BAG_ITEMS.values().forEach(bag -> e.register(com.itmecasey.thoroughenderstorage.v1_21_1.BagTint1211::color, bag.get())));
        }
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, ForgeVersionHelper::onAttachBlockEntityCaps);
        MinecraftForge.EVENT_BUS.addListener(ForgeVersionHelper::onItemPickup);
    }

    private static void onItemPickup(EntityItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        var entity = event.getItem();
        if (entity.hasPickUpDelay()) return;
        java.util.UUID reservedFor = net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(net.minecraft.world.entity.item.ItemEntity.class, entity, "target");
        if (reservedFor != null && !reservedFor.equals(sp.getUUID())) return;
        if (EnderBagItem.tryAutoPickup(sp, entity.getItem())) {
            entity.discard();
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
            event.setCanceled(true);
        }
    }

    private static void onAttachBlockEntityCaps(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity be = event.getObject();
        if (be instanceof EnderChestBlockEntity chestBe) {
            attach(event, "item_handler", ForgeCapabilities.ITEM_HANDLER, LazyOptional.of(() -> new InvWrapper(new LiveChestContainer(chestBe))));
        } else if (be instanceof EnderTankBlockEntity tankBe) {
            attach(event, "fluid_handler", ForgeCapabilities.FLUID_HANDLER, LazyOptional.of(() -> new ForgeFluidHandler(tankBe)));
        }
    }

    /** Offers one handler for the block's whole life and tells pipes when the block is gone. */
    private static <H> void attach(AttachCapabilitiesEvent<BlockEntity> event, String name, Capability<H> wanted, LazyOptional<H> handler) {
        event.addCapability(ResourceLocation.fromNamespaceAndPath(ModConstants.MOD_ID, name), new ICapabilityProvider() {
            @Override
            public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                return wanted.orEmpty(cap, handler);
            }
        });
        event.addListener(handler::invalidate);
    }

    private static final class ForgeFluidHandler implements IFluidHandler {
        private final EnderTankBlockEntity be;

        ForgeFluidHandler(EnderTankBlockEntity be) {
            this.be = be;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tankIdx) {
            var t = be.getServerTank();
            return t != null && !t.isEmpty() ? new FluidStack(t.getFluid(), t.getAmount()) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tankIdx) {
            return be.getTier().tankMillibuckets();
        }

        @Override
        public boolean isFluidValid(int tankIdx, @NotNull FluidStack stack) {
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
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            var t = be.getServerTank();
            if (t == null || resource.isEmpty() || t.getFluid() != resource.getFluid()) return FluidStack.EMPTY;
            int drained = t.drain(resource.getFluid(), resource.getAmount(), action.simulate());
            if (drained > 0 && action.execute()) {
                be.syncToClients();
            }
            return drained > 0 ? new FluidStack(resource.getFluid(), drained) : FluidStack.EMPTY;
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            var t = be.getServerTank();
            if (t == null || t.isEmpty()) return FluidStack.EMPTY;
            var f = t.getFluid();
            int drained = t.drain(maxDrain, action.simulate());
            if (drained > 0 && action.execute()) {
                be.syncToClients();
            }
            return drained > 0 ? new FluidStack(f, drained) : FluidStack.EMPTY;
        }
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistry.CHEST_MENU.get(), EnderChestScreen1211::new);
            MenuScreens.register(ModRegistry.TANK_MENU.get(), EnderTankScreen1211::new);
        });
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestRenderer1211::new);
        event.registerBlockEntityRenderer(ModRegistry.TANK_BLOCK_ENTITY.get(), EnderTankRenderer1211::new);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        if (payload instanceof ConfigUpdatePayload || payload instanceof ScrollUpdatePayload || payload instanceof BagSettingsPayload) {
            CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (payload instanceof ConfigUpdatePayload msg) {
            CHANNEL.send(msg, PacketDistributor.PLAYER.with(player));
        }
    }
}
