package com.newarsenal.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record BackWeaponData(ItemStack backWeapon, boolean holdingBackWeapon) {
    public static final Codec<BackWeaponData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ItemStack.CODEC.optionalFieldOf("back_weapon", ItemStack.EMPTY).forGetter(BackWeaponData::backWeapon),
        Codec.BOOL.optionalFieldOf("holding_back_weapon", false).forGetter(BackWeaponData::holdingBackWeapon)
    ).apply(instance, BackWeaponData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BackWeaponData> STREAM_CODEC = StreamCodec.composite(
        ItemStack.OPTIONAL_STREAM_CODEC, BackWeaponData::backWeapon,
        ByteBufCodecs.BOOL, BackWeaponData::holdingBackWeapon,
        BackWeaponData::new
    );

    public BackWeaponData() {
        this(ItemStack.EMPTY, false);
    }
}
