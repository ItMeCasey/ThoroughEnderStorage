package com.itmecasey.thoroughenderstorage.network;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent from Client -> Server when the player saves Scope or 3-Color Code in the Config GUI.
 */
public record ConfigUpdatePayload(BlockPos pos, StorageScope scope, int packedCode) implements CustomPacketPayload {

    public static final Type<ConfigUpdatePayload> TYPE = VersionBridge.Holder.get().payloadType("config_update");

    public static final StreamCodec<FriendlyByteBuf, ConfigUpdatePayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBlockPos(payload.pos);
                buf.writeByte(payload.scope.ordinal());
                buf.writeShort(payload.packedCode);
            },
            buf -> new ConfigUpdatePayload(
                    buf.readBlockPos(),
                    StorageScope.values()[Math.max(0, Math.min(StorageScope.values().length - 1, buf.readByte()))],
                    buf.readShort() & 0xFFF
            )
    );

    public ColorCode colorCode() {
        return ColorCode.unpack(packedCode);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
