package com.newarsenal.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ManaData(float mana) {
    public static final float MAX_MANA = 100.0F;

    public static final Codec<ManaData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.FLOAT.fieldOf("mana").forGetter(ManaData::mana)
    ).apply(instance, ManaData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ManaData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, ManaData::mana,
        ManaData::new
    );

    public ManaData() {
        this(MAX_MANA);
    }
}
