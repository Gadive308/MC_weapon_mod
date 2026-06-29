package com.newarsenal.item;

import com.newarsenal.NewArsenal;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Unit;

public class ModDataComponents {
    public static final DataComponentType<Unit> ASHEN_SPEAR_CHARGING = DataComponentType.<Unit>builder()
        .persistent(Unit.CODEC)
        .networkSynchronized(Unit.STREAM_CODEC)
        .build();

    public static final DataComponentType<String> FEARMONGER_OWNER = DataComponentType.<String>builder()
        .persistent(Codec.STRING)
        .networkSynchronized(ByteBufCodecs.STRING_UTF8)
        .build();

    public static void register() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, NewArsenal.id("ashen_spear_charging"), ASHEN_SPEAR_CHARGING);
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, NewArsenal.id("fearmonger_owner"), FEARMONGER_OWNER);
    }
}
