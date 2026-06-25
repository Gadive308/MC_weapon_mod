package com.newarsenal.effect;

import com.newarsenal.NewArsenal;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;

public class ModEffects {
    public static final Holder<MobEffect> STUN = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        ResourceKey.create(Registries.MOB_EFFECT, NewArsenal.id("stun")),
        new StunEffect()
    );

    public static void register() {}
}
