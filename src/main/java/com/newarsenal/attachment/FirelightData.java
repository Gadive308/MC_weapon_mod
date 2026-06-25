package com.newarsenal.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FirelightData(Optional<UUID> markedTarget, long markTime, int stage) {
    public static final Codec<FirelightData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        UUIDUtil.CODEC.optionalFieldOf("marked_target").forGetter(FirelightData::markedTarget),
        Codec.LONG.fieldOf("mark_time").forGetter(FirelightData::markTime),
        Codec.INT.optionalFieldOf("stage", 0).forGetter(FirelightData::stage)
    ).apply(instance, FirelightData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FirelightData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FirelightData decode(RegistryFriendlyByteBuf buf) {
            return new FirelightData(
                buf.readOptional(b -> b.readUUID()),
                buf.readVarLong(),
                buf.readVarInt()
            );
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FirelightData data) {
            buf.writeOptional(data.markedTarget(), (b, uuid) -> b.writeUUID(uuid));
            buf.writeVarLong(data.markTime());
            buf.writeVarInt(data.stage());
        }
    };

    public FirelightData() {
        this(Optional.empty(), 0L, 0);
    }
}
