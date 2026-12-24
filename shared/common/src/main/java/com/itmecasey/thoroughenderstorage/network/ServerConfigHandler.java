package com.itmecasey.thoroughenderstorage.network;

import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlockEntity;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public final class ServerConfigHandler {
    private ServerConfigHandler() {}

    public static void handleBagSettings(BagSettingsPayload payload, ServerPlayer player) {
        if (player == null) return;
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof EnderBagItem) {
            EnderBagItem.setAutoPickup(main, payload.autoPickup());
            return;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof EnderBagItem) {
            EnderBagItem.setAutoPickup(off, payload.autoPickup());
        }
    }

    public static void handleScroll(ScrollUpdatePayload payload, ServerPlayer player) {
        if (player == null) return;
        if (player.containerMenu instanceof EnderChestMenu menu && menu.containerId == payload.containerId()) {
            menu.setScrollRow(payload.scrollRow());
            // the same slots now show other items, which Minecraft would not notice
            menu.sendAllDataToRemote();
        }
    }

    public static void handle(ConfigUpdatePayload payload, ServerPlayer player) {
        if (player == null || !player.level().isLoaded(payload.pos())
                || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) return;
        BlockEntity be = player.level().getBlockEntity(payload.pos());
        if (!(be instanceof AbstractEnderStorageBlockEntity storageBe)) {
            return;
        }
        if (!storageBe.canAccess(player)) {
            VersionBridge.Holder.get().sendActionBar(
                    player,
                    Component.translatable("message.thoroughenderstorage.no_access", storageBe.getScope().displayName())
            );
            return;
        }
        storageBe.applyConfig(player, payload.scope(), payload.colorCode());
    }
}
