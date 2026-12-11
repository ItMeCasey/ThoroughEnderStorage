package com.itmecasey.thoroughenderstorage.menu;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MenuOpenData(StorageTier tier, BlockPos pos) {
    public static final StreamCodec<FriendlyByteBuf, MenuOpenData> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeByte(data.tier.level());
                buf.writeBlockPos(data.pos);
            },
            buf -> new MenuOpenData(StorageTier.byLevel(buf.readByte()), buf.readBlockPos())
    );
}
