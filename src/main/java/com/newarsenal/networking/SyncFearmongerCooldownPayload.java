package com.newarsenal.networking;

import com.newarsenal.NewArsenal;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncFearmongerCooldownPayload(
    int shadowstepRemaining,
    int shadowstepMax,
    int phantomKnifeRemaining,
    int phantomKnifeMax
) implements CustomPacketPayload {
    public static final Type<SyncFearmongerCooldownPayload> TYPE = new Type<>(NewArsenal.id("sync_fearmonger_cooldowns"));

    public static final StreamCodec<FriendlyByteBuf, SyncFearmongerCooldownPayload> STREAM_CODEC = StreamCodec.of(
        (buf, value) -> {
            buf.writeVarInt(value.shadowstepRemaining());
            buf.writeVarInt(value.shadowstepMax());
            buf.writeVarInt(value.phantomKnifeRemaining());
            buf.writeVarInt(value.phantomKnifeMax());
        },
        buf -> new SyncFearmongerCooldownPayload(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt()
        )
    );

    @Override
    public Type<SyncFearmongerCooldownPayload> type() {
        return TYPE;
    }
}
