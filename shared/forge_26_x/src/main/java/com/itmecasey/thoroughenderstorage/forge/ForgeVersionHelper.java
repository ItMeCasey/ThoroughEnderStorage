package com.itmecasey.thoroughenderstorage.forge;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.network.BagSettingsPayload;
import com.itmecasey.thoroughenderstorage.network.ConfigUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ScrollUpdatePayload;
import com.itmecasey.thoroughenderstorage.network.ServerConfigHandler;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.v26_x.EnderChestRenderer26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderChestScreen26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderTankRenderer26x;
import com.itmecasey.thoroughenderstorage.v26_x.EnderTankScreen26x;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

public final class ForgeVersionHelper {
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(
            Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "main")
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
        return new BlockEntityType<>(factory::apply, java.util.Set.of(blocks));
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

    public static void register(FMLJavaModLoadingContext context, DeferredRegister<?>... registers) {
        var busGroup = context.getModBusGroup();
        for (DeferredRegister<?> reg : registers) {
            reg.register(busGroup);
        }
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FMLClientSetupEvent.getBus(busGroup).addListener(ForgeVersionHelper::onClientSetup);
            EntityRenderersEvent.RegisterRenderers.BUS.addListener(ForgeVersionHelper::onRegisterRenderers);
        }
        EntityItemPickupEvent.BUS.addListener(ForgeVersionHelper::onItemPickup);
    }

    private static boolean onItemPickup(EntityItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return false;
        var entity = event.getItem();
        if (entity.hasPickUpDelay()) return false;
        if (EnderBagItem.tryAutoPickup(sp, entity.getItem())) {
            entity.discard();
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
            return true;
        }
        return false;
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistry.CHEST_MENU.get(), EnderChestScreen26x::new);
            MenuScreens.register(ModRegistry.TANK_MENU.get(), EnderTankScreen26x::new);
        });
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.CHEST_BLOCK_ENTITY.get(), EnderChestRenderer26x::new);
        event.registerBlockEntityRenderer(ModRegistry.TANK_BLOCK_ENTITY.get(), EnderTankRenderer26x::new);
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
