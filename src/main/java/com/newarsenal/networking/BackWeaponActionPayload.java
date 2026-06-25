package com.newarsenal.networking;

import com.newarsenal.NewArsenal;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BackWeaponActionPayload(int action) implements CustomPacketPayload {
    public static final int TOGGLE_HOLD = 0;
    public static final int SWAP = 1;

    public static final Type<BackWeaponActionPayload> TYPE = new Type<>(NewArsenal.id("back_weapon_action"));

    public static final StreamCodec<FriendlyByteBuf, BackWeaponActionPayload> STREAM_CODEC = StreamCodec.of(
        (buf, value) -> buf.writeVarInt(value.action()),
        buf -> new BackWeaponActionPayload(buf.readVarInt())
    );

    @Override
    public Type<BackWeaponActionPayload> type() {
        return TYPE;
    }
}
