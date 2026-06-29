package com.newarsenal.index;

import com.newarsenal.NewArsenal;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
    public static final SoundEvent ITEM_SCYTHE_HIT = register("item.scythe.hit");
    public static final SoundEvent ITEM_ANCHORBLADE_HIT = register("item.anchorblade.hit");
    public static final SoundEvent ITEM_ASHEN_SPEAR_HIT = register("item.ashen_spear.hit");
    public static final SoundEvent ITEM_ASHEN_SPEAR_CRITICAL_HIT = register("item.ashen_spear.critical_hit");
    public static final SoundEvent ITEM_ASHEN_SPEAR_CHANNELING = register("item.ashen_spear.channeling");
    public static final SoundEvent ITEM_ASHEN_SPEAR_THROW_SHORT = register("item.ashen_spear.throw_short");
    public static final SoundEvent ITEM_ASHEN_SPEAR_THROW_LONG = register("item.ashen_spear.throw_long");
    public static final SoundEvent ITEM_FIRELIGHT_TARGET = register("item.firelight.target");
    public static final SoundEvent ITEM_FIRELIGHT_HIT = register("item.firelight.hit");
    public static final SoundEvent ITEM_FIRELIGHT_CRITICAL_HIT = register("item.firelight.critical_hit");
    public static final SoundEvent ITEM_FIRELIGHT_ABILITY_HIT = register("item.firelight.ability_hit");
    public static final SoundEvent ITEM_FIRELIGHT_ABILITY_CRITICAL_HIT = register("item.firelight.ability_critical_hit");
    public static final SoundEvent ITEM_FEARMONGER_BACKSTAB = register("item.fearmonger.backstab");
    public static final SoundEvent ITEM_FEARMONGER_SHADOWSTEP = register("item.fearmonger.shadowstep");
    public static final SoundEvent ITEM_FEARMONGER_LAUGH = register("item.fearmonger.laugh");
    public static final SoundEvent ITEM_FEARMONGER_KNIFE_THROW = register("item.fearmonger.knife_throw");
    public static final SoundEvent ITEM_FEARMONGER_STAB = register("item.fearmonger.stab");

    public static void register() {}

    private static SoundEvent register(String path) {
        ResourceKey<SoundEvent> key = ResourceKey.create(Registries.SOUND_EVENT, NewArsenal.id(path));
        return Registry.register(BuiltInRegistries.SOUND_EVENT, key, SoundEvent.createVariableRangeEvent(NewArsenal.id(path)));
    }
}
