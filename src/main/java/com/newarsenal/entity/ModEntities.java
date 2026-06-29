package com.newarsenal.entity;

import com.newarsenal.NewArsenal;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final ResourceKey<EntityType<?>> THROWN_ASHEN_SPEAR_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE, NewArsenal.id("thrown_ashen_spear")
    );
    public static final ResourceKey<EntityType<?>> PHANTOM_KNIFE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE, NewArsenal.id("phantom_knife")
    );

    public static final EntityType<ThrownAshenSpear> THROWN_ASHEN_SPEAR = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        THROWN_ASHEN_SPEAR_KEY,
        EntityType.Builder.<ThrownAshenSpear>of(ThrownAshenSpear::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(4)
            .updateInterval(20)
            .build(THROWN_ASHEN_SPEAR_KEY)
    );

    public static final EntityType<PhantomKnifeEntity> PHANTOM_KNIFE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        PHANTOM_KNIFE_KEY,
        EntityType.Builder.<PhantomKnifeEntity>of(PhantomKnifeEntity::new, MobCategory.MISC)
            .sized(0.35F, 0.35F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build(PHANTOM_KNIFE_KEY)
    );

    public static void register() {}
}
