package com.newarsenal.networking;

import com.newarsenal.NewArsenal;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncManaPayload(float mana) implements CustomPacketPayload {
    public static final Type<SyncManaPayload> TYPE = new Type<>(NewArsenal.id("sync_mana"));

    public static final StreamCodec<FriendlyByteBuf, SyncManaPayload> STREAM_CODEC = StreamCodec.of(
        (buf, value) -> buf.writeFloat(value.mana()),
        buf -> new SyncManaPayload(buf.readFloat())
    );

    @Override
    public Type<SyncManaPayload> type() {
        return TYPE;
    }
}
