package com.itmecasey.thoroughenderstorage.network;

import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent from Client -> Server when toggling Ender Bag settings (e.g. Auto-Pickup).
 */
public record BagSettingsPayload(boolean autoPickup) implements CustomPacketPayload {

    public static final Type<BagSettingsPayload> TYPE = VersionBridge.Holder.get().payloadType("bag_settings");

    public static final StreamCodec<FriendlyByteBuf, BagSettingsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeBoolean(payload.autoPickup),
            buf -> new BagSettingsPayload(buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
