package com.itmecasey.thoroughenderstorage.network;

import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent from Client -> Server when the player scrolls or drags the Ender Chest scrollbar.
 */
public record ScrollUpdatePayload(int containerId, int scrollRow) implements CustomPacketPayload {

    public static final Type<ScrollUpdatePayload> TYPE = VersionBridge.Holder.get().payloadType("scroll_update");

    public static final StreamCodec<FriendlyByteBuf, ScrollUpdatePayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeInt(payload.containerId);
                buf.writeShort(payload.scrollRow);
            },
            buf -> new ScrollUpdatePayload(buf.readInt(), buf.readShort())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
