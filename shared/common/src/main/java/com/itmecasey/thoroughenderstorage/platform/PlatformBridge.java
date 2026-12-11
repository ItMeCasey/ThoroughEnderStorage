package com.itmecasey.thoroughenderstorage.platform;

import com.itmecasey.thoroughenderstorage.menu.MenuOpenData;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.material.Fluid;

public interface PlatformBridge {

    final class Holder {
        private static PlatformBridge instance;

        public static void set(PlatformBridge bridge) {
            instance = bridge;
        }

        public static PlatformBridge get() {
            if (instance == null) {
                throw new IllegalStateException("PlatformBridge has not been initialized!");
            }
            return instance;
        }
    }

    boolean isClient();

    void sendToServer(CustomPacketPayload payload);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    void openMenu(ServerPlayer player, MenuProvider provider, MenuOpenData data);

    /**
     * Returns the player's team identifier (FTB Teams if present, else Vanilla Scoreboard team),
     * or empty string if the player is not in a team.
     */
    String getTeamId(ServerPlayer player);

    /**
     * Resolves a human-readable team name for display in tooltips and config screens.
     */
    String getTeamDisplayName(MinecraftServer server, String teamId);

    TextureAtlasSprite getFluidSprite(Fluid fluid);

    int getFluidTint(Fluid fluid);

    boolean isFluidGlowing(Fluid fluid);
}
